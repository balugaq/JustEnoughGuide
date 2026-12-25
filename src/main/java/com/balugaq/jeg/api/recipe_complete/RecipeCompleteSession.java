/*
 * Copyright (c) 2024-2026 balugaq
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 */

package com.balugaq.jeg.api.recipe_complete;

import com.balugaq.jeg.api.objects.events.GuideEvents;
import com.balugaq.jeg.api.objects.events.RecipeCompleteEvents;
import com.balugaq.jeg.api.recipe_complete.source.ContainerInteractor;
import com.balugaq.jeg.api.recipe_complete.source.ItemSource;
import com.balugaq.jeg.core.lang.Lang;
import com.balugaq.jeg.implementation.JustEnoughGuide;
import com.balugaq.jeg.utils.Debug;
import com.balugaq.jeg.utils.GuideUtil;
import com.balugaq.jeg.utils.RecipeCompletionUtils;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItem;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import me.mrCookieSlime.CSCoreLibPlugin.general.Inventory.ClickAction;
import me.mrCookieSlime.Slimefun.api.inventory.BlockMenu;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.RecipeChoice;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.index.qual.Positive;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Range;
import org.jetbrains.annotations.UnknownNullability;
import org.jspecify.annotations.NullMarked;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author balugaq
 * @since 2.0
 */
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@NoArgsConstructor(access = AccessLevel.PRIVATE)
@Data
@NullMarked
@SuppressWarnings({"deprecation", "unused", "ConstantValue"})
public class RecipeCompleteSession {
    private static Map<Player, RecipeCompleteSession> SESSIONS = new ConcurrentHashMap<>();

    public static void shutdown() {
        SESSIONS.clear();
    }
    private final Map<ItemSource, Object> cache = new HashMap<>();
    private final Set<ItemSource> notHandleable = new HashSet<>();
    private final Map<ItemStack, Set<ItemSource>> itemNotIn = new HashMap<>();
    private Player player;
    private GuideEvents.@UnknownNullability ItemButtonClickEvent event;
    private @UnknownNullability Location target;
    private Block block;
    private @UnknownNullability Inventory inventory;
    private @UnknownNullability BlockMenu menu;
    private ClickAction clickAction;
    private SlimefunItem slimefunItem;
    private @Range(from = 0, to = 53) int[] ingredientSlots;
    private boolean unordered;
    private @Positive int recipeDepth;
    private @NonNegative int pushed;
    private int times;
    private boolean expired;
    private ContainerInteractor interactor;
    private List<@Nullable RecipeChoice> choices;

    @Nullable
    public static RecipeCompleteSession create(BlockMenu menu, Player player, ClickAction clickAction, @Range(from = 0, to = 53) int[] ingredientSlots, boolean unordered, int recipeDepth) {
        player = GuideUtil.updatePlayer(player);
        if (player == null) return null;
        if (!RecipeCompleteRateLimiter.tryAcquire(player)) {
            player.sendMessage(Lang.t("recipe-complete.rate-limited"));
            return null;
        }
        var session = new RecipeCompleteSession();
        session.player = player;
        session.block = menu.getBlock();
        session.menu = menu;
        session.clickAction = clickAction;
        session.ingredientSlots = ingredientSlots;
        session.unordered = unordered;
        session.recipeDepth = recipeDepth;
        Debug.debug(session + " is created");
        return fireEvent(session);
    }

    @Nullable
    private static RecipeCompleteSession fireEvent(RecipeCompleteSession session) {
        var event = new RecipeCompleteEvents.SessionCreateEvent(session);
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            String reason = event.getCancelReason();
            session.player.sendMessage(Lang.t("recipe-complete.cancelled",
                reason == null ? Lang.t("recipe-complete.cancelled-reason-unknown") : reason));
            return null;
        }
        SESSIONS.put(session.getPlayer(), session);
        return event.getSession();
    }

    @Nullable
    public static RecipeCompleteSession create(Block block, Inventory inventory, Player player, ClickAction clickAction, @Range(from = 0, to = 53) int[] ingredientSlots, boolean unordered, int recipeDepth) {
        player = GuideUtil.updatePlayer(player);
        if (player == null) return null;
        if (!RecipeCompleteRateLimiter.tryAcquire(player)) {
            player.sendMessage(Lang.t("recipe-complete.rate-limited"));
            return null;
        }
        var session = new RecipeCompleteSession();
        session.player = player;
        session.block = block;
        session.inventory = inventory;
        session.clickAction = clickAction;
        session.ingredientSlots = ingredientSlots;
        session.unordered = unordered;
        session.recipeDepth = recipeDepth;
        Debug.debug(session + " is created");
        return fireEvent(session);
    }

    public static void complete(Player player) {
        var session = getSession(player);
        if (session == null) return;
        complete(session);
    }

    public static void complete(RecipeCompleteSession session) {
        Debug.debug(session + " is completed");
        Bukkit.getPluginManager().callEvent(new RecipeCompleteEvents.SessionCompleteEvent(session));
        session.setExpired(true);
    }

    public static void cancel(Player player) {
        var session = getSession(player);
        if (session == null) return;
        cancel(session);
    }

    public static void cancel(RecipeCompleteSession session) {
        Debug.debug(session + " is cancelled");
        Bukkit.getPluginManager().callEvent(new RecipeCompleteEvents.SessionCancelEvent(session));
        session.setExpired(true);
    }

    @Nullable
    public static RecipeCompleteSession getSession(Player player) {
        return SESSIONS.get(player);
    }

    public static boolean canStart(RecipeCompleteSession session) {
        var event = new RecipeCompleteEvents.SessionStartEvent(session);
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled() || session.isExpired()) {
            String reason = event.getCancelReason();
            Debug.debug(session + " cannot start for the reason: " + reason);
            cancel(session);
            session.player.sendMessage(Lang.t("recipe-complete.cancelled",
                reason == null ? Lang.t("recipe-complete.cancelled-reason-unknown") : reason));
        }
        return !event.isCancelled() && !session.isExpired();
    }

    @Nullable
    public <T> T getCache(ItemSource source, Class<T> clazz) {
        var obj = cache.get(source);
        return clazz.isInstance(obj) ? clazz.cast(obj) : null;
    }

    public void setCache(ItemSource source, Object obj) {
        cache.put(source, obj);
    }

    @SuppressWarnings("ConstantValue")
    public Location getLocation() {
        return block != null ? block.getLocation() : menu.getLocation();
    }

    public boolean isNotHandleable(ItemSource source) {
        return notHandleable.contains(source);
    }

    public void setNotHandleable(ItemSource source) {
        notHandleable.add(source);
    }

    public boolean isExpired() {
        return expired || pushed > 3456 || !RecipeCompletionUtils.depthInRange(player, recipeDepth);
    }

    public static void setExpired(Player player) {
        var session = getSession(player);
        if (session != null) session.setExpired(true);
    }

    public void setExpired(boolean expired) {
        this.expired = expired;
        if (expired) {
            Debug.debug(this + " is expired");
            SESSIONS.remove(getPlayer());
        } else {
            SESSIONS.put(getPlayer(), this);
        }
    }

    public void complete() {
        complete(this);
    }

    public void cancel() {
        cancel(this);
    }

    public ClickAction getClickAction() {
        if (event != null) return event.getClickAction();
        return clickAction;
    }

    public void setTimes(int times) {
        if (times <= 0) {
            cancel();
            return;
        }
        if (times > JustEnoughGuide.getConfigManager().getMaxRecipeCompletionTimes()) {
            times = JustEnoughGuide.getConfigManager().getMaxRecipeCompletionTimes();
        }
        this.times = times;
    }

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    public boolean canStart() {
        return canStart(this);
    }

    public boolean itemNotIn(ItemSource source, ItemStack itemStack) {
        return itemNotIn.containsKey(itemStack) && itemNotIn.get(itemStack).contains(source);
    }

    public void setItemNotIn(ItemSource source, ItemStack itemStack) {
        if (!itemNotIn.containsKey(itemStack)) {
            itemNotIn.put(itemStack, new HashSet<>());
        }
        itemNotIn.get(itemStack).add(source);
    }

    @Override
    public String toString() {
        return "RecipeCompleteSession{type=" + (inventory == null ? "sf" : "vanilla") + ", player=" + player.getUniqueId() + "}";
    }
}

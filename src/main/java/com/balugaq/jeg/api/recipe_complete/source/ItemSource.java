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

package com.balugaq.jeg.api.recipe_complete.source;

import com.balugaq.jeg.api.recipe_complete.RecipeCompletableRegistry;
import com.balugaq.jeg.api.recipe_complete.RecipeCompleteSession;
import com.balugaq.jeg.core.lang.Lang;
import com.balugaq.jeg.utils.Debug;
import com.balugaq.jeg.utils.GuideUtil;
import com.balugaq.jeg.utils.RecipeCompletionUtils;
import com.balugaq.jeg.utils.StackUtils;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItem;
import it.unimi.dsi.fastutil.ints.IntSet;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.plugin.java.JavaPlugin;
import org.checkerframework.checker.index.qual.NonNegative;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NullMarked;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author balugaq
 * @since 1.9
 */
@SuppressWarnings("unused")
@NullMarked
public interface ItemSource {
    JavaPlugin plugin();

    // 返回这个 session 是否可以从这个 source 获取物品
    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    boolean handleable(RecipeCompleteSession session);

    /**
     * @return gotten
     */
    @NonNegative
    long getItemStack(RecipeCompleteSession session, ItemStack itemStack, long need);

    @NonNegative
    long countAmount(RecipeCompleteSession session, ItemStack template);

    /**
     * The handle level of the source. The lower the level, the earlier items will try to be gotten from.
     *
     * @return the handle level
     */
    default int handleLevel() {
        return 20;
    }

    @CanIgnoreReturnValue
    static boolean completeRecipeWithGuide(RecipeCompleteSession session) {
        Debug.debug("handling " + session + " :completeRecipeWithGuide");
        var event = session.getEvent();
        var ingredientSlots = session.getIngredientSlots();
        var recipeDepth = session.getRecipeDepth();

        Player player = GuideUtil.updatePlayer(event.getPlayer());
        if (player == null) {
            return false;
        }

        ItemStack clickedItem = event.getClickedItem();
        if (clickedItem == null) {
            return false;
        }

        var success = completeRecipeWithGuide(session, clickedItem, session.getSlimefunItem(), session.getTimes());
        RecipeCompletionUtils.handleMissingMaterial(session);
        return success;
    }

    static boolean completeRecipeWithGuide(RecipeCompleteSession session, ItemStack targetItem, SlimefunItem sf, int times) {
        Debug.debug("handling " + session + " :completeRecipeWithGuide#sub");

        Player player = GuideUtil.updatePlayer(session.getEvent().getPlayer());
        if (player == null) return false;
        session.getEvent().setCancelled(true);

        // involves amounts in choices
        List<@Nullable RecipeChoice> choices = RecipeCompletionUtils.getRecipe(player, session.getSlimefunItem(), targetItem);
        if (choices == null) {
            RecipeCompletionUtils.sendMissingMaterial(player, targetItem, session.getTimes());
            return false;
        }
        session.setChoices(choices);

        // 支持针对机器本体自定义处理
        if (session.getMenu() != null) {
            var theMachine = session.getMenu().getPreset().getSlimefunItem();
            var injector = RecipeCompletableRegistry.getRecipeCompletableInjector(theMachine);
            if (injector != null) {
                try {
                    // 处理 Injector
                    if (!injector.inject(session, sf, times)) {
                        // inject 返回 true 时才继续执行原本的逻辑
                        return true; // todo: invalid the return value and let session become a context, which injector can edit some values.
                    }
                } catch (Exception e) {
                    Lang.sendMessage(player, "recipe-completion.injector-failed");
                    Debug.warn("Could not inject recipe completion: " + e.getMessage() + " with " + injector.getClass());
                    Debug.trace(e);
                }
            }
        }

        int maxTimes = times;

        // 计算实际可最大合成数
        var craftResult = RecipeCompletionUtils.maxCraftable(maxTimes, session.getInteractor(), choices);
        if (craftResult.leftInt() <= 0) {
            // 无法放置
            Lang.sendMessage(player, "recipe-complete.no-space");
            return false;
        }

        if (craftResult.leftInt() < session.getTimes()) {
            // 可供放置的位置不足，这部分另外提醒
            Lang.sendMessage(player, "recipe-complete.insufficient-space",
                craftResult.leftInt(), session.getTimes(), craftResult.leftInt() * 100 / session.getTimes());
        }

        maxTimes = craftResult.leftInt(); // actual max times

        // 获取物品并推送
        Map<ItemStack, Integer> missingMap = new HashMap<>();
        Map<ItemStack, Integer> pushFailed = new HashMap<>();
        for (int i = 0; i < choices.size(); i++) {
            if (i >= session.getIngredientSlots().length) break;

            RecipeChoice choice = choices.get(i);
            if (choice == null) continue;

            ItemStack itemStack = RecipeCompletionUtils.toItemStacks(choice).getFirst();
            var key = StackUtils.asKey(itemStack);
            var preferred = craftResult.right().getOrDefault(key, IntSet.of());
            // Issue #64
            // 防止出现目标容器在计算期间容量变化导致无法推送物品
            if (!session.getInteractor().fits(itemStack, i, preferred)) continue;

            int amt = itemStack.getAmount() * maxTimes;
            int receivedAmount = (int) RecipeCompleteProvider.getItemStack(session, itemStack, amt);
            if (receivedAmount < amt) {
                if (session.isExpired() || !RecipeCompletionUtils.depthInRange(player, session.getRecipeDepth() + 1)) {
                    RecipeCompletionUtils.sendMissingMaterial(player, itemStack, amt - receivedAmount);
                } else {
                    // schedule -> 补全材料的材料配方
                    missingMap.compute(key, (k, v) -> v == null ? amt - receivedAmount : v + amt - receivedAmount);
                }
            }

            if (receivedAmount > 0) {
                var stk = StackUtils.getAsQuantity(itemStack, receivedAmount);
                session.getInteractor().pushItem(stk, i, preferred);
                // 防止出现目标容器在计算期间容量变化导致无法推送物品
                session.setPushed(session.getPushed() + receivedAmount - stk.getAmount());
                if (stk.getAmount() > 0) {
                    pushFailed.compute(key, (k, v) -> v == null ? stk.getAmount() : stk.getAmount() + v);
                }
            }
        }

        boolean sendHeadMessage = false;
        if (!missingMap.isEmpty()) {
            if (RecipeCompletionUtils.depthInRange(player, session.getRecipeDepth() + 1)) {
                for (var e : missingMap.entrySet()) {
                    if (!sendHeadMessage) {
                        sendHeadMessage(player, targetItem, session.getRecipeDepth());
                        sendHeadMessage = true;
                    }
                    SlimefunItem sf2 = SlimefunItem.getByItem(e.getKey());
                    if (sf2 == null) {
                        // 暂不支持非粘液物品配方补全
                        RecipeCompletionUtils.sendMissingMaterial(player, e.getKey(), e.getValue());
                    } else {
                        session.setRecipeDepth(session.getRecipeDepth() + 1);
                        completeRecipeWithGuide(session, e.getKey(), sf2, e.getValue());
                        session.setRecipeDepth(session.getRecipeDepth() - 1);
                    }
                }
            } else {
                sendHeadMessage(player, targetItem, session.getRecipeDepth());
                for (var e : missingMap.entrySet()) {
                    RecipeCompletionUtils.sendMissingMaterial(player, e.getKey(), e.getValue());
                }
            }
        }

        if (!pushFailed.isEmpty()) {
            for (var e : pushFailed.entrySet()) {
                player.sendMessage(Lang.t("recipe-complete.cannot-place",
                    RecipeCompletionUtils.getAmountString(e.getKey(), e.getValue())));
                player.getWorld().dropItemNaturally(player.getLocation(), StackUtils.getAsQuantity(e.getKey(), e.getValue()));
            }
        }

        return true;
    }

    private static void sendHeadMessage(Player player, ItemStack targetItem, int depth) {
        String[] parts = RecipeCompletionUtils.splitAround(Lang.t("recipe-complete.trying", RecipeCompletionUtils.COMPONENT_PLACEHOLDER));
        player.sendMessage(Component.text().color(NamedTextColor.GREEN)
            .append(Component.text(parts[0]))
            .append(RecipeCompletionUtils.getClickableItemName(targetItem))
            .append(Component.text(parts[1]))
            .hoverEvent(HoverEvent.showText(Component.text().color(NamedTextColor.YELLOW)
                .append(Component.text(Lang.t("recipe-complete.hover-recipe-depth", depth))))));
    }
}

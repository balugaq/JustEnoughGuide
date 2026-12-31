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

package com.balugaq.jeg.core.integrations.slimeaeplugin;

import com.balugaq.jeg.api.recipe_complete.RecipeCompleteSession;
import com.balugaq.jeg.api.recipe_complete.RecipeCompletableRegistry;
import com.balugaq.jeg.api.recipe_complete.inject.RecipeCompletableInjector;
import com.balugaq.jeg.api.recipe_complete.source.RecipeCompleteProvider;
import com.balugaq.jeg.core.integrations.Integration;
import com.balugaq.jeg.utils.RecipeCompletionUtils;
import com.balugaq.jeg.utils.ReflectionUtil;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItem;
import io.github.thebusybiscuit.slimefun4.implementation.Slimefun;
import io.github.thebusybiscuit.slimefun4.libraries.dough.protection.Interaction;
import me.ddggdd135.slimeae.SlimeAEPlugin;
import me.ddggdd135.slimeae.api.interfaces.IStorage;
import me.ddggdd135.slimeae.api.interfaces.ISettingSlotHolder;
import me.ddggdd135.slimeae.core.NetworkInfo;
import me.ddggdd135.slimeae.core.items.MenuItems;
import me.ddggdd135.slimeae.utils.ItemUtils;
import me.mrCookieSlime.Slimefun.api.inventory.BlockMenu;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NullMarked;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * @author balugaq
 * @since 1.9
 */
@SuppressWarnings({"DataFlowIssue", "ConstantValue"})
@NullMarked
public class SlimeAEPluginIntegrationMain implements Integration {
    public static final int[] CRAFTING_TERMINAL_INPUT_SLOTS = new int[]{6, 7, 8, 15, 16, 17, 24, 25, 26};
    public static final int[] PATTERN_TERMINAL_INPUT_SLOTS = new int[]{6, 7, 8, 15, 16, 17, 24, 25, 26};
    public static final int[] PATTERN_WORKBENCH_INPUT_SLOTS = new int[]{
        0, 1, 2, 3, 4, 5, 6, 7, 8,
        9, 10, 11, 12, 13, 14, 15, 16, 17,
        18, 19, 20, 21, 22, 23, 24, 25, 26
    };
    public static final int[] EXPORT_BUS_SETTING_SLOTS = new int[]{3, 4, 5, 12, 13, 14, 21, 22, 23};
    public static final String[] EXPORT_BUS_IDS = new String[]{
        "ME_EXPORT_BUS",
        "ME_VANILLA_EXPORT_BUS",
        "ME_ADVANCED_EXPORT_BUS",
        "ME_ADVANCED_VANILLA_EXPORT_BUS",
        "ME_CHAINED_EXPORT_BUS",
        "ME_IE_BUS",
        "ME_VANILLA_IE_BUS",
        "ME_ADVANCED_IE_BUS",
        "ME_ADVANCED_VANILLA_IE_BUS",
        "ME_CHAINED_IE_BUS"
    };
    public static final List<SlimefunItem> handledSlimefunItems = new ArrayList<>();
    private static final List<RecipeCompletableInjector> handledInjectors = new ArrayList<>();
    public static final BlockFace[] VALID_FACES = new BlockFace[]{
        BlockFace.UP, BlockFace.DOWN, BlockFace.NORTH, BlockFace.EAST, BlockFace.SOUTH, BlockFace.WEST
    };
    public static JavaPlugin plugin = null;

    public static JavaPlugin getPlugin() {
        if (plugin == null) {
            plugin = (JavaPlugin) Bukkit.getPluginManager().getPlugin("SlimeAEPlugin");
        }

        return plugin;
    }

    public static Set<IStorage> findNearbyIStorages(Player p, Location location) {
        Set<IStorage> networkStorages = new HashSet<>();

        for (BlockFace blockFace : VALID_FACES) {
            Location clone = location.clone();
            switch (blockFace) {
                case NORTH -> clone.set(clone.getBlockX(), clone.getBlockY(), clone.getBlockZ() - 1);
                case EAST -> clone.set(clone.getBlockX() + 1, clone.getBlockY(), clone.getBlockZ());
                case SOUTH -> clone.set(clone.getBlockX(), clone.getBlockY(), clone.getBlockZ() + 1);
                case WEST -> clone.set(clone.getBlockX() - 1, clone.getBlockY(), clone.getBlockZ());
                case UP -> clone.set(clone.getBlockX(), clone.getBlockY() + 1, clone.getBlockZ());
                case DOWN -> clone.set(clone.getBlockX(), clone.getBlockY() - 1, clone.getBlockZ());
            }
            NetworkInfo def2 = SlimeAEPlugin.getNetworkData().getNetworkInfo(clone);
            if (def2 != null) {
                var storage = getIStorage(def2);
                if (storage != null && Slimefun.getProtectionManager().hasPermission(p, clone, Interaction.INTERACT_BLOCK)) {
                    networkStorages.add(storage);
                }
            }
        }

        return networkStorages;
    }

    @Nullable
    public static IStorage getIStorage(NetworkInfo info) {
        return (IStorage) ReflectionUtil.invokeMethod(info, "getStorage");
    }

    public static void rrc(String id, int[] slots, boolean unordered) {
        SlimefunItem slimefunItem = SlimefunItem.getById(id);
        if (slimefunItem != null) {
            rrc(slimefunItem, slots, unordered);
        }
    }

    public static void rrc(SlimefunItem slimefunItem, int[] slots, boolean unordered) {
        handledSlimefunItems.add(slimefunItem);
        RecipeCompletableRegistry.registerRecipeCompletable(slimefunItem, slots, unordered);
    }

    @Override
    public String getHookPlugin() {
        return "SlimeAEPlugin";
    }

    @Override
    public void onEnable() {
        RecipeCompleteProvider.addSource(new SlimeAEPluginSource() {});

        rrc("ME_CRAFTING_TERMINAL", CRAFTING_TERMINAL_INPUT_SLOTS, false);
        rrc("ME_PATTERN_TERMINAL", PATTERN_TERMINAL_INPUT_SLOTS, false);
        rrc("PATTERN_WORKBENCH", PATTERN_WORKBENCH_INPUT_SLOTS, true);

        for (String id : EXPORT_BUS_IDS) {
            SlimefunItem slimefunItem = SlimefunItem.getById(id);
            if (slimefunItem == null) continue;
            rrc(slimefunItem, EXPORT_BUS_SETTING_SLOTS, false);
            RecipeCompletableInjector injector = new ExportBusRecipeCompletableInjector(slimefunItem);
            RecipeCompletableRegistry.registerRecipeCompletableInjector(injector);
            handledInjectors.add(injector);
        }
    }

    @Override
    public void onDisable() {
        for (RecipeCompletableInjector injector : handledInjectors) {
            RecipeCompletableRegistry.unregisterRecipeCompletableInjector(injector);
        }
        handledInjectors.clear();
        for (SlimefunItem slimefunItem : handledSlimefunItems) {
            RecipeCompletableRegistry.unregisterRecipeCompletable(slimefunItem);
        }
        handledSlimefunItems.clear();
    }

    private static class ExportBusRecipeCompletableInjector implements RecipeCompletableInjector {
        private final SlimefunItem slimefunItem;

        private ExportBusRecipeCompletableInjector(SlimefunItem slimefunItem) {
            this.slimefunItem = slimefunItem;
        }

        @Override
        public SlimefunItem getSlimefunItem() {
            return slimefunItem;
        }

        @Override
        public boolean inject(RecipeCompleteSession session, @Nullable SlimefunItem toCraft, int scheduleCraftTimes) {
            // 输出总线的设置槽只是过滤/数量配置，写入配方材料不能扣掉玩家或网络里的物品
            BlockMenu menu = session.getMenu();
            if (menu == null) return true;

            var choices = session.getChoices();
            int times = Math.max(1, scheduleCraftTimes);
            for (int i = 0; i < EXPORT_BUS_SETTING_SLOTS.length; i++) {
                int slot = EXPORT_BUS_SETTING_SLOTS[i];
                RecipeChoice choice = i < choices.size() ? choices.get(i) : null;
                var stacks = RecipeCompletionUtils.toItemStacks(choice);
                ItemStack settingItem = stacks.isEmpty() ? null : stacks.getFirst();
                if (settingItem == null || settingItem.getType().isAir()) {
                    ItemUtils.setSettingItem(menu.getInventory(), slot, MenuItems.SETTING);
                    continue;
                }

                ItemStack configured = settingItem.clone();
                configured.setAmount((int) Math.min((long) configured.getAmount() * times, configured.getMaxStackSize()));
                ItemUtils.setSettingItem(menu.getInventory(), slot, configured);
            }

            // 总线按位置缓存设置槽，写入后失效以便下一次 tick 重新读取
            ISettingSlotHolder.cache.remove(menu.getLocation());
            return false;
        }
    }
}

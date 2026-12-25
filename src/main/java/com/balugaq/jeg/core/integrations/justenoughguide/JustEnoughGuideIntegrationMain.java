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

package com.balugaq.jeg.core.integrations.justenoughguide;

import com.balugaq.jeg.api.objects.annotations.CallTimeSensitive;
import com.balugaq.jeg.api.patches.JEGGuideSettings;
import com.balugaq.jeg.api.recipe_complete.RecipeCompletableRegistry;
import com.balugaq.jeg.api.recipe_complete.source.RecipeCompleteProvider;
import com.balugaq.jeg.core.integrations.Integration;
import com.balugaq.jeg.core.lang.Lang;
import com.balugaq.jeg.core.listeners.RecipeCompletableListener;
import com.balugaq.jeg.implementation.JustEnoughGuide;
import com.balugaq.jeg.implementation.option.BeginnersGuideOption;
import com.balugaq.jeg.implementation.option.CerPatchGuideOption;
import com.balugaq.jeg.implementation.option.KeybindsSettingsGuideOption;
import com.balugaq.jeg.implementation.option.NoticeMissingMaterialGuideOption;
import com.balugaq.jeg.implementation.option.OpenBigRecipeMenuWhenPossibleGuideOption;
import com.balugaq.jeg.implementation.option.RecipeCompleteOpenModeGuideOption;
import com.balugaq.jeg.implementation.option.RecipeCompletionGuideOption;
import com.balugaq.jeg.implementation.option.RecipeFillingWithNearbyContainerGuideOption;
import com.balugaq.jeg.implementation.option.RecursiveRecipeFillingGuideOption;
import com.balugaq.jeg.implementation.option.SearchModeGuideOption;
import com.balugaq.jeg.implementation.option.ShareInGuideOption;
import com.balugaq.jeg.implementation.option.ShareOutGuideOption;
import com.balugaq.jeg.implementation.option.SlimefunIdDisplayGuideOption;
import com.balugaq.jeg.utils.Debug;
import com.balugaq.jeg.utils.MinecraftVersion;
import com.balugaq.jeg.utils.ReflectionUtil;
import com.xzavier0722.mc.plugin.slimefun4.storage.controller.SlimefunChunkData;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItem;
import io.github.thebusybiscuit.slimefun4.implementation.Slimefun;
import io.github.thebusybiscuit.slimefun4.implementation.SlimefunItems;
import io.github.thebusybiscuit.slimefun4.libraries.dough.items.CustomItemStack;
import me.mrCookieSlime.Slimefun.Objects.SlimefunItem.abstractItems.AContainer;
import me.mrCookieSlime.Slimefun.api.inventory.BlockMenu;
import me.mrCookieSlime.Slimefun.api.inventory.BlockMenuPreset;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NullMarked;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * @author balugaq
 * @since 2.1
 */
@NullMarked
public class JustEnoughGuideIntegrationMain implements Integration {
    private static final Map<String, BlockMenuPreset> ORIGINAL_PRESETS = new HashMap<>();

    private static BlockMenuPreset unwrap(BlockMenuPreset preset) {
        BlockMenuPreset current = preset;
        while (current instanceof JEGBlockMenuPreset wrapper && wrapper.getPreset() != null) {
            current = wrapper.getPreset();
        }
        return current;
    }

    @Override
    public String getHookPlugin() {
        return JustEnoughGuide.getInstance().getRepo();
    }

    @CallTimeSensitive(CallTimeSensitive.AfterSlimefunLoaded)
    @Override
    public void onEnable() {
        RecipeCompleteProvider.addSource(new PlayerNearbyContainerSource() {});
        RecipeCompleteProvider.addSource(new PlayerInventorySource() {});

        if (!JustEnoughGuide.getConfigManager().isDisabledBundleInteraction()
            && MinecraftVersion.current().isAtLeast(MinecraftVersion.V1_17)) {
            RecipeCompletableRegistry.registerPlayerInventoryItemGetter(new BundlePlayerInventoryItemSeeker());
        }
        RecipeCompletableRegistry.registerPlayerInventoryItemGetter(new ShulkerBoxPlayerInventoryItemSeeker());

        try {
            ItemStack easterEgg = new CustomItemStack(
                Material.GLOWSTONE_DUST,
                Lang.t("misc.easter-egg-name"),
                Lang.t("misc.easter-egg-lore")
            );
            if (SlimefunItems.ELECTRIC_INGOT_FACTORY_2.getItem() instanceof AContainer ac) {
                ac.registerRecipe(114514, easterEgg, easterEgg);
            }
        } catch (Exception ignored) {
        }

        for (SlimefunItem slimefunItem : new ArrayList<>(Slimefun.getRegistry().getAllSlimefunItems())) {
            if (slimefunItem instanceof RecipeCompletableListener.NotApplicable) {
                RecipeCompletableRegistry.addNotApplicableItem(slimefunItem);
            }
        }

        Debug.info("Loading guide options...");
        JEGGuideSettings.patchSlimefun();
        if (JustEnoughGuide.getConfigManager().isSlimefunIdDisplay()) {
            JEGGuideSettings.addOption(SlimefunIdDisplayGuideOption.instance());
        }
        JEGGuideSettings.addOption(KeybindsSettingsGuideOption.instance());
        JEGGuideSettings.addOption(SearchModeGuideOption.instance());
        if (JustEnoughGuide.getConfigManager().isBeginnerOption()) {
            JEGGuideSettings.addOption(BeginnersGuideOption.instance());
        }
        JEGGuideSettings.addOption(CerPatchGuideOption.instance());
        JEGGuideSettings.addOption(ShareInGuideOption.instance());
        JEGGuideSettings.addOption(ShareOutGuideOption.instance());
        if (JustEnoughGuide.getConfigManager().isRecipeComplete()) {
            JEGGuideSettings.addOption(RecursiveRecipeFillingGuideOption.instance());
            JEGGuideSettings.addOption(NoticeMissingMaterialGuideOption.instance());
            JEGGuideSettings.addOption(RecipeFillingWithNearbyContainerGuideOption.instance());
            JEGGuideSettings.addOption(RecipeCompleteOpenModeGuideOption.instance());
            JEGGuideSettings.addOption(RecipeCompletionGuideOption.instance());
        }
        JEGGuideSettings.addOption(OpenBigRecipeMenuWhenPossibleGuideOption.instance());
        Debug.info("Guide options loaded!");

        if (JustEnoughGuide.getConfigManager().isAutoAddRecipeCompleteButton()) {
            Debug.info("Auto-adding JustEnoughGuide recipe completion buttons");
            Debug.debug("Added RecipeComplete Buttons at: ");
            int count = 0;
            for (var entry : new HashMap<>(Slimefun.getRegistry().getMenuPresets()).entrySet()) {
                BlockMenuPreset preset = unwrap(entry.getValue());

                SlimefunItem sf = SlimefunItem.getById((preset.getID()));
                if (sf == null || !RecipeCompletableRegistry.getAllRecipeCompletableBlocks().contains(sf)) {
                    continue;
                }

                if (JustEnoughGuide.getConfigManager().getNoAutoAddRecipeCompleteBlocks().contains(sf.getId())
                    || JustEnoughGuide.getConfigManager().getNoAutoAddRecipeCompleteAddons().contains(sf.getAddon().getName())) {
                    continue;
                }

                new JEGBlockMenuPreset(preset);
                ORIGINAL_PRESETS.put(preset.getID(), preset);
                Debug.debug(sf);

                count++;
            }
            Debug.info("Added recipe completion buttons to " + count + " machines");
            Slimefun.getDatabaseManager().getBlockDataController().getAllLoadedChunkData().stream()
                .map(SlimefunChunkData::getAllBlockData)
                .flatMap(Collection::stream)
                .forEach(bd -> {
                    BlockMenu oldMenu = bd.getBlockMenu();
                    if (oldMenu == null) {
                        return;
                    }
                    BlockMenuPreset newPreset = Slimefun.getRegistry().getMenuPresets().get(oldMenu.getPreset().getID());
                    if (newPreset == null || newPreset == oldMenu.getPreset()) {
                        return;
                    }
                    // 复用原 Inventory，否则两参构造只会填入预设背景而清空机器内物品
                    BlockMenu newMenu = new BlockMenu(newPreset, bd.getLocation(), oldMenu.getInventory());
                    newPreset.newInstance(newMenu, bd.getLocation().getBlock());
                    ReflectionUtil.setValue(bd, "menu", newMenu);
                });
        }
    }

    @Override
    public void onDisable() {
        if (ORIGINAL_PRESETS.isEmpty()) {
            return;
        }

        Map<String, BlockMenuPreset> menuPresets = Slimefun.getRegistry().getMenuPresets();
        for (Map.Entry<String, BlockMenuPreset> entry : ORIGINAL_PRESETS.entrySet()) {
            if (menuPresets.get(entry.getKey()) instanceof JEGBlockMenuPreset) {
                menuPresets.put(entry.getKey(), entry.getValue());
            }
        }

        Slimefun.getDatabaseManager().getBlockDataController().getAllLoadedChunkData().stream()
            .map(SlimefunChunkData::getAllBlockData)
            .flatMap(Collection::stream)
            .forEach(bd -> {
                BlockMenu oldMenu = bd.getBlockMenu();
                if (oldMenu == null || !(oldMenu.getPreset() instanceof JEGBlockMenuPreset)) {
                    return;
                }
                BlockMenuPreset original = ORIGINAL_PRESETS.get(oldMenu.getPreset().getID());
                if (original == null) {
                    return;
                }
                // 复用原 Inventory 并还原预设背景与点击处理器，避免清掉机器内物品
                BlockMenu restored = new BlockMenu(original, bd.getLocation(), oldMenu.getInventory());
                ReflectionUtil.invokeMethod(original, "clone", restored);
                ReflectionUtil.setValue(bd, "menu", restored);
            });

        ORIGINAL_PRESETS.clear();
    }
}

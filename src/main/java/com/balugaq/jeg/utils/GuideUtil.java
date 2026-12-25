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

package com.balugaq.jeg.utils;

import com.balugaq.jeg.api.cost.please_set_cer_patch_to_false_in_config_when_you_see_this.CERCalculator;
import com.balugaq.jeg.api.editor.GroupResorter;
import com.balugaq.jeg.api.groups.BaseGroup;
import com.balugaq.jeg.api.groups.CERRecipeGroup;
import com.balugaq.jeg.api.groups.MixedGroup;
import com.balugaq.jeg.api.groups.RTSSearchGroup;
import com.balugaq.jeg.api.groups.SearchGroup;
import com.balugaq.jeg.api.interfaces.BookmarkRelocation;
import com.balugaq.jeg.api.interfaces.DisplayInCheatMode;
import com.balugaq.jeg.api.interfaces.DisplayInSurvivalMode;
import com.balugaq.jeg.api.interfaces.JEGSlimefunGuideImplementation;
import com.balugaq.jeg.api.interfaces.NotDisplayInCheatMode;
import com.balugaq.jeg.api.interfaces.NotDisplayInSurvivalMode;
import com.balugaq.jeg.api.objects.annotations.CallTimeSensitive;
import com.balugaq.jeg.api.objects.collection.data.MachineData;
import com.balugaq.jeg.api.objects.enums.ClickSide;
import com.balugaq.jeg.api.objects.enums.PatchScope;
import com.balugaq.jeg.api.objects.events.GuideEvents;
import com.balugaq.jeg.api.objects.events.RTSEvents;
import com.balugaq.jeg.api.patches.JEGGuideHistory;
import com.balugaq.jeg.api.patches.JEGGuideSettings;
import com.balugaq.jeg.api.recipe_complete.CompletionBehaviour;
import com.balugaq.jeg.core.integrations.slimefunrecipe.SlimeFunRecipeIntegrationMain;
import com.balugaq.jeg.core.lang.Lang;
import com.balugaq.jeg.core.listeners.GuideListener;
import com.balugaq.jeg.core.listeners.RTSListener;
import com.balugaq.jeg.implementation.JustEnoughGuide;
import com.balugaq.jeg.implementation.groups.ActionSelectGroup;
import com.balugaq.jeg.implementation.groups.KeybindItemsGroup;
import com.balugaq.jeg.implementation.groups.KeybindsItemsGroup;
import com.balugaq.jeg.implementation.groups.SubKeybindsItemsGroup;
import com.balugaq.jeg.implementation.option.RecipeCompletionGuideOption;
import com.balugaq.jeg.utils.clickhandler.BaseAction;
import com.balugaq.jeg.utils.clickhandler.OnClick;
import com.balugaq.jeg.utils.compatibility.Converter;
import com.balugaq.jeg.utils.formatter.Format;
import com.balugaq.jeg.utils.formatter.Formats;
import io.github.thebusybiscuit.slimefun4.api.SlimefunAddon;
import io.github.thebusybiscuit.slimefun4.api.events.SlimefunGuideOpenEvent;
import io.github.thebusybiscuit.slimefun4.api.items.ItemGroup;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItem;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItemStack;
import io.github.thebusybiscuit.slimefun4.api.items.groups.FlexItemGroup;
import io.github.thebusybiscuit.slimefun4.api.items.groups.LockedItemGroup;
import io.github.thebusybiscuit.slimefun4.api.items.groups.SeasonalItemGroup;
import io.github.thebusybiscuit.slimefun4.api.items.groups.SubItemGroup;
import io.github.thebusybiscuit.slimefun4.api.player.PlayerProfile;
import io.github.thebusybiscuit.slimefun4.core.guide.GuideHistory;
import io.github.thebusybiscuit.slimefun4.core.guide.SlimefunGuideImplementation;
import io.github.thebusybiscuit.slimefun4.core.guide.SlimefunGuideMode;
import io.github.thebusybiscuit.slimefun4.implementation.Slimefun;
import io.github.thebusybiscuit.slimefun4.libraries.dough.chat.ChatInput;
import io.github.thebusybiscuit.slimefun4.libraries.dough.common.ChatColors;
import io.github.thebusybiscuit.slimefun4.utils.ChatUtils;
import io.github.thebusybiscuit.slimefun4.utils.ChestMenuUtils;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import lombok.Getter;
import lombok.experimental.UtilityClass;
import me.mrCookieSlime.CSCoreLibPlugin.general.Inventory.ChestMenu;
import net.wesjd.anvilgui.AnvilGUI;
import net.wesjd.anvilgui.version.VersionMatcher;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Range;
import org.jspecify.annotations.NullMarked;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/**
 * This class contains utility methods for the guide system.
 *
 * @author Final_ROOT
 * @author balugaq
 * @since 1.0
 */
@SuppressWarnings({"unused", "deprecation", "unchecked", "UnnecessaryUnicodeEscape"})
@UtilityClass
@NullMarked
public class GuideUtil {
    private static final List<ItemGroup> forceHiddens = new ArrayList<>();

    private static ItemStack bookMarkMenuButton() {
        return Converter.getItem(new SlimefunItemStack(
            "JEG_BOOK_MARK_BUTTON",
            Material.NETHER_STAR, Lang.t("guide-util.bookmark-list-button")
        ));
    }

    private static ItemStack itemMarkMenuButton() {
        return Converter.getItem(new SlimefunItemStack(
            "JEG_ITEM_MARK_BUTTON",
            Material.WRITABLE_BOOK, Lang.t("guide-util.bookmark-item-button")
        ));
    }

    private static ItemStack cerMenuButton() {
        return Converter.getItem(new SlimefunItemStack(
            "JEG_CER_BUTTON", Material.EMERALD,
            Lang.t("guide-util.cer-button")
        ));
    }
    private static boolean rtsLoad = false;

    @Getter
    private static final Map<NamespacedKey, ItemGroup> cachedAllGroups = new HashMap<>();

    @Getter
    private static final List<ItemGroup> cachedAllGroupsList = new ArrayList<>();

    @Getter
    private static final Int2ObjectOpenHashMap<List<ItemGroup>> cachedMainMenu = new Int2ObjectOpenHashMap<>();

    public static int getGuideModeIndex(SlimefunGuideMode mode, boolean guideTierMode) {
        return mode.ordinal() + (guideTierMode ? 2 : 0);
    }

    public static void openMainMenuAsync(Player player) {
        openMainMenuAsync(player, getLastGuideMode(player));
    }

    public static void openMainMenuAsync(Player player, SlimefunGuideMode mode) {
        openMainMenuAsync(player, mode, 1);
    }

    /**
     * Open the main menu of the guide for the given player and mode.
     *
     * @param player       The player to open the guide for.
     * @param mode         The mode to open the guide for.
     * @param selectedPage The page to open the guide to.
     */
    public static void openMainMenuAsync(Player player, SlimefunGuideMode mode, int selectedPage) {
        if (!PlayerProfile.get(
            player, profile -> Slimefun.runSync(() -> openMainMenu(player, profile, mode, selectedPage)))) {
            Slimefun.getLocalization().sendMessage(player, "messages.opening-guide");
        }
    }

    /**
     * Open the main menu of the guide for the given player and mode.
     *
     * @param player       The player to open the guide for.
     * @param profile      The player's profile.
     * @param mode         The mode to open the guide for.
     * @param selectedPage The page to open the guide to.
     */
    public static void openMainMenu(Player player, PlayerProfile profile, SlimefunGuideMode mode, int selectedPage) {
        getGuide(player, mode).openMainMenu(profile, selectedPage);
    }

    public static void removeLastEntry(PlayerProfile profile) {
        removeLastEntry(getProfile(profile).getGuideHistory());
    }

    public static void removeLastEntry(GuideHistory guideHistory) {
        if (guideHistory instanceof JEGGuideHistory jeg) {
            jeg.removeLastEntry();
            return;
        }

        ReflectionUtil.invokeMethod(guideHistory, "getLastEntry", true);
    }

    @Nullable
    public static JEGSlimefunGuideImplementation asJEG(SlimefunGuideImplementation guide) {
        if (guide instanceof JEGSlimefunGuideImplementation jeg) return jeg;
        return getJEGGuide(guide.getMode());
    }

    public boolean checkRTS(Player pl) {
        try {
            if (!rtsLoad) {
                try {
                    rtsLoad = true;
                    new VersionMatcher().match();
                    RTSSearchGroup.setRtsAvailable(true);
                } catch (Exception e) {
                    RTSSearchGroup.setRtsAvailable(false);
                }
            }

            if (!RTSSearchGroup.isRtsAvailable()) {
                MinecraftVersion maxVersion = MinecraftVersion.of(0, 0, 0);
                Map<String, String> v2r = (Map<String, String>)
                    ReflectionUtil.getStaticValue(VersionMatcher.class, "VERSION_TO_REVISION", Map.class);
                if (v2r != null) {
                    for (MinecraftVersion v : v2r.keySet().stream().map(MinecraftVersion::of).toList()) {
                        maxVersion = MinecraftVersion.max(maxVersion, v);
                    }
                } else {
                    maxVersion = MinecraftVersion.UNKNOWN;
                }
                Lang.sendMessage(pl, "guide.rts-unavailable-version",
                    MinecraftVersion.current().humanize(), maxVersion.humanize());
                return false;
            }
        } catch (Exception e) {
            Debug.trace(e);
            Lang.sendMessage(pl, "guide.rts-check-failed");
            return false;
        }

        return true;
    }

    @SuppressWarnings("deprecation")
    public static void addRTSButton(
        ChestMenu menu,
        Format format,
        PlayerProfile profile,
        Player p) {
        if (!JustEnoughGuide.getConfigManager().isRTSSearch()) {
            addBackgroundItems(menu, format, Formats.Char.RTS, profile);
            return;
        }

        for (int ss : format.getChars(Formats.Char.RTS)) {
            menu.addItem(
                ss,
                PatchScope.RealTimeSearch.patch(p, Models.rtsItem()),
                (pl, slot, itemstack, action) -> EventUtil.callEvent(new GuideEvents.RTSButtonClickEvent(
                        pl, itemstack, slot, action, menu, getLastGuide(pl)))
                    .ifSuccess(() -> {
                        openRTS(pl, profile);
                        return false;
                    })
            );
        }
    }

    private static void onRTSPreviousButtonClick(Player pl) {
        // previous page button clicked
        SearchGroup rts = RTSSearchGroup.RTS_SEARCH_GROUPS.get(pl);
        if (rts == null) return;

        int oldPage = RTSSearchGroup.RTS_PAGES.getOrDefault(pl, 1);
        int newPage = Math.max(1, oldPage - 1);
        RTSEvents.PageChangeEvent event =
            new RTSEvents.PageChangeEvent(
                pl,
                RTSSearchGroup.RTS_PLAYERS.get(pl),
                oldPage,
                newPage,
                getLastGuideMode(pl)
            );
        Bukkit.getPluginManager().callEvent(event);
        if (!event.isCancelled()) {
            RTSSearchGroup.RTS_PAGES.put(pl, newPage);
        }
    }

    private static void onRTSNextButtonClick(Player pl) {
        // next page button clicked
        SearchGroup rts = RTSSearchGroup.RTS_SEARCH_GROUPS.get(pl);
        if (rts == null) return;

        int oldPage = RTSSearchGroup.RTS_PAGES.getOrDefault(pl, 1);
        int newPage = Math.min(
            (rts.slimefunItemList.size() - 1)
                / RTSListener.FILL_ORDER.length
                + 1,
            oldPage + 1
        );
        RTSEvents.PageChangeEvent event =
            new RTSEvents.PageChangeEvent(
                pl,
                RTSSearchGroup.RTS_PLAYERS.get(pl),
                oldPage,
                newPage,
                getLastGuideMode(pl)
            );
        Bukkit.getPluginManager().callEvent(event);
        if (!event.isCancelled()) {
            RTSSearchGroup.RTS_PAGES.put(pl, newPage);
        }
    }

    private static void handleRTSClick(PlayerProfile profile, Player pl, int s, AnvilGUI.StateSnapshot snapshot) {
        if (s == AnvilGUI.Slot.INPUT_LEFT) {
            // back button clicked
            GuideHistory history = profile.getGuideHistory();
            goBack(history);
        } else if (s == AnvilGUI.Slot.INPUT_RIGHT) {
            onRTSPreviousButtonClick(pl);
        } else if (s == AnvilGUI.Slot.OUTPUT) {
            onRTSNextButtonClick(pl);
        }
    }

    public static void openRTS(Player pl, PlayerProfile profile) {
        // check version
        if (!checkRTS(pl)) {
            return;
        }

        try {
            RTSSearchGroup.newRTSInventoryFor(
                pl,
                getLastGuideMode(pl),
                (s, snapshot) -> GuideUtil.handleRTSClick(profile, pl, s, snapshot),
                new int[]{
                    AnvilGUI.Slot.INPUT_LEFT,
                    AnvilGUI.Slot.INPUT_RIGHT,
                    AnvilGUI.Slot.OUTPUT
                },
                null
            );
        } catch (Exception ignored) {
            Lang.sendMessage(pl, "guide.rts-incompatible");
        }
    }

    @SuppressWarnings("DataFlowIssue")
    public static void goBack(GuideHistory history) {
        if (history instanceof JEGGuideHistory jeg) {
            jeg.goBack();
            return;
        }

        goBack(ReflectionUtil.getValue(history, "profile", PlayerProfile.class));
    }

    public static void goBack(PlayerProfile profile) {
        var p = profile.getPlayer();
        if (p == null) return;

        GuideHistory history = profile.getGuideHistory();
        if (history instanceof JEGGuideHistory jeg) {
            jeg.goBack();
            return;
        }

        var entry = ReflectionUtil.invokeMethod(history, "getLastEntry", true);
        var guide = getLastGuide(p);

        if (entry == null) {
            guide.openMainMenu(profile, history.getMainMenuPage());
            return;
        }
        var content = ReflectionUtil.invokeMethod(entry, "getIndexedObject");
        @SuppressWarnings("DataFlowIssue") int page = (int) ReflectionUtil.invokeMethod(entry, "getPage");
        if (content instanceof final ItemGroup group) {
            guide.openItemGroup(profile, group, page);
            return;
        }

        if (content instanceof final SlimefunItem item) {
            guide.displayItem(profile, item, false);
            return;
        }

        if (content instanceof final ItemStack stack) {
            guide.displayItem(profile, stack, page, false);
            return;
        }

        if (content instanceof final String query) {
            guide.openSearch(profile, query, false);
            return;
        }

        throw new IllegalStateException("Unknown GuideHistory entry: " + content);
    }

    public static SlimefunGuideImplementation getLastGuide(Player player) {
        var mode = GuideListener.guideModeMap.get(player);
        return getGuide(player, mode == null ? SlimefunGuideMode.SURVIVAL_MODE : mode);
    }

    public static SlimefunGuideImplementation getGuide(Player player, SlimefunGuideMode mode) {
        if (mode == SlimefunGuideMode.SURVIVAL_MODE) {
            return getSlimefunGuide(SlimefunGuideMode.SURVIVAL_MODE);
        }

        // Player must be op or have the permission "slimefun.cheat.items" to access the cheat guide
        if ((player.isOp() || player.hasPermission("slimefun.cheat.items")) && mode == SlimefunGuideMode.CHEAT_MODE) {
            return getSlimefunGuide(SlimefunGuideMode.CHEAT_MODE);
        }

        // Fallback to survival guide if no permission is given
        return getSlimefunGuide(SlimefunGuideMode.SURVIVAL_MODE);
    }

    public static SlimefunGuideImplementation getSlimefunGuide(SlimefunGuideMode mode) {
        return Slimefun.getRegistry().getSlimefunGuide(mode);
    }

    @Nullable
    public static JEGSlimefunGuideImplementation getJEGGuide(SlimefunGuideMode mode) {
        var guide = getSlimefunGuide(mode);
        if (guide instanceof JEGSlimefunGuideImplementation jeg) return jeg;
        return null;
    }

    @Nullable
    public static JEGSlimefunGuideImplementation getLastJEGGuide(Player player) {
        if (getLastGuide(player) instanceof JEGSlimefunGuideImplementation impl) return impl;
        return null;
    }

    @SuppressWarnings("deprecation")
    public static void addBookMarkButton(
        ChestMenu menu,
        Format format,
        PlayerProfile profile,
        Player p,
        @Nullable ItemGroup itemGroup) {
        if (!JustEnoughGuide.getConfigManager().isBookmark()) {
            addBackgroundItems(menu, format, Formats.Char.BOOK_MARK, profile);
            return;
        }

        JEGSlimefunGuideImplementation implementation = getLastJEGGuide(p);
        if (implementation == null) return;
        BookmarkRelocation b =
            itemGroup instanceof BookmarkRelocation bookmarkRelocation ? bookmarkRelocation : null;
        for (int s : b != null ? b.getBookMark(implementation, p) : format.getChars(Formats.Char.BOOK_MARK)) {
            menu.addItem(
                s,
                PatchScope.BookMark.patch(p, getBookMarkMenuButton()),
                (pl, slot, itemstack, action) -> EventUtil.callEvent(new GuideEvents.BookMarkButtonClickEvent(
                        pl, itemstack, slot, action, menu, implementation))
                    .ifSuccess(() -> {
                        implementation.openBookMarkGroup(pl, profile);
                        return false;
                    })
            );
        }
    }

    public static ItemStack getBookMarkMenuButton() {
        return bookMarkMenuButton();
    }

    /**
     * Builds the display icon for an item group, applying the JEG patch chain and
     * the custom name configured in tiers.yml.
     */
    public static ItemStack getItemGroupDisplayIcon(Player player, ItemGroup itemGroup) {
        return getItemGroupDisplayIcon(player, itemGroup, itemGroup.getItem(player));
    }

    /**
     * Builds the display icon for an item group based on the given icon,
     * applying the JEG patch chain and the custom name configured in tiers.yml.
     */
    public static ItemStack getItemGroupDisplayIcon(Player player, ItemGroup itemGroup, ItemStack icon) {
        return GroupResorter.applyName(itemGroup, PatchScope.ItemGroup.patch(player, icon));
    }

    @SuppressWarnings("deprecation")
    public static void addItemMarkButton(
        ChestMenu menu,
        Format format,
        PlayerProfile profile,
        Player p,
        @Nullable ItemGroup itemGroup) {
        if (itemGroup == null || !JustEnoughGuide.getConfigManager().isBookmark() || !isTaggedGroupType(itemGroup)) {
            addBackgroundItems(menu, format, Formats.Char.ITEM_MARK, profile);
            return;
        }

        JEGSlimefunGuideImplementation implementation = getLastJEGGuide(p);
        if (implementation == null) return;
        BookmarkRelocation b = itemGroup instanceof BookmarkRelocation relocation ? relocation : null;
        for (int ss : b != null ? b.getItemMark(implementation, p) : format.getChars(Formats.Char.ITEM_MARK)) {
            menu.addItem(
                ss,
                PatchScope.ItemMark.patch(p, getItemMarkMenuButton()),
                (pl, slot, itemstack, action) -> EventUtil.callEvent(new GuideEvents.ItemMarkButtonClickEvent(
                        pl, itemstack, slot, action, menu, implementation))
                    .ifSuccess(() -> {
                        implementation.openItemMarkGroup(itemGroup, pl, profile);
                        return false;
                    })
            );
        }
    }

    public static boolean isTaggedGroupType(ItemGroup itemGroup) {
        Class<?> clazz = itemGroup.getClass();
        return !(itemGroup instanceof FlexItemGroup)
            && (clazz == ItemGroup.class
            || clazz == SubItemGroup.class
            || clazz == LockedItemGroup.class
            || clazz == SeasonalItemGroup.class
            || itemGroup instanceof BookmarkRelocation
            || clazz.getName().equalsIgnoreCase("me.voper.slimeframe.implementation.groups.ChildGroup")
            || clazz.getName().endsWith("DummyItemGroup")
            || clazz.getName().endsWith("SubGroup"));
    }

    public static ItemStack getItemMarkMenuButton() {
        return itemMarkMenuButton();
    }

    @SuppressWarnings({"deprecation"})
    @CallTimeSensitive(CallTimeSensitive.AfterIntegrationsLoaded)
    public static void addCerButton(ChestMenu menu, Format format, PlayerProfile profile, Player p, SlimefunItem machine) {
        if (!JustEnoughGuide.getConfigManager().isCerPatch() || !CERCalculator.cerable(machine)) {
            return;
        }

        var implementation = getLastGuide(p);
        for (int ss : format.getChars(Formats.Char.CER_PATCH)) {
            menu.addItem(
                ss, PatchScope.Cer.patch(p, getCerMenuButton()),
                (pl, slot, itemstack, action) -> EventUtil.callEvent(new GuideEvents.CerButtonClickEvent(pl, itemstack, slot, action, menu, implementation)).ifSuccess(() -> new CERRecipeGroup(pl, machine, MachineData.get(machine).wrap())
                    .open(pl, profile, getLastGuideMode(pl)))
            );
        }
    }

    public static void addSlimefunRecipeEditButton(ChestMenu menu, Player p, PlayerProfile profile, SlimefunItem item, Format format) {
        if (JustEnoughGuide.getIntegrationManager().isEnabledSlimeFunRecipe() && p.isOp()) {
            for (int s : format.getChars(Formats.Char.RECIPE_EDIT)) {
                menu.addItem(s, PatchScope.SlimefunRecipeEdit.patch(profile, Models.slimefunRecipeEdit()), (player, slot, itemStack, action) -> {
                    SlimeFunRecipeIntegrationMain.openGui(player, item);
                    return false;
                });
            }
        }
    }

    public static ItemStack getCerMenuButton() {
        return cerMenuButton();
    }

    public static void setForceHiddens(ItemGroup itemGroup, boolean forceHidden) {
        if (forceHidden) {
            forceHiddens.add(itemGroup);
        } else {
            forceHiddens.remove(itemGroup);
        }
    }

    public static List<ItemGroup> getForceHiddens() {
        return new ArrayList<>(forceHiddens);
    }

    public static void shutdown() {
        forceHiddens.clear();
        cachedAllGroups.clear();
        cachedAllGroupsList.clear();
        cachedMainMenu.clear();
    }

    public static void openKeybindsGui(Player player) {
        PlayerProfile.get(
            player, prf ->
                new KeybindsItemsGroup().open(player, prf, SlimefunGuideMode.SURVIVAL_MODE)
        );
    }

    public static void openSubKeybindsGui(Player player, OnClick keybindsSet) {
        PlayerProfile.get(
            player, prf ->
                new SubKeybindsItemsGroup(keybindsSet).open(player, prf, SlimefunGuideMode.SURVIVAL_MODE)
        );
    }

    public static ItemStack getKeybindIcon(OnClick keybind) {
        return Converter.getItem(keybind.material(), ChatColors.color("&7" + keybind.name()));
    }

    public static void openKeybindGui(Player player, OnClick keybind) {
        PlayerProfile.get(
            player, prf ->
                new KeybindItemsGroup(player, keybind).open(player, prf, SlimefunGuideMode.SURVIVAL_MODE)
        );
    }

    public static void openActionSelectGui(Player player, OnClick keybind, BaseAction action) {
        PlayerProfile.get(
            player, prf -> new ActionSelectGroup(player, keybind, action)
                .open(player, prf, SlimefunGuideMode.SURVIVAL_MODE)
        );
    }

    public static ItemStack getActionIcon(BaseAction action) {
        return Converter.getItem(action.material(), ChatColors.color("&7" + action.name()));
    }

    public static ItemStack getLeftActionIcon(BaseAction action) {
        return Converter.getItem(
            action.material(),
            ChatColors.color(Lang.t("guide-util.keybind-action", action.getKey().getKey(), action.name()))
        );
    }

    private static PlayerProfile tryPatchPlayerProfile(PlayerProfile profile) {
        GuideHistory history = profile.getGuideHistory();
        if (!(history instanceof JEGGuideHistory jeg)) {
            ReflectionUtil.setValue(profile, "guideHistory", new JEGGuideHistory(profile));
        }
        return profile;
    }

    public static PlayerProfile getProfile(PlayerProfile profile) {
        return tryPatchPlayerProfile(profile);
    }

    public static PlayerProfile getProfile(OfflinePlayer player) {
        PlayerProfile profile = PlayerProfile.find(player).orElse(null);
        if (profile == null) return null;
        return tryPatchPlayerProfile(profile);
    }

    public static @Nullable Player updatePlayer(Player player) {
        return Bukkit.getPlayer(player.getUniqueId());
    }

    public static @Nullable Player updatePlayer(UUID uuid) {
        return Bukkit.getPlayer(uuid);
    }

    public static boolean groupsChanged() {
        List<ItemGroup> current = Slimefun.getRegistry().getAllItemGroups();

        // don't use equals method, since Slimefun check them only by key, instead of content.
        if (current.size() != cachedAllGroups.size()) return true;
        GroupResorter.sort(current);

        for (int i = 0; i < current.size(); i++) {
            // check by reference
            if (current.get(i) != cachedAllGroupsList.get(i)) return true;
        }

        return false;
    }

    public static void tryRefreshCacheGroups() {
        if (cachedAllGroups.isEmpty() || groupsChanged()) {
            cachedAllGroups.clear();
            cachedAllGroupsList.clear();
            cachedAllGroups.putAll(Slimefun.getRegistry().getAllItemGroups().stream().collect(Collectors.toMap(ItemGroup::getKey, itemGroup -> itemGroup, (a, b) -> a)));
            cachedAllGroupsList.addAll(Slimefun.getRegistry().getAllItemGroups());
            cachedMainMenu.clear();
        }
    }

    public static void tryRefreshMainMenuCache(Player p, PlayerProfile prf, SlimefunGuideMode mode, boolean guideTierMode) {
        tryRefreshCacheGroups();

        int idx = getGuideModeIndex(mode, guideTierMode);
        if (!cachedMainMenu.containsKey(idx)) {
            cachedMainMenu.put(idx, mode == SlimefunGuideMode.CHEAT_MODE ? getVisibleItemGroupsCheat0(p, prf, guideTierMode) : getVisibleItemGroupsSurvival0(p, prf, guideTierMode));
        }
    }

    @CallTimeSensitive(CallTimeSensitive.AfterSlimefunLoaded)
    public static List<ItemGroup> getVisibleItemGroupsCheat(Player p, PlayerProfile profile, boolean guideTierMode) {
        tryRefreshMainMenuCache(p, profile, SlimefunGuideMode.CHEAT_MODE, guideTierMode);
        return cachedMainMenu.get(getGuideModeIndex(SlimefunGuideMode.CHEAT_MODE, guideTierMode));
    }

    @CallTimeSensitive(CallTimeSensitive.AfterSlimefunLoaded)
    public static List<ItemGroup> getVisibleItemGroupsCheat0(Player p, PlayerProfile profile, boolean guideTierMode) {
        List<ItemGroup> groups = new ArrayList<>();
        List<ItemGroup> specialGroups = new ArrayList<>();
        List<ItemGroup> survival = getVisibleItemGroupsSurvival(p, profile, guideTierMode);
        for (ItemGroup group : new ArrayList<>(Slimefun.getRegistry().getAllItemGroups())) {
            try {
                if (group.getClass().isAnnotationPresent(NotDisplayInCheatMode.class)) {
                    continue;
                }
                if (group.getClass().isAnnotationPresent(DisplayInCheatMode.class)) {
                    groups.add(group);
                    continue;
                }

                if (!guideTierMode && isForceHidden(group)) {
                    continue;
                }

                if (DisplayInCheatMode.Checker.contains(group)) {
                    if (DisplayInCheatMode.Checker.isSpecial(group)) {
                        specialGroups.add(group);
                        continue;
                    } else {
                        groups.add(group);
                        continue;
                    }
                } else if (NotDisplayInCheatMode.Checker.contains(group)) {
                    continue;
                }

                if (group instanceof SeasonalItemGroup) {
                    specialGroups.add(group);
                } else {
                    if (survival.contains(group) || (group instanceof FlexItemGroup flex
                        ? flex.isVisible(p, profile, SlimefunGuideMode.CHEAT_MODE)
                        : (group.isVisible(p) && !group.isHidden(p)))) {
                        groups.add(group);
                    } else {
                        var sm = group.getClass().getSimpleName();
                        if (group instanceof FlexItemGroup flexItemGroup && sm.startsWith("RSCItemGroup")
                            /* Skip nested/normal */
                            && !flexItemGroup.isVisible/*InMainMenu*/(p, profile, SlimefunGuideMode.CHEAT_MODE)) {
                            // check if we really shouldn't display it.
                            var tp = ReflectionUtil.getValue(group, "type", Enum.class);
                            if (tp != null && !"seasonal".equals(tp.name())) {
                                continue;
                            }
                        }
                        if ("AdvancementsItemGroup".equals(sm)) continue;
                        if (!(group instanceof SubItemGroup) && !sm.equals("DummyItemGroup")) {
                            String key = group.getKey().getKey();
                            if ((sm.equals("SubGroup")
                                && !key.equals("infinity_cheat")
                                && !key.equals("omc_forge_cheat")
                            ) || key.equals("momotech_final_")) {
                                continue;
                            }
                            specialGroups.add(group);
                        }
                    }
                }
            } catch (Exception | LinkageError x) {
                SlimefunAddon addon = group.getAddon();
                Logger logger = addon != null
                    ? addon.getLogger()
                    : JustEnoughGuide.getInstance().getLogger();
                logger.log(Level.SEVERE, x, () -> "Could not display item group: " + group);
            }
        }

        groups = new ArrayList<>(groups.stream().distinct().toList());
        GroupResorter.sort(groups);
        groups.addAll(specialGroups);

        return groups;
    }

    public static List<ItemGroup> getVisibleItemGroupsSurvival(Player p, PlayerProfile profile, boolean guideTierMode) {
        tryRefreshMainMenuCache(p, profile, SlimefunGuideMode.SURVIVAL_MODE, guideTierMode);
        return cachedMainMenu.get(getGuideModeIndex(SlimefunGuideMode.SURVIVAL_MODE, guideTierMode));
    }

    @CallTimeSensitive(CallTimeSensitive.AfterSlimefunLoaded)
    public static List<ItemGroup> getVisibleItemGroupsSurvival0(Player p, PlayerProfile profile, boolean guideTierMode) {
        List<ItemGroup> groups = new ArrayList<>();

        for (ItemGroup group : new ArrayList<>(Slimefun.getRegistry().getAllItemGroups())) {
            try {
                if (group.getClass().isAnnotationPresent(NotDisplayInSurvivalMode.class)) {
                    continue;
                }
                if (group.getClass().isAnnotationPresent(DisplayInSurvivalMode.class)) {
                    groups.add(group);
                    continue;
                }
                if (!guideTierMode && isForceHidden(group)) {
                    continue;
                }
                if (group instanceof FlexItemGroup flexItemGroup) {
                    if (flexItemGroup.isVisible(p, profile, SlimefunGuideMode.SURVIVAL_MODE)) {
                        groups.add(group);
                    }
                } else if (!group.isHidden(p) && group.isVisible(p) && group.isAccessible(p)) {
                    groups.add(group);
                }
            } catch (Exception | LinkageError x) {
                SlimefunAddon addon = group.getAddon();

                if (addon != null) {
                    addon.getLogger().log(Level.SEVERE, x, () -> "Could not display item group: " + group);
                } else {
                    JustEnoughGuide.getInstance()
                        .getLogger()
                        .log(Level.SEVERE, x, () -> "Could not display item group: " + group);
                }
            }
        }
        GroupResorter.sort(groups);

        return groups;
    }

    public static void openGuide(Player player) {
        SlimefunGuideOpenEvent event = new SlimefunGuideOpenEvent(
            player, getLastGuide(player).getItem(), getLastGuideMode(player)
        );
        Bukkit.getPluginManager().callEvent(event);
    }

    public static boolean isForceHidden(ItemGroup group) {
        return forceHiddens.contains(group);
    }

    public static SlimefunGuideMode getLastGuideMode(Player player) {
        return getLastGuide(player).getMode();
    }

    public static void goBack(Player player) {
        PlayerProfile.get(player, GuideUtil::goBack);
    }

    public static void addItemToGroup(ItemGroup itemGroup, SlimefunItem sf) {
        if (itemGroup instanceof MixedGroup<?> mixedGroup) {
            mixedGroup.addItem(sf);
        } else {
            itemGroup.add(sf);
        }
    }

    public static String getGuideTitle(SlimefunGuideMode mode) {
        if (mode == SlimefunGuideMode.SURVIVAL_MODE) {
            return JustEnoughGuide.getConfigManager().getSurvivalGuideTitle();
        } else {
            return JustEnoughGuide.getConfigManager().getCheatGuideTitle();
        }
    }

    public static void addBackgroundItems(ChestMenu menu, Format format, PlayerProfile profile) {
        addBackgroundItems(menu, format, profile, ChestMenuUtils.getBackground());
    }

    public static void addBackgroundItems(ChestMenu menu, Format format, char ch, PlayerProfile profile) {
        addBackgroundItems(menu, format, ch, profile, ChestMenuUtils.getBackground());
    }

    public static void addBackgroundItems(ChestMenu menu, Format format, PlayerProfile profile, ItemStack background) {
        addBackgroundItems(menu, format, Formats.Char.BACKGROUND, profile, background);
    }

    public static void addBackgroundItems(ChestMenu menu, Format format, char ch, PlayerProfile profile, ItemStack background) {
        addBackgroundItems(menu, format.getChars(ch), profile, background);
    }

    public static void addBackgroundItems(ChestMenu menu, List<Integer> slots, PlayerProfile profile, ItemStack background) {
        for (int ss : slots) {
            menu.addItem(ss, PatchScope.Background.patch(profile, background));
            menu.addMenuClickHandler(ss, ChestMenuUtils.getEmptyClickHandler());
        }
    }

    // 1-based page
    public static void addPreviousPageButton(ChestMenu menu, Format format, PlayerProfile profile, Player player, @Nullable ItemGroup group, int currentPage, int maxPage) {
        addPreviousPageButton(menu, format, profile, player, group, currentPage, maxPage, null);
    }

    // 1-based page
    public static void addPreviousPageButton(ChestMenu menu, Format format, PlayerProfile profile, Player player, @Nullable ItemGroup group, int currentPage, int maxPage, @Nullable PageOpener opener) {
        addPreviousPageButton(menu, format.getChars(Formats.Char.PREVIOUS_PAGE), profile, player, group, currentPage, maxPage, opener);
    }

    // 1-based page
    public static void addPreviousPageButton(ChestMenu menu, List<Integer> slots, PlayerProfile profile, Player player, @Nullable ItemGroup group, int currentPage, int maxPage) {
        addPreviousPageButton(menu, slots, profile, player, group, currentPage, maxPage, null);
    }

    // 1-based page
    public static void addPreviousPageButton(ChestMenu menu, List<Integer> slots, PlayerProfile profile, Player player, @Nullable ItemGroup group, int currentPage, int maxPage, @Nullable PageOpener opener) {
        var impl = getLastJEGGuide(player);
        if (impl == null) return;
        for (int ss : slots) {
            menu.addItem(ss, PatchScope.PreviousPage.patch(profile, ChestMenuUtils.getPreviousButton(player, currentPage, maxPage)));
            menu.addMenuClickHandler(ss, (p, slot, item, action) -> EventUtil.callEvent(new GuideEvents.PreviousButtonClickEvent(p, item, slot, action, menu, impl)).ifSuccess(() -> {
                if (opener == null || opener.rmHistory()) {
                    removeLastEntry(profile.getGuideHistory());
                }
                int newPage = Math.max(currentPage - 1, 1);
                if (group instanceof BaseGroup<?> baseGroup) {
                    BaseGroup<?> newGroup = baseGroup.getByPage(newPage);
                    newGroup.open(player, profile, getLastGuideMode(player));
                } else if (opener != null) {
                    opener.open(newPage);
                }
                return false;
            }));
        }
    }

    public static void addBackButton(ChestMenu menu, Format format, PlayerProfile profile, Player player) {
        addBackButton(menu, format.getChars(Formats.Char.BACK), profile, player);
    }

    public static ItemStack getBackButton(Player player) {
        return ChestMenuUtils.getBackButton(
            player,
            "",
            ChatColor.GRAY + Slimefun.getLocalization().getMessage(player, "guide.back.guide"));
    }

    public static void addBackButton(ChestMenu menu, List<Integer> slots, PlayerProfile profile, Player player) {
        var impl = getLastJEGGuide(player);
        if (impl == null) return;
        GuideHistory history = profile.getGuideHistory();
        ItemStack backIcon;
        if (history.size() > 1) {
            backIcon = getBackButton(player);
        } else {
            backIcon = ChestMenuUtils.getBackButton(
                player,
                "",
                Lang.t("guide-util.back-left"),
                Lang.t("guide-util.back-shift")
            );
        }
        for (int ss : slots) {
            menu.addItem(ss, PatchScope.Back.patch(profile, backIcon));
            menu.addMenuClickHandler(ss, (pl, s, is, action) -> EventUtil.callEvent(new GuideEvents.BackButtonClickEvent(pl, is, s, action, menu, impl)).ifSuccess(() -> {
                GuideHistory guideHistory = profile.getGuideHistory();
                if (history.size() == 1 || action.isShiftClicked()) {
                    openMainMenu(pl, profile, getLastGuideMode(pl), guideHistory.getMainMenuPage());
                    return false;
                }

                goBack(guideHistory);
                return false;
            }));
        }
    }

    public static void addSearchButton(ChestMenu menu, Format format, PlayerProfile profile, Player player) {
        addSearchButton(menu, format.getChars(Formats.Char.SEARCH), profile, player);
    }

    public static void addSearchButton(ChestMenu menu, List<Integer> slots, PlayerProfile profile, Player player) {
        for (int ss : slots) {
            menu.addItem(ss, PatchScope.Search.patch(profile, ChestMenuUtils.getSearchButton(player)));
            menu.addMenuClickHandler(ss, (pl, slot, item, action) -> EventUtil.callEvent(new GuideEvents.SearchButtonClickEvent(pl, item, slot, action, menu, getLastGuide(pl)))
                .ifSuccess(() -> {
                    pl.closeInventory();

                    Slimefun.getLocalization().sendMessage(pl, "guide.search.message");
                    ChatInput.waitForPlayer(
                        JustEnoughGuide.getInstance(),
                        pl,
                        msg -> getLastGuide(pl).openSearch(
                            profile,
                            msg,
                            true
                        )
                    );

                    return false;
                })
            );
        }
    }

    // 1-based page
    public static void addNextPageButton(ChestMenu menu, Format format, PlayerProfile profile, Player player, @Nullable ItemGroup group, int currentPage, int maxPage) {
        addNextPageButton(menu, format, profile, player, group, currentPage, maxPage, null);
    }

    // 1-based page
    public static void addNextPageButton(ChestMenu menu, Format format, PlayerProfile profile, Player player, @Nullable ItemGroup group, int currentPage, int maxPage, @Nullable PageOpener opener) {
        addNextPageButton(menu, format.getChars(Formats.Char.NEXT_PAGE), profile, player, group, currentPage, maxPage, opener);
    }

    // 1-based page
    public static void addNextPageButton(ChestMenu menu, List<Integer> slots, PlayerProfile profile, Player player, @Nullable ItemGroup group, int currentPage, int maxPage) {
        addNextPageButton(menu, slots, profile, player, group, currentPage, maxPage, null);
    }

    // 1-based page
    public static void addNextPageButton(ChestMenu menu, List<Integer> slots, PlayerProfile profile, Player player, @Nullable ItemGroup group, int currentPage, int maxPage, @Nullable PageOpener opener) {
        var impl = getLastJEGGuide(player);
        if (impl == null) return;
        for (int ss : slots) {
            menu.addItem(ss, PatchScope.NextPage.patch(profile, ChestMenuUtils.getNextButton(player, currentPage, maxPage)));
            menu.addMenuClickHandler(ss, (p, slot, item, action) -> EventUtil.callEvent(new GuideEvents.NextButtonClickEvent(p, item, slot, action, menu, impl))
                .ifSuccess(() -> {
                    if (opener == null || opener.rmHistory()) {
                        removeLastEntry(profile.getGuideHistory());
                    }
                    int newPage = Math.min(currentPage + 1, maxPage);
                    if (group instanceof BaseGroup<?> baseGroup) {
                        BaseGroup<?> newGroup = baseGroup.getByPage(newPage);
                        newGroup.open(player, profile, getLastGuideMode(player));
                    } else if (opener != null) {
                        opener.open(newPage);
                    }
                    return false;
                })
            );
        }
    }

    public static void addSettingsPanelButton(ChestMenu menu, Format format, PlayerProfile profile, Player player) {
        for (int s : format.getChars(Formats.Char.SETTINGS_PANEL_BUTTON)) {
            menu.addItem(s, PatchScope.Settings.patch(profile, ChestMenuUtils.getMenuButton(player)));
            menu.addMenuClickHandler(s, (pl, slot, item, action) -> EventUtil.callEvent(new GuideEvents.SettingsButtonClickEvent(pl, item, slot, action, menu, getLastGuide(pl))).ifSuccess(() -> {
                if (GroupResorter.isSelecting(pl)) {
                    Lang.sendMessage(pl, "guide.settings-disabled-in-mode");
                    return false;
                }

                JEGGuideSettings.openSettings(pl, pl.getInventory().getItemInMainHand());
                return false;
            }));
        }
    }

    public static void commonRender(ChestMenu menu, Format format, PlayerProfile profile, Player player) {
        OnClick.preset(menu);
        addBackgroundItems(menu, format, profile);
        addBackButton(menu, format, profile, player);
        addSettingsPanelButton(menu, format, profile, player);
        addSearchButton(menu, format, profile, player);
        addRTSButton(menu, format, profile, player);
        format.renderCustom(menu);
    }


    /**
     * @param currentPage 1-based page, 0 means don't add page buttons
     * @param maxPage     1-based page, 0 means don't add page buttons
     */
    public static void commonRender(
        ChestMenu menu,
        Format format,
        PlayerProfile profile,
        Player player,
        @Nullable ItemGroup group,
        @Range(from = 0, to = Integer.MAX_VALUE) int currentPage,
        @Range(from = 0, to = Integer.MAX_VALUE) int maxPage
    ) {
        commonRender(menu, format, profile, player, group, currentPage, maxPage, null);
    }

    /**
     * @param currentPage 1-based page, 0 means don't add page buttons
     * @param maxPage     1-based page, 0 means don't add page buttons
     */
    public static void commonRender(
        ChestMenu menu,
        Format format,
        PlayerProfile profile,
        Player player,
        @Nullable ItemGroup group,
        @Range(from = 0, to = Integer.MAX_VALUE) int currentPage,
        @Range(from = 0, to = Integer.MAX_VALUE) int maxPage,
        @Nullable PageOpener pageOpener
    ) {
        OnClick.preset(menu);
        addBackgroundItems(menu, format, profile);
        addBackButton(menu, format, profile, player);
        addSettingsPanelButton(menu, format, profile, player);
        addSearchButton(menu, format, profile, player);
        if (currentPage != 0 && maxPage != 0) {
            addPageButtons(menu, format, profile, player, group, currentPage, maxPage, pageOpener);
        }
        addRTSButton(menu, format, profile, player);
        addBookMarkButton(menu, format, profile, player, group);
        addItemMarkButton(menu, format, profile, player, group);
        format.renderCustom(menu);
    }

    public static void addPageButtons(
        ChestMenu menu,
        Format format,
        PlayerProfile profile,
        Player player,
        @Nullable ItemGroup group,
        @Range(from = 0, to = Integer.MAX_VALUE) int currentPage,
        @Range(from = 0, to = Integer.MAX_VALUE) int maxPage,
        @Nullable PageOpener pageOpener
    ) {
        addPreviousPageButton(menu, format, profile, player, group, currentPage, maxPage, pageOpener);
        addNextPageButton(menu, format, profile, player, group, currentPage, maxPage, pageOpener);
    }

    public static void addWikiButton(ChestMenu menu, Format format, Player p, SlimefunItem item) {
        Optional<String> wiki = item.getWikipage();
        if (wiki.isEmpty()) return;

        for (int s : format.getChars(Formats.Char.ITEM_WIKI_PAGE)) {
            menu.addItem(s, PatchScope.ItemWiki.patch(p, Converter.getItem(
                Material.KNOWLEDGE_BOOK,
                ChatColors.color("&f" + Slimefun.getLocalization().getMessage(p, "guide.tooltips.wiki")),
                "",
                ChatColors.color("&7\u21E8 &a" + Slimefun.getLocalization().getMessage(p, "guide.tooltips.open-itemgroup"))
            )));
            menu.addMenuClickHandler(s, (pl, slot, itemstack, action) -> EventUtil.callEvent(new GuideEvents.WikiButtonClickEvent(pl, itemstack, slot, action, menu, getLastGuide(pl))).ifSuccess(() -> {
                pl.closeInventory();
                ChatUtils.sendURL(pl, wiki.get());
                return false;
            }));
        }
    }

    public static void addBigRecipeButton(ChestMenu menu, Format format, PlayerProfile profile, Player p, SlimefunItem item) {
        if (!SpecialMenuProvider.isSpecialItem(item)) {
            return;
        }
        for (int s : format.getChars(Formats.Char.BIG_RECIPE)) {
            menu.addItem(s, PatchScope.BigRecipe.patch(p, Models.specialMenuItem()), (pl, slot, itemstack, action) -> EventUtil.callEvent(new GuideEvents.BigRecipeButtonClickEvent(pl, itemstack, slot, action, menu, getLastGuide(pl))).ifSuccess(() -> {
                try {
                    SpecialMenuProvider.open(pl, profile, getLastGuideMode(pl), item);
                } catch (InstantiationException
                         | IllegalAccessException
                         | InvocationTargetException e) {
                    Debug.trace(e);
                }
                return false;
            }));
        }
    }

    public void refreshCurrentPage(Player player) {
        PlayerProfile profile = PlayerProfile.find(player).orElse(null);
        if (profile == null) return;
        GuideHistory history = profile.getGuideHistory();
        if (history instanceof JEGGuideHistory jeg) {
            jeg.openLastEntry(getLastGuide(player));
            return;
        }

        Deque<?> queue = ReflectionUtil.getValue(history, "queue", Deque.class);
        if (queue == null) return;
        if (queue.isEmpty()) {
            openMainMenuAsync(player);
            return;
        }

        ReflectionUtil.invokeMethod(history, "open", getLastGuide(player), queue.getLast());
    }

    /**
     * Handle hot-reload cases
     */
    public static ItemGroup refreshGroup(ItemGroup group) {
        tryRefreshCacheGroups();

        // Fuck ProductState
        // Never, never, never register two item groups with the same key
        if (JustEnoughGuide.getIntegrationManager().isEnabledProductState()
            && group.getKey().getKey().equals("sub_ag_jiqi_shengchanxing")) {
            return group;
        }

        var cached = cachedAllGroups.get(group.getKey());
        if (cached != null) return cached;

        // fallback
        return group;
    }

    /**
     * Handle hot-reload cases
     */
    public static SlimefunItem refreshSlimefunItem(SlimefunItem slimefunItem) {
        var cached = SlimefunItem.getById(slimefunItem.getId());
        if (cached != null) return cached;

        // fallback
        return slimefunItem;
    }

    public static void openRecipeCompletionGui(Player player) {
        ChestMenu menu = new ChestMenu(ChatColors.color(Lang.t("guide-util.rc-gui-title")));
        menu.addItem(0, getBackButton(player), (p, s, i, a) -> {
            JEGGuideSettings.openSettings(p);
            return false;
        });
        int[] backgroundSlots = new int[] {1, 3, 4, 5, 7, 8, 13};
        for (int i : backgroundSlots) {
            menu.addItem(i, ChestMenuUtils.getBackground(), ChestMenuUtils.getEmptyClickHandler());
        }
        var currLeft = RecipeCompletionGuideOption.get(player, ClickSide.LEFT);
        menu.addItem(2, Converter.getItem(
            Material.GOLDEN_APPLE,
            Lang.t("guide-util.rc-edit-left"),
            Lang.t("guide-util.rc-current", currLeft.timesString(player, ClickSide.LEFT))
        ), ChestMenuUtils.getEmptyClickHandler());

        var currRight = RecipeCompletionGuideOption.get(player, ClickSide.RIGHT);
        menu.addItem(6, Converter.getItem(
            Material.GOLDEN_APPLE,
            Lang.t("guide-util.rc-edit-right"),
            Lang.t("guide-util.rc-current", currLeft.timesString(player, ClickSide.RIGHT))
        ), ChestMenuUtils.getEmptyClickHandler());

        int i = 0;
        for (var be : CompletionBehaviour.values()) {
            menu.addItem(9 + i++, be.icon(currLeft), be.onClick(ClickSide.LEFT));
        }

        int j = 0;
        for (var be : CompletionBehaviour.values()) {
            menu.addItem(14 + j++, be.icon(currRight), be.onClick(ClickSide.RIGHT));
        }
        menu.open(player);
    }

    /**
     * @author balugaq
     * @since 2.1
     */
    @FunctionalInterface
    public interface PageOpener {
        void open(int page);

        default boolean rmHistory() {
            return true;
        }
    }
}

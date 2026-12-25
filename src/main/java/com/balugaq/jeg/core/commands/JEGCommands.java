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

package com.balugaq.jeg.core.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CatchUnknown;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Description;
import co.aikar.commands.annotation.Optional;
import co.aikar.commands.annotation.Single;
import co.aikar.commands.annotation.Subcommand;
import co.aikar.commands.annotation.Syntax;
import co.aikar.commands.annotation.Values;
import com.balugaq.jeg.api.groups.SearchGroup;
import com.balugaq.jeg.core.lang.Lang;
import com.balugaq.jeg.core.listeners.SlimefunCommandInterceptorListener;
import com.balugaq.jeg.core.profiler.JEGProfiler;
import com.balugaq.jeg.core.profiler.JEGProfilerManager;
import com.balugaq.jeg.implementation.JustEnoughGuide;
import com.balugaq.jeg.implementation.items.GroupTierEditorGuide;
import com.balugaq.jeg.utils.Debug;
import com.balugaq.jeg.utils.ClipboardUtil;
import com.balugaq.jeg.utils.GuideUtil;
import com.balugaq.jeg.utils.clickhandler.OnClick;
import com.balugaq.jeg.utils.compatibility.Converter;
import io.github.thebusybiscuit.slimefun4.api.items.ItemGroup;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItem;
import io.github.thebusybiscuit.slimefun4.api.player.PlayerProfile;
import io.github.thebusybiscuit.slimefun4.implementation.Slimefun;
import io.github.thebusybiscuit.slimefun4.libraries.dough.common.ChatColors;
import io.github.thebusybiscuit.slimefun4.utils.ChestMenuUtils;
import me.mrCookieSlime.CSCoreLibPlugin.general.Inventory.ChestMenu;
import net.guizhanss.minecraft.guizhanlib.gugu.minecraft.helpers.inventory.ItemStackHelper;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Range;
import org.jspecify.annotations.NullMarked;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static com.balugaq.jeg.core.lang.Lang.sendMessage;

/**
 * @author balugaq
 * @since 1.1
 */
@CommandAlias("justenoughguide|jeg")
@SuppressWarnings({"unused", "deprecation", "ConstantValue"})
@NullMarked
public class JEGCommands extends BaseCommand {

    // ---- 帮助：/jeg 与 /jeg <未知> 走这里；ACF 同时自动生成 /jeg help 列表 ----
    @Default
    @CatchUnknown
    @Description("Show JEG command help")
    public void onHelp(CommandSender sender) {
        sendMessage(sender, "commands.help");
    }

    // ---- op 专用后台命令 ----

    @Subcommand("reload")
    @CommandPermission("jeg.reload")
    @Description("Reload JEG plugin")
    public void onReload(CommandSender sender) {
        JustEnoughGuide.reload(sender);
    }

    @Subcommand("disable")
    @CommandPermission("jeg.disable")
    @Description("Disable JEG plugin")
    public void onDisable(CommandSender sender) {
        sender.sendMessage(ChatColor.GREEN + "Disabling plugin...");
        try {
            JustEnoughGuide.getInstance().unloadInternal();
            sender.sendMessage(ChatColor.GREEN + "plugin has been disabled.");
        } catch (Exception e) {
            sender.sendMessage(ChatColor.RED + "Failed to disable plugin.");
            Debug.trace(e);
        }
    }

    @Subcommand("cache")
    @CommandPermission("jeg.cache")
    @Description("Inspect JEG search caches")
    public void onCache(
        CommandSender sender,
        @Values("1|2|kw|keyword|dr|display_recipes") String section,
        @Single @Syntax("@completion[cachekey]") String key) {
        Map<Character, Set<SlimefunItem>> cache;
        switch (section) {
            case "1", "kw", "keyword" -> cache = SearchGroup.KEYWORD_CACHE;
            case "2", "dr", "display_recipes" -> cache = SearchGroup.DISPLAY_RECIPES_CACHE;
            default -> {
                sender.sendMessage(ChatColor.RED + "Invalid section number. Please choose 1 or 2.");
                return;
            }
        }

        if (cache == null) {
            sender.sendMessage(ChatColor.RED + "Invalid cache.");
            return;
        }

        if ("clear".equalsIgnoreCase(key)) {
            cache.clear();
            sender.sendMessage(ChatColor.GREEN + "Cache " + section + " cleared.");
            return;
        }

        char cacheKey = key.charAt(0);
        sender.sendMessage(ChatColor.GREEN + "Checking cache " + section + " for " + cacheKey + "...");
        if (!cache.containsKey(cacheKey)) {
            sender.sendMessage(ChatColor.RED + "Cache for " + cacheKey + " is invalid.");
            return;
        }

        int size = -1;
        Set<SlimefunItem> set = cache.get(cacheKey);
        if (set != null) {
            size = set.size();
            sender.sendMessage(ChatColor.GREEN + "Items: ");
            for (SlimefunItem item : set) {
                sender.sendMessage(ChatColor.GREEN + " - " + item.getItemName());
            }
        }

        sender.sendMessage(ChatColor.GREEN + "Cache for " + cacheKey + " is valid.");
        sender.sendMessage(ChatColor.GREEN + "Cache size: " + cache.size());
        if (size != -1) {
            sender.sendMessage(ChatColor.GREEN + "Character set size: " + size);
        }
    }

    // ---- op 专用玩家命令 ----

    @Subcommand("gteg")
    @CommandPermission("jeg.gteg")
    @Description("Get the Guide Tier Editor item")
    public void onGteg(Player player) {
        player.getInventory().addItem(GroupTierEditorGuide.instance().clone());
    }

    @Subcommand("categories")
    @CommandPermission("jeg.categories")
    @Description("View all Slimefun item groups")
    public void onCategories(Player player) {
        ChestMenu menu = new ChestMenu(Lang.t("categories.menu-title"));
        menu.setSize(54);
        populateCategoryMenu(menu, new ArrayList<>(Slimefun.getRegistry().getAllItemGroups()), 1, player);
        menu.setPlayerInventoryClickable(false);
        menu.open(player);
    }

    @Subcommand("search")
    @CommandPermission("jeg.search")
    @Description("Search for items")
    public void onSearch(Player player, @Optional String query) {
        if (query == null) {
            ItemStack stack = player.getInventory().getItemInMainHand();
            if (stack == null || stack.getType().isAir()) {
                stack = player.getInventory().getItemInOffHand();
            }
            if (stack == null || stack.getType().isAir()) {
                sendMessage(player, "commands.must-hold-item");
                return;
            }

            String itemName = ItemStackHelper.getDisplayName(stack).trim();
            player.chat("/sf search " + ChatColor.stripColor(itemName));
            return;
        }

        player.chat("/sf search " + ChatColor.stripColor(query));
    }

    // ---- 任意玩家可用命令（无 @CommandPermission） ----

    @Subcommand("share")
    @Description("Share the item in hand")
    public void onShare(Player player) {
        ItemStack item = player.getInventory().getItemInMainHand();
        if (item == null || item.getType().isAir()) {
            item = player.getInventory().getItemInOffHand();
        }
        if (item == null || item.getType().isAir()) {
            sendMessage(player, "commands.put-item-on-hand");
            return;
        }
        OnClick.share(player, ItemStackHelper.getDisplayName(item).trim());
    }

    @Subcommand("viewitem")
    @Description("View a Slimefun item by id")
    @Syntax("@completion[sfitems]")
    public void onViewItem(Player player, @Single String id) {
        SlimefunItem slimefunItem = SlimefunItem.getById(id.toUpperCase(Locale.ROOT));
        if (slimefunItem == null || (!player.isOp() && slimefunItem.isDisabledIn(player.getWorld()))) {
            sendMessage(player, "commands.cannot-view-item", id);
            return;
        }
        PlayerProfile profile = PlayerProfile.find(player).orElse(null);
        if (profile == null) {
            return;
        }
        GuideUtil.getLastGuide(player).displayItem(profile, slimefunItem, true);
    }

    @Subcommand("timings")
    @CommandPermission("jeg.timings")
    @Description("View Slimefun machine performance of the last tick")
    @Syntax("[--verbose]")
    public void onTimings(CommandSender sender, @Optional @Single String flag) {
        JEGProfiler profiler = JEGProfilerManager.profiler();
        if (profiler == null) {
            sendMessage(sender, "commands.timings.unavailable");
            return;
        }

        boolean verbose = "--verbose".equalsIgnoreCase(flag);

        sendMessage(sender, "commands.timings.collecting", verbose ? Lang.t("commands.timings.verbose-suffix") : "");
        profiler.requestReport(sender, verbose);
    }

    @Subcommand("serverinfo")
    @CommandPermission("jeg.serverinfo")
    @Description("Show server info as copyable text")
    public void onServerInfo(CommandSender sender) {
        List<String> lines = buildServerInfoLines();
        if (sender instanceof Player player) {
            String fullText = String.join("\n", lines);
            Component hover = Component.text(Lang.t("misc.click-copy-all"), NamedTextColor.YELLOW);
            for (String line : lines) {
                player.sendMessage(ClipboardUtil.makeComponentPaper(Component.text(line), hover, fullText));
            }
        } else {
            for (String line : lines) {
                sender.sendMessage(line);
            }
        }
    }

    private static List<String> buildServerInfoLines() {
        List<String> lines = new ArrayList<>();
        lines.add(Lang.t("commands.serverinfo.title"));
        lines.add(Lang.t("commands.serverinfo.generated-at",
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").format(LocalDateTime.now())));
        lines.add(Lang.t("commands.serverinfo.server", Bukkit.getVersion(), Bukkit.getBukkitVersion()));
        lines.add(Lang.t("commands.serverinfo.java", System.getProperty("java.version")));
        lines.add(Lang.t("commands.serverinfo.players", Bukkit.getOnlinePlayers().size()));
        double[] tps = Bukkit.getTPS();
        lines.add(Lang.t("commands.serverinfo.tps", IntStream.of(0, 1, 2)
            .mapToObj(i -> String.format(Locale.ROOT, "%.2f", tps[i]))
            .collect(Collectors.joining(", "))));
        lines.add(Lang.t("commands.serverinfo.plugins-header"));
        int index = 1;
        for (Plugin plugin : Bukkit.getPluginManager().getPlugins()) {
            lines.add(Lang.t("commands.serverinfo.plugin-entry",
                index++, plugin.getName(), plugin.getDescription().getVersion()));
        }
        return lines;
    }

    // ---- /sf 系列被接管命令的原版逃生通道：参数原样透传给 Slimefun ----

    @Subcommand("sf timings")
    @CommandPermission("slimefun.command.timings")
    @Description("Run Slimefun's original /sf timings")
    @Syntax("[--verbose|--avg|--low]")
    public void onSfTimings(CommandSender sender, String... args) {
        dispatchOriginal(sender, "sf timings", args);
    }

    @Subcommand("sf banitem")
    @CommandPermission("slimefun.command.banitem")
    @Description("Run Slimefun's original /sf banitem")
    @Syntax("<Slimefun Item ID>")
    public void onSfBanitem(CommandSender sender, String... args) {
        dispatchOriginal(sender, "sf banitem", args);
    }

    @Subcommand("sf unbanitem")
    @CommandPermission("slimefun.command.unbanitem")
    @Description("Run Slimefun's original /sf unbanitem")
    @Syntax("<Slimefun Item ID>")
    public void onSfUnbanitem(CommandSender sender, String... args) {
        dispatchOriginal(sender, "sf unbanitem", args);
    }

    private static void dispatchOriginal(CommandSender sender, String subCommand, String... args) {
        StringBuilder command = new StringBuilder(subCommand);
        for (String arg : args) {
            if (!arg.isBlank()) {
                command.append(' ').append(arg);
            }
        }

        SlimefunCommandInterceptorListener.passThrough();
        try {
            Bukkit.dispatchCommand(sender, command.toString());
        } finally {
            SlimefunCommandInterceptorListener.endPassThrough();
        }
    }

    // ---- Categories 命令的 GUI 辅助（原 CategoriesCommand 静态逻辑平移）----
    @SuppressWarnings("deprecation")
    private static void populateCategoryMenu(
        ChestMenu menu, List<ItemGroup> groups, @Range(from = 1, to = Integer.MAX_VALUE) int page, Player p) {
        for (int i = 0; i < 54; i++) {
            menu.addMenuClickHandler(i, ChestMenuUtils.getEmptyClickHandler());
        }

        for (int i = 45; i < 54; i++) {
            menu.replaceExistingItem(i, ChestMenuUtils.getBackground());
        }

        for (int i = 0; i < 45; i++) {
            int groupIndex = i + 1 + (page - 1) * 45;
            ItemGroup group = getItemGroupOrNull(groups, groupIndex);
            if (group != null) {
                ItemStack catItem = group.getItem(p).clone();
                ItemMeta catMeta = catItem.getItemMeta();
                List<String> categoryLore = catMeta.getLore();

                String id = group.getKey().getNamespace() + ":" + group.getKey().getKey();
                String className = group.getClass().getName();
                if (categoryLore == null) {
                    categoryLore = new ArrayList<>(2);
                }
                categoryLore.set(
                    categoryLore.size() - 1, ChatColors.color("&6ID: " + id)); // Replaces the "Click to Open" line
                categoryLore.add(ChatColors.color("&6class: " + className));
                categoryLore.add(ChatColors.color(Lang.t("categories.copy-hint")));
                catMeta.setLore(categoryLore);
                catItem.setItemMeta(catMeta);
                menu.replaceExistingItem(i, catItem);
                menu.addMenuClickHandler(
                    i, (p1, s1, i1, a1) -> {
                        com.balugaq.jeg.utils.ClipboardUtil.send(p1, Lang.t("categories.copy-hover", id), Lang.t("categories.copy-action"), id);
                        com.balugaq.jeg.utils.ClipboardUtil.send(p1, Lang.t("categories.copy-hover", className), Lang.t("categories.copy-action"), className);
                        return false;
                    }
                );
            } else {
                menu.replaceExistingItem(i, Converter.air());
            }
        }

        if (page > 1) {
            menu.replaceExistingItem(46, Converter.getItem(Material.LIME_STAINED_GLASS_PANE, Lang.t("categories.prev-page")));
            menu.addMenuClickHandler(
                46, (pl, s, is, action) -> {
                    populateCategoryMenu(menu, groups, page - 1, p);
                    return false;
                }
            );
        }

        if (getItemGroupOrNull(groups, 45 * page + 1) != null) {
            menu.replaceExistingItem(52, Converter.getItem(Material.LIME_STAINED_GLASS_PANE, Lang.t("categories.next-page")));
            menu.addMenuClickHandler(
                52, (pl, s, is, action) -> {
                    populateCategoryMenu(menu, groups, page + 1, p);
                    return false;
                }
            );
        }
    }

    private static @Nullable ItemGroup getItemGroupOrNull(List<ItemGroup> groups, int index) {
        return index < groups.size() ? groups.get(index) : null;
    }
}

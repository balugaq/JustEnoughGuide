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

package com.balugaq.jeg.core.listeners;

import com.balugaq.jeg.core.lang.Lang;
import com.balugaq.jeg.core.profiler.JEGProfiler;
import com.balugaq.jeg.core.profiler.JEGProfilerManager;
import com.balugaq.jeg.implementation.items.ReplacementCardAdapter;
import com.balugaq.jeg.utils.ClipboardUtil;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItem;
import io.github.thebusybiscuit.slimefun4.implementation.Slimefun;
import io.github.thebusybiscuit.slimefun4.libraries.paperlib.PaperLib;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.server.ServerCommandEvent;
import org.jspecify.annotations.NullMarked;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * 接管 /sf 的 banitem / unbanitem / timings：取消原事件改走 JEG 实现（banitem 联动 replacement card 联动物品，timings 走 JEGProfiler）。
 *
 * @author balugaq
 * @since 2.1
 */
@SuppressWarnings({"unused", "deprecation"})
@NullMarked
public class SlimefunCommandInterceptorListener implements Listener {
    private static final Set<UUID> noticedPlayers = new HashSet<>();
    private static boolean noticedConsole = false;
    private static final Set<UUID> timingsNoticedPlayers = new HashSet<>();
    private static boolean timingsNoticedConsole = false;

    // /jeg sf <cmd> 要按原版执行，防止 dispatchCommand 被某些服务端/插件再转一道 preprocess 时又被本监听器接管
    private static final ThreadLocal<Boolean> PASS_THROUGH = ThreadLocal.withInitial(() -> false);

    public static void passThrough() {
        PASS_THROUGH.set(true);
    }

    public static void endPassThrough() {
        PASS_THROUGH.remove();
    }

    public static void unload() {
        noticedPlayers.clear();
        noticedConsole = false;
        timingsNoticedPlayers.clear();
        timingsNoticedConsole = false;
        PASS_THROUGH.remove();
    }

    @EventHandler
    public void onCommand(PlayerCommandPreprocessEvent e) {
        preprocessEvent(e, e.getPlayer(), e.getMessage().substring(1));
    }

    @EventHandler
    public void onCommand(ServerCommandEvent e) {
        preprocessEvent(e, e.getSender(), e.getCommand());
    }

    @SuppressWarnings("unused")
    public void preprocessEvent(Cancellable event, CommandSender sender, String command) {
        if (PASS_THROUGH.get()) {
            return;
        }

        if (command.startsWith("sf banitem") || command.startsWith("slimefun banitem")) {
            banitem(sender, command);
        } else if (command.startsWith("sf unbanitem") || command.startsWith("slimefun unbanitem")) {
            unbanitem(sender, command);
        } else if (command.startsWith("sf timings") || command.startsWith("slimefun timings")) {
            timings(event, sender, command);
        }
    }

    /**
     * 完全接管 /sf timings：取消原版事件，改走 JEG 的精确性能报告。
     */
    public void timings(Cancellable event, CommandSender sender, String command) {
        event.setCancelled(true);

        if (sender instanceof Player player) {
            if (!timingsNoticedPlayers.contains(player.getUniqueId())) {
                sendNotice(sender, "/sf timings");
                timingsNoticedPlayers.add(player.getUniqueId());
            }
        } else {
            if (!timingsNoticedConsole) {
                sendNotice(sender, "/sf timings");
                timingsNoticedConsole = true;
            }
        }

        if (!sender.isOp() && !sender.hasPermission("slimefun.command.timings")
            && !(sender instanceof ConsoleCommandSender)) {
            Slimefun.getLocalization().sendMessage(sender, "messages.no-permission", true);
            return;
        }

        JEGProfiler profiler = JEGProfilerManager.profiler();
        if (profiler == null) {
            Lang.sendMessage(sender, "commands.timings.unavailable");
            return;
        }

        String[] args = command.split(" ");
        boolean verbose = false;
        for (int i = 1; i < args.length; i++) {
            if ("--verbose".equalsIgnoreCase(args[i])) {
                verbose = true;
                break;
            }
        }

        Lang.sendMessage(sender, "commands.timings.collecting", verbose ? Lang.t("commands.timings.verbose-suffix") : "");
        profiler.requestReport(sender, verbose);
    }

    private void sendNotice(CommandSender sender, String command) {
        Lang.sendMessage(sender, "rc.taken-over", command);
    }

    public void unbanitem(CommandSender sender, String command) {
        if (sender instanceof Player player) {
            if (!noticedPlayers.contains(player.getUniqueId())) {
                sendNotice(sender, "/sf unbanitem");
                noticedPlayers.add(player.getUniqueId());
            }
        } else {
            if (!noticedConsole) {
                sendNotice(sender, "/sf unbanitem");
                noticedConsole = true;
            }
        }

        if (!sender.isOp() && !sender.hasPermission("slimefun.command.unbanitem") && !(sender instanceof ConsoleCommandSender)) {
            Slimefun.getLocalization().sendMessage(sender, "messages.no-permission", true);
            return;
        }

        String[] args = command.split(" ");

        if (args.length == 2) {
            // no id provided
            if (sender instanceof Player player) {
                SlimefunItem item = SlimefunItem.getByItem(player.getInventory().getItemInMainHand());
                if (item == null) {
                    Slimefun.getLocalization().sendMessage(sender, "invalid-item-in-hand", true);
                    return;
                }
                unbanitem(sender, item);
            } else {
                sendUsage(sender, "unbanitem");
            }
        } else if (args.length == 3) {
            // provided id
            SlimefunItem item = SlimefunItem.getById(args[2]);
            if (item == null) {
                Slimefun.getLocalization().sendMessage(
                    sender,
                    "messages.invalid-item",
                    true,
                    msg -> msg.replace("%item%", args[1]));
                return;
            }
            unbanitem(sender, item);
        } else {
            sendUsage(sender, "unbanitem");
        }
    }

    public void banitem(CommandSender sender, String command) {
        if (sender instanceof Player player) {
            if (!noticedPlayers.contains(player.getUniqueId())) {
                sendNotice(sender, "/sf banitem");
                noticedPlayers.add(player.getUniqueId());
            }
        } else {
            if (!noticedConsole) {
                sendNotice(sender, "/sf banitem");
                noticedConsole = true;
            }
        }

        if (!sender.isOp() && !sender.hasPermission("slimefun.command.banitem") && !(sender instanceof ConsoleCommandSender)) {
            Slimefun.getLocalization().sendMessage(sender, "messages.no-permission", true);
            return;
        }

        String[] args = command.split(" ");

        if (args.length == 2) {
            // no id provided
            if (sender instanceof Player player) {
                SlimefunItem item = SlimefunItem.getByItem(player.getInventory().getItemInMainHand());
                if (item == null) {
                    Slimefun.getLocalization().sendMessage(sender, "invalid-item-in-hand", true);
                    return;
                }
                banitem(sender, item);
            } else {
                sendUsage(sender, "banitem");
            }
        } else if (args.length == 3) {
            // provided id
            SlimefunItem item = SlimefunItem.getById(args[2]);
            if (item == null) {
                Slimefun.getLocalization().sendMessage(
                    sender,
                    "messages.invalid-item",
                    true,
                    msg -> msg.replace("%item%", args[1]));
                return;
            }
            banitem(sender, item);
        } else {
            sendUsage(sender, "banitem");
        }
    }

    public void unbanitem(SlimefunItem slimefunItem) {
        slimefunItem.enable();
        Slimefun.getItemCfg().setValue(slimefunItem.getId() + ".enabled", true);
        Slimefun.getItemCfg().save();
    }

    public void banitem(SlimefunItem slimefunItem) {
        slimefunItem.disable();
        Slimefun.getItemCfg().setValue(slimefunItem.getId() + ".enabled", false);
        Slimefun.getItemCfg().save();
    }

    public void unbanitem(CommandSender sender, SlimefunItem item) {
        String formattedName = item.getItemName() + " &r&c(" + item.getId() + ")";
        Set<SlimefunItem> items = ReplacementCardAdapter.getAdaptedItems(item);

        int count = 0;
        if (items != null) {
            for (SlimefunItem sf2 : items) {
                if (sf2.isDisabled()) {
                    unbanitem(sf2);
                    if (PaperLib.isPaper()) {
                        sender.sendMessage(Component.text().color(NamedTextColor.GREEN)
                            .append(Component.text(Lang.t("rc.companion-unbanned-prefix")))
                            .append(ClipboardUtil.makeComponentPaper(
                                Component.text(sf2.getId()),
                                sf2.getId()
                            ))
                            .append(Component.text(".")
                            ));
                    } else {
                        Lang.sendMessage(sender, "rc.companion-unbanned", sf2.getId());
                    }
                    count++;
                }
            }
        }

        if (count != 0) {
            Lang.sendMessage(sender, "rc.companion-unbanned-all", count);
        } else {
            if (items != null) {
                Lang.sendMessage(sender, "rc.companion-already-unbanned-all", items.size());
            }
        }

        if (!item.isDisabled()) {
            if (PaperLib.isPaper()) {
                sender.sendMessage(Component.text().color(NamedTextColor.GREEN).append(Component.text(Lang.t("rc.item-already-unbanned-prefix")))
                    .append(ClipboardUtil.makeComponentPaper(
                        Component.text(item.getItemName()),
                        ChatColor.stripColor(item.getItemName())
                    ))
                    .append(ClipboardUtil.makeComponentPaper(
                        Component.text(" (" + item.getId() + ") "),
                        item.getId()
                    ))
                    .append(Component.text(Lang.t("rc.item-already-unbanned-suffix")))
                );
            } else {
                Lang.sendMessage(sender, "rc.item-already-unbanned", formattedName);
            }
        } else {
            unbanitem(item);
            if (PaperLib.isPaper()) {
                sender.sendMessage(Component.text().color(NamedTextColor.GREEN).append(Component.text(Lang.t("rc.item-unbanned-prefix")))
                    .append(ClipboardUtil.makeComponentPaper(
                        Component.text(item.getItemName()),
                        ChatColor.stripColor(item.getItemName())
                    ))
                    .append(ClipboardUtil.makeComponentPaper(
                        Component.text(" (" + item.getId() + ") "),
                        item.getId()
                    ))
                    .append(Component.text("."))
                );
            } else {
                Lang.sendMessage(sender, "rc.item-unbanned", formattedName);
            }
        }
    }

    public void banitem(CommandSender sender, SlimefunItem item) {
        String formattedName = item.getItemName() + " &r&c(" + item.getId() + ")";
        Set<SlimefunItem> items = ReplacementCardAdapter.getAdaptedItems(item);

        int count = 0;
        if (items != null) {
            for (SlimefunItem sf2 : items) {
                if (!sf2.isDisabled()) {
                    banitem(sf2);
                    if (PaperLib.isPaper()) {
                        sender.sendMessage(Component.text().color(NamedTextColor.GREEN)
                            .append(Component.text(Lang.t("rc.companion-banned-prefix")))
                            .append(ClipboardUtil.makeComponentPaper(
                                Component.text(sf2.getId()),
                                sf2.getId()
                            ))
                            .append(Component.text("."))
                        );
                    } else {
                        Lang.sendMessage(sender, "rc.companion-banned", sf2.getId());
                    }
                    count++;
                }
            }
        }

        if (count != 0) {
            Lang.sendMessage(sender, "rc.companion-banned-all", count);
        } else {
            if (items != null) {
                Lang.sendMessage(sender, "rc.companion-already-banned-all", items.size());
            }
        }

        if (item.isDisabled()) {
            if (PaperLib.isPaper()) {
                sender.sendMessage(Component.text().color(NamedTextColor.RED).append(Component.text(Lang.t("rc.item-already-banned-prefix")))
                    .append(ClipboardUtil.makeComponentPaper(
                        Component.text(item.getItemName()),
                        ChatColor.stripColor(item.getItemName())
                    ))
                    .append(ClipboardUtil.makeComponentPaper(
                        Component.text(" (" + item.getId() + ") "),
                        item.getId()
                    ))
                    .append(Component.text(Lang.t("rc.item-already-banned-suffix")))
                );
            } else {
                Lang.sendMessage(sender, "rc.item-already-banned", formattedName);
            }
        } else {
            banitem(item);
            if (PaperLib.isPaper()) {
                sender.sendMessage(Component.text().color(NamedTextColor.GREEN).append(Component.text(Lang.t("rc.item-banned-prefix")))
                    .append(ClipboardUtil.makeComponentPaper(
                        Component.text(item.getItemName()),
                        ChatColor.stripColor(item.getItemName())
                    ))
                    .append(ClipboardUtil.makeComponentPaper(
                        Component.text(" (" + item.getId() + ") "),
                        item.getId()
                    ))
                    .append(Component.text("."))
                );
            } else {
                Lang.sendMessage(sender, "rc.item-banned", formattedName);
            }
        }
    }

    public void sendUsage(CommandSender sender, String command) {
        Slimefun.getLocalization().sendMessage(
            sender,
            "messages.usage",
            true,
            msg -> msg.replace("%usage%", "/sf " + command + " <Slimefun Item ID>")
        );
    }
}

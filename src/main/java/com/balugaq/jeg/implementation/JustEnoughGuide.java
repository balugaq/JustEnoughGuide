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

package com.balugaq.jeg.implementation;

import com.balugaq.jeg.api.CustomGroupConfigurations;
import com.balugaq.jeg.api.cost.please_set_cer_patch_to_false_in_config_when_you_see_this.CERCalculator;
import com.balugaq.jeg.api.cost.please_set_cer_patch_to_false_in_config_when_you_see_this.ValueTable;
import com.balugaq.jeg.api.editor.GroupResorter;
import com.balugaq.jeg.api.groups.SearchGroup;
import com.balugaq.jeg.api.multiblock.MultiBlockBuilder;
import com.balugaq.jeg.api.patches.JEGGuideSettings;
import com.balugaq.jeg.api.recipe_complete.source.RecipeCompleteProvider;
import com.balugaq.jeg.core.integrations.finaltechs.finalTECHCommon.FinalTechDustRecipeCompletePrecheckListener;
import com.balugaq.jeg.core.integrations.finaltechs.finalTECHCommon.FinalTechDustRecipeSettingsGuideOption;
import com.balugaq.jeg.core.integrations.finaltechs.finalTECHCommon.FinalTECHValueDisplayGuideOption;
import com.balugaq.jeg.core.integrations.momotech.MomotechCreativeItemRecipeCompletePrecheckListener;
import com.balugaq.jeg.core.lang.Lang;
import com.balugaq.jeg.core.listeners.SlimefunRegistryFinalizeListener;
import com.balugaq.jeg.core.managers.BookmarkManager;
import com.balugaq.jeg.core.managers.CommandManager;
import com.balugaq.jeg.core.managers.ConfigManager;
import com.balugaq.jeg.core.managers.IntegrationManager;
import com.balugaq.jeg.core.managers.ListenerManager;
import com.balugaq.jeg.core.managers.RTSBackpackManager;
import com.balugaq.jeg.core.profiler.JEGProfilerManager;
import com.balugaq.jeg.implementation.groups.GroupSetup;
import com.balugaq.jeg.implementation.groups.VanillaItemsGroup;
import com.balugaq.jeg.implementation.guide.CheatGuideImplementation;
import com.balugaq.jeg.implementation.guide.SurvivalGuideImplementation;
import com.balugaq.jeg.implementation.items.ItemsSetup;
import com.balugaq.jeg.implementation.items.ReplacementCardAdapter;
import com.balugaq.jeg.utils.Debug;
import com.balugaq.jeg.utils.GuideUtil;
import com.balugaq.jeg.utils.LocalHelper;
import com.balugaq.jeg.utils.MinecraftVersion;
import com.balugaq.jeg.utils.ReflectionUtil;
import com.balugaq.jeg.utils.SlimefunRegistryUtil;
import com.balugaq.jeg.utils.SpecialMenuProvider;
import com.balugaq.jeg.utils.UUIDUtils;
import com.balugaq.jeg.utils.formatter.Formats;
import com.balugaq.jeg.utils.platform.PlatformUtil;
import com.balugaq.jeg.utils.platform.scheduler.TaskScheduler;
import com.github.houbb.opencc4j.support.data.impl.OpenccDatas;
import com.tcoded.folialib.FoliaLib;
import io.github.thebusybiscuit.slimefun4.api.SlimefunAddon;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItem;
import io.github.thebusybiscuit.slimefun4.core.guide.SlimefunGuideImplementation;
import io.github.thebusybiscuit.slimefun4.core.guide.SlimefunGuideMode;
import io.github.thebusybiscuit.slimefun4.core.guide.options.SlimefunGuideOption;
import io.github.thebusybiscuit.slimefun4.implementation.Slimefun;
import io.github.thebusybiscuit.slimefun4.implementation.guide.CheatSheetSlimefunGuide;
import io.github.thebusybiscuit.slimefun4.implementation.guide.SurvivalSlimefunGuide;
import io.github.thebusybiscuit.slimefun4.utils.NumberUtils;
import lombok.Getter;
import net.byteflux.libby.BukkitLibraryManager;
import net.byteflux.libby.Library;
import net.byteflux.libby.LibraryManager;
import net.guizhanss.minecraft.guizhanlib.updater.GuizhanUpdater;
import net.kyori.adventure.internal.properties.AdventureProperties;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.UnknownNullability;
import org.jspecify.annotations.NullMarked;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;
import java.util.logging.Level;

/**
 * This is the main class of the JustEnoughGuide plugin. It depends on the Slimefun4 plugin and provides a set of
 * features to improve the game experience.
 *
 * @author balugaq
 * @since 1.0
 */
@SuppressWarnings({"unused", "deprecation", "ResultOfMethodCallIgnored"})
@Getter
@NullMarked
public class JustEnoughGuide extends JavaPlugin implements SlimefunAddon {
    public static final int RECOMMENDED_JAVA_VERSION = 21;
    public static final int LEAST_JAVA_VERSION = 21;
    public static final MinecraftVersion RECOMMENDED_MC_VERSION = MinecraftVersion.V1_21_10;
    public static final MinecraftVersion LEAST_MC_VERSION = MinecraftVersion.V1_16;
    @Getter
    private @Nullable Boolean pinyinDownloaded = null;

    @Getter
    @UnknownNullability
    private static JustEnoughGuide instance = null;

    @Getter
    @UnknownNullability
    private static UUID serverUUID = null;

    @Getter
    private final String author;

    @Getter
    private final String repo;

    @Getter
    private final String branch;

    @UnknownNullability
    private BookmarkManager bookmarkManager = null;

    @UnknownNullability
    private CommandManager commandManager = null;

    @UnknownNullability
    private ConfigManager configManager = null;

    @UnknownNullability
    private IntegrationManager integrationManager = null;

    @UnknownNullability
    private ListenerManager listenerManager = null;

    @UnknownNullability
    private RTSBackpackManager rtsBackpackManager = null;

    @UnknownNullability
    private MinecraftVersion minecraftVersion = null;

    @UnknownNullability
    private TaskScheduler scheduler = null;

    @Getter
    @UnknownNullability
    private JEGMetrics metrics = null;

    @Getter
    @UnknownNullability
    private FoliaLib foliaLib = null;

    @Getter
    private int javaVersion = 0;

    public JustEnoughGuide() {
        author = "balugaq";
        repo = "JustEnoughGuide";
        branch = "master";
    }

    public static BookmarkManager getBookmarkManager() {
        return getInstance().bookmarkManager;
    }

    public static CommandManager getCommandManager() {
        return getInstance().commandManager;
    }

    public static ListenerManager getListenerManager() {
        return getInstance().listenerManager;
    }

    public static IntegrationManager getIntegrationManager() {
        return getInstance().integrationManager;
    }

    public static MinecraftVersion getMinecraftVersion() {
        return getInstance().minecraftVersion;
    }

    public static void postServerStartup(Runnable runnable) {
        JustEnoughGuide.runAsync(runnable);
    }

    public static void runAsync(Runnable runnable) {
        getScheduler().runAsync(runnable);
    }

    public static TaskScheduler getScheduler() {
        return getInstance().scheduler;
    }

    public static void postServerStartupAsynchronously(Runnable runnable) {
        JustEnoughGuide.runLaterAsync(runnable, 1L);
    }

    public static void runLaterAsync(Runnable runnable, long delay) {
        getScheduler().runLaterAsync(runnable, delay);
    }

    public static void runLaterAsync(Supplier<?> callable, long delay) {
        getScheduler().runLaterAsync(callable, delay);
    }

    public static boolean disableAutomaticallyLoadItems() {
        boolean before = Slimefun.getConfigManager().isAutoLoadingEnabled();
        Slimefun.getConfigManager().setAutoLoadingMode(false);
        return before;
    }

    public static void setAutomaticallyLoadItems(boolean value) {
        Slimefun.getConfigManager().setAutoLoadingMode(value);
    }

    public static void runLater(Runnable runnable, long delay) {
        getScheduler().runLater(runnable, delay);
    }

    public static void runTimer(Runnable runnable, long delay, long period) {
        getScheduler().runTimer(runnable, delay, period);
    }

    public static void runTimerAsync(Runnable runnable, long delay, long period) {
        getScheduler().runTimerAsync(runnable, delay, period);
    }

    public static void reload(CommandSender sender) {
        var plugin = getInstance();
        sender.sendMessage(ChatColor.GREEN + "Reloading plugin...");
        try {
            if (plugin == null) {
                sender.sendMessage(ChatColor.RED + "Failed to reload plugin.");
                return;
            }

            plugin.unloadInternal();
            plugin.onEnable();
            plugin.reloadConfig();
            SlimefunRegistryFinalizeListener.getTasks().forEach(Runnable::run);
            SlimefunRegistryFinalizeListener.clearTasks();
            Debug.info("Plugin reloaded.");
            sender.sendMessage(ChatColor.GREEN + "Plugin reloaded.");
        } catch (Exception e) {
            sender.sendMessage(ChatColor.RED + "Failed to reload plugin.");
            Debug.trace(e);
        }
    }

    public static ConfigManager getConfigManager() {
        return getInstance().configManager;
    }

    /**
     * Returns the JavaPlugin instance.
     *
     * @return the JavaPlugin instance
     */
    @Override
    public JavaPlugin getJavaPlugin() {
        return this;
    }

    /**
     * Returns the bug tracker URL for the plugin.
     *
     * @return the bug tracker URL
     */
    @Nullable
    @Override
    public String getBugTrackerURL() {
        return MessageFormat.format("https://github.com/{0}/{1}/issues/", author, repo);
    }

    /**
     * Logs a debug message if debugging is enabled.
     *
     * @param message the debug message to log
     */
    public void debug(String message) {
        Debug.debug(message);
    }

    public String getVersion() {
        return getDescription().getVersion();
    }

    /**
     * Initializes the plugin and sets up all necessary components.
     */
    @SuppressWarnings("UnstableApiUsage")
    @Override
    public void onEnable() {
        instance = this;

        if (!Boolean.TRUE.equals(AdventureProperties.TEXT_WARN_WHEN_LEGACY_FORMATTING_DETECTED.value())) {
            Debug.warn("=======================================================================");
            Debug.warn("Detected net.kyori.adventure.text.warnWhenLegacyFormattingDetected = false");
            Debug.warn("To avoid log spam, we strongly recommend adding the following JVM argument to suppress the warning:               ");
            Debug.warn("-Dnet.kyori.adventure.text.warn_when_legacy_formatting_detected=false  ");
            Debug.warn("See https://docs.papermc.io/paper/reference/system-properties/#netkyoriadventuretextwarnwhenlegacyformattingdetected");
            Debug.warn("=======================================================================");
        }

        // Checking environment compatibility
        boolean isCompatible = environmentCheck();

        if (!isCompatible) {
            getLogger().warning("Incompatible environment! Plugin is disabled!");
            onDisable();
            return;
        }

        foliaLib = new FoliaLib(JustEnoughGuide.getInstance());
        PlatformUtil.initialize();
        scheduler = TaskScheduler.create();

        getLogger().info("Loading config...");
        saveDefaultConfig();
        configManager = new ConfigManager(this);
        configManager.load();

        getLogger().info("Loading dependencies...");
        loadLibraries();

        try {
            configManager.processSharedChars(OpenccDatas.stChar().data().getDataMap().entrySet());
            configManager.processSharedChars(OpenccDatas.twStChar().data().getDataMap().entrySet());
        } catch (Exception e) {
            Debug.warn(e);
        }

        Lang.load(this);
        LocalHelper.load();
        Formats.load();

        getLogger().info("Registering listeners...");
        listenerManager = new ListenerManager(this);
        listenerManager.load();

        getLogger().info("Registering commands");
        commandManager = new CommandManager(this);
        commandManager.load();

        getLogger().info("Replacing guide...");
        Map<SlimefunGuideMode, SlimefunGuideImplementation> newGuides = new EnumMap<>(SlimefunGuideMode.class);
        newGuides.put(SlimefunGuideMode.SURVIVAL_MODE, new SurvivalGuideImplementation());
        newGuides.put(SlimefunGuideMode.CHEAT_MODE, new CheatGuideImplementation());

        try {
            ReflectionUtil.setValue(Slimefun.getRegistry(), "guides", newGuides);
        } catch (Exception e) {
            Debug.trace(e);
        }

        getLogger().info("Loading bookmarks...");
        bookmarkManager = new BookmarkManager(this);
        bookmarkManager.load();

        getLogger().info("Loading item groups...");
        GroupSetup.setup();
        JustEnoughGuide.runLaterAsync(CustomGroupConfigurations::load, 1L);

        if (getConfigManager().isCerPatch()) {
            getLogger().info("Cost-performance system enabled");
            CERCalculator.load();
            ValueTable.load();
        }

        ItemsSetup.setup(this);

        rtsBackpackManager = new RTSBackpackManager(this);
        rtsBackpackManager.load();

        setupServerUUID();
        SearchGroup.load();
        GroupResorter.load();
        SpecialMenuProvider.load();
        ReplacementCardAdapter.load();
        MultiBlockBuilder.load();
        ThirdPartyWarnings.check();
        IntegrationManager.scheduleRun(JEGGuideSettings::sortOptions);

        getLogger().info("Adapting other plugins...");
        integrationManager = new IntegrationManager(this);
        integrationManager.load();

        getLogger().info("Trying auto-update...");
        tryUpdate();

        getLogger().info("Loading Metrics...");
        metrics = new JEGMetrics();

        // 物品注册（PostSetup）早于本插件 onEnable，这里再延后一拍，确保所有附属的机器都已注册完
        JustEnoughGuide.runLaterAsync(JEGProfilerManager::install, 5L);

        getLogger().info("JustEnoughGuide enabled");
    }

    public void unloadInternal() {
        // 必须在 unregisterItems 之前还原，否则包装器会连同 JEG 自己的物品一起被丢弃
        JEGProfilerManager.uninstall();
        Lang.unload();
        LocalHelper.unload();

        CustomGroupConfigurations.unload();
        GroupResorter.rollback();

        GroupSetup.shutdown();
        RecipeCompleteProvider.shutdown();
        GuideUtil.shutdown();
        SearchGroup.unload();
        ReplacementCardAdapter.unload();
        MultiBlockBuilder.unload();
        SpecialMenuProvider.unload();
        CERCalculator.unload();
        ValueTable.unload();

        /**
         * Unregister all {@link SlimefunItem}
         *
         * @see VanillaItemsGroup
         * @see ItemsSetup#RECIPE_COMPLETE_GUIDE
         */
        SlimefunRegistryUtil.unregisterItems(JustEnoughGuide.getInstance());

        try {
            List<SlimefunGuideOption<?>> l = JEGGuideSettings.getOptions();
            List<SlimefunGuideOption<?>> copy = new ArrayList<>(l);
            for (SlimefunGuideOption<?> option : copy) {
                if (option.getAddon() instanceof JustEnoughGuide) {
                    l.remove(option);
                }
            }
            JEGGuideSettings.unpatchSlimefun();
            FinalTECHValueDisplayGuideOption.setBooted(false);
            FinalTechDustRecipeSettingsGuideOption.booted = false;
            FinalTechDustRecipeCompletePrecheckListener.booted = false;
            MomotechCreativeItemRecipeCompletePrecheckListener.booted = false;
        } catch (Exception ignored) {
        }

        try {
            Map<SlimefunGuideMode, SlimefunGuideImplementation> newGuides = new EnumMap<>(SlimefunGuideMode.class);
            newGuides.put(SlimefunGuideMode.SURVIVAL_MODE, new SurvivalSlimefunGuide());
            newGuides.put(SlimefunGuideMode.CHEAT_MODE, new CheatSheetSlimefunGuide());
            ReflectionUtil.setValue(Slimefun.getRegistry(), "guides", newGuides);
        } catch (Exception e) {
            Debug.trace(e);
        }

        // Managers
        if (bookmarkManager != null) {
            bookmarkManager.unload();
        }

        if (integrationManager != null) {
            integrationManager.unload();
        }

        if (commandManager != null) {
            commandManager.unload();
        }

        if (listenerManager != null) {
            listenerManager.unload();
        }

        if (rtsBackpackManager != null) {
            rtsBackpackManager.unload();
        }

        if (metrics != null) {
            metrics.shutdown();
        }

        if (configManager != null) {
            configManager.unload();
        }

        SlimefunRegistryFinalizeListener.clearTasks();
    }

    /**
     * Cleans up resources and shuts down the plugin.
     */
    @Override
    public void onDisable() {
        unloadInternal();

        bookmarkManager = null;
        integrationManager = null;
        commandManager = null;
        listenerManager = null;
        rtsBackpackManager = null;
        metrics = null;
        configManager = null;
        Debug.setPlugin(null);

        // Other fields
        minecraftVersion = null;
        javaVersion = 0;

        // Clear instance
        instance = null;
        getLogger().info("JustEnoughGuide disabled");
    }

    /**
     * Checks if debugging is enabled.
     *
     * @return true if debugging is enabled, false otherwise
     */
    public boolean isDebug() {
        return getConfigManager().isDebug();
    }

    /**
     * Checks the environment compatibility for the plugin.
     *
     * @return true if the environment is compatible, false otherwise
     */
    private boolean environmentCheck() {
        minecraftVersion = MinecraftVersion.current();
        javaVersion = NumberUtils.getJavaVersion();
        if (minecraftVersion == null) {
            getLogger().warning("Failed to get the Minecraft version!");
            return false;
        }

        if (minecraftVersion == MinecraftVersion.UNKNOWN) {
            getLogger().warning("Cannot recognize the current Minecraft version! (" + javaVersion + ")");
        } else if (!minecraftVersion.isAtLeast(LEAST_MC_VERSION)) {
            getLogger()
                .warning("Minecraft version too low (" + minecraftVersion.humanize() + "), please use Minecraft "
                    + RECOMMENDED_MC_VERSION.humanize() + " or above!");
        }

        if (javaVersion < LEAST_JAVA_VERSION) {
            getLogger().warning("Java version too low, please use Java " + RECOMMENDED_JAVA_VERSION + " or above!");
        }

        if (!Bukkit.getServer().getPluginManager().isPluginEnabled("GuizhanLibPlugin")) {
            getLogger().log(Level.SEVERE, "This plugin requires GuizhanLibPlugin to run!");
            getLogger().log(Level.SEVERE, "Download it from: https://50l.cc/gzlib");
            getLogger().log(Level.SEVERE, "When this error occurs, the author is not responsible for any subsequent errors");
            return false;
        }

        return true;
    }

    /**
     * Attempts to update the plugin if auto-update is enabled.
     */
    private void tryUpdate() {
        try {
            if (configManager.isAutoUpdate() && getDescription().getVersion().startsWith("Build")) {
                GuizhanUpdater.start(this, getFile(), author, repo, branch);
            }
        } catch (NoClassDefFoundError | NullPointerException | UnsupportedClassVersionError e) {
            getLogger().info("Auto-update failed: " + e.getMessage());
            Debug.trace(e);
        }
    }

    private void setupServerUUID() {
        File uuidFile = new File(getDataFolder(), "server-uuid");
        Path path = Path.of(uuidFile.getPath());
        if (uuidFile.exists()) {
            try {
                serverUUID = UUID.nameUUIDFromBytes(Files.readAllBytes(path));
            } catch (IOException e) {
                Debug.warn(e);
            }
        } else {
            serverUUID = UUID.randomUUID();
            try {
                getDataFolder().mkdirs();
                uuidFile.createNewFile();
                Files.write(path, UUIDUtils.toByteArray(serverUUID));
            } catch (IOException e) {
                Debug.warn(e);
            }
        }
    }

    private void loadLibraries() {
        LibraryManager libraryManager = new BukkitLibraryManager(this);
        libraryManager.addMavenCentral();

        if (getConfigManager().isPinyinSearch()) {
            try {
                getLogger().info("Loading Pinyin");
                Library pinyin = Library.builder()
                    .groupId("com{}github{}houbb")
                    .artifactId("pinyin")
                    .version("0.4.0")
                    .build();
                libraryManager.loadLibrary(pinyin);

                getLogger().info("Loading opencc4j");
                Library opencc4j = Library.builder()
                    .groupId("com{}github{}houbb")
                    .artifactId("opencc4j")
                    .version("1.14.0")
                    .build();
                libraryManager.loadLibrary(opencc4j);

                getLogger().info("Loading heaven");
                Library heaven = Library.builder()
                    .groupId("com{}github{}houbb")
                    .artifactId("heaven")
                    .version("0.13.0")
                    .build();
                libraryManager.loadLibrary(heaven);

                getLogger().info("Loading nlp-common");
                Library nlp = Library.builder()
                    .groupId("com{}github{}houbb")
                    .artifactId("nlp-common")
                    .version("0.0.5")
                    .build();
                libraryManager.loadLibrary(nlp);
                pinyinDownloaded = true;
            } catch (RuntimeException e) {
                Debug.severe("Failed to download dependency libraries! Pinyin search is unavailable!");
                Debug.severe(e);
                pinyinDownloaded = false;
            }
        }
    }
}

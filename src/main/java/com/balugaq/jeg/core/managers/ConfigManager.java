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

package com.balugaq.jeg.core.managers;

import com.balugaq.jeg.api.managers.AbstractManager;
import com.balugaq.jeg.api.objects.collection.Pair;
import com.balugaq.jeg.api.objects.enums.SearchMode;
import com.balugaq.jeg.implementation.JustEnoughGuide;
import com.balugaq.jeg.utils.Debug;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import org.jspecify.annotations.NullMarked;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * This class is responsible for managing the configuration of the plugin.
 *
 * @author balugaq
 * @since 1.0
 */
@SuppressWarnings({"ConstantValue", "unused"})
@NullMarked
public class ConfigManager extends AbstractManager {
    private final boolean AUTO_UPDATE;
    private final boolean DEBUG;
    private final boolean RECIPE_COMPLETE;
    private final boolean PINYIN_SEARCH;
    private final boolean BOOKMARK;
    private final boolean RTS_SEARCH;
    private final boolean BEGINNER_OPTION;
    private final boolean DISABLE_BUNDLE_INTERACTION;
    private final String SURVIVAL_GUIDE_TITLE;
    private final String CHEAT_GUIDE_TITLE;
    private final String SETTINGS_GUIDE_TITLE;
    private final String CREDITS_GUIDE_TITLE;
    private final List<String> SHARED_CHARS;
    private final List<String> BLACKLIST;
    private final List<String> MAIN_FORMAT;
    private final List<String> NESTED_GROUP_FORMAT;
    private final List<String> SUB_GROUP_FORMAT;
    private final List<String> RECIPE_FORMAT;
    private final List<String> HELPER_FORMAT;
    private final List<String> RECIPE_VANILLA_FORMAT;
    private final List<String> RECIPE_DISPLAY_FORMAT;
    private final List<String> SETTINGS_FORMAT;
    private final List<String> CONTRIBUTORS_FORMAT;
    private final List<String> KEYBINDS_FORMAT;
    private final List<String> KEYBIND_FORMAT;
    private final List<String> ACTION_SELECT_FORMAT;
    private final Map<String, String> LOCAL_TRANSLATE;
    private final List<String> BANLIST;
    private final List<String> NO_REPLACEMENT_CARD_COMPANION_ITEM_IDS;
    private final List<String> NO_REPLACEMENT_CARD_COMPANION_ADDONS;
    private final List<String> NO_AUTO_ADD_RECIPE_COMPLETE_BLOCKS;
    private final List<String> NO_AUTO_ADD_RECIPE_COMPLETE_ADDONS;
    private final JavaPlugin plugin;
    private final boolean EMC_VALUE_DISPLAY;
    private final boolean FinalTech_VALUE_DISPLAY;
    private final boolean FinalTECH_VALUE_DISPLAY;
    private final boolean ITEM_SHAREABLE;
    private final boolean CER_PATCH;
    private final boolean ALLOW_ACTION_REDIRECT;
    private final boolean LOGITECH_MACHINE_STACKABLE_DISPLAY;
    private final boolean SLIMEFUN_ID_DISPLAY;
    private final boolean ADAPT_REPLACEMENT_CARDS;
    private final boolean AUTO_ADD_RECIPE_COMPLETE_BUTTON;
    private final boolean CLICK_PRINT_WARNING;
    private final int CONFIG_VERSION;
    private final int MAX_RECIPE_COMPLETION_TIMES;
    private final boolean RECIPE_COMPLETE_RATE_LIMIT;
    private final long RECIPE_COMPLETE_RATE_LIMIT_INTERVAL_MS;
    private final int RECIPE_COMPLETE_RATE_LIMIT_MAX_PER_MINUTE;
    private final String LANGUAGE;

    public ConfigManager(JavaPlugin plugin) {
        this.plugin = plugin;
        setupDefaultConfig();
        FileConfiguration cfg = plugin.getConfig();

        this.AUTO_UPDATE = cfg.getBoolean("auto-update", false);
        this.DEBUG = cfg.getBoolean("debug", false);
        this.RECIPE_COMPLETE = cfg.getBoolean("guide.recipe-complete", true);
        this.PINYIN_SEARCH = cfg.getBoolean("improvements.pinyin-search", true);
        this.LANGUAGE = cfg.getString("language", "zh_CN");
        this.BOOKMARK = cfg.getBoolean("improvements.bookmark", true);
        this.SURVIVAL_GUIDE_TITLE = cfg
            .getString("guide.survival-guide-title", "&2&lSlimefun 指南 (生存模式)         &e&l爱来自 JustEnoughGuide");
        this.CHEAT_GUIDE_TITLE = cfg
            .getString("guide.cheat-guide-title", "&c&lSlimefun 指南 (作弊模式)         &e&l爱来自 JustEnoughGuide");
        this.SETTINGS_GUIDE_TITLE = cfg.getString("guide.settings-guide-title", "设置 & 详情");
        this.CREDITS_GUIDE_TITLE = cfg.getString("guide.credits-guide-title", "Slimefun4 贡献者");
        this.RTS_SEARCH = cfg.getBoolean("improvements.rts-search", true);

        this.BEGINNER_OPTION = cfg.getBoolean("improvements.beginner-option", true);
        this.DISABLE_BUNDLE_INTERACTION = cfg.getBoolean("disable-bundle-interaction", true);

        List<String> rawBlacklist = cfg.getStringList("blacklist");
        if (rawBlacklist == null || rawBlacklist.isEmpty()) {
            this.BLACKLIST = new ArrayList<>();
            this.BLACKLIST.add("快捷");
        } else {
            this.BLACKLIST = rawBlacklist;
        }

        List<String> rawSharedChars = cfg.getStringList("shared-chars");
        if (rawSharedChars == null || rawSharedChars.isEmpty()) {
            this.SHARED_CHARS = new ArrayList<>();
        } else {
            this.SHARED_CHARS = rawSharedChars;
        }

        List<String> rawMainFormat = cfg.getStringList("custom-format.main");
        if (rawMainFormat == null || rawMainFormat.isEmpty()) {
            this.MAIN_FORMAT = new ArrayList<>();
            this.MAIN_FORMAT.add("BTBBBBRSB");
            this.MAIN_FORMAT.add("GGGGGGGGG");
            this.MAIN_FORMAT.add("GGGGGGGGG");
            this.MAIN_FORMAT.add("GGGGGGGGG");
            this.MAIN_FORMAT.add("GGGGGGGGG");
            this.MAIN_FORMAT.add("BPBBCBBNB");
        } else {
            this.MAIN_FORMAT = rawMainFormat;
        }

        List<String> rawNestedGroupFormat = cfg.getStringList("custom-format.nested-group");
        if (rawNestedGroupFormat == null || rawNestedGroupFormat.isEmpty()) {
            this.NESTED_GROUP_FORMAT = new ArrayList<>();
            this.NESTED_GROUP_FORMAT.add("BbBBBBRSB");
            this.NESTED_GROUP_FORMAT.add("GGGGGGGGG");
            this.NESTED_GROUP_FORMAT.add("GGGGGGGGG");
            this.NESTED_GROUP_FORMAT.add("GGGGGGGGG");
            this.NESTED_GROUP_FORMAT.add("GGGGGGGGG");
            this.NESTED_GROUP_FORMAT.add("BPBBCBBNB");
        } else {
            this.NESTED_GROUP_FORMAT = rawNestedGroupFormat;
        }

        List<String> rawSubGroupFormat = cfg.getStringList("custom-format.sub-group");
        if (rawSubGroupFormat == null || rawSubGroupFormat.isEmpty()) {
            this.SUB_GROUP_FORMAT = new ArrayList<>();
            this.SUB_GROUP_FORMAT.add("BbBBBBRSB");
            this.SUB_GROUP_FORMAT.add("iiiiiiiii");
            this.SUB_GROUP_FORMAT.add("iiiiiiiii");
            this.SUB_GROUP_FORMAT.add("iiiiiiiii");
            this.SUB_GROUP_FORMAT.add("iiiiiiiii");
            this.SUB_GROUP_FORMAT.add("BPBcCBBNB");
        } else {
            this.SUB_GROUP_FORMAT = rawSubGroupFormat;
        }

        List<String> rawRecipeFormat = cfg.getStringList("custom-format.recipe");
        if (rawRecipeFormat == null || rawRecipeFormat.isEmpty()) {
            this.RECIPE_FORMAT = new ArrayList<>();
            this.RECIPE_FORMAT.add("b  rrr  w");
            this.RECIPE_FORMAT.add(" t rrr i ");
            this.RECIPE_FORMAT.add("m  rrr  E");
        } else {
            List<String> old = new ArrayList<>();
            old.add("b  rrr  w");
            old.add(" t rrr i ");
            old.add("   rrr  E");
            List<String> n = new ArrayList<>();
            n.add("b  rrr  w");
            n.add(" t rrr i ");
            n.add("m  rrr  E");
            if (rawRecipeFormat.equals(old)) {
                cfg.set("custom-format.recipe", n);
                this.RECIPE_FORMAT = n;
            } else {
                this.RECIPE_FORMAT = rawRecipeFormat;
            }
        }

        List<String> rawHelperFormat = cfg.getStringList("custom-format.helper");
        if (rawHelperFormat == null || rawHelperFormat.isEmpty()) {
            this.HELPER_FORMAT = new ArrayList<>();
            this.HELPER_FORMAT.add("BbBBBBRSB");
            this.HELPER_FORMAT.add("B   A   B");
            this.HELPER_FORMAT.add("BhhhhhhhB");
            this.HELPER_FORMAT.add("BhhhhhhhB");
            this.HELPER_FORMAT.add("BhhhhhhhB");
            this.HELPER_FORMAT.add("BPBBCBBNB");
        } else {
            this.HELPER_FORMAT = rawHelperFormat;
        }

        List<String> rawRecipeVanillaFormat = cfg.getStringList("custom-format.recipe-vanilla");
        if (rawRecipeVanillaFormat == null || rawRecipeVanillaFormat.isEmpty()) {
            this.RECIPE_VANILLA_FORMAT = new ArrayList<>();
            this.RECIPE_VANILLA_FORMAT.add("b  rrr  w");
            this.RECIPE_VANILLA_FORMAT.add(" t rrr i ");
            this.RECIPE_VANILLA_FORMAT.add("   rrr   ");
            this.RECIPE_VANILLA_FORMAT.add("BPBBBBBNB");
        } else {
            this.RECIPE_VANILLA_FORMAT = rawRecipeVanillaFormat;
        }

        List<String> rawRecipeDisplayFormat = cfg.getStringList("custom-format.recipe-display");
        if (rawRecipeDisplayFormat == null || rawRecipeDisplayFormat.isEmpty()) {
            this.RECIPE_DISPLAY_FORMAT = new ArrayList<>();
            this.RECIPE_DISPLAY_FORMAT.add("b  rrr  w");
            this.RECIPE_DISPLAY_FORMAT.add(" t rrr i ");
            this.RECIPE_DISPLAY_FORMAT.add("m  rrr  E");
            this.RECIPE_DISPLAY_FORMAT.add("BPBBBBBNB");
            this.RECIPE_DISPLAY_FORMAT.add("ddddddddd");
            this.RECIPE_DISPLAY_FORMAT.add("ddddddddd");
        } else {
            List<String> old = new ArrayList<>();
            old.add("b  rrr  w");
            old.add(" t rrr i ");
            old.add("   rrr  E");
            old.add("BPBBBBBNB");
            old.add("ddddddddd");
            old.add("ddddddddd");
            List<String> n = new ArrayList<>();
            n.add("b  rrr  w");
            n.add(" t rrr i ");
            n.add("m  rrr  E");
            n.add("BPBBBBBNB");
            n.add("ddddddddd");
            n.add("ddddddddd");
            if (rawRecipeDisplayFormat.equals(old)) {
                cfg.set("custom-format.recipe-display", n);
                this.RECIPE_DISPLAY_FORMAT = n;
            } else {
                this.RECIPE_DISPLAY_FORMAT = rawRecipeDisplayFormat;
            }
        }

        List<String> rawSettingsFormat = cfg.getStringList("custom-format.settings");
        if (rawSettingsFormat == null || rawSettingsFormat.isEmpty()) {
            this.SETTINGS_FORMAT = new ArrayList<>();
            this.SETTINGS_FORMAT.add("bBsBvBuBW");
            this.SETTINGS_FORMAT.add("BBBBBBBBB");
            this.SETTINGS_FORMAT.add("BoooooooB");
            this.SETTINGS_FORMAT.add("BoooooooB");
            this.SETTINGS_FORMAT.add("BPBBBBBNB");
            this.SETTINGS_FORMAT.add("BBlBBBUBB");
        } else {
            this.SETTINGS_FORMAT = rawSettingsFormat;
        }

        List<String> rawContributorsFormat = cfg.getStringList("custom-format.contributors");
        if (rawContributorsFormat == null || rawContributorsFormat.isEmpty()) {
            this.CONTRIBUTORS_FORMAT = new ArrayList<>();
            this.CONTRIBUTORS_FORMAT.add("BbBBBBBBB");
            this.CONTRIBUTORS_FORMAT.add("ppppppppp");
            this.CONTRIBUTORS_FORMAT.add("ppppppppp");
            this.CONTRIBUTORS_FORMAT.add("ppppppppp");
            this.CONTRIBUTORS_FORMAT.add("ppppppppp");
            this.CONTRIBUTORS_FORMAT.add("BPBBBBBNB");
        } else {
            this.CONTRIBUTORS_FORMAT = rawContributorsFormat;
        }

        List<String> rawKeybindsFormat = cfg.getStringList("custom-format.keybinds");
        if (rawKeybindsFormat == null || rawKeybindsFormat.isEmpty()) {
            this.KEYBINDS_FORMAT = new ArrayList<>();
            this.KEYBINDS_FORMAT.add("BBBBBBBBB");
            this.KEYBINDS_FORMAT.add("BiiiiiiiB");
            this.KEYBINDS_FORMAT.add("BiiiiiiiB");
            this.KEYBINDS_FORMAT.add("BiiiiiiiB");
            this.KEYBINDS_FORMAT.add("BiiiiiiiB");
            this.KEYBINDS_FORMAT.add("BPBBBBBNB");
        } else {
            this.KEYBINDS_FORMAT = rawKeybindsFormat;
        }

        List<String> rawKeybindFormat = cfg.getStringList("custom-format.keybind");
        if (rawKeybindFormat == null || rawKeybindFormat.isEmpty()) {
            this.KEYBIND_FORMAT = new ArrayList<>();
            this.KEYBIND_FORMAT.add("BbBBBBBBB");
            this.KEYBIND_FORMAT.add("BxyzBxyzB");
            this.KEYBIND_FORMAT.add("BxyzBxyzB");
            this.KEYBIND_FORMAT.add("BxyzBxyzB");
            this.KEYBIND_FORMAT.add("BxyzBxyzB");
            this.KEYBIND_FORMAT.add("BPBBBBBNB");
        } else {
            this.KEYBIND_FORMAT = rawKeybindFormat;
        }

        List<String> rawActionSelectFormat = cfg.getStringList("custom-format.action-select");
        if (rawActionSelectFormat == null || rawActionSelectFormat.isEmpty()) {
            this.ACTION_SELECT_FORMAT = new ArrayList<>();
            this.ACTION_SELECT_FORMAT.add("iiiiiiiii");
            this.ACTION_SELECT_FORMAT.add("iiiiiiiii");
            this.ACTION_SELECT_FORMAT.add("BPBBBBBNB");
        } else {
            this.ACTION_SELECT_FORMAT = rawActionSelectFormat;
        }

        this.LOCAL_TRANSLATE = new HashMap<>();
        ConfigurationSection c = cfg.getConfigurationSection("local-translate");
        if (c != null) {
            for (String k : c.getKeys(false)) {
                String s = c.getString(k);
                if (s != null) {
                    this.LOCAL_TRANSLATE.put(k, s);
                }
            }
        }

        this.BANLIST = cfg.getStringList("banlist");
        this.EMC_VALUE_DISPLAY = cfg.getBoolean("improvements.emc-display-option", true);
        this.FinalTech_VALUE_DISPLAY = cfg.getBoolean("improvements.finaltech-emc-display-option", true);
        this.FinalTECH_VALUE_DISPLAY = cfg.getBoolean("improvements.finalTECH-emc-display-option", true);
        this.ITEM_SHAREABLE = cfg.getBoolean("improvements.item-shareable", true);
        this.CER_PATCH = cfg.getBoolean("improvements.cer-patch", true);
        this.ALLOW_ACTION_REDIRECT = cfg.getBoolean("improvements.allow-action-redirect", true);
        this.LOGITECH_MACHINE_STACKABLE_DISPLAY = cfg.getBoolean("improvements.logitech-machine-stackable-display", true);
        this.SLIMEFUN_ID_DISPLAY = cfg.getBoolean("improvements.slimefun-id-display", true);
        this.ADAPT_REPLACEMENT_CARDS = cfg.getBoolean("adapt-replacement-cards", true);
        this.AUTO_ADD_RECIPE_COMPLETE_BUTTON = cfg.getBoolean("auto-add-recipe-complete-button", true);
        this.NO_REPLACEMENT_CARD_COMPANION_ITEM_IDS = cfg.getStringList("no-replacement-card-companion-item-ids");
        this.NO_REPLACEMENT_CARD_COMPANION_ADDONS = cfg.getStringList("no-replacement-card-companion-addons");
        this.NO_AUTO_ADD_RECIPE_COMPLETE_BLOCKS = cfg.getStringList("no-replacement-card-companion-blocks");
        this.NO_AUTO_ADD_RECIPE_COMPLETE_ADDONS = cfg.getStringList("no-replacement-card-companion-addons");
        this.CLICK_PRINT_WARNING = cfg.getBoolean("click-print-warning", true);
        this.CONFIG_VERSION = cfg.getInt("data.config-version", 0);
        this.MAX_RECIPE_COMPLETION_TIMES = cfg.getInt("max-recipe-completion-times", 3456);
        this.RECIPE_COMPLETE_RATE_LIMIT = cfg.getBoolean("recipe-complete-rate-limit.enabled", true);
        this.RECIPE_COMPLETE_RATE_LIMIT_INTERVAL_MS = cfg.getLong("recipe-complete-rate-limit.interval-ms", 500);
        this.RECIPE_COMPLETE_RATE_LIMIT_MAX_PER_MINUTE = cfg.getInt("recipe-complete-rate-limit.max-per-minute", 30);

        configUpdate();
    }

    private File getConfigFile() {
        return new File(plugin.getDataFolder(), "config.yml");
    }

    private void setupDefaultConfig() {
        // config.yml
        final InputStream inputStream = plugin.getResource("config.yml");
        final File existingFile = getConfigFile();

        if (inputStream == null) {
            return;
        }

        final Reader reader = new InputStreamReader(inputStream);
        final FileConfiguration resourceConfig = YamlConfiguration.loadConfiguration(reader);
        final FileConfiguration existingConfig = YamlConfiguration.loadConfiguration(existingFile);

        for (String key : resourceConfig.getKeys(false)) {
            checkKey(existingConfig, resourceConfig, key);
        }

        try {
            existingConfig.save(existingFile);
        } catch (IOException e) {
            Debug.trace(e);
        }
    }

    private void checkKey(FileConfiguration existingConfig, FileConfiguration resourceConfig, String key) {
        final Object currentValue = existingConfig.get(key);
        final Object newValue = resourceConfig.get(key);
        if (newValue instanceof ConfigurationSection section) {
            for (String sectionKey : section.getKeys(false)) {
                checkKey(existingConfig, resourceConfig, key + "." + sectionKey);
            }
        } else if (currentValue == null) {
            existingConfig.set(key, newValue);
        }
    }

    private void configUpdate() {
        if (getConfigVersion() <= 20260714) {
            if (getRecipeFormat().equals(List.of(
                "b  rrr  w",
                " t rrr i ",
                "m  rrr  E"
            ))) {
                getRecipeFormat().clear();
                getRecipeFormat().addAll(List.of(
                    "bK rrr  w",
                    " t rrr i ",
                    "m  rrr  E"
                ));
            }

            if (getRecipeDisplayFormat().equals(List.of(
                "b  rrr  w",
                " t rrr i ",
                "m  rrr  E",
                "BPBBBBBNB",
                "ddddddddd",
                "ddddddddd"
            ))) {
                getRecipeDisplayFormat().clear();
                getRecipeDisplayFormat().addAll(List.of(
                    "bK rrr  w",
                    " t rrr i ",
                    "m  rrr  E",
                    "BPBBBBBNB",
                    "ddddddddd",
                    "ddddddddd"
                ));
            }
        }
    }

    public boolean isAutoUpdate() {
        return AUTO_UPDATE;
    }

    public boolean isDebug() {
        return DEBUG;
    }

    public boolean isPinyinSearch() {
        return (JustEnoughGuide.getInstance().getPinyinDownloaded() != null && JustEnoughGuide.getInstance().getPinyinDownloaded())
            || PINYIN_SEARCH;
    }

    public String getLanguage() {
        return LANGUAGE;
    }

    /**
     * 按配置语言推导的默认搜索模式（Issue #125）：
     * 语言含 zh/jp/ko 时为 CJK，否则为拉丁语种搜索。
     */
    public SearchMode getDefaultSearchMode() {
        return SearchMode.fromLanguage(LANGUAGE);
    }

    /** 配置语言是否支持拼音搜索（仅中文）。 */
    public boolean languageSupportsPinyin() {
        return JustEnoughGuide.getInstance().getPinyinDownloaded() != null && JustEnoughGuide.getInstance().getPinyinDownloaded()
            && SearchMode.languageSupportsPinyin(LANGUAGE);
    }

    public boolean isBookmark() {
        return BOOKMARK;
    }

    public boolean isBeginnerOption() {
        return BEGINNER_OPTION;
    }

    public String getSurvivalGuideTitle() {
        return SURVIVAL_GUIDE_TITLE;
    }

    public String getCheatGuideTitle() {
        return CHEAT_GUIDE_TITLE;
    }

    public String getSettingsGuideTitle() {
        return SETTINGS_GUIDE_TITLE;
    }

    public String getCreditsGuideTitle() {
        return CREDITS_GUIDE_TITLE;
    }

    public boolean isRTSSearch() {
        return RTS_SEARCH;
    }

    public List<String> getSharedChars() {
        return SHARED_CHARS;
    }

    public List<String> getBlacklist() {
        return BLACKLIST;
    }

    public List<String> getMainFormat() {
        return MAIN_FORMAT;
    }

    public List<String> getNestedGroupFormat() {
        return NESTED_GROUP_FORMAT;
    }

    public List<String> getSubGroupFormat() {
        return SUB_GROUP_FORMAT;
    }

    public List<String> getRecipeFormat() {
        return RECIPE_FORMAT;
    }

    public List<String> getHelperFormat() {
        return HELPER_FORMAT;
    }

    public List<String> getRecipeVanillaFormat() {
        return RECIPE_VANILLA_FORMAT;
    }

    public List<String> getRecipeDisplayFormat() {
        return RECIPE_DISPLAY_FORMAT;
    }

    public List<String> getSettingsFormat() {
        return SETTINGS_FORMAT;
    }

    public List<String> getContributorsFormat() {
        return CONTRIBUTORS_FORMAT;
    }

    public List<String> getKeybindsFormat() {
        return KEYBINDS_FORMAT;
    }

    public List<String> getKeybindFormat() {
        return KEYBIND_FORMAT;
    }

    public List<String> getActionSelectFormat() {
        return ACTION_SELECT_FORMAT;
    }

    public Map<String, String> getLocalTranslate() {
        return LOCAL_TRANSLATE;
    }

    public List<String> getBanlist() {
        return BANLIST;
    }

    public boolean isRecipeComplete() {
        return RECIPE_COMPLETE;
    }

    public boolean isEMCValueDisplay() {
        return EMC_VALUE_DISPLAY;
    }

    public boolean isFinalTechValueDisplay() {
        return FinalTech_VALUE_DISPLAY;
    }

    public boolean isFinalTECHValueDisplay() {
        return FinalTECH_VALUE_DISPLAY;
    }

    public boolean isItemShareable() {
        return ITEM_SHAREABLE;
    }

    public boolean isDisabledBundleInteraction() {
        return DISABLE_BUNDLE_INTERACTION;
    }

    public boolean isCerPatch() {
        return CER_PATCH;
    }

    public boolean isAllowActionRedirect() {
        return ALLOW_ACTION_REDIRECT;
    }

    public boolean isLogitechMachineStackableDisplay() {
        return LOGITECH_MACHINE_STACKABLE_DISPLAY;
    }

    public void processSharedChars(Set<Map.Entry<String, List<String>>> data) {
        for (Pair<String, String> p : data.stream().map(e -> new Pair<>(e.getKey(), e.getValue().getFirst())).toList()) {
            if (p.first().length() != p.second().length()) {
                continue;
            }

            for (int i = 0; i < p.first().length(); i++) {
                this.SHARED_CHARS.add("" + p.first.charAt(i) + p.second.charAt(i));
            }
        }
    }

    public boolean isSlimefunIdDisplay() {
        return SLIMEFUN_ID_DISPLAY;
    }

    public boolean isAdaptReplacementCards() {
        return ADAPT_REPLACEMENT_CARDS;
    }

    public boolean isAutoAddRecipeCompleteButton() {
        return AUTO_ADD_RECIPE_COMPLETE_BUTTON;
    }

    public List<String> getNoReplacementCardCompanionItemIds() {
        return NO_REPLACEMENT_CARD_COMPANION_ITEM_IDS;
    }

    public List<String> getNoReplacementCardCompanionAddons() {
        return NO_REPLACEMENT_CARD_COMPANION_ADDONS;
    }

    public List<String> getNoAutoAddRecipeCompleteBlocks() {
        return NO_AUTO_ADD_RECIPE_COMPLETE_BLOCKS;
    }

    public List<String> getNoAutoAddRecipeCompleteAddons() {
        return NO_AUTO_ADD_RECIPE_COMPLETE_ADDONS;
    }

    public int getConfigVersion() {
        return CONFIG_VERSION;
    }

    public boolean isClickPrintWarning() {
        return CLICK_PRINT_WARNING;
    }

    public int getMaxRecipeCompletionTimes() {
        return MAX_RECIPE_COMPLETION_TIMES;
    }

    public boolean isRecipeCompleteRateLimit() {
        return RECIPE_COMPLETE_RATE_LIMIT;
    }

    public long getRecipeCompleteRateLimitIntervalMs() {
        return RECIPE_COMPLETE_RATE_LIMIT_INTERVAL_MS;
    }

    public int getRecipeCompleteRateLimitMaxPerMinute() {
        return RECIPE_COMPLETE_RATE_LIMIT_MAX_PER_MINUTE;
    }
}

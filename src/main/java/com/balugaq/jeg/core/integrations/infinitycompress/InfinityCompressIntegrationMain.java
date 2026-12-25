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

package com.balugaq.jeg.core.integrations.infinitycompress;

import com.balugaq.jeg.api.recipe_complete.RecipeCompletableRegistry;
import com.balugaq.jeg.core.integrations.Integration;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItem;
import org.jspecify.annotations.NullMarked;

import java.util.ArrayList;
import java.util.List;

/**
 * @author balugaq
 * @since 1.9
 */
@NullMarked
public class InfinityCompressIntegrationMain implements Integration {
    public static final int[] INFINITY_FORGE_INPUT_SLOTS = new int[]{
        0, 1, 2, 3, 4, 5,
        9, 10, 11, 12, 13, 14,
        18, 19, 20, 21, 22, 23,
        27, 28, 29, 30, 31, 32,
        36, 37, 38, 39, 40, 41,
        45, 46, 47, 48, 49, 50
    };
    public static final int[] AUTO_INPUT_SLOTS = new int[]{
        19, 20, 21,
        28, 29, 30,
        37, 38, 39
    };
    public static final List<SlimefunItem> handledSlimefunItems = new ArrayList<>();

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
        return "InfinityCompress";
    }

    @Override
    public void onEnable() {
        rrc("INFINITYCOMPRESS_AUTOCRAFTER", INFINITY_FORGE_INPUT_SLOTS, false);
        rrc("INFINITYCOMPRESS_NEW_INF_FORGE", INFINITY_FORGE_INPUT_SLOTS, false);
        rrc("INFCP_AUTO_METAL_FORGE", AUTO_INPUT_SLOTS, false);
        rrc("INFCP_AUTO_MILL", AUTO_INPUT_SLOTS, false);
        rrc("INFCP_AUTO_SMELTRY", AUTO_INPUT_SLOTS, false);
        rrc("INFCP_FN_AUTO_ASSEMBLING_STATION", AUTO_INPUT_SLOTS, false);
        rrc("INFCP_FN_AUTO_SCRAP_RECYCLER", AUTO_INPUT_SLOTS, false);
        rrc("INFCP_FN_AUTO_GEM_ALTAR", AUTO_INPUT_SLOTS, false);
        rrc("INFCP_FN_AUTO_MAGIC_ALTAR", AUTO_INPUT_SLOTS, false);
        rrc("INFCP_FN_AUTO_STICK_ALTAR", AUTO_INPUT_SLOTS, false);
    }

    @Override
    public void onDisable() {
        for (SlimefunItem slimefunItem : handledSlimefunItems) {
            RecipeCompletableRegistry.unregisterRecipeCompletable(slimefunItem);
        }
        handledSlimefunItems.clear();
    }
}

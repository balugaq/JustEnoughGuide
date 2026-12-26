/*
 * Copyright (c) 2026 balugaq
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

package com.balugaq.jeg.api.recipe_complete.inject;

import com.balugaq.jeg.api.recipe_complete.RecipeCompleteSession;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItem;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NullMarked;

/**
 * @author balugaq
 * @since 2.2
 */
@NullMarked
public interface RecipeCompletableInjector {
    SlimefunItem getSlimefunItem();

    /**
     * @return true if call origin recipe completion logic, otherwise false
     */
    boolean inject(RecipeCompleteSession session, @Nullable SlimefunItem toCraft, int scheduleCraftTimes);
}

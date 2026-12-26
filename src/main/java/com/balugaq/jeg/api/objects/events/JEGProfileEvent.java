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

package com.balugaq.jeg.api.objects.events;

import com.balugaq.jeg.core.profiler.TimedSample;
import org.bukkit.command.CommandSender;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;

import java.util.Map;
import java.util.Queue;

/**
 * @author balugaq
 * @since 2.2
 */
@NullMarked
public class JEGProfileEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();

    final Queue<TimedSample> samples;
    final Map<CommandSender, Boolean> waiting;

    public JEGProfileEvent(Queue<TimedSample> samples, Map<CommandSender, Boolean> waiting) {
        super(true);
        this.samples = samples;
        this.waiting = waiting;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}

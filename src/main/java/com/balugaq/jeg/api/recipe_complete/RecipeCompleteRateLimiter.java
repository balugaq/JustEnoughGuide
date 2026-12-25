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

package com.balugaq.jeg.api.recipe_complete;

import com.balugaq.jeg.core.managers.ConfigManager;
import com.balugaq.jeg.implementation.JustEnoughGuide;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 限制玩家开启配方补全 session 的频率，防止大量点击补全卡服。
 *
 * @author balugaq
 * @since 2.3.1
 */
@NullMarked
public class RecipeCompleteRateLimiter {
    private static final long WINDOW_MS = 60_000;
    private static final Map<UUID, Long> LAST_CLICK = new ConcurrentHashMap<>();
    private static final Map<UUID, Deque<Long>> WINDOW_CLICKS = new ConcurrentHashMap<>();

    private RecipeCompleteRateLimiter() {
    }

    public static void shutdown() {
        LAST_CLICK.clear();
        WINDOW_CLICKS.clear();
    }

    /**
     * @return true 表示本次开启放行；false 表示被限流（不记录本次点击）
     */
    public static boolean tryAcquire(Player player) {
        ConfigManager cfg = JustEnoughGuide.getConfigManager();
        if (!cfg.isRecipeCompleteRateLimit()) {
            return true;
        }

        UUID uuid = player.getUniqueId();
        long now = System.currentTimeMillis();
        long interval = Math.max(0, cfg.getRecipeCompleteRateLimitIntervalMs());
        int maxPerMinute = Math.max(0, cfg.getRecipeCompleteRateLimitMaxPerMinute());

        Long last = LAST_CLICK.get(uuid);
        if (last != null && interval > 0 && now - last < interval) {
            return false;
        }

        if (maxPerMinute > 0) {
            Deque<Long> clicks = WINDOW_CLICKS.computeIfAbsent(uuid, k -> new ArrayDeque<>());
            synchronized (clicks) {
                while (!clicks.isEmpty() && now - clicks.peekFirst() >= WINDOW_MS) {
                    clicks.pollFirst();
                }

                if (clicks.size() >= maxPerMinute) {
                    return false;
                }

                clicks.addLast(now);
            }
        }

        LAST_CLICK.put(uuid, now);
        return true;
    }

    public static void cleanup(UUID uuid) {
        LAST_CLICK.remove(uuid);
        WINDOW_CLICKS.remove(uuid);
    }
}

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

package com.balugaq.jeg.core.profiler;

import io.github.thebusybiscuit.slimefun4.api.SlimefunAddon;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItem;
import it.unimi.dsi.fastutil.longs.LongList;

import java.util.Map;
import java.util.PriorityQueue;

/**
 * 统计结果快照。
 *
 * @param itemStats       机器 -> 原始样本
 * @param addonStats      附属 -> 原始样本
 * @param chunkStats      区块键 -> 原始样本
 * @param roundTotalNanos 本轮总耗时（纳秒）
 * @param period          Ticker 运行周期（tick 数）
 * @param frozen          快照时是否处于 tick freeze
 * @author balugaq
 * @since 2.2
 */
public record TimingsSnapshot(
    Map<SlimefunItem, LongList> itemStats,
    Map<SlimefunAddon, LongList> addonStats,
    Map<ChunkKey, LongList> chunkStats,
    PriorityQueue<TimedSample> topBlock,
    long roundTotalNanos,
    int period,
    boolean frozen) {

    public int totalBlocks() {
        return itemStats().values().stream().mapToInt(LongList::size).sum();
    }
}

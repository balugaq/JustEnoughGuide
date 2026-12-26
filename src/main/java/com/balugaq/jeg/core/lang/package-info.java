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

/**
 * 多语言支持：{@code resources/lang/<语言>.yml} + {@link com.balugaq.jeg.core.lang.Lang} 静态门面。
 * <p>
 * 语言由 {@code config.yml} 的 {@code language} 键选择（运行时全局只有一种语言）；
 * 解析核心在 {@link com.balugaq.jeg.core.lang.LangRegistry}（可无服务器单测）。
 */
package com.balugaq.jeg.core.lang;

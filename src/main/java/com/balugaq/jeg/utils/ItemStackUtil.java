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

package com.balugaq.jeg.utils;

import com.balugaq.jeg.implementation.JustEnoughGuide;
import com.balugaq.jeg.utils.compatibility.Converter;
import io.github.projectunified.uniitem.all.AllItemProvider;
import io.github.projectunified.uniitem.api.ItemKey;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItem;
import io.github.thebusybiscuit.slimefun4.libraries.dough.common.ChatColors;
import io.github.thebusybiscuit.slimefun4.libraries.dough.skins.PlayerHead;
import io.github.thebusybiscuit.slimefun4.libraries.dough.skins.PlayerSkin;
import io.github.thebusybiscuit.slimefun4.utils.compatibility.VersionedEnchantment;
import lombok.experimental.UtilityClass;
import net.Zrips.CMILib.Colors.CMIChatColor;
import net.guizhanss.slimefuntranslation.api.SlimefunTranslationAPI;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.FireworkEffectMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Range;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.NullMarked;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * This class provides utility methods for working with ItemStacks.
 *
 * @author balugaq
 * @since 1.1
 */
@SuppressWarnings("ConstantValue")
@UtilityClass
@NullMarked
public final class ItemStackUtil {
    @Unmodifiable
    private static final ItemStack AIR = new ItemStack(Material.AIR);
    @Unmodifiable
    private static final ItemStack BARRIER = new ItemStack(Material.BARRIER);

    private static final Map<String, String> materialMappings = Map.of(
        "GRASS", "SHORT_GRASS",
        "SHORT_GRASS", "GRASS",
        "SCUTE", "TURTLE_SCUTE",
        "TURTLE_SCUTE", "SCUTE",
        "CHAIN", "IRON_CHAIN",
        "IRON_CHAIN", "CHAIN"
    );

    public static ItemStack air() {
        return AIR.clone();
    }

    public static ItemStack barrier() {
        return BARRIER.clone();
    }

    /**
     * This method is used to convert an {@code MyItemStack extends ItemStack} to a pure {@code ItemStack}.
     *
     * @param item The MyItemStack to be converted.
     * @return A pure ItemStack.
     */
    public static ItemStack getCleanItem(@Nullable ItemStack item) {
        if (item == null) return air();

        ItemStack cleanItem = new ItemStack(item.getType());
        cleanItem.setAmount(item.getAmount());
        if (item.hasItemMeta()) {
            cleanItem.setItemMeta(item.getItemMeta());
        }

        return cleanItem;
    }

    public static ItemStack getAsQuantity(@Nullable ItemStack itemStack, int amount) {
        if (itemStack == null) return air();

        ItemStack clone = itemStack.clone();
        clone.setAmount(amount);
        return clone;
    }

    /**
     * @author lijinhong11
     * @author balugaq
     */
    @Nullable
    public static ItemStack readItem(char c, @Nullable ConfigurationSection section) {
        if (section == null) {
            return null;
        }

        String type = section.getString("material_type", "mc");
        if (!type.equalsIgnoreCase("none") && !section.contains("material")) {
            Debug.severe("Icon definition " + c + " is missing the material field");
            return null;
        }

        String material = section.getString("material", "");
        List<String> lore;
        List<String> rawLore = section.getStringList("lore");
        if (JustEnoughGuide.getIntegrationManager().isEnabledCMILib()) {
            lore = CMIChatColor.translate(rawLore);
        } else {
            lore = new ArrayList<>();
            for (String loreLine : rawLore) {
                lore.add(ChatColors.color(loreLine));
            }
        }
        String name;
        String rawName = section.getString("name", "");
        if (JustEnoughGuide.getIntegrationManager().isEnabledCMILib()) {
            name = CMIChatColor.translate(rawName);
        } else {
            name = ChatColors.color(rawName);
        }
        boolean glow = section.getBoolean("glow", false);
        boolean hasEnchantment = section.contains("enchantments") && section.isList("enchantments");
        int modelId = section.getInt("modelId");
        int amount = section.getInt("amount", 1);
        if (material.contains("|")) {
            String[] split = material.split("\\|");
            for (String mat : split) {
                ItemStack item =
                    readItem(c, section, type, mat.trim(), name, lore, glow, hasEnchantment, modelId, amount, true);
                if (item != null) {
                    return item;
                }
            }

            Debug.severe("Icon definition " + c + " cannot be read, converted to stone");
            return null;
        } else {
            return readItem(
                c, section, type, material.trim(), name, lore, glow, hasEnchantment, modelId, amount, false);
        }
    }

    /**
     * @author lijinhong11
     * @author balugaq
     */
    @Nullable
    @SuppressWarnings("deprecation")
    public static ItemStack readItem(
        char c,
        final ConfigurationSection section,
        String type,
        final String material,
        final String name,
        final List<String> lore,
        boolean glow,
        boolean hasEnchantment,
        int modelId,
        int amount,
        boolean isBranch) {

        if (material.startsWith("ey") || material.startsWith("ew")) {
            type = "skull";
        } else if (material.startsWith("http") || material.startsWith("https")) {
            type = "skull_url";
        } else if (material.matches("^[0-9A-Fa-f]{64}+$")) {
            type = "skull_hash";
        }

        ItemStack itemStack;

        switch (type.toLowerCase(Locale.ROOT)) {
            case "none" -> {
                return air();
            }
            case "skull_hash" -> {
                PlayerSkin playerSkin = PlayerSkin.fromHashCode(material);
                ItemStack head = PlayerHead.getItemStack(playerSkin);

                itemStack = Converter.getItem(head, name, lore);
            }
            case "skull_base64", "skull" -> {
                PlayerSkin playerSkin = PlayerSkin.fromBase64(material);
                ItemStack head = PlayerHead.getItemStack(playerSkin);

                itemStack = Converter.getItem(head, name, lore);
            }
            case "skull_url" -> {
                PlayerSkin playerSkin = PlayerSkin.fromURL(material);
                ItemStack head = PlayerHead.getItemStack(playerSkin);

                itemStack = Converter.getItem(head, name, lore);
            }
            case "slimefun" -> {
                SlimefunItem sfItem = SlimefunItem.getById(material.toUpperCase(Locale.ROOT));
                if (sfItem != null) {
                    itemStack = Converter.getItem(sfItem.getItem().clone());
                    itemStack.editMeta(m -> {
                        if (!name.isBlank()) {
                            m.setDisplayName(name);
                        }

                        if (!lore.isEmpty()) {
                            m.setLore(lore);
                        }
                    });
                } else {
                    if (isBranch) {
                        return null;
                    }
                    Debug.severe("Icon definition " + c + " cannot be read, converted to stone");
                    itemStack = Converter.getItem(Material.STONE, name, lore);
                }
            }
            case "uniitem" -> {
                AllItemProvider provider = new AllItemProvider();
                String[] split = material.split("::");
                if (split.length != 2) {
                    Debug.severe("Icon definition " + c + " has an invalid uniitem field " + material + ", converted to stone");
                    itemStack = Converter.getItem(Material.STONE, name, lore);
                } else {
                    ItemStack item = provider.item(new ItemKey(split[0], split[1]));
                    if (item == null) {
                        Debug.severe("Icon definition " + c + " cannot read uniitem material " + material + ", converted to stone");
                        itemStack = Converter.getItem(Material.STONE, name, lore);
                    } else {
                        itemStack = Converter.getItem(item, name, lore);
                    }
                }
            }
            // mc
            default -> {
                Optional<Material> materialOptional = Optional.ofNullable(Material.matchMaterial(material));
                Material mat = Material.STONE;

                if (materialOptional.isPresent()) {
                    mat = materialOptional.get();
                } else if (SlimefunItem.getById(material) == null) {
                    if (materialMappings.containsKey(material)) {
                        materialOptional = Optional.ofNullable(Material.matchMaterial(materialMappings.get(material)));
                        if (materialOptional.isPresent()) {
                            mat = materialOptional.get();
                            Debug.warn("Icon definition " + c + " has an invalid material field " + material + ", auto-fixed to " + mat);
                        } else {
                            if (isBranch) {
                                return null;
                            }
                            Debug.severe("Icon definition " + c + " cannot be read, converted to stone");
                        }
                    } else {
                        if (isBranch) {
                            return null;
                        }
                        Debug.severe("Icon definition " + c + " cannot be read, converted to stone");
                    }
                }

                if (!mat.isItem() || mat.isLegacy()) {
                    Debug.warn("Icon definition has an invalid material: " + mat + ", converted to stone");
                    mat = Material.STONE;
                }

                itemStack = Converter.getItem(mat, name, lore);

                if (section.contains("color")) {
                    String color = section.getString("color", "");
                    String[] parts = color.split(",");
                    if (parts.length != 3) {
                        Debug.warn("Icon definition " + c + " has an invalid color field " + color + ", ignored");
                    } else {
                        try {
                            Color bkcolor = Color.fromRGB(
                                Integer.parseInt(parts[0].trim()),
                                Integer.parseInt(parts[1].trim()),
                                Integer.parseInt(parts[2].trim()));
                            itemStack.editMeta(meta -> {
                                if (meta instanceof LeatherArmorMeta lam) {
                                    lam.setColor(bkcolor);
                                } else if (meta instanceof PotionMeta pm) {
                                    pm.setColor(bkcolor);
                                    pm.addItemFlags(JEGVersionedItemFlag.HIDE_ADDITIONAL_TOOLTIP);
                                } else if (meta instanceof FireworkEffectMeta fem) {
                                    fem.setEffect(FireworkEffect.builder().withColor(bkcolor).build());
                                    fem.addItemFlags(JEGVersionedItemFlag.HIDE_ADDITIONAL_TOOLTIP);
                                }
                            });
                        } catch (NumberFormatException e) {
                            Debug.warn("Icon definition " + c + " has an invalid color field " + color + ", ignored");
                        }
                    }
                }
            }
        }

        ItemMeta meta = itemStack.getItemMeta();
        if (modelId > 0) {
            meta.setCustomModelData(modelId);
        }

        if (amount > 100 || amount < -1) {
            Debug.severe("Icon definition " + c + " cannot be read, field amount is out of range: -1 < amount <= 100");
            return null;
        }
        itemStack.setAmount(amount);

        itemStack.setItemMeta(meta);

        if (hasEnchantment) {
            List<String> enchants = section.getStringList("enchantments");
            for (String enchant : enchants) {
                String[] s2 = enchant.split(" ");
                if (s2.length != 2) {
                    Debug.severe("Icon definition " + c + " cannot read enchantment " + enchant + ", skipping this enchantment");
                    continue;
                }

                String enchantName = s2[0];
                int lvl = Integer.parseInt(s2[1]);

                Enchantment enchantment = Enchantment.getByKey(NamespacedKey.minecraft(enchantName.toLowerCase(Locale.ROOT)));
                if (enchantment == null) {
                    Debug.severe("Icon definition " + c + " cannot read enchantment " + enchant + ", skipping this enchantment");
                    continue;
                }

                itemStack.addUnsafeEnchantment(enchantment, lvl);
            }
        }

        return glow ? doGlow(itemStack) : itemStack;
    }

    /**
     * @author lijinhong11
     */
    public static ItemStack doGlow(ItemStack item) {
        item.addUnsafeEnchantment(VersionedEnchantment.LUCK_OF_THE_SEA, 1);
        item.addItemFlags(ItemFlag.HIDE_ENCHANTS);

        return item;
    }

    /**
     * Checks if the given Slimefun item is an instance of the specified class.
     *
     * @param item            The Slimefun item.
     * @param classSimpleName The simple name of the class to check against.
     * @return True if the item is an instance of the specified class, false otherwise.
     */
    public static <T extends SlimefunItem> boolean isInstanceSimple(T item, String classSimpleName) {
        Class<?> clazz = item.getClass();
        while (clazz != SlimefunItem.class) {
            if (clazz.getSimpleName().equals(classSimpleName)) {
                return true;
            }
            clazz = clazz.getSuperclass();
        }
        return false;
    }

    @SuppressWarnings({"unused", "BooleanMethodIsAlwaysInverted"})
    public static <T extends SlimefunItem> boolean isInstance(T item, String className) {
        Class<?> clazz = item.getClass();
        while (clazz != SlimefunItem.class) {
            if (clazz.getName().equals(className)) {
                return true;
            }
            clazz = clazz.getSuperclass();
        }
        return false;
    }

    public static @Nullable ItemStack[] translateIntoItemStackArray(String[] strings, int[] amounts) {
        int v = Math.min(amounts.length, strings.length);
        @Nullable ItemStack[] array = new ItemStack[v];
        for (int i = 0; i < v; i++) {
            String s = strings[i];
            if (s == null) {
                array[i] = null;
                continue;
            }
            int amount = amounts[i];

            SlimefunItem sf = SlimefunItem.getById(s);
            if (sf != null) {
                array[i] = StackUtils.getAsQuantity(sf.getItem(), amount);
            } else {
                Material material = Material.getMaterial(s);
                if (material == null) {
                    array[i] = null;
                    continue;
                }

                array[i] = new ItemStack(material, amount);
            }
        }

        return array;
    }

    @SuppressWarnings("MathClampMigration")
    @Range(from = 1, to = 99)
    public static int getValidItemAmountAtLeastOne(ItemStack itemStack) {
        // stack may overstack, but we still need to handle them.
        return Math.max(1, Math.min(itemStack.getAmount(), itemStack.getMaxStackSize()));
    }

    @Range(from = 0, to = 99)
    public static int getValidItemAmount(ItemStack itemStack) {
        return Math.min(itemStack.getAmount(), itemStack.getMaxStackSize());
    }

    public static String getItemName(Player player, SlimefunItem slimefunItem) {
        if (JustEnoughGuide.getIntegrationManager().isEnabledSlimefunTranslation()) {
            return SlimefunTranslationAPI.getItemName(SlimefunTranslationAPI.getUser(player), slimefunItem);
        }

        return slimefunItem.getItemName();
    }
}

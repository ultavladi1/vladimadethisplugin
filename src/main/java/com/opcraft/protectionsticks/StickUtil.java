package com.opcraft.protectionsticks;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;

import java.util.List;

/**
 * Builds and identifies the Protection Stick / Unprotection Stick items.
 */
public class StickUtil {

    public static final String PROTECTION_STICK = "protection_stick";
    public static final String UNPROTECTION_STICK = "unprotection_stick";

    private final NamespacedKey stickTypeKey;

    public StickUtil(ProtectionSticksPlugin plugin) {
        this.stickTypeKey = new NamespacedKey(plugin, "stick_type");
    }

    public ItemStack createProtectionStick() {
        return build(
                Material.STICK,
                PROTECTION_STICK,
                Component.text("Protection Stick", NamedTextColor.GREEN).decoration(TextDecoration.ITALIC, false),
                List.of(
                        Component.text("Left-click a block: set corner 1", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false),
                        Component.text("Right-click a block: set corner 2 & protect", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false),
                        Component.text("OP only", NamedTextColor.RED).decoration(TextDecoration.ITALIC, false)
                )
        );
    }

    public ItemStack createUnprotectionStick() {
        return build(
                Material.STICK,
                UNPROTECTION_STICK,
                Component.text("Unprotection Stick", NamedTextColor.RED).decoration(TextDecoration.ITALIC, false),
                List.of(
                        Component.text("Left-click a block: set corner 1", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false),
                        Component.text("Right-click a block: set corner 2 & unprotect", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false),
                        Component.text("OP only", NamedTextColor.RED).decoration(TextDecoration.ITALIC, false)
                )
        );
    }

    private ItemStack build(Material material, String type, Component name, List<Component> lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(name);
        meta.lore(lore);
        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
        meta.getPersistentDataContainer().set(stickTypeKey, PersistentDataType.STRING, type);
        item.setItemMeta(meta);
        return item;
    }

    /** Returns PROTECTION_STICK, UNPROTECTION_STICK, or null if the item is not one of ours. */
    public String getStickType(ItemStack item) {
        if (item == null || item.getType() == Material.AIR || !item.hasItemMeta()) {
            return null;
        }
        ItemMeta meta = item.getItemMeta();
        return meta.getPersistentDataContainer().get(stickTypeKey, PersistentDataType.STRING);
    }
}

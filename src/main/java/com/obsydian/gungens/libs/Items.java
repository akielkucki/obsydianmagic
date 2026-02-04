package com.obsydian.gungens.libs;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.components.ToolComponent;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;

public class Items {
    public static ItemStack explosiveArrow = new ItemStack(Material.ARROW);
    public static ItemStack flintPickaxe = new ItemStack(Material.STONE_PICKAXE);
    public static ItemStack obsidianPickaxe = new ItemStack(Material.NETHERITE_PICKAXE);
    public static ItemStack obsidianSword = new ItemStack(Material.NETHERITE_SWORD);
    public static ItemStack iceShield = new ItemStack(Material.SHIELD);
    public static ItemStack goldStaff = new ItemStack(Material.BLAZE_ROD);
    public static ItemStack stardustStaff = new ItemStack(Material.BLAZE_ROD);
    public static ItemStack coalStaff = new ItemStack(Material.BLAZE_ROD);
    static {
        ItemMeta meta = explosiveArrow.getItemMeta();
        var pdc = meta.getPersistentDataContainer();
        pdc.set(Keys.EXP_ARROW_ITEM, PersistentDataType.BOOLEAN, true);
        final Component component = Component.text("Explosive Arrow")
                .color(TextColor.color(0x991122));
        meta.displayName(component);
        explosiveArrow.setItemMeta(meta);
    }

    static {
        ItemMeta meta = flintPickaxe.getItemMeta();

        // Flint has a more greyish color
        final Component component = Component.text("Flint Pickaxe")
                .color(TextColor.color(0x646464)).decoration(TextDecoration.ITALIC, false);
        meta.displayName(component);

        // Set durability (between wood and stone)
        ToolComponent toolComponent = meta.getTool();
        if (meta instanceof Damageable) {
            Damageable damageableItemMeta = (Damageable) meta;
            ((Damageable) meta).setMaxDamage(150);
        }

        // Flint should be between wood (2.0) and stone (4.0) in speed
        toolComponent.setDefaultMiningSpeed(3.0f);
        toolComponent.setDamagePerBlock(1);

        // Add mining rules for blocks a flint pickaxe should handle
        // Can mine stone-tier blocks but not iron-tier
        toolComponent.addRule(Material.STONE, 4.5f, true);
        toolComponent.addRule(Material.COBBLESTONE, 4.5f, true);
        toolComponent.addRule(Material.GRANITE, 4.5f, true);
        toolComponent.addRule(Material.DIORITE, 4.5f, true);
        toolComponent.addRule(Material.ANDESITE, 4.5f, true);
        toolComponent.addRule(Material.SANDSTONE, 4.5f, true);
        toolComponent.addRule(Material.RED_SANDSTONE, 4.5f, true);
        toolComponent.addRule(Material.COAL_ORE, 4.5f, true);
        toolComponent.addRule(Material.DEEPSLATE_COAL_ORE, 4.5f, true);
        toolComponent.addRule(Material.COPPER_ORE, 4.5f, true);
        toolComponent.addRule(Material.DEEPSLATE_COPPER_ORE, 4.5f, true);

        // Cannot efficiently mine iron-tier blocks (slow speed, not correct tool)
        toolComponent.addRule(Material.IRON_ORE, 1.0f, false);
        toolComponent.addRule(Material.DEEPSLATE_IRON_ORE, 1.0f, false);
        toolComponent.addRule(Material.GOLD_ORE, 1.0f, false);
        toolComponent.addRule(Material.DEEPSLATE_GOLD_ORE, 1.0f, false);

        meta.setTool(toolComponent);

        // Set enchantability (flint should be less enchantable than iron but more than stone)
        meta.setEnchantmentGlintOverride(false);

        flintPickaxe.setItemMeta(meta);
    }

    static {
        ItemMeta meta = obsidianPickaxe.getItemMeta();
        var pdc = meta.getPersistentDataContainer();
        pdc.set(Keys.OBSIDIAN_PICKAXE, PersistentDataType.BOOLEAN, true);
        // Obsidian has a dark purple-black color
        final Component component = Component.text("Obsidian Pickaxe")
                .color(TextColor.color(0x0f0f23)).decoration(TextDecoration.ITALIC, false);
        meta.displayName(component);

        // Very high durability - more than netherite
        if (meta instanceof Damageable) {
            ((Damageable) meta).setMaxDamage(2500);
        }

        ToolComponent toolComponent = meta.getTool();

        // Slow mining speed but high damage
        toolComponent.setDefaultMiningSpeed(1.5f);
        toolComponent.setDamagePerBlock(3); // High damage per block

        // Can mine all diamond-tier blocks but slowly
        toolComponent.addRule(Material.STONE, 2.0f, true);
        toolComponent.addRule(Material.COBBLESTONE, 2.0f, true);
        toolComponent.addRule(Material.GRANITE, 2.0f, true);
        toolComponent.addRule(Material.DIORITE, 2.0f, true);
        toolComponent.addRule(Material.ANDESITE, 2.0f, true);
        toolComponent.addRule(Material.SANDSTONE, 2.0f, true);
        toolComponent.addRule(Material.RED_SANDSTONE, 2.0f, true);

        // Ores - can mine all tiers but slowly
        toolComponent.addRule(Material.COAL_ORE, 2.0f, true);
        toolComponent.addRule(Material.DEEPSLATE_COAL_ORE, 2.0f, true);
        toolComponent.addRule(Material.COPPER_ORE, 2.0f, true);
        toolComponent.addRule(Material.DEEPSLATE_COPPER_ORE, 2.0f, true);
        toolComponent.addRule(Material.IRON_ORE, 2.0f, true);
        toolComponent.addRule(Material.DEEPSLATE_IRON_ORE, 2.0f, true);
        toolComponent.addRule(Material.GOLD_ORE, 2.0f, true);
        toolComponent.addRule(Material.DEEPSLATE_GOLD_ORE, 2.0f, true);
        toolComponent.addRule(Material.DIAMOND_ORE, 2.0f, true);
        toolComponent.addRule(Material.DEEPSLATE_DIAMOND_ORE, 2.0f, true);
        toolComponent.addRule(Material.EMERALD_ORE, 2.0f, true);
        toolComponent.addRule(Material.DEEPSLATE_EMERALD_ORE, 2.0f, true);
        toolComponent.addRule(Material.LAPIS_ORE, 2.0f, true);
        toolComponent.addRule(Material.DEEPSLATE_LAPIS_ORE, 2.0f, true);
        toolComponent.addRule(Material.REDSTONE_ORE, 2.0f, true);
        toolComponent.addRule(Material.DEEPSLATE_REDSTONE_ORE, 2.0f, true);

        // Special feature - can slowly mine obsidian itself
        toolComponent.addRule(Material.OBSIDIAN, 1.0f, true);
        toolComponent.addRule(Material.CRYING_OBSIDIAN, 1.0f, true);

        // Nether materials
        toolComponent.addRule(Material.NETHERRACK, 2.5f, true);
        toolComponent.addRule(Material.BLACKSTONE, 2.0f, true);
        toolComponent.addRule(Material.BASALT, 2.0f, true);
        toolComponent.addRule(Material.NETHER_QUARTZ_ORE, 2.0f, true);
        toolComponent.addRule(Material.NETHER_GOLD_ORE, 2.0f, true);
        toolComponent.addRule(Material.ANCIENT_DEBRIS, 1.5f, true);

        meta.setTool(toolComponent);
        meta.setEnchantmentGlintOverride(false);

        obsidianPickaxe.setItemMeta(meta);
    }
    static {
        ItemMeta meta = obsidianSword.getItemMeta();
        var pdc = meta.getPersistentDataContainer();
        pdc.set(Keys.OBSIDIAN_SWORD, PersistentDataType.BOOLEAN, true);
        final Component component = Component.text("Obsidian Sword")
                .color(TextColor.color(0x450080)).decoration(TextDecoration.ITALIC, false);
        meta.displayName(component);
        meta.setEnchantmentGlintOverride(false);
        obsidianSword.setItemMeta(meta);
    }
    static {
        ItemMeta meta = iceShield.getItemMeta();
        var pdc = meta.getPersistentDataContainer();
        pdc.set(Keys.ICE_SHIELD, PersistentDataType.BOOLEAN, true);
        final Component component = Component.text("Ice Shield")
                .color(TextColor.color(0x52A1FF)).decoration(TextDecoration.ITALIC, false);
        meta.displayName(component);
        iceShield.setItemMeta(meta);
    }
    static {
        ItemMeta meta = goldStaff.getItemMeta();
        meta.setItemModel(new NamespacedKey("minecraft", "gold_staff"));
        final Component component = Component.text("Gold Staff")
                .color(TextColor.color(0xFFDB00)).decoration(TextDecoration.ITALIC, false);
        final Component lore = Component.text("Shoots golden flames")
                .color(TextColor.color(0xFFDB00)).decoration(TextDecoration.ITALIC, false);
        meta.displayName(component);
        var pdc = meta.getPersistentDataContainer();
        pdc.set(Keys.GOLD_STAFF, PersistentDataType.BOOLEAN, true);
        meta.lore(List.of(lore,Component.text("Uses 10 Mana ★").color(TextColor.color(0x1AFF))));
        meta.setEnchantmentGlintOverride(true);
        goldStaff.setItemMeta(meta);
    }
    static {
        ItemMeta meta = stardustStaff.getItemMeta();
        meta.setItemModel(new NamespacedKey("minecraft", "stardust_staff"));
        final Component component = Component.text("Stardust Staff")
                .color(TextColor.color(0xFFDB00)).decoration(TextDecoration.ITALIC, false);
        final Component lore = Component.text("Shoots a star powered beam, derived from Sirius B")
                .color(TextColor.color(0xFFDB00)).decoration(TextDecoration.ITALIC, false);
        meta.displayName(component);
        var pdc = meta.getPersistentDataContainer();
        pdc.set(Keys.STAR_STAFF, PersistentDataType.BOOLEAN, true);
        meta.lore(List.of(lore,Component.text("Uses 20 Mana ★").color(TextColor.color(0x1AFF))));
        meta.setEnchantmentGlintOverride(true);
        stardustStaff.setItemMeta(meta);
    }
    static {
        ItemMeta meta = coalStaff.getItemMeta();
        meta.setItemModel(new NamespacedKey("minecraft", "coal_staff"));
        final Component component = Component.text("Coal Staff")
                .color(TextColor.color(0x4B4F4F)).decoration(TextDecoration.ITALIC, false);
        final Component lore = Component.text("Shoots a coal beam")
                .color(TextColor.color(0xFFDB00)).decoration(TextDecoration.ITALIC, false);
        meta.displayName(component);
        var pdc = meta.getPersistentDataContainer();
        pdc.set(Keys.COAL_STAFF, PersistentDataType.BOOLEAN, true);
        meta.lore(List.of(lore,
                Component.text("Uses 8 Mana ★").color(TextColor.color(0x1AFF)),
                Component.text("Consumes 1 Coal").color(TextColor.color(0xFF6966)),
                Component.text("\"Yer a wizard, Harry\"").color(TextColor.color(0x333234)).decoration(TextDecoration.ITALIC, true)

        ));
        meta.setEnchantmentGlintOverride(true);
        coalStaff.setItemMeta(meta);
    }
}
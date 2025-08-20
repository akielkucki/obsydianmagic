package com.obsydian.wakedSMP;

import com.obsydian.wakedSMP.commands.SpawnCommand;
import com.obsydian.wakedSMP.libs.Items;
import com.obsydian.wakedSMP.libs.Keys;
import com.obsydian.wakedSMP.listeners.*;
import org.bukkit.Material;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.plugin.java.JavaPlugin;

public final class WakedSMP extends JavaPlugin {
    public static WakedSMP instance;
    @Override
    public void onEnable() {
        instance = this;
        ShapedRecipe expArrowRecipe = new ShapedRecipe(Keys.EXP_ARROW_CRAFTABLE, Items.explosiveArrow);
        expArrowRecipe.shape(" x ", " e ", " x ");
        expArrowRecipe.setIngredient('x', Material.GUNPOWDER);
        expArrowRecipe.setIngredient('e', Material.ARROW);
        expArrowRecipe.setIngredient('x', Material.GUNPOWDER);

        ShapedRecipe flintPickRecipe = new ShapedRecipe(Keys.FLINT_PICKAXE_CRAFTABLE, Items.flintPickaxe);
        flintPickRecipe.shape("xxx", " e ", " e ");
        flintPickRecipe.setIngredient('x', Material.FLINT);
        flintPickRecipe.setIngredient('e', Material.STICK);
        flintPickRecipe.setIngredient('e', Material.STICK);

        ShapedRecipe obbyPickRecipe = new ShapedRecipe(Keys.OBSIDIAN_PICKAXE_CRAFTABLE, Items.obsidianPickaxe);
        obbyPickRecipe.shape("xxx", " e ", " e ");
        obbyPickRecipe.setIngredient('x', Material.OBSIDIAN);
        obbyPickRecipe.setIngredient('e', Material.DIAMOND);
        obbyPickRecipe.setIngredient('e', Material.DIAMOND);

        ShapedRecipe obbySwordRecipe = new ShapedRecipe(Keys.OBSIDIAN_SWORD, Items.obsidianSword);
        obbySwordRecipe.shape(" x ", " x ", " e ");
        obbySwordRecipe.setIngredient('x', Material.OBSIDIAN);
        obbySwordRecipe.setIngredient('x', Material.OBSIDIAN);
        obbySwordRecipe.setIngredient('e', Material.NETHERITE_INGOT);

        ShapedRecipe iceShieldRecipe = new ShapedRecipe(Keys.ICE_SHIELD, Items.iceShield);
        iceShieldRecipe.shape("xxx", "xex", "xxx");
        iceShieldRecipe.setIngredient('x', Material.BLUE_ICE);
        iceShieldRecipe.setIngredient('x', Material.BLUE_ICE);
        iceShieldRecipe.setIngredient('e', Material.SHIELD);

        ShapedRecipe goldStaffRecipe = new ShapedRecipe(Keys.GOLD_STAFF, Items.goldStaff);
        goldStaffRecipe.shape(" x ", " x ", " e ");
        goldStaffRecipe.setIngredient('x', Material.GOLD_INGOT);
        goldStaffRecipe.setIngredient('x', Material.GOLD_INGOT);
        goldStaffRecipe.setIngredient('e', Material.GOLDEN_SWORD);

        if (getServer().getRecipe(Keys.EXP_ARROW_CRAFTABLE) == null &&
                getServer().getRecipe(Keys.FLINT_PICKAXE_CRAFTABLE) == null &&
                getServer().getRecipe(Keys.OBSIDIAN_PICKAXE_CRAFTABLE) == null &&
                getServer().getRecipe(Keys.OBSIDIAN_SWORD) == null &&
                getServer().getRecipe(Keys.ICE_SHIELD) == null

        ) {
            getServer().addRecipe(expArrowRecipe);
            getServer().addRecipe(flintPickRecipe);
            getServer().addRecipe(obbyPickRecipe);
            getServer().addRecipe(obbySwordRecipe);
            getServer().addRecipe(iceShieldRecipe);
            getServer().addRecipe(goldStaffRecipe);
        } else {
            getServer().removeRecipe(Keys.EXP_ARROW_CRAFTABLE);
            getServer().removeRecipe(Keys.FLINT_PICKAXE_CRAFTABLE);
            getServer().removeRecipe(Keys.OBSIDIAN_PICKAXE_CRAFTABLE);
            getServer().removeRecipe(Keys.OBSIDIAN_SWORD);
            getServer().removeRecipe(Keys.ICE_SHIELD);
            getServer().removeRecipe(Keys.GOLD_STAFF);
            onEnable();
        }
        getServer().getPluginManager().registerEvents(new BowListeners(),this);
        getServer().getPluginManager().registerEvents(new PickListeners(),this);
        getServer().getPluginManager().registerEvents(new SwordListeners(),this);
        getServer().getPluginManager().registerEvents(new WakedListeners(),this);
        getServer().getPluginManager().registerEvents(new ShieldListeners(),this);
        getServer().getPluginManager().registerEvents(new GemStaffListeners(),this);

        getServer().getScheduler().scheduleSyncRepeatingTask(this, new ArrowTasks(), 0, 1);
        getServer().getScheduler().scheduleSyncRepeatingTask(this, new ManaTasks(), 0, 1);

        getCommand("spawn").setExecutor(new SpawnCommand());
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }
}

package com.obsydian.gungens;

import com.obsydian.gungens.commands.GetItemsCommand;
import com.obsydian.gungens.commands.SpawnCommand;
import com.obsydian.gungens.commands.TeamCommand;
import com.obsydian.gungens.libs.Items;
import com.obsydian.gungens.libs.Keys;
import com.obsydian.gungens.libs.LocationWriteBuffer;
import com.obsydian.gungens.listeners.*;
import com.obsydian.gungens.mana.ManaUtils;
import com.obsydian.gungens.managers.DatabaseService;
import com.obsydian.gungens.managers.TeamManager;
import com.obsydian.gungens.models.Team;
import org.bukkit.Material;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.plugin.java.JavaPlugin;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.sql.SQLException;

public final class GunGens extends JavaPlugin {
    private static final Logger log = LoggerFactory.getLogger(GunGens.class);
    public static GunGens instance;
    public LocationWriteBuffer locationWriteBuffer;
    public String databasePath;
    public DatabaseService service;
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

        ShapedRecipe stardustStaffRecipe = new ShapedRecipe(Keys.STAR_STAFF, Items.stardustStaff);
        stardustStaffRecipe.shape(" x ", " x ", " e ");
        stardustStaffRecipe.setIngredient('x', Material.LAPIS_BLOCK);
        stardustStaffRecipe.setIngredient('x', Material.LAPIS_BLOCK);
        stardustStaffRecipe.setIngredient('e', Material.BEACON);

        ShapedRecipe coalStaffRecipe = new ShapedRecipe(Keys.COAL_STAFF, Items.coalStaff);
        coalStaffRecipe.shape(" x ", " x ", " e ");
        coalStaffRecipe.setIngredient('x', Material.COAL_BLOCK);
        coalStaffRecipe.setIngredient('x', Material.COAL_BLOCK);
        coalStaffRecipe.setIngredient('e', Material.BEACON);

        if (getServer().getRecipe(Keys.EXP_ARROW_CRAFTABLE) == null &&
                getServer().getRecipe(Keys.FLINT_PICKAXE_CRAFTABLE) == null &&
                getServer().getRecipe(Keys.OBSIDIAN_PICKAXE_CRAFTABLE) == null &&
                getServer().getRecipe(Keys.OBSIDIAN_SWORD) == null &&
                getServer().getRecipe(Keys.ICE_SHIELD) == null &&
                getServer().getRecipe(Keys.STAR_STAFF) == null &&
                getServer().getRecipe(Keys.GOLD_STAFF) == null &&
                getServer().getRecipe(Keys.COAL_STAFF) == null

        ) {
            getServer().addRecipe(expArrowRecipe);
            getServer().addRecipe(flintPickRecipe);
            getServer().addRecipe(obbyPickRecipe);
            getServer().addRecipe(obbySwordRecipe);
            getServer().addRecipe(iceShieldRecipe);
            getServer().addRecipe(goldStaffRecipe);
            getServer().addRecipe(stardustStaffRecipe);
            getServer().addRecipe(coalStaffRecipe);
        } else {
            getServer().removeRecipe(Keys.EXP_ARROW_CRAFTABLE);
            getServer().removeRecipe(Keys.FLINT_PICKAXE_CRAFTABLE);
            getServer().removeRecipe(Keys.OBSIDIAN_PICKAXE_CRAFTABLE);
            getServer().removeRecipe(Keys.OBSIDIAN_SWORD);
            getServer().removeRecipe(Keys.ICE_SHIELD);
            getServer().removeRecipe(Keys.GOLD_STAFF);
            getServer().removeRecipe(Keys.STAR_STAFF);
            getServer().removeRecipe(Keys.COAL_STAFF);
            onEnable();
        }
        if (!getDataFolder().exists()) {
            getDataFolder().mkdirs();
        }
        databasePath = "jdbc:sqlite:" + getDataFolder().getAbsolutePath() + "/database.db";
        service = new DatabaseService();

        try {
            locationWriteBuffer = new LocationWriteBuffer(this);
        } catch (IOException e) {
            log.error("Failed to create location write buffer", e);
        }
        ManaUtils.init(this);
        getServer().getPluginManager().registerEvents(new BowListeners(),this);
        getServer().getPluginManager().registerEvents(new PickListeners(),this);
        getServer().getPluginManager().registerEvents(new SwordListeners(),this);
        getServer().getPluginManager().registerEvents(new GunGensListeners(),this);
        getServer().getPluginManager().registerEvents(new ShieldListeners(),this);
        getServer().getPluginManager().registerEvents(new GemStaffListeners(),this);
        getServer().getPluginManager().registerEvents(new CombatListener(),this);
        getServer().getPluginManager().registerEvents(new JoinQuitListener(),this);
        getServer().getPluginManager().registerEvents(new BuildListeners(),this);
        getServer().getPluginManager().registerEvents(new TeamListeners(),this);

        getServer().getScheduler().scheduleSyncRepeatingTask(this, new ArrowTasks(), 0, 1);
        startTask(service);
        getCommand("spawn").setExecutor(new SpawnCommand());
        getCommand("team").setExecutor(new TeamCommand());
        getCommand("team").setTabCompleter(new TeamCommand());
        getCommand("getitems").setExecutor(new GetItemsCommand());
    }

    @Override
    public void onDisable() {
        for (Team team : TeamManager.getTeams()) {

        }
    }
    private void startTask(DatabaseService service) {
        getServer().getScheduler().scheduleSyncRepeatingTask(this, service::flushDirtyTeams, 0, 60L);
    }
}

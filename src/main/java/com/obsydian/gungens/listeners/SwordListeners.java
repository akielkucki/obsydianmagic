package com.obsydian.gungens.listeners;

import com.obsydian.gungens.GunGens;
import com.obsydian.gungens.libs.Keys;
import com.obsydian.gungens.mana.ManaUtils;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.Vector;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class SwordListeners implements Listener {

    private static final int FIRE_COLUMN_COST = 25;
    private static final int WIND_CHARGE_COST = 35;
    private static final long ABILITY_COOLDOWN_MS = 800; // 0.8s per-player throttle

    private final Map<UUID, Long> lastAbilityUse = new ConcurrentHashMap<>();
    private boolean onCd(Player p) {
        Long last = lastAbilityUse.get(p.getUniqueId());
        return last != null && (System.currentTimeMillis() - last) < ABILITY_COOLDOWN_MS;
    }
    private void setCd(Player p) { lastAbilityUse.put(p.getUniqueId(), System.currentTimeMillis()); }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player damager)) return;
        if (!(event.getEntity() instanceof LivingEntity entity)) return;

        if (damager.getInventory().getItemInMainHand().getPersistentDataContainer()
                .has(Keys.OBSIDIAN_SWORD, PersistentDataType.BOOLEAN)) {

            createFlameCirculation(entity);
            entity.setFireTicks(300);
            entity.setVelocity(damager.getEyeLocation().getDirection().multiply(1.5).normalize());
            entity.getWorld().playSound(entity.getLocation(), Sound.ENTITY_BLAZE_HURT, 1.0f, 1.0f);

            // make sure regen pauses even without separate combat listener
            ManaUtils.markCombat(damager);
            if (entity instanceof Player victim) ManaUtils.markCombat(victim);
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (!player.getInventory().getItemInMainHand().getPersistentDataContainer()
                .has(Keys.OBSIDIAN_SWORD, PersistentDataType.BOOLEAN)) return;

        Action a = event.getAction();

        // LEFT CLICK -> Fire Column
        if (a == Action.LEFT_CLICK_AIR || a == Action.LEFT_CLICK_BLOCK) {
            event.setCancelled(true);
            if (onCd(player)) return;
            if (!ManaUtils.consume(player, FIRE_COLUMN_COST)) return; // shows insufficient + pauses regen
            setCd(player);
            createFireColumn(player);
            return;
        }

        // RIGHT CLICK -> Wind Charge
        if (a == Action.RIGHT_CLICK_AIR || a == Action.RIGHT_CLICK_BLOCK) {
            event.setCancelled(true);
            if (onCd(player)) return;
            if (!ManaUtils.consume(player, WIND_CHARGE_COST)) return;
            setCd(player);
            createWindCharge(player);
        }
    }

    private void createWindCharge(Player player) {
        // launch
        player.setVelocity(player.getVelocity().clone().add(new Vector(0, 1.5, 0)).multiply(1.5).normalize());
        // spawn + explode shortly after
        Bukkit.getScheduler().runTaskLater(GunGens.instance, () -> {
            BreezeWindCharge wc = (BreezeWindCharge) player.getWorld().spawnEntity(
                    player.getLocation().clone().subtract(0, 0.8, 0),
                    EntityType.BREEZE_WIND_CHARGE
            );
            wc.setYield(4);
            wc.explode();
            player.getWorld().playSound(player.getLocation(), Sound.ENTITY_GENERIC_EXPLODE, 0.8f, 1.2f);
        }, 4L);
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_BREEZE_SHOOT, 1.0f, 0.8f);
    }

    private void createFlameCirculation(LivingEntity entity) {
        double yawRad = Math.toRadians(entity.getLocation().getYaw());
        double cos = Math.cos(yawRad), sin = Math.sin(yawRad);
        entity.getWorld().spawnParticle(
                Particle.FLAME,
                entity.getLocation().add(cos * 0.5, 1, sin * 0.5),
                10,
                cos, 1, sin,
                0.0
        );
    }

    private void createFireColumn(Player player) {
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_BLAZE_SHOOT, 1.0f, 1.0f);

        Vector dir = player.getEyeLocation().getDirection().normalize();
        Location start = player.getLocation().add(0, 0.6, 0);

        for (int i = 1; i <= 8; i++) {
            Location loc = start.clone().add(dir.clone().multiply(i));

            loc.getWorld().spawnParticle(Particle.FLAME, loc.clone().add(0, 1, 0),
                    5, 0.4, 0.6, 0.4, 0.08);
            loc.getWorld().spawnParticle(Particle.SMOKE, loc.clone().add(0, 1.5, 0),
                    8, 0.3, 0.3, 0.3, 0.02);
            loc.getWorld().spawnParticle(Particle.LAVA, loc, 2, 0.2, 0.2, 0.2, 0.0);

            for (Entity e : loc.getWorld().getNearbyEntities(loc, 1.2, 2, 1.2)) {
                if (e instanceof LivingEntity le && e != player) {
                    le.damage(4.5, player);
                    if (le.getLastDamage() > 0.01) le.setFireTicks(150);
                    createFlameCirculation(le);
                    e.getWorld().playSound(e.getLocation(), Sound.ENTITY_GENERIC_BURN, 0.8f, 1.2f);
                }
            }
        }
        player.getWorld().playSound(player.getLocation(), Sound.BLOCK_FIRE_AMBIENT, 1.5f, 0.8f);
    }
}

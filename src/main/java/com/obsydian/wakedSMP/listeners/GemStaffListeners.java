package com.obsydian.wakedSMP.listeners;

import com.obsydian.wakedSMP.WakedSMP;
import com.obsydian.wakedSMP.libs.Keys;
import com.obsydian.wakedSMP.mana.ManaUtils;
import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.concurrent.atomic.AtomicInteger;

public class GemStaffListeners implements Listener {
    @EventHandler
    public void onShoot(PlayerInteractEvent event) {
        if (event.getPlayer().getInventory().getItemInMainHand().getItemMeta() == null) return;
        Player p = event.getPlayer();
        if (!p.getInventory().getItemInMainHand().getPersistentDataContainer().has(Keys.GOLD_STAFF)) return;
        if (!event.getAction().toString().contains("LEFT_CLICK")) return;
        if (!ManaUtils.mana.containsKey(p.getUniqueId())) {
            ManaUtils.mana.put(p.getUniqueId(), 100);
        }
        if (ManaUtils.mana.get(p.getUniqueId()) < 10) {
            ManaUtils.showInsufficientMana(p, 10);
            return;
        }
        ManaUtils.showManaUsage(p, 10);
        ManaUtils.setPlayerMana(p, ManaUtils.mana.get(p.getUniqueId()) - 10);
        ManaUtils.lastHitTimes.put(p.getUniqueId(), System.currentTimeMillis());
        createFireColumn(p);
    }

    private void createGoldCirculation(LivingEntity entity) {
        var cos = Math.cos(entity.getLocation().getYaw() * Math.PI / 180.0);
        var sin = Math.sin(entity.getLocation().getYaw() * Math.PI / 180.0);
        entity.getWorld().spawnParticle(
                Particle.DUST_COLOR_TRANSITION,
                entity.getLocation().add(cos * 0.5, 1, sin * 0.5),
                10,
                cos / 4, 1, sin / 4,
                0.0,
                new Particle.DustTransition(Color.YELLOW, Color.ORANGE, 4)
        );
    }

    private void createFireColumn(Player player) {
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_BLAZE_SHOOT, 1.0f, 1.0f);

        Vector direction = player.getEyeLocation().getDirection();
        direction.normalize();

        Location startLocation = player.getLocation().add(0, 1, 0);
        AtomicInteger i = new AtomicInteger(0);
        var task = Bukkit.getScheduler().scheduleSyncRepeatingTask(WakedSMP.instance, new Runnable() {
            @Override
            public void run() {

                Location fireLocation = startLocation.clone().add(direction.clone().multiply(2*i.getAndIncrement()));


                // Create fire particles
                fireLocation.getWorld().spawnParticle(
                        Particle.DUST_COLOR_TRANSITION,
                        fireLocation,
                        3,
                        0.1, 0.2, 0.1,
                        0.0,
                        new Particle.DustTransition(Color.YELLOW, Color.ORANGE, 1)
                );

                // Damage entities at this location
                for (Entity entity : fireLocation.getWorld().getNearbyEntities(fireLocation, 1, 1.2, 1)) {
                    if (entity instanceof LivingEntity livingEntity && entity != player) {
                        final double hp = livingEntity.getHealth();
                        livingEntity.damage(4.5, player);
                        if (livingEntity.getHealth() < hp && livingEntity.getHealth() > 0.01) {
                            livingEntity.setFireTicks(100);
                        }
                        createGoldCirculation(livingEntity);
                        entity.getWorld().playSound(entity.getLocation(), Sound.ENTITY_GENERIC_BURN, 0.8f, 1.2f);
                    }
                }

                // Play additional sound effects
                if (i.get() % 2 == 0) {
                    player.getWorld().playSound(fireLocation, Sound.BLOCK_AMETHYST_BLOCK_HIT, 1.5f, 0.8f);

                }
            }
        }, 1L, 1L);

    Bukkit.getScheduler().scheduleSyncDelayedTask(WakedSMP.instance, () -> {
        Bukkit.getScheduler().cancelTask(task);
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_BLAZE_HURT, 1.0f, 1.0f);
    },60L);
    }
}

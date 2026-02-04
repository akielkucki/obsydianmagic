package com.obsydian.gungens.listeners;

import com.obsydian.gungens.GunGens;
import com.obsydian.gungens.libs.Cooldowns;
import com.obsydian.gungens.libs.Keys;
import com.obsydian.gungens.mana.ManaUtils;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

public class GemStaffListeners implements Listener {
    @EventHandler
    public void onShoot(PlayerInteractEvent event) {
        if (event.getPlayer().getInventory().getItemInMainHand().getItemMeta() == null) return;

        final Action a = event.getAction();
        if (!(a == Action.LEFT_CLICK_AIR || a == Action.LEFT_CLICK_BLOCK
                || a == Action.RIGHT_CLICK_AIR || a == Action.RIGHT_CLICK_BLOCK)) return;

        final Player p = event.getPlayer();
        final ItemStack item = p.getInventory().getItemInMainHand();

        // only staffs
        var meta = item.getItemMeta();
        if (meta == null) return;

        boolean isGold = meta.getPersistentDataContainer().has(Keys.GOLD_STAFF);
        boolean isStar = meta.getPersistentDataContainer().has(Keys.STAR_STAFF);
        boolean isCoal = meta.getPersistentDataContainer().has(Keys.COAL_STAFF);
        if (!isGold && !isStar && !isCoal) return;

        if (isGold && (a == Action.LEFT_CLICK_AIR || a == Action.LEFT_CLICK_BLOCK)) {
            if (!Cooldowns.canUse(item, Keys.GOLD_TIMER)) return;
            if (!ManaUtils.consume(p, 10)) return;

            Cooldowns.markUsed(item, 1000, Keys.GOLD_TIMER);
            createFireColumn(p);
            return;
        }

        if (isStar) {
            if (a == Action.LEFT_CLICK_AIR || a == Action.LEFT_CLICK_BLOCK) {
                if (!Cooldowns.canUse(item, Keys.STAR_TIMER)) return;
                if (!ManaUtils.consume(p, 20)) return;

                Cooldowns.markUsed(item, 750, Keys.STAR_TIMER);
                createStarColumn(p, p.getEyeLocation().getDirection());
                return;
            }
            if (a == Action.RIGHT_CLICK_AIR || a == Action.RIGHT_CLICK_BLOCK) {
                if (!Cooldowns.canUse(item, Keys.STAR_TIMER)) return;
                if (!ManaUtils.consume(p, 100)) return;

                Cooldowns.markUsed(item, 1500, Keys.STAR_TIMER); // separate cd for summon
                createEarthquake(p);
                return;
            }
        }
        if (isCoal) {
            if (a == Action.LEFT_CLICK_AIR || a == Action.LEFT_CLICK_BLOCK) {
                if (!p.getInventory().contains(Material.COAL)) return;
                if (!Cooldowns.canUse(item, Keys.COAL_TIMER)) return;
                if (!ManaUtils.consume(p, 8)) return;

                List<Integer> slots = IntStream.range(0, p.getInventory().getSize())
                        .filter(i -> {
                            ItemStack s = p.getInventory().getItem(i);
                            return s != null && s.getType() == Material.COAL;
                        })
                        .boxed()
                        .toList();

                if (!slots.isEmpty()) {
                    int slot = slots.get(slots.size() - 1); // last matching slot
                    ItemStack stack = p.getInventory().getItem(slot);
                    if (stack.getAmount() > 1) {
                        stack.setAmount(stack.getAmount() - 1);
                    } else {
                        p.getInventory().setItem(slot, null);
                    }
                }


                createCoalColumn(p);
                Cooldowns.markUsed(item, 1000, Keys.COAL_TIMER);
                return;
            }
        }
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
                new Particle.DustTransition(Color.YELLOW, Color.ORANGE, 2)
        );
    }
    private void createStarCirculation(LivingEntity entity) {
        var cos = Math.cos(entity.getLocation().getYaw() * Math.PI / 180.0);
        var sin = Math.sin(entity.getLocation().getYaw() * Math.PI / 180.0);
        entity.getWorld().spawnParticle(
                Particle.DUST_COLOR_TRANSITION,
                entity.getLocation().add(cos * 0.5, 1, sin * 0.5),
                10,
                cos / 4, 1, sin / 4,
                0.0,
                new Particle.DustTransition(Color.BLUE, Color.AQUA, 2)
        );
    }
    private void createCoalCirculation(LivingEntity entity) {
        var cos = Math.cos(entity.getLocation().getYaw() * Math.PI / 180.0);
        var sin = Math.sin(entity.getLocation().getYaw() * Math.PI / 180.0);
        entity.getWorld().spawnParticle(
                Particle.DUST_COLOR_TRANSITION,
                entity.getLocation().add(cos * 0.5, 1, sin * 0.5),
                10,
                cos / 4, 1, sin / 4,
                0.0,
                new Particle.DustTransition(Color.GRAY, Color.BLACK, 3)
        );
    }
    private void createCoalColumn(Player player) {
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_BLAZE_SHOOT, 1.0f, 1.0f);

        Vector direction = player.getEyeLocation().getDirection();
        direction.normalize();

        Location startLocation = player.getLocation().add(0, 1, 0);
        AtomicInteger i = new AtomicInteger(0);
        var task = new BukkitRunnable() {
            @Override
            public void run() {

                Location fireLocation = startLocation.clone().add(direction.clone().multiply(2*i.getAndIncrement()));


                // Create fire particles
                fireLocation.getWorld().spawnParticle(
                        Particle.DUST_COLOR_TRANSITION,
                        fireLocation,
                        2,
                        0.1, 0.2, 0.1,
                        0.0,
                        new Particle.DustTransition(Color.GRAY, Color.BLACK, 1)
                );
                if (fireLocation.getBlock().getType().isSolid()) {
                    this.cancel();
                }
                // Damage entities at this location
                for (Entity entity : fireLocation.getWorld().getNearbyEntities(fireLocation, 1, 1.2, 1)) {
                    if (entity instanceof LivingEntity livingEntity && entity != player) {
                        final double hp = livingEntity.getHealth();
                        livingEntity.damage(2.5, player);
                        if (livingEntity.getHealth() < hp && livingEntity.getHealth() > 0.01) {
                            livingEntity.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 2, 1));
                        }
                        createCoalCirculation(livingEntity);
                        entity.getWorld().playSound(entity.getLocation(), Sound.ENTITY_FIREWORK_ROCKET_BLAST, 0.8f, 1.2f);
                    }
                }

                // Play additional sound effects
                if (i.get() % 2 == 0) {
                    player.getWorld().playSound(fireLocation, Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, 1.5f, 0.8f);

                }
            }
        }.runTaskTimer(GunGens.instance, 0L, 1L);

        Bukkit.getScheduler().scheduleSyncDelayedTask(GunGens.instance, () -> {
            task.cancel();
            player.getWorld().playSound(player.getLocation(), Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1.0f, 1.0f);
        },60L);
    }
    private void createFireColumn(Player player) {
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_BLAZE_SHOOT, 1.0f, 1.0f);

        Vector direction = player.getEyeLocation().getDirection();
        direction.normalize();

        Location startLocation = player.getLocation().add(0, 1, 0);
        AtomicInteger i = new AtomicInteger(0);
        var task = new BukkitRunnable() {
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
                if (fireLocation.getBlock().getType().isSolid()) {
                    this.cancel();
                }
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
        }.runTaskTimer(GunGens.instance, 0L, 1L);

    Bukkit.getScheduler().scheduleSyncDelayedTask(GunGens.instance, () -> {
        task.cancel();
        player.getWorld().playSound(player.getLocation(), Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1.0f, 1.0f);
    },60L);
    }
    private void createStarColumn(Player player, Vector facing) {
        player.getWorld().playSound(player.getLocation(), Sound.BLOCK_BEACON_ACTIVATE, 1.2f, 1.0f);

        Vector direction = player.getEyeLocation().getDirection().normalize();
        Location startLocation = player.getLocation().add(0, 1, 0);

        AtomicInteger i = new AtomicInteger(0);
        var task = Bukkit.getScheduler().scheduleSyncRepeatingTask(GunGens.instance, new Runnable() {
            @Override
            public void run() {
                Location starLocation = startLocation.clone().add(direction.clone().multiply(1.5 * i.getAndIncrement()));

                // Core starry particles (bright blue trail)
                starLocation.getWorld().spawnParticle(
                        Particle.DUST_COLOR_TRANSITION,
                        starLocation,
                        8,
                        0.3, 0.4, 0.3,
                        0.0,
                        new Particle.DustTransition(Color.AQUA, Color.BLUE, 1.5f)
                );

                // Sparkling stars around the beam
                starLocation.getWorld().spawnParticle(
                        Particle.END_ROD,
                        starLocation,
                        5,
                        0.2, 0.5, 0.2,
                        0.01
                );

                // Enchantment glint shimmer
                starLocation.getWorld().spawnParticle(
                        Particle.ENCHANT,
                        starLocation,
                        12,
                        0.6, 0.3, 0.6,
                        0.0
                );

                // Damage + freeze vibe
                for (Entity entity : starLocation.getWorld().getNearbyEntities(starLocation, 1.2, 1.5, 1.2)) {
                    if (entity instanceof LivingEntity livingEntity && entity != player) {
                        double hp = livingEntity.getHealth();
                        livingEntity.damage(7.0, player);

                        if (livingEntity.getHealth() < hp && livingEntity.getHealth() > 0.01) {
                            livingEntity.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 60, 1)); // freeze vibe
                            livingEntity.getWorld().playSound(livingEntity.getLocation(), Sound.BLOCK_GLASS_BREAK, 1.0f, 1.5f);
                            livingEntity.setGlowing(true);
                            livingEntity.getWorld().strikeLightning(livingEntity.getLocation());
                            createStarCirculation(livingEntity);
                            livingEntity.setVelocity(facing.clone().add(new Vector(0,1,0)).multiply(0.5).normalize());
                            Bukkit.getScheduler().scheduleSyncDelayedTask(GunGens.instance,
                                    () -> livingEntity.setGlowing(false), 40L);
                        }
                    }
                }

                // Rhythmic celestial sounds
                if (i.get() % 3 == 0) {
                    player.getWorld().playSound(starLocation, Sound.BLOCK_BEACON_AMBIENT, 0.6f, 1.4f);
                    player.getWorld().playSound(starLocation, Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1.5f, 1.0f);
                }
            }
        }, 1L, 1L);

        // Stop after 3 seconds
        Bukkit.getScheduler().scheduleSyncDelayedTask(GunGens.instance, () -> {
            Bukkit.getScheduler().cancelTask(task);
            player.getWorld().playSound(player.getLocation(), Sound.BLOCK_BEACON_DEACTIVATE, 1.2f, 1.2f);

            // Finale burst
            player.getWorld().spawnParticle(
                    Particle.FIREWORK,
                    player.getLocation().add(0, 1, 0),
                    50,
                    1.0, 1.0, 1.0,
                    0.2
            );
        }, 60L);
    }
    // Replace the summonStarAllay method call in the main event handler with:
// createEarthquake(p);

    private void createEarthquake(Player owner) {
        Location center = owner.getLocation();
        World world = owner.getWorld();

        // Play earthquake sounds
        world.playSound(center, Sound.ENTITY_WITHER_BREAK_BLOCK, 2.0f, 0.5f);
        world.playSound(center, Sound.ENTITY_GENERIC_EXPLODE, 1.5f, 0.8f);
        world.playSound(center, Sound.BLOCK_STONE_BREAK, 2.0f, 0.7f);

        // Create earthquake task for gradual effect
        new BukkitRunnable() {
            int ticksPassed = 0;
            final int maxTicks = 40; // 2 seconds

            @Override
            public void run() {
                if (ticksPassed >= maxTicks) {
                    cancel();
                    return;
                }

                // Create expanding crumble effect
                double currentRadius = (ticksPassed / (double) maxTicks) * 8.0;

                // Create crumble effect on blocks in expanding radius
                for (int x = -8; x <= 8; x++) {
                    for (int y = -2; y <= 2; y++) {
                        for (int z = -8; z <= 8; z++) {
                            double distance = Math.sqrt(x*x + z*z);
                            if (distance > 8 || distance > currentRadius) continue;

                            Location blockLoc = center.clone().add(x, y, z);
                            Block block = blockLoc.getBlock();

                            if (block.getType() != Material.AIR && !block.getType().isAir()) {
                                // Create crumble particles
                                world.spawnParticle(
                                        Particle.BLOCK_CRUMBLE,
                                        blockLoc.clone().add(0.5, 1.0, 0.5),
                                        8,
                                        0.4, 0.3, 0.4,
                                        0.15,
                                        block.getBlockData()
                                );

                                // Add dust clouds
                                world.spawnParticle(
                                        Particle.DUST_COLOR_TRANSITION,
                                        blockLoc.clone().add(0.5, 1.2, 0.5),
                                        5,
                                        0.3, 0.2, 0.3,
                                        0.0,
                                        new Particle.DustTransition(Color.GRAY, Color.WHITE, 1.5f)
                                );
                            }
                        }
                    }
                }

                // Knockback entities every few ticks
                if (ticksPassed % 8 == 0) {
                    for (Entity entity : world.getNearbyEntities(center, 8, 5, 8)) {
                        if (!(entity instanceof LivingEntity)) continue;
                        if (entity == owner) continue;

                        LivingEntity livingEntity = (LivingEntity) entity;
                        double entityDistance = entity.getLocation().distance(center);

                        if (entityDistance <= 8) {
                            // Calculate knockback direction (away from player)
                            Vector knockback = entity.getLocation().toVector().subtract(center.toVector());
                            knockback.setY(0); // Remove Y component for horizontal calculation
                            if (knockback.length() > 0) {
                                knockback.normalize();
                            } else {
                                // If entity is exactly on player, push in random direction
                                knockback = new Vector(Math.random() - 0.5, 0, Math.random() - 0.5).normalize();
                            }

                            // Stronger knockback for closer entities
                            double force = Math.max(0.8, 2.0 - (entityDistance / 8.0));
                            knockback.multiply(force); // Horizontal force
                            knockback.setY(Math.max(0.6, 1.2 - (entityDistance / 10.0))); // Upward force

                            // Apply knockback
                            entity.setVelocity(knockback);

                            // Damage based on distance
                            double damage = Math.max(4.0, 12.0 - (entityDistance * 1.5));
                            livingEntity.damage(damage, owner);

                            // Create impact particles around hit entities
                            createStarCirculation(livingEntity);

                            // Sound effects
                            world.playSound(entity.getLocation(), Sound.ENTITY_GENERIC_HURT, 1.0f, 0.8f);
                            world.playSound(entity.getLocation(), Sound.BLOCK_GRAVEL_BREAK, 1.2f, 1.0f);
                        }
                    }
                }

                // Additional earthquake sounds
                if (ticksPassed % 12 == 0) {
                    world.playSound(center, Sound.BLOCK_STONE_BREAK, 1.5f, 0.6f);
                }

                ticksPassed++;
            }
        }.runTaskTimer(GunGens.instance, 0L, 1L);

        // Final earthquake finale
        Bukkit.getScheduler().scheduleSyncDelayedTask(GunGens.instance, () -> {
            world.playSound(center, Sound.ENTITY_GENERIC_EXPLODE, 2.0f, 0.5f);

            // Final particle burst
            world.spawnParticle(
                    Particle.EXPLOSION,
                    center.clone().add(0, 1, 0),
                    12,
                    3.0, 1.0, 3.0,
                    0.0
            );

            // Ground crack particles
            for (int i = 0; i < 50; i++) {
                double angle = Math.random() * 2 * Math.PI;
                double radius = Math.random() * 8;
                Location crackLoc = center.clone().add(
                        Math.cos(angle) * radius,
                        0,
                        Math.sin(angle) * radius
                );

                world.spawnParticle(
                        Particle.DUST_COLOR_TRANSITION,
                        crackLoc,
                        3,
                        0.1, 0.1, 0.1,
                        0.0,
                        new Particle.DustTransition(Color.fromRGB(101, 67, 33), Color.fromRGB(139, 69, 19), 2.0f)
                );
            }
        }, 50L);
    }





}

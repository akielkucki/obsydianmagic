package com.obsydian.wakedSMP;

import com.obsydian.wakedSMP.listeners.BowListeners;
import com.obsydian.wakedSMP.listeners.SwordListeners;
import org.bukkit.Color;
import org.bukkit.Particle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ArrowTasks implements Runnable {
    private static final Logger log = LoggerFactory.getLogger(ArrowTasks.class);

    @Override
    public void run() {
        BowListeners.getArrows().forEach((uuid, arrow) -> {
            if (!arrow.isOnGround() && !arrow.isDead()) {
                arrow.getWorld().spawnParticle(
                        Particle.DUST_COLOR_TRANSITION,
                        arrow.getLocation(),
                        2, // count
                        0.1, 0.1, 0.1, // offsets (spread)
                        0.05, // extra (usually ignored for this particle)
                        new Particle.DustTransition(
                                Color.fromRGB(255, 0, 0),   // start color (red)
                                Color.fromRGB(255, 255, 0), // end color (yellow)
                                1.5f // size
                        )
                );
            }
        });

    }
}

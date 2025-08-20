package com.obsydian.wakedSMP.listeners;

import com.obsydian.wakedSMP.libs.Keys;
import org.bukkit.entity.Arrow;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class BowListeners implements Listener {
    private static final Map<UUID, Arrow> arrows = new HashMap<>();
    public static Map<UUID, Arrow> getArrows() {
        return arrows;
    }

    @EventHandler
    public void onArrowLoad(EntityShootBowEvent event) {
        if (event.getConsumable() == null) return;

        if (event.getProjectile() instanceof Arrow arrow) {
            if (isExplosiveArrow(event.getConsumable())) {
               setExplosiveArrow(arrow, true);
            }
        }

    }

    @EventHandler
    public void onArrowHit(ProjectileHitEvent event) {
        if (event.getEntity() instanceof Arrow arrow) {
            if (isExplosiveArrow(arrow)) {
                arrow.getLocation().createExplosion(2.0f, true);
                arrows.remove(arrow.getUniqueId());
                arrow.remove();
            }
        }
    }

    public boolean isExplosiveArrow(Arrow arrow) {
        var pdc = arrow.getPersistentDataContainer();
        return pdc.has(Keys.EXP_ARROW);
    }
    public boolean isExplosiveArrow(ItemStack arrowItem) {
        var pdc = arrowItem.getPersistentDataContainer();
        return pdc.has(Keys.EXP_ARROW_ITEM);
    }
    private void setExplosiveArrow(Arrow arrow, boolean explosive) {
        var pdc = arrow.getPersistentDataContainer();
        pdc.set(Keys.EXP_ARROW, PersistentDataType.BOOLEAN, explosive);
        arrows.put(arrow.getUniqueId(), arrow);
    }

}


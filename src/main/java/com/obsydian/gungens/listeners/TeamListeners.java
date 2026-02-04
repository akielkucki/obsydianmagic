package com.obsydian.gungens.listeners;

import com.obsydian.gungens.managers.TeamManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public class TeamListeners implements Listener {
    @EventHandler(priority=EventPriority.HIGHEST)
    public void onPlayerHurt(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Player damager) {
            if (event.getEntity() instanceof Player victim) {
                if (TeamManager.isATeamMember(damager.getUniqueId(), victim.getUniqueId())) {
                    event.setCancelled(true);
                }
            }
        }
    }
}

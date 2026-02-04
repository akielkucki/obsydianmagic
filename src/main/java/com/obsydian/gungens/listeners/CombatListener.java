package com.obsydian.gungens.listeners;

import com.obsydian.gungens.mana.ManaUtils;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public final class CombatListener implements Listener {

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent e) {
        if (e.getDamager() instanceof Player damager) ManaUtils.markCombat(damager);
        if (e.getEntity()  instanceof Player victim)  ManaUtils.markCombat(victim);
    }
}

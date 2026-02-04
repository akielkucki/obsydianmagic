package com.obsydian.gungens.listeners;

import com.obsydian.gungens.mana.ManaUtils;
import com.obsydian.gungens.managers.DailyRewardsManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public final class JoinQuitListener implements Listener {
    @EventHandler public void onJoin(PlayerJoinEvent e) {
        ManaUtils.initPlayer(e.getPlayer());
        DailyRewardsManager.instance.openInventoryForPlayer(e.getPlayer());
    }
    @EventHandler public void onQuit(PlayerQuitEvent e) { ManaUtils.clear(e.getPlayer()); }
}

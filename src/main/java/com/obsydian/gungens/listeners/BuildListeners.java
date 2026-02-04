package com.obsydian.gungens.listeners;

import com.gestankbratwurst.playerblocktracker.PlayerBlockTracker;
import com.obsydian.gungens.GunGens;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class BuildListeners implements Listener {
    public static Map<UUID, Location> blockPlacements = new ConcurrentHashMap<>();
    private Map<UUID, Boolean> testingPlayers = new ConcurrentHashMap<>();
    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        if (event.getPlayer().hasPermission("gungens.build.bypass") && !testingPlayers.containsKey(event.getPlayer().getUniqueId())) return;

        if (GunGens.instance.locationWriteBuffer == null) {
            event.setCancelled(true);
            return;
        }

        Player p = event.getPlayer();
        PlayerBlockTracker.track(event.getBlock());
        GunGens.instance.locationWriteBuffer.enqueue(p.getUniqueId(), event.getBlockPlaced().getLocation(), event.getBlockPlaced());
    }
    @EventHandler
    public void onChat(AsyncPlayerChatEvent event) {
        if (event.getMessage().startsWith("testpl")) {
            testingPlayers.put(event.getPlayer().getUniqueId(), true);
            event.getPlayer().sendMessage("Test started!");
            event.getPlayer().sendMessage("Type \"endtest\" to end the test.");
        } else if (event.getMessage().startsWith("endtest")) {
            testingPlayers.remove(event.getPlayer().getUniqueId());
            event.getPlayer().sendMessage("Test ended!");
        }
    }

}

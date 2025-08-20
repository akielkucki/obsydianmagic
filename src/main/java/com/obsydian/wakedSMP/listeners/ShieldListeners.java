package com.obsydian.wakedSMP.listeners;

import com.obsydian.wakedSMP.WakedSMP;
import com.obsydian.wakedSMP.libs.Keys;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Map;

public class ShieldListeners implements Listener {
    @EventHandler
    public void onShieldBlock(PlayerInteractEvent event) {
        if (event.getPlayer().getInventory().getItemInMainHand().getItemMeta() == null) return;
        if (!event.getPlayer().getInventory().getItemInMainHand().getItemMeta().getPersistentDataContainer().has(Keys.ICE_SHIELD)) return;
        if (!event.getAction().toString().contains("RIGHT_CLICK")) return;
        createIceHalfCircle(event.getPlayer(), 10);
    }
    public void createIceHalfCircle(Player p, int R) {
        final double BAND = 360; // thickness around the arc (in blocks^2)

        Location base = p.getLocation();
        World w = base.getWorld();

        // Flat forward; ignore pitch so the arch is vertical
        Vector f = base.getDirection().setY(0).normalize();
        Vector up = new Vector(0, 1, 0);

        base = new Location(w, base.getBlockX() + 0.5, base.getBlockY(), base.getBlockZ() + 0.5);

        Map<Location, Block> prev = new HashMap<>();

        int r2 = R * R;
        for (int a = 0; a <= R; a++) {        // a: forward distance (>=0 keeps front half)
            for (int h = 0; h <= R; h++) {    // h: height (top half; use -R..R for a full vertical semicircle)
                int d2 = a * a + h * h;
                if (Math.abs(d2 - r2) <= BAND) { // near the circle
                    Location loc = base.clone().add(f.clone().multiply(a)).add(0, h, 0);
                    Block b = w.getBlockAt(loc);
                    prev.put(b.getLocation(), b);
                    b.setType(Material.ICE, false);
                }
            }
        }

        // revert after 30 ticks
        Bukkit.getScheduler().runTaskLater(WakedSMP.instance, () -> {
            prev.forEach((loc, data) -> {
                loc.getBlock().setType(data.getType());
                loc.getBlock().setBlockData(data.getBlockData());
            });
        }, 30L);
    }

}

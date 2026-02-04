package com.obsydian.gungens.listeners;

import com.obsydian.gungens.GunGens;
import com.obsydian.gungens.libs.ItemSerializer;
import com.obsydian.gungens.libs.Keys;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

public class GunGensListeners implements Listener {
    private static final Logger log = LoggerFactory.getLogger(GunGensListeners.class);

    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        event.setRespawnLocation(event.getPlayer().getWorld().getSpawnLocation());
    }
    @EventHandler
    public void onPlayerChat(AsyncPlayerChatEvent event) {
        if (event.getMessage().equalsIgnoreCase("[item]")) {
            ItemStack item = event.getPlayer().getInventory().getItemInMainHand();

            if (item == null || item.getType() == Material.AIR) return;

            ItemMeta meta = item.getItemMeta();
            Component displayName = (meta.hasDisplayName()
                    ? meta.displayName()
                    : Component.translatable(item.translationKey()))
                    .color(NamedTextColor.GOLD);

            Component amount = Component.text(" x" + item.getAmount(), NamedTextColor.YELLOW);

            // Build hover text
            AtomicReference<Component> hover = new AtomicReference<>(Component.empty());

            // Material + amount
            hover.set(hover.get().append(displayName)
                    .append(Component.text(" (" + item.getAmount() + ")", NamedTextColor.GRAY))
                    .append(Component.newline()));

            // Lore
            if (meta.hasLore()) {
                hover.set(hover.get().append(Component.text("Lore:", NamedTextColor.DARK_PURPLE))
                        .append(Component.newline()));
                List<Component> lore = meta.lore();
                if (lore != null) {
                    for (Component line : lore) {
                        hover.set(hover.get().append(line).append(Component.newline()));
                    }
                }
            }

            // Enchants
            if (meta.hasEnchants()) {
                hover.set(hover.get().append(Component.text("Enchantments:", NamedTextColor.AQUA))
                        .append(Component.newline()));
                meta.getEnchants().forEach((ench, level) -> {
                    hover.set(hover.get().append(Component.text(ench.getKey().getKey() + " " + level,
                                    NamedTextColor.BLUE))
                            .append(Component.newline()));
                });
            }

            // Main broadcast component with hover
            Component message = Component.text(event.getPlayer().getName() + " is holding: ")
                    .append(displayName)
                    .append(amount)
                    .hoverEvent(HoverEvent.showText(hover.get()));

            Bukkit.getServer().broadcast(message);

            event.setCancelled(true); // cancel original [item] message
        }
    }
    @EventHandler
    public void onShulkerInteract(PlayerInteractEvent event) {
        if (event.getItem() == null) return;
        if (!event.getAction().toString().contains("RIGHT_CLICK")) return;
        if (event.getItem().getType() == Material.SHULKER_BOX) {
            Player player = event.getPlayer();
            if (player.getInventory().getItemInMainHand().getType() != Material.SHULKER_BOX) return;
            event.setCancelled(true);
            Inventory inventory = Bukkit.createInventory(null, 9*4, "Personal Box");
            player.openInventory(inventory);
            var pdc = player.getInventory().getItemInMainHand().getItemMeta().getPersistentDataContainer();
            try {
                String b64 = pdc.get(Keys.INVENTORY, PersistentDataType.STRING);
                ItemStack[] contents = ItemSerializer.itemStackArrayFromBase64(b64);
                inventory.setContents(contents);
            } catch (Exception e) {
                log.error("Failed to load inventory for player {} {}", player.getName(), e.getMessage());
            }
            player.playSound(player.getLocation(), "block.note_block.pling", 1.0f, 1.0f);
        }
    }
    @EventHandler
    public void onShulkerClose(InventoryCloseEvent event) throws IOException {
        if (event.getView().getTitle().equals("Personal Box")) {
            Player player = (Player) event.getPlayer();
            Inventory inventory = event.getInventory();
            ItemStack[] contents = inventory.getContents();
            String b64 = ItemSerializer.itemStackArrayToBase64(contents);
            ItemMeta meta = player.getInventory().getItemInMainHand().getItemMeta();
            var pdc = meta.getPersistentDataContainer();
            pdc.set(Keys.INVENTORY, PersistentDataType.STRING, b64);
            player.getInventory().getItemInMainHand().setItemMeta(meta);
            player.playSound(player.getLocation(), "block.note_block.pling", 1.0f, 0.8f);
        }
    }
    private final Map<UUID, ItemStack> savedChest = new ConcurrentHashMap<>();
    private NamespacedKey TEMP_ELYTRA;

    public GunGensListeners() {
        TEMP_ELYTRA = new NamespacedKey(GunGens.instance, "temp_elytra");
    }
    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        if (e.getTo() == null) return;

        // Only react on block-to-block moves to cut spam
        if (e.getFrom().getBlockX() == e.getTo().getBlockX()
                && e.getFrom().getBlockY() == e.getTo().getBlockY()
                && e.getFrom().getBlockZ() == e.getTo().getBlockZ()) return;

        Player p = e.getPlayer();
        Location to = e.getTo();
        Block below = to.getWorld().getBlockAt(to.getBlockX(), to.getBlockY(), to.getBlockZ());

        // TAKEOFF: step on heavy plate above cliff height
        if (p.getLocation().getY() > 73
                && below.getType() == Material.HEAVY_WEIGHTED_PRESSURE_PLATE
                && !isWearingTempElytra(p)) {

            // Save original once
            savedChest.putIfAbsent(p.getUniqueId(), cloneOrNull(p.getInventory().getChestplate()));

            // Give marked temp elytra
            ItemStack elytra = new ItemStack(Material.ELYTRA, 1);
            ItemMeta meta = elytra.getItemMeta();
            meta.getPersistentDataContainer().set(TEMP_ELYTRA, PersistentDataType.BYTE, (byte) 1);
            elytra.setItemMeta(meta);

            p.getInventory().setChestplate(elytra);
            Component text = Component.text("You've been given an elytra! Have a safe trip down (:")
                    .color(TextColor.color(255, 170, 0));
            p.sendMessage(text);
            return;
        }

        // LANDING: wearing our temp elytra, below target height, on solid ground
        if (isWearingTempElytra(p)
                && p.getLocation().getY() < 73
                && isSolidGround(e.getTo())) {

            ItemStack prev = savedChest.remove(p.getUniqueId());
            p.getInventory().setChestplate(prev); // may be null
        }
    }

    private boolean isWearingTempElytra(Player p) {
        ItemStack cp = p.getInventory().getChestplate();
        if (cp == null || cp.getType() != Material.ELYTRA) return false;
        ItemMeta m = cp.getItemMeta();
        return m != null && m.getPersistentDataContainer().has(TEMP_ELYTRA, PersistentDataType.BYTE);
    }

    private boolean isSolidGround(Location to) {
        Block b = to.getBlock().getRelative(0, -1, 0);
        // Avoid carpets/slabs: require non-passable, full-ish block
        return !b.isPassable() && b.getType().isSolid();
    }

    private ItemStack cloneOrNull(ItemStack it) {
        return it == null ? new ItemStack(Material.AIR) : it.clone();
    }

    // Optional hygiene so you don't leak saved items if something interrupts
    @EventHandler
    public void onQuit(org.bukkit.event.player.PlayerQuitEvent e) {
        savedChest.remove(e.getPlayer().getUniqueId());
    }
    @EventHandler
    public void onDeath(org.bukkit.event.entity.PlayerDeathEvent e) {
        savedChest.remove(e.getEntity().getUniqueId());
    }
    @EventHandler
    public void onInventroyClick(InventoryClickEvent e) {
        if (!e.getCurrentItem().hasItemMeta()) return;
        if (e.getCurrentItem().getItemMeta().getPersistentDataContainer().has(TEMP_ELYTRA, PersistentDataType.BYTE)) {
            e.setCancelled(true);
            e.getWhoClicked().sendMessage("You can't do that!");
        }
    }
}


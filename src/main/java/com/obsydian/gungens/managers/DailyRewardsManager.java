package com.obsydian.gungens.managers;

import com.obsydian.gungens.GunGens;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public class DailyRewardsManager implements Listener {
    public static final DailyRewardsManager instance = new DailyRewardsManager();

    private final NamespacedKey DAY_KEY = new NamespacedKey(GunGens.instance, "daily_day");

    private DailyRewardsManager() {
        Bukkit.getPluginManager().registerEvents(this, GunGens.instance);
    }

    /* ---------- Utility: menu holder with per-slot callbacks ---------- */
    private static final class ClickMenu implements InventoryHolder {
        private final Inventory inv;
        private final Map<Integer, Function<InventoryClickEvent, Boolean>> callbacks = new HashMap<>();
        ClickMenu(Component title, int size) { this.inv = Bukkit.createInventory(this, size, title); }
        @Override public Inventory getInventory() { return inv; }
        void setItem(int slot, ItemStack item, Function<InventoryClickEvent, Boolean> cb) {
            inv.setItem(slot, item);
            if (cb != null) callbacks.put(slot, cb);
        }
        boolean handle(InventoryClickEvent e) {
            int slot = e.getRawSlot();
            var cb = callbacks.get(slot);
            if (cb == null) return false;
            e.setCancelled(true);
            cb.apply(e);
            return true;
        }
    }

    /* ---------- Item builders ---------- */
    private ItemStack createRewardDisplay(int day) {
        ItemStack item = new ItemStack(Material.ENDER_CHEST);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text("Day " + day).color(TextColor.color(255, 170, 0)));
        // persist the day on the item to avoid parsing names later
        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        pdc.set(DAY_KEY, PersistentDataType.INTEGER, day);
        item.setItemMeta(meta);
        return item;
    }

    private int getDayFrom(ItemStack stack) {
        if (stack == null || !stack.hasItemMeta()) return -1;
        Integer day = stack.getItemMeta().getPersistentDataContainer().get(DAY_KEY, PersistentDataType.INTEGER);
        return day == null ? -1 : day;
    }

    /* ---------- Public API ---------- */
    public void openInventoryForPlayer(Player player) {
        Component title = Component.text("Daily Rewards").color(TextColor.color(0x00FF83));
        ClickMenu menu = new ClickMenu(title, 27);

        for (int i = 0; i < 27; i++) {
            final int day = i + 1;
            ItemStack display = createRewardDisplay(day);
            menu.setItem(i, display, (event) -> {
                Player p = (Player) event.getWhoClicked();
                giveReward(p, day);
                p.playSound(p.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1f, 1.2f);
                p.closeInventory();
                return true;
            });
        }

        player.openInventory(menu.getInventory());
        playSfx(player);
    }

    public void openAdminGui(Player player) {
        Component title = Component.text("Daily Rewards Admin").color(TextColor.color(0x00FF83));
        ClickMenu menu = new ClickMenu(title, 27);

        for (int i = 0; i < 27; i++) {
            final int day = i + 1;
            ItemStack display = createRewardDisplay(day);
            menu.setItem(i, display, (event) -> {
                openSubAdminInventory(player, day);
                return true;
            });
        }

        player.openInventory(menu.getInventory());
    }

    public void openSubAdminInventory(Player player, int day) {
        ClickMenu sub = new ClickMenu(
                Component.text("Editing Day " + day).color(TextColor.color(0x00FF83)), 27
        );

        // Example admin controls (fill these out with real actions)
        ItemStack setReward = new ItemStack(Material.ANVIL);
        ItemMeta meta = setReward.getItemMeta();
        meta.displayName(Component.text("Set Reward for Day " + day));
        setReward.setItemMeta(meta);

        sub.setItem(13, setReward, (e) -> {
            player.sendMessage(Component.text("Opening reward editor for day " + day));
            // TODO: open another menu / prompt / chat flow
            return true;
        });

        player.openInventory(sub.getInventory());
    }

    public void giveReward(Player player, int day) {
        // TODO: your actual reward logic. Example:
        player.getInventory().addItem(new ItemStack(Material.DIAMOND, Math.min(64, day)));
        player.sendMessage(Component.text("Claimed Day " + day + " reward!"));
    }

    /* ---------- Thin wrapper matching your earlier API ---------- */
    public void createClickableItem(Inventory inventory, int slot, ItemStack item,
                                    Function<InventoryClickEvent, Boolean> callback) {
        if (!(inventory.getHolder() instanceof ClickMenu menu)) {
            // Safety: if not our menu, just set item
            inventory.setItem(slot, item);
            return;
        }
        menu.setItem(slot, item, callback);
    }

    /* ---------- Events ---------- */
    @EventHandler
    public void onInventoryClick(InventoryClickEvent e) {
        if (!(e.getInventory().getHolder() instanceof ClickMenu menu)) return;
        // Only handle top inventory clicks
        if (e.getClickedInventory() != e.getView().getTopInventory()) return;
        menu.handle(e);
    }

    /* ---------- SFX / scheduler ---------- */
    private void playSfx(Player player) {
        player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BELL, 1f, 1f);
        delay(() -> player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BELL, 1f, 2f), 20);
        delay(() -> player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BIT, 1f, 1.5f), 30);
    }

    private void delay(Runnable task, long delayTicks) {
        Bukkit.getScheduler().runTaskLater(GunGens.instance, task, delayTicks);
    }
}

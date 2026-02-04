package com.obsydian.gungens.mana;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class ManaUtils {
    private ManaUtils() {}

    // --- Tunables ---
    public static final int MAX_MANA = 100;
    public static final int REGEN_PER_TICK = 1;          // mana per tick when eligible
    public static final long TICK_PERIOD_TICKS = 2L;    // 1s
    public static final long COMBAT_COOLDOWN_MS = 8000;  // pause regen for 8s after hit/use

    // --- State ---
    private static final Map<UUID, Integer> mana = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> lastCombat = new ConcurrentHashMap<>();

    public static void init(org.bukkit.plugin.Plugin plugin) {
        Bukkit.getScheduler().runTaskTimer(plugin, ManaUtils::tick, TICK_PERIOD_TICKS, TICK_PERIOD_TICKS);
    }

    // --- Public API ---
    public static int get(Player p) { return mana.getOrDefault(p.getUniqueId(), MAX_MANA); }
    public static void set(Player p, int value) { mana.put(p.getUniqueId(), clamp(value)); }

    public static boolean consume(Player p, int cost) {
        int cur = get(p);
        if (cur < cost) {
            showInsufficient(p, cost);
            return false;
        }
        set(p, cur - cost);
        markCombat(p);
        showUse(p, cost);
        return true;
    }

    public static void markCombat(Player p) { lastCombat.put(p.getUniqueId(), System.currentTimeMillis()); }

    // --- Tick / Regen ---
    private static void tick() {
        long now = System.currentTimeMillis();
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (!canRegen(p, now)) {
                // still show bar while locked, so players see the timer state
                showBar(p, now);
                continue;
            }
            set(p, get(p) + REGEN_PER_TICK);
            showBar(p, now);
        }
    }

    private static boolean canRegen(Player p, long now) {
        Long last = lastCombat.get(p.getUniqueId());
        if (p.getInventory().getItemInOffHand().hasItemMeta()) {
            ItemStack offHand = p.getInventory().getItemInOffHand();
            if (offHand.getItemMeta().hasDisplayName() && offHand.getItemMeta().getDisplayName().contains("Mysterious Mushroom")) {
                return last == null || now - last >= COMBAT_COOLDOWN_MS/2;
            }
        }
        return last == null || now - last >= COMBAT_COOLDOWN_MS;
    }

    private static int clamp(int v) { return Math.max(0, Math.min(MAX_MANA, v)); }

    // --- HUD / SFX ---
    private static final int BAR_SEGMENTS = 20;
    private static final char SEG_CHAR = '█'; // looks good in vanilla font

    private static void showBar(Player p, long now) {
        int cur = get(p);
        boolean regen = canRegen(p, now);
        Component bar = progressBar(cur, MAX_MANA);
        Component status = Component.text(regen ? " ⟳" : " ⏳", regen ? NamedTextColor.AQUA : NamedTextColor.GRAY);
        Component text = Component.text("Mana ", NamedTextColor.GRAY)
                .append(Component.text(cur + "/" + MAX_MANA + " ", NamedTextColor.AQUA))
                .append(bar)
                .append(status);
        p.sendActionBar(text);
    }

    private static void showUse(Player p, int cost) {
        p.playSound(p, Sound.BLOCK_AMETHYST_BLOCK_STEP, 0.8f, 1.25f);
        long now = System.currentTimeMillis();
        Component text = Component.text("-" + cost + " mana • ", NamedTextColor.AQUA)
                .append(progressBar(get(p), MAX_MANA))
                .append(Component.text(canRegen(p, now) ? " ⟳" : " ⏳",
                        canRegen(p, now) ? NamedTextColor.AQUA : NamedTextColor.GRAY));
        p.sendActionBar(text);
    }

    private static void showInsufficient(Player p, int need) {
        p.playSound(p, Sound.BLOCK_NOTE_BLOCK_BIT, 0.8f, 0.7f);
        long now = System.currentTimeMillis();
        Component text = Component.text("Need " + need + " mana • ", NamedTextColor.RED)
                .append(progressBar(get(p), MAX_MANA))
                .append(Component.text(canRegen(p, now) ? " ⟳" : " ⏳",
                        canRegen(p, now) ? NamedTextColor.AQUA : NamedTextColor.GRAY));
        p.sendActionBar(text);
    }

    // Build a colored segment bar (filled aqua → empty dark gray)
    private static Component progressBar(int cur, int max) {
        int filled = (int) Math.round((cur / (double) max) * BAR_SEGMENTS);
        if (filled < 0) filled = 0; if (filled > BAR_SEGMENTS) filled = BAR_SEGMENTS;

        Component c = Component.empty();
        for (int i = 0; i < BAR_SEGMENTS; i++) {
            boolean on = i < filled;
            // slight left→right gradient for filled segments
            int shade = 0x00C8FF - (int) ((i / (double) Math.max(1, filled)) * 0x003080);
            TextColor col = on ? TextColor.color(Math.max(0x0088BF, shade)) : TextColor.color(0x2B2B2B);
            c = c.append(Component.text(SEG_CHAR).color(col));
        }
        return c;
    }


    // Join/Quit helpers
    public static void initPlayer(Player p) { mana.putIfAbsent(p.getUniqueId(), MAX_MANA); }
    public static void clear(Player p) { mana.remove(p.getUniqueId()); lastCombat.remove(p.getUniqueId()); }
}

package com.obsydian.wakedSMP.mana;

import com.obsydian.wakedSMP.ManaTasks;
import com.obsydian.wakedSMP.WakedSMP;
import com.obsydian.wakedSMP.listeners.SwordListeners;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class ManaUtils {
    public static Map<UUID, Integer> mana = new ConcurrentHashMap<>();
    public static final int MAX_MANA = 100;
    public static final int MANA_REGEN_AMOUNT = 3; // Fixed regeneration amount
    public static final long REGEN_DELAY = 3000; // 3 seconds after last ability use
    public static final long DISPLAY_INTERVAL = 2000; // Show mana every 2 seconds
    public static Map<UUID, Long> lastHitTimes = new ConcurrentHashMap<>();

    public static void showManaRegeneration(Player player, int currentMana) {
        Component manaBar = createManaBar(currentMana);
        Component regenIndicator = Component.text(" ↑").color(TextColor.color(0x00FF00));
        Component manaText = Component.text(String.format(" %d/%d", currentMana, MAX_MANA))
                .color(getManaColor(currentMana));

        player.sendActionBar(manaBar.append(regenIndicator).append(manaText));

        // Optional: Play subtle regeneration sound
        player.playSound(player.getLocation(), Sound.BLOCK_BEACON_AMBIENT, 0.1f, 2.0f);
    }

    public static void showManaDisplay(Player player, int currentMana, boolean isUsingAbility) {
        Component manaBar = createManaBar(currentMana);
        Component manaText = Component.text(String.format(" %d/%d", currentMana, MAX_MANA))
                .color(getManaColor(currentMana));

        if (isUsingAbility) {
            Component usageIndicator = Component.text(" ⚡").color(TextColor.color(0xFFAA00));
            player.sendActionBar(manaBar.append(usageIndicator).append(manaText));
        } else {
            player.sendActionBar(manaBar.append(manaText));
        }
    }

    private static Component createManaBar(int currentMana) {
        int filledBars = (currentMana * 15) / MAX_MANA; // 15 character bar for compactness
        int emptyBars = 15 - filledBars;

        Component filledPortion = Component.text("█".repeat(filledBars))
                .color(getManaColor(currentMana));
        Component emptyPortion = Component.text("░".repeat(emptyBars))
                .color(TextColor.color(0x444444));

        return filledPortion.append(emptyPortion);
    }

    private static TextColor getManaColor(int currentMana) {
        if (currentMana >= 80) return TextColor.color(0x00FF00);      // Bright Green
        if (currentMana >= 60) return TextColor.color(0x88FF00);      // Yellow-Green
        if (currentMana >= 40) return TextColor.color(0xFFFF00);      // Yellow
        if (currentMana >= 25) return TextColor.color(0xFF8800);      // Orange
        if (currentMana >= 10) return TextColor.color(0xFF4400);      // Red-Orange
        return TextColor.color(0xFF0000);                             // Red
    }

    // Static utility methods for external use
    public static void showManaUsage(Player player, int manaCost) {
        int currentMana = mana.getOrDefault(player.getUniqueId(), MAX_MANA);

        showManaDisplay(player, Math.max(0, currentMana - manaCost), true);
    }

    public static void showInsufficientMana(Player player, int required) {
        int currentMana = mana.getOrDefault(player.getUniqueId(), MAX_MANA);

        Component warning = Component.text("⚠ Need " + required + " mana! ")
                .color(TextColor.color(0xFF0000));
        Component current = Component.text("(" + currentMana + "/" + MAX_MANA + ")")
                .color(TextColor.color(0xFF4444));

        player.sendActionBar(warning.append(current));
        player.playSound(player.getLocation(), org.bukkit.Sound.ENTITY_VILLAGER_NO, 0.3f, 1.5f);
    }
    public static void cleanupDisconnectedPlayers() {
        ManaUtils.lastHitTimes.entrySet().removeIf(entry -> {
            Player player = WakedSMP.instance.getServer().getPlayer(entry.getKey());
            if (player == null) {
                mana.remove(entry.getKey());
                return true;
            }
            return false;
        });
    }
    // Utility methods for external access
    public static int getPlayerMana(Player player) {
        return mana.getOrDefault(player.getUniqueId(), MAX_MANA);
    }

    public static void setPlayerMana(Player player, int amount) {
        mana.put(player.getUniqueId(), Math.max(0, Math.min(MAX_MANA, amount)));
    }

    public static void addPlayerMana(Player player, int amount) {
        UUID playerId = player.getUniqueId();
        mana.compute(playerId, (uuid, currentMana) -> {
            if (currentMana == null) currentMana = MAX_MANA;
            return Math.max(0, Math.min(MAX_MANA, currentMana + amount));
        });
    }
}

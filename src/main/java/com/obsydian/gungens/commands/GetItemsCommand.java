package com.obsydian.gungens.commands;

import com.obsydian.gungens.libs.Items;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class GetItemsCommand implements CommandExecutor {

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String @NotNull [] strings) {
        if (!(commandSender instanceof Player player)) {
            commandSender.sendMessage("This command can only be used by players.");
            return true;
        }

        if (!player.isOp()) {
            player.sendMessage(Component.text("You must be an operator to use this command.")
                    .color(TextColor.color(0xFF5555)));
            return true;
        }

        player.getInventory().addItem(
                Items.explosiveArrow.clone(),
                Items.flintPickaxe.clone(),
                Items.obsidianPickaxe.clone(),
                Items.obsidianSword.clone(),
                Items.iceShield.clone(),
                Items.goldStaff.clone(),
                Items.stardustStaff.clone(),
                Items.coalStaff.clone()
        );

        player.sendMessage(Component.text("You received all GunGens items!")
                .color(TextColor.color(0x55FF55)));

        return true;
    }
}

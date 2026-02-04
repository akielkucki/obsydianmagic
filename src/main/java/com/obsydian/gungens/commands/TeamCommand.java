package com.obsydian.gungens.commands;

import com.obsydian.gungens.GunGens;
import com.obsydian.gungens.managers.TeamManager;
import com.obsydian.gungens.models.Team;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import static net.kyori.adventure.text.Component.text;
import static net.kyori.adventure.text.format.NamedTextColor.*;

public class TeamCommand implements TabExecutor {
    private static final Component PREFIX =
            text("⟢ ", GOLD)
                    .append(text("Team", GOLD, TextDecoration.BOLD))
                    .append(text(" | ", NamedTextColor.DARK_GRAY));

    private static final long INVITE_TTL_MS = 60_000L;

    private static final class Invite {
        final UUID inviter;
        final Team team;
        final long expiresAt;
        Invite(UUID inviter, Team team, long expiresAt) {
            this.inviter = inviter; this.team = team; this.expiresAt = expiresAt;
        }
        boolean expired() { return System.currentTimeMillis() > expiresAt; }
    }

    // invitee -> invite
    private final Map<UUID, Invite> invites = new ConcurrentHashMap<>();

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command cmd,
                             @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player p)) {
            sender.sendMessage(PREFIX.append(text("Players only.", RED)));
            return true;
        }
        if (args.length == 0) {
            help(p, label);
            return true;
        }

        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "create" -> {
                if (TeamManager.hasTeam(p.getUniqueId())) { msg(p, RED, "You’re already in a team."); return true; }
                if (args.length < 2) { msg(p, YELLOW, "Usage: /" + label + " create <name>"); return true; }

                String name = String.join(" ", Arrays.copyOfRange(args, 1, args.length)).trim();
                if (name.isEmpty()) { msg(p, YELLOW, "Team name cannot be empty."); return true; }

                Team team = new Team(name, p.getUniqueId(), new ArrayList<>(List.of(p.getUniqueId())));
                TeamManager.setTeam(p.getUniqueId(), team);
                GunGens.instance.getServer().dispatchCommand(GunGens.instance.getServer().getConsoleSender(), String.format("lp user %s meta setsuffix 1 \"&7[%s&7]\"", p.getName(), team.getTeamName()));


                broadcast(team, text(p.getName(), GREEN).append(text(" created team ")).append(text(name, GOLD)));
            }
            case "disband" -> {
                Team team = TeamManager.getTeam(p.getUniqueId());
                if (team == null) { msg(p, RED, "You’re not in a team."); return true; }
                if (!team.getTeamLeader().equals(p.getUniqueId())) { msg(p, RED, "Only the leader can disband."); return true; }

                broadcast(team, text("Team ").append(text(team.getTeamName(), GOLD))
                        .append(text(" was disbanded by ")).append(text(p.getName(), RED)));

                // remove all mappings for members
                for (UUID id : new ArrayList<>(team.getTeamMembers())) {
                    GunGens.instance.getServer().dispatchCommand(GunGens.instance.getServer().getConsoleSender(), String.format("lp user %s meta setsuffix 1 \"\"", Bukkit.getPlayer(id).getName()));

                    TeamManager.disbandTeam(team);
                }
                team.getTeamMembers().clear();
            }
            case "invite" -> {
                Team team = TeamManager.getTeam(p.getUniqueId());
                if (team == null) { msg(p, RED, "Create a team first: /" + label + " create <name>"); return true; }
                if (!team.getTeamLeader().equals(p.getUniqueId())) { msg(p, RED, "Only the leader can invite."); return true; }
                if (args.length < 2) { msg(p, YELLOW, "Usage: /" + label + " invite <player>"); return true; }

                Player target = Bukkit.getPlayerExact(args[1]);
                if (target == null) { msg(p, RED, "Player not found."); return true; }
                if (TeamManager.hasTeam(target.getUniqueId())) { msg(p, RED, target.getName() + " is already in a team."); return true; }

                invites.put(target.getUniqueId(), new Invite(p.getUniqueId(), team, System.currentTimeMillis() + INVITE_TTL_MS));
                msg(p, GREEN, "Invite sent to " + target.getName() + ".");

                Component cta = text("[ACCEPT]", GREEN, TextDecoration.BOLD)
                        .clickEvent(ClickEvent.runCommand("/" + label + " accept"))
                        .append(text("  "))
                        .append(text("[DECLINE]", RED, TextDecoration.BOLD)
                                .clickEvent(ClickEvent.runCommand("/" + label + " decline")));
                target.sendMessage(PREFIX.append(
                        text(p.getName(), GOLD).append(text(" invited you to join "))
                                .append(text(team.getTeamName(), GOLD)).append(text("."))));
                target.sendMessage(cta);
                target.sendMessage(text("This invite expires in 60s.", GRAY));
            }
            case "accept" -> {
                Invite inv = invites.remove(p.getUniqueId());
                if (inv == null || inv.expired()) { msg(p, RED, "No pending invite."); return true; }
                if (TeamManager.hasTeam(p.getUniqueId())) { msg(p, RED, "You’re already in a team."); return true; }

                Team team = inv.team;
                team.getTeamMembers().add(p.getUniqueId());
                TeamManager.setTeam(p.getUniqueId(), team);
                GunGens.instance.getServer().dispatchCommand(GunGens.instance.getServer().getConsoleSender(), String.format("lp user %s meta setsuffix 1 \"&7[%s&7]\"", p.getName(), team.getTeamName()));
                broadcast(team, text(p.getName(), GREEN).append(text(" joined the team.")));
            }
            case "decline" -> {
                Invite inv = invites.remove(p.getUniqueId());
                if (inv == null) { msg(p, YELLOW, "No pending invite."); return true; }
                Player inviter = Bukkit.getPlayer(inv.inviter);
                if (inviter != null) inviter.sendMessage(PREFIX.append(text(p.getName(), YELLOW)).append(text(" declined the invite.")));
                msg(p, GRAY, "Invite declined.");
            }
            case "leave" -> {
                Team team = TeamManager.getTeam(p.getUniqueId());
                if (team == null) { msg(p, RED, "You’re not in a team."); return true; }
                if (team.getTeamLeader().equals(p.getUniqueId())) { msg(p, RED, "Leader must /" + label + " disband."); return true; }

                TeamManager.removePlayer(p.getUniqueId(), team);
                GunGens.instance.getServer().dispatchCommand(GunGens.instance.getServer().getConsoleSender(), String.format("lp user %s meta setsuffix 1 \"\"", p.getName()));

                broadcast(team, text(p.getName(), YELLOW).append(text(" left the team.")));
            }
            case "kick" -> {
                Team team = TeamManager.getTeam(p.getUniqueId());
                if (team == null) { msg(p, RED, "You’re not in a team."); return true; }
                if (!team.getTeamLeader().equals(p.getUniqueId())) { msg(p, RED, "Only the leader can kick."); return true; }
                if (args.length < 2) { msg(p, YELLOW, "Usage: /" + label + " kick <player>"); return true; }

                Player target = Bukkit.getPlayerExact(args[1]);
                if (target == null) { msg(p, RED, "Player not found or not online."); return true; }

                Team targetTeam = TeamManager.getTeam(target.getUniqueId());
                if (targetTeam == null || targetTeam != team) { msg(p, RED, target.getName() + " is not in your team."); return true; }
                if (target.getUniqueId().equals(team.getTeamLeader())) { msg(p, RED, "You can't kick the leader."); return true; }

                // remove from team + mapping
                TeamManager.removePlayer(target.getUniqueId(), team);

                // notify
                target.sendMessage(PREFIX.append(
                        text("You were kicked from ", RED)
                                .append(text(team.getTeamName(), GOLD))
                                .append(text(" by "))
                                .append(text(p.getName(), RED))
                ));
                broadcast(team, text(target.getName(), YELLOW)
                        .append(text(" was kicked by "))
                        .append(text(p.getName(), RED))
                        .append(text(".")));
            }

            case "info" -> {
                Team team = TeamManager.getTeam(p.getUniqueId());
                if (team == null) { msg(p, RED, "You’re not in a team."); return true; }

                String owner = Optional.ofNullable(Bukkit.getPlayer(team.getTeamLeader()))
                        .map(Player::getName)
                        .orElse(team.getTeamLeader().toString().substring(0, 8));

                List<String> names = team.getTeamMembers().stream()
                        .map(id -> {
                            Player pl = Bukkit.getPlayer(id);
                            return pl != null ? pl.getName() : id.toString().substring(0, 8);
                        }).sorted().collect(Collectors.toList());

                Component line = text("Team ", GRAY)
                        .append(text(team.getTeamName(), GOLD, TextDecoration.BOLD))
                        .append(text(" | Leader: ", GRAY)).append(text(owner, AQUA))
                        .append(text(" | Members: ", GRAY))
                        .append(text(String.join(", ", names), WHITE));

                p.sendMessage(PREFIX.append(line));
            }
            case "list" -> {
                // compress players->team map into unique teams (online only)
                Map<Team, Boolean> uniq = new LinkedHashMap<>();
                Bukkit.getOnlinePlayers().forEach(pl -> {
                    Team t = TeamManager.getTeam(pl.getUniqueId());
                    if (t != null) uniq.putIfAbsent(t, true);
                });

                if (uniq.isEmpty()) { msg(p, GRAY, "No teams online."); return true; }
                msg(p, GOLD, "Teams online:");
                for (Team t : uniq.keySet()) {
                    String owner = Optional.ofNullable(Bukkit.getPlayer(t.getTeamLeader()))
                            .map(Player::getName).orElse(t.getTeamLeader().toString().substring(0, 8));
                    p.sendMessage(text(" • ", DARK_GRAY)
                            .append(text(t.getTeamName(), GOLD))
                            .append(text(" (", DARK_GRAY))
                            .append(text("leader: ", GRAY)).append(text(owner, AQUA))
                            .append(text(" | members: ", GRAY)).append(text(String.valueOf(t.getTeamMembers().size()), WHITE))
                            .append(text(")", DARK_GRAY)));
                }
            }
            default -> help(p, label);
        }
        return true;
    }

    private void help(Player p, String label) {
        p.sendMessage(PREFIX.append(text("Commands:", GOLD)));
        p.sendMessage(text(" /" + label + " create <name>", GRAY));
        p.sendMessage(text(" /" + label + " disband", GRAY));
        p.sendMessage(text(" /" + label + " invite <player>", GRAY));
        p.sendMessage(text(" /" + label + " accept | decline", GRAY));
        p.sendMessage(text(" /" + label + " leave", GRAY));
        p.sendMessage(text(" /" + label + " info", GRAY));
        p.sendMessage(text(" /" + label + " list", GRAY));
    }

    private void msg(CommandSender s, NamedTextColor color, String m) {
        s.sendMessage(PREFIX.append(text(m, color)));
    }

    private void broadcast(Team team, Component message) {
        for (UUID id : team.getTeamMembers()) {
            Player pl = Bukkit.getPlayer(id);
            if (pl != null) pl.sendMessage(PREFIX.append(message));
        }
    }

    // --- Tab completion ---
    @Override
    public @NotNull List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                               @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1) {
            return Arrays.asList("create","disband","invite","accept","decline","leave","info","list")
                    .stream().filter(s -> s.startsWith(args[0].toLowerCase(Locale.ROOT))).toList();
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("invite")) {
            return Bukkit.getOnlinePlayers().stream().map(Player::getName)
                    .filter(n -> n.toLowerCase(Locale.ROOT).startsWith(args[1].toLowerCase(Locale.ROOT)))
                    .toList();
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("kick") && sender instanceof Player pl) {
            Team t = TeamManager.getTeam(pl.getUniqueId());
            if (t != null) {
                return t.getTeamMembers().stream()
                        .filter(id -> !id.equals(pl.getUniqueId()))
                        .map(Bukkit::getPlayer)
                        .filter(Objects::nonNull)
                        .map(Player::getName)
                        .filter(n -> n.toLowerCase(Locale.ROOT).startsWith(args[1].toLowerCase(Locale.ROOT)))
                        .toList();
            }
        }

        return Collections.emptyList();
    }
}

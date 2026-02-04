package com.obsydian.gungens.managers;

import com.obsydian.gungens.GunGens;
import com.obsydian.gungens.models.Team;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.stream.Collectors;

public class TeamManager {
    private static final Logger log = LoggerFactory.getLogger(TeamManager.class);
    private static Map<UUID, Team> teams = new HashMap<>();
    // mark dirty helpers



    public static Team getTeam(UUID uuid) {
        return teams.get(uuid);
    }
    public static List<Team> getTeams() {
        return List.copyOf(teams.values());
    }
    public static void loadAllTeams(List<Team> teamsToAdd) {
        teams.clear();
        teams.putAll(teamsToAdd.stream().collect(Collectors.toMap(Team::getTeamLeader, t -> t)));
        log.info("Loaded {} teams", teams.size());
    }
    public static void setTeam(UUID uuid, Team team) {
        teams.put(uuid, team);
        GunGens.instance.service.markDirty(team.getTeamLeader());

    }
    public static boolean hasTeam(UUID uuid) {
        return teams.containsKey(uuid);
    }

    // add this helper so an empty team is fully removed
    public static void disbandTeam(Team team) {
        GunGens.instance.service.markTeamDelete(team);
    }
    public static boolean isATeamMember(UUID p1, UUID p2) {
        if (!hasTeam(p1)) return false;
        if (!hasTeam(p2)) return false;
        Team t1 = getTeam(p1);
        Team t2 = getTeam(p2);
        return t1.getTeamMembers().contains(p2);
    }

    public static void addPlayer(Team team, UUID uuid) {
        team.getTeamMembers().add(uuid);
        GunGens.instance.service.markDirty(team.getTeamLeader());
    }
    public static void removePlayer(UUID uuid, Team team) {
        team.getTeamMembers().remove(uuid);
        if (team.getTeamMembers().isEmpty()) {
            disbandTeam(team);
        }
        GunGens.instance.service.markTeamUpsert(team);
    }


}

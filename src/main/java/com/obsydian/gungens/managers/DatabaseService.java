package com.obsydian.gungens.managers;


import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.dao.DaoManager;
import com.j256.ormlite.jdbc.JdbcConnectionSource;
import com.j256.ormlite.support.ConnectionSource;
import com.j256.ormlite.table.TableUtils;
import com.obsydian.gungens.GunGens;
import com.obsydian.gungens.models.Team;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;

public class DatabaseService {
    private final ConnectionSource cs;
    private final Dao<Team, UUID> teamDao;

    // track dirty users so we only write what changed
    private final ConcurrentHashMap<UUID, Boolean> dirty = new ConcurrentHashMap<>();
    private final ScheduledExecutorService saver = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "gungens-user-saver");
        t.setDaemon(true);
        return t;
    });

    public DatabaseService() {
        try {
            String url = GunGens.instance.databasePath; // e.g. jdbc:sqlite:... or jdbc:postgresql://...
            this.cs = new JdbcConnectionSource(url);
            this.teamDao = DaoManager.createDao(cs, Team.class);
            TableUtils.createTableIfNotExists(cs, Team.class);
            Bukkit.getLogger().log(Level.INFO, "DB connected: " + url);
            loadTeams();

        } catch (Exception e) {
            throw new RuntimeException("Failed to init DB", e);
        }

        // autosave every 60s (tune as needed)
        saver.scheduleAtFixedRate(this::safeFlushDirty, 60, 60, TimeUnit.SECONDS);
    }

    /** Load or create users for currently online players into cache. */
    public void loadTeams() throws SQLException {
        TeamManager.loadAllTeams(teamDao.queryForAll());
    }

    /** Mark a user as needing persistence. Call this whenever you mutate a User. */
    public void markDirty(UUID uuid) {
        if (uuid != null) dirty.put(uuid, Boolean.TRUE);
    }
    public void markRemoval(UUID uuid) {
        if (uuid != null) dirty.put(uuid, Boolean.FALSE);
    }

    public void flushDirtyTeams() {
        var upserts = new ArrayList<UUID>();
        var deletes = new ArrayList<UUID>();
        dirty.forEach((id, isUpsert) -> (isUpsert ? upserts : deletes).add(id));
        if (upserts.isEmpty() && deletes.isEmpty()) return;

        dirty.keySet().removeAll(upserts);
        dirty.keySet().removeAll(deletes);

        try {
            teamDao.callBatchTasks(() -> {
                // upserts
                for (UUID id : upserts) {
                    Team t = TeamManager.getTeam(id);
                    if (t != null) {
                        teamDao.createOrUpdate(t);
                    } else {
                        // team vanished; ensure no orphan row
                        int n = teamDao.deleteById(id);
                        if (n == 0) {
                            // fallback in case PK mismatch
                            teamDao.deleteBuilder()
                                    .where().eq("team_leader", id);
                            teamDao.deleteBuilder().delete();
                        }
                    }
                }
                // deletes
                for (UUID id : deletes) {
                    int n = teamDao.deleteById(id);
                    if (n == 0) {
                        // fallback
                        teamDao.deleteBuilder()
                                .where().eq("team_leader", id);
                        teamDao.deleteBuilder().delete();
                    }
                }
                return null;
            });
        } catch (Exception e) {
            upserts.forEach(id -> dirty.put(id, true));
            deletes.forEach(id -> dirty.put(id, false));
            throw new RuntimeException("flushDirtyTeams failed", e);
        }
    }


    public void markTeamUpsert(Team team) { dirty.put(team.getTeamLeader(), true); }
    public void markTeamDelete(Team team) { dirty.put(team.getTeamLeader(), false); }

    /** Safe wrapper for autosave thread. */
    private void safeFlushDirty() {
        flushDirtyTeams();
    }

    public void shutdown() {
        saver.shutdownNow();
        safeFlushDirty(); // final attempt
        try {
            cs.close();
        } catch (Exception ignore) {}
    }

}

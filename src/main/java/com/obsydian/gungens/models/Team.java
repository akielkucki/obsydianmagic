package com.obsydian.gungens.models;

import com.j256.ormlite.field.DataType;
import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@DatabaseTable(tableName = "teams")
public class Team implements Serializable {
    private static final long serialVersionUID = 1L;

    // PK = owner's UUID
    @DatabaseField(id = true, columnName = "team_leader", dataType = DataType.UUID, canBeNull = false)
    private UUID teamLeader;

    @DatabaseField(columnName = "team_name", canBeNull = false, unique = true)
    private String teamName;

    // Stored as a serialized blob (bytea)
    @DatabaseField(columnName = "team_members", canBeNull = false, dataType = DataType.SERIALIZABLE)
    private ArrayList<UUID> teamMembers = new ArrayList<>();

    public Team() {} // ORMLite needs no-arg

    public Team(String teamName, UUID teamLeader, List<UUID> teamMembers) {
        this.teamName = teamName;
        this.teamLeader = teamLeader;
        this.teamMembers = new ArrayList<>(teamMembers);
    }

    public UUID getTeamLeader() { return teamLeader; }
    public void setTeamLeader(UUID teamLeader) { this.teamLeader = teamLeader; }

    public String getTeamName() { return teamName; }
    public void setTeamName(String teamName) { this.teamName = teamName; }

    public List<UUID> getTeamMembers() { return teamMembers; }
    public void setTeamMembers(List<UUID> teamMembers) { this.teamMembers = new ArrayList<>(teamMembers); }
}

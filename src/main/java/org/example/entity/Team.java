package org.example.entity;

import java.time.LocalDateTime;

public class Team {

    private int teamId;
    private String teamName;
    private String leadName;
    private LocalDateTime createdAt;

    public Team() {
    }

    public Team(int teamId, String teamName, String leadName, LocalDateTime createdAt) {
        this.teamId = teamId;
        this.teamName = teamName;
        this.leadName = leadName;
        this.createdAt = createdAt;
    }

    public int getTeamId() {
        return teamId;
    }

    public void setTeamId(int teamId) {
        this.teamId = teamId;
    }

    public String getTeamName() {
        return teamName;
    }

    public void setTeamName(String teamName) {
        this.teamName = teamName;
    }

    public String getLeadName() {
        return leadName;
    }

    public void setLeadName(String leadName) {
        this.leadName = leadName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

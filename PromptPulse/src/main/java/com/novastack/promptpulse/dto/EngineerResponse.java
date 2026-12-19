
package com.novastack.promptpulse.dto;

public class EngineerResponse {

    private Long id;
    private String fullName;
    private String team;
    private Integer monthlyTokenLimit;
    private boolean active;

    public EngineerResponse(Long id, String fullName, String team,
                            Integer monthlyTokenLimit, boolean active) {
        this.id = id;
        this.fullName = fullName;
        this.team = team;
        this.monthlyTokenLimit = monthlyTokenLimit;
        this.active = active;
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getTeam() {
        return team;
    }

    public Integer getMonthlyTokenLimit() {
        return monthlyTokenLimit;
    }

    public boolean isActive() {
        return active;
    }
}


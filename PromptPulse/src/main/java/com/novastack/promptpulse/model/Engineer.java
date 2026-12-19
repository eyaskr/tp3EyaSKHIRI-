package com.novastack.promptpulse.model;
import jakarta.persistence.*;
import java.util.List;
import java.util.ArrayList;
@Entity
@Table(name = "engineers")
public class Engineer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name")
    private String fullName;

    private String team;

    @Column(name = "monthly_token_limit")
    private Integer monthlyTokenLimit;

    private boolean active;

    public Engineer() {
    }

    public Engineer(String fullName, String team,
                    Integer monthlyTokenLimit, boolean active) {
        this.fullName = fullName;
        this.team = team;
        this.monthlyTokenLimit = monthlyTokenLimit;
        this.active = active;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getTeam() {
        return team;
    }

    public void setTeam(String team) {
        this.team = team;
    }

    public Integer getMonthlyTokenLimit() {
        return monthlyTokenLimit;
    }

    public void setMonthlyTokenLimit(Integer monthlyTokenLimit) {
        this.monthlyTokenLimit = monthlyTokenLimit;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
    @OneToMany(mappedBy = "engineer")
    private List<UsageLog> usageLogs = new ArrayList<>();

    @ManyToMany
    @JoinTable(
            name = "engineer_models",
            joinColumns = @JoinColumn(name = "engineer_id"),
            inverseJoinColumns = @JoinColumn(name = "model_id")
    )
    private List<LlmModel> models = new ArrayList<>();

    public List<UsageLog> getUsageLogs() {
        return usageLogs;
    }

    public void setUsageLogs(List<UsageLog> usageLogs) {
        this.usageLogs = usageLogs;
    }

    public List<LlmModel> getModels() {
        return models;
    }

    public void setModels(List<LlmModel> models) {
        this.models = models;
    }
}


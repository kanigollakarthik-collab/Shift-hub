package edu.sst.volunteershifthub.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Response DTO representing a persisted organizer profile.
 */
public class OrganizerProfileResponse {

    private Long id;
    private String organizationName;
    private String email;
    private String mission;
    private List<String> causes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public OrganizerProfileResponse() {
    }

    public OrganizerProfileResponse(
            Long id,
            String organizationName,
            String email,
            String mission,
            List<String> causes,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {
        this.id = id;
        this.organizationName = organizationName;
        this.email = email;
        this.mission = mission;
        this.causes = causes;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMission() {
        return mission;
    }

    public void setMission(String mission) {
        this.mission = mission;
    }

    public List<String> getCauses() {
        return causes;
    }

    public void setCauses(List<String> causes) {
        this.causes = causes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}

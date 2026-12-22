package edu.sst.volunteershifthub.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Response DTO representing a persisted volunteer shift listing with bounded owner metadata.
 */
public class VolunteerShiftResponse {

    private Long id;
    private String title;
    private String description;
    private List<String> causeTags;
    private Long ownerId;
    private String ownerOrganizationName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public VolunteerShiftResponse() {
    }

    public VolunteerShiftResponse(
            Long id,
            String title,
            String description,
            List<String> causeTags,
            Long ownerId,
            String ownerOrganizationName,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.causeTags = causeTags;
        this.ownerId = ownerId;
        this.ownerOrganizationName = ownerOrganizationName;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getCauseTags() {
        return causeTags;
    }

    public void setCauseTags(List<String> causeTags) {
        this.causeTags = causeTags;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public String getOwnerOrganizationName() {
        return ownerOrganizationName;
    }

    public void setOwnerOrganizationName(String ownerOrganizationName) {
        this.ownerOrganizationName = ownerOrganizationName;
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

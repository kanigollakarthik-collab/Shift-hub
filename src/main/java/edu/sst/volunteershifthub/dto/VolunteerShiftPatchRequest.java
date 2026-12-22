package edu.sst.volunteershifthub.dto;

import java.util.List;

/**
 * Request payload for partial update (PATCH) of a volunteer shift listing; null fields remain unchanged.
 */
public class VolunteerShiftPatchRequest {

    private String title;
    private String description;
    private List<String> causeTags;
    private Long ownerId;

    public VolunteerShiftPatchRequest() {
    }

    public VolunteerShiftPatchRequest(String title, String description, List<String> causeTags, Long ownerId) {
        this.title = title;
        this.description = description;
        this.causeTags = causeTags;
        this.ownerId = ownerId;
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
}

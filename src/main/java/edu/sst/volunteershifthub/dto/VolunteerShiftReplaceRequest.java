package edu.sst.volunteershifthub.dto;

import java.util.List;

/**
 * Request payload for full replacement (PUT) of a volunteer shift listing.
 */
public class VolunteerShiftReplaceRequest {

    private String title;
    private String description;
    private List<String> causeTags;
    private Long ownerId;

    public VolunteerShiftReplaceRequest() {
    }

    public VolunteerShiftReplaceRequest(String title, String description, List<String> causeTags, Long ownerId) {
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

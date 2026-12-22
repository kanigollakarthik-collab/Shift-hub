package edu.sst.volunteershifthub.dto;

import java.util.List;

/**
 * Request payload for partial update (PATCH) of an organizer profile; null fields remain unchanged.
 */
public class OrganizerProfilePatchRequest {

    private String organizationName;
    private String email;
    private String mission;
    private List<String> causes;

    public OrganizerProfilePatchRequest() {
    }

    public OrganizerProfilePatchRequest(String organizationName, String email, String mission, List<String> causes) {
        this.organizationName = organizationName;
        this.email = email;
        this.mission = mission;
        this.causes = causes;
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
}

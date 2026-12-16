package edu.sst.volunteershifthub.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * JPA entity representing a volunteer organizing group and its primary contact profile.
 */
@Entity
@Table(name = "organizer_profiles")
public class OrganizerProfile {

    // Named "id" so Spring Data derived queries such as findByOwner_Id resolve directly.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "organization_name", nullable = false)
    private String organizationName;

    // Named "email" so findByEmailIgnoreCase resolves directly in OrganizerProfileRepository.
    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @Column(name = "mission", nullable = false, length = 1000)
    private String mission;

    // LinkedHashSet preserves insertion order and gives the collection table a composite PK (no bag semantics).
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name = "organizer_profile_causes",
            joinColumns = @JoinColumn(name = "organizer_profile_id")
    )
    @Column(name = "cause", nullable = false)
    private Set<String> causes = new LinkedHashSet<>();

    @OneToMany(mappedBy = "owner", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<VolunteerShift> shifts = new ArrayList<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Required no-argument constructor for JPA.
     */
    public OrganizerProfile() {
    }

    /**
     * Creates a new organizer profile with its core attributes.
     */
    public OrganizerProfile(String organizationName, String email, String mission, Set<String> causes) {
        this.organizationName = organizationName;
        this.email = email;
        this.mission = mission;
        setCauses(causes);
    }

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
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

    public Set<String> getCauses() {
        return causes;
    }

    /**
     * Replaces the managed causes collection in-place so Hibernate keeps tracking collection changes.
     */
    public void setCauses(Set<String> causes) {
        if (this.causes == null) {
            this.causes = new LinkedHashSet<>();
        } else if (this.causes == causes) {
            return;
        } else {
            this.causes.clear();
        }
        if (causes != null) {
            this.causes.addAll(causes);
        }
    }

    public List<VolunteerShift> getShifts() {
        return shifts;
    }

    public void setShifts(List<VolunteerShift> shifts) {
        if (this.shifts == null) {
            this.shifts = new ArrayList<>();
        } else if (this.shifts == shifts) {
            return;
        } else {
            this.shifts.clear();
        }
        if (shifts != null) {
            for (VolunteerShift shift : shifts) {
                addShift(shift);
            }
        }
    }

    /**
     * Attaches a shift listing to this organizer profile and keeps both sides of the association aligned.
     */
    public void addShift(VolunteerShift shift) {
        if (shift == null) {
            return;
        }
        if (this.shifts == null) {
            this.shifts = new ArrayList<>();
        }
        this.shifts.add(shift);
        shift.setOwner(this);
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

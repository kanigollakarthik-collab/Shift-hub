package edu.sst.volunteershifthub.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * JPA entity representing a volunteer shift listing owned by an {@link OrganizerProfile}.
 */
@Entity
@Table(name = "volunteer_shifts")
public class VolunteerShift {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "description", nullable = false, length = 1500)
    private String description;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name = "volunteer_shift_cause_tags",
            joinColumns = @JoinColumn(name = "volunteer_shift_id")
    )
    @Column(name = "tag", nullable = false)
    private Set<String> causeTags = new LinkedHashSet<>();

    // Named "owner" so VolunteerShiftRepository.findByOwner_Id resolves against OrganizerProfile.id.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private OrganizerProfile owner;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Required no-argument constructor for JPA.
     */
    public VolunteerShift() {
    }

    /**
     * Creates a new volunteer shift listing linked to an owning organizer profile.
     */
    public VolunteerShift(String title, String description, Set<String> causeTags, OrganizerProfile owner) {
        this.title = title;
        this.description = description;
        setCauseTags(causeTags);
        this.owner = owner;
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

    public Set<String> getCauseTags() {
        return causeTags;
    }

    /**
     * Replaces the managed cause tags collection in-place so Hibernate keeps tracking collection changes.
     */
    public void setCauseTags(Set<String> causeTags) {
        if (this.causeTags == null) {
            this.causeTags = new LinkedHashSet<>();
        } else if (this.causeTags == causeTags) {
            return;
        } else {
            this.causeTags.clear();
        }
        if (causeTags != null) {
            this.causeTags.addAll(causeTags);
        }
    }

    public OrganizerProfile getOwner() {
        return owner;
    }

    public void setOwner(OrganizerProfile owner) {
        this.owner = owner;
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

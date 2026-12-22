package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.OrganizerProfileCreateRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfilePatchRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileReplaceRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileResponse;
import edu.sst.volunteershifthub.entity.OrganizerProfile;
import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * Service handling business rules, validation, DTO mapping, and persistence for {@link OrganizerProfile}.
 */
@Service
public class OrganizerProfileService {

    private final OrganizerProfileRepository organizerProfileRepository;

    public OrganizerProfileService(OrganizerProfileRepository organizerProfileRepository) {
        this.organizerProfileRepository = organizerProfileRepository;
    }

    @Transactional
    public OrganizerProfileResponse create(OrganizerProfileCreateRequest request) {
        ServiceValidationHelper.requireNonNullBody(request, "OrganizerProfile");
        String organizationName = ServiceValidationHelper.requireNonBlank(request.getOrganizationName(), "organizationName");
        String email = ServiceValidationHelper.requireValidEmail(request.getEmail());
        String mission = ServiceValidationHelper.requireNonBlank(request.getMission(), "mission");
        Set<String> causes = ServiceValidationHelper.normalizeTags(request.getCauses(), "causes");

        ensureUniqueEmail(email, null);

        OrganizerProfile profile = new OrganizerProfile(organizationName, email, mission, causes);
        OrganizerProfile saved = organizerProfileRepository.save(profile);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<OrganizerProfileResponse> findAll() {
        return organizerProfileRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrganizerProfileResponse findById(Long id) {
        ServiceValidationHelper.requireValidId(id, "Organizer profile id");
        return toResponse(findProfileOrThrow(id));
    }

    @Transactional
    public OrganizerProfileResponse replace(Long id, OrganizerProfileReplaceRequest request) {
        ServiceValidationHelper.requireValidId(id, "Organizer profile id");
        ServiceValidationHelper.requireNonNullBody(request, "OrganizerProfile");

        String organizationName = ServiceValidationHelper.requireNonBlank(request.getOrganizationName(), "organizationName");
        String email = ServiceValidationHelper.requireValidEmail(request.getEmail());
        String mission = ServiceValidationHelper.requireNonBlank(request.getMission(), "mission");
        Set<String> causes = ServiceValidationHelper.normalizeTags(request.getCauses(), "causes");

        OrganizerProfile existing = findProfileOrThrow(id);
        ensureUniqueEmail(email, id);

        existing.setOrganizationName(organizationName);
        existing.setEmail(email);
        existing.setMission(mission);
        existing.setCauses(causes);
        // Refresh updatedAt explicitly because element-collection-only changes may not trigger @PreUpdate.
        existing.setUpdatedAt(LocalDateTime.now());

        OrganizerProfile saved = organizerProfileRepository.saveAndFlush(existing);
        return toResponse(saved);
    }

    @Transactional
    public OrganizerProfileResponse patch(Long id, OrganizerProfilePatchRequest request) {
        ServiceValidationHelper.requireValidId(id, "Organizer profile id");
        ServiceValidationHelper.requireNonNullBody(request, "OrganizerProfile");

        OrganizerProfile existing = findProfileOrThrow(id);

        if (request.getOrganizationName() != null) {
            existing.setOrganizationName(
                    ServiceValidationHelper.requireNonBlank(request.getOrganizationName(), "organizationName")
            );
        }
        if (request.getEmail() != null) {
            String email = ServiceValidationHelper.requireValidEmail(request.getEmail());
            ensureUniqueEmail(email, id);
            existing.setEmail(email);
        }
        if (request.getMission() != null) {
            existing.setMission(ServiceValidationHelper.requireNonBlank(request.getMission(), "mission"));
        }
        if (request.getCauses() != null) {
            existing.setCauses(ServiceValidationHelper.normalizeTags(request.getCauses(), "causes"));
        }
        existing.setUpdatedAt(LocalDateTime.now());

        OrganizerProfile saved = organizerProfileRepository.saveAndFlush(existing);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<OrganizerProfileResponse> searchByTag(String tag) {
        String normalizedTag = ServiceValidationHelper.requireNonBlank(tag, "tag");
        return organizerProfileRepository.findDistinctByTag(normalizedTag).stream()
                .map(this::toResponse)
                .toList();
    }

    private OrganizerProfile findProfileOrThrow(Long id) {
        return organizerProfileRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Organizer profile not found with id: " + id));
    }

    private void ensureUniqueEmail(String email, Long excludeId) {
        organizerProfileRepository.findByEmailIgnoreCase(email)
                .filter(found -> excludeId == null || !found.getId().equals(excludeId))
                .ifPresent(found -> {
                    throw new IllegalStateException("An organizer profile with email '" + email + "' already exists");
                });
    }

    private OrganizerProfileResponse toResponse(OrganizerProfile profile) {
        return new OrganizerProfileResponse(
                profile.getId(),
                profile.getOrganizationName(),
                profile.getEmail(),
                profile.getMission(),
                ServiceValidationHelper.toOrderedList(profile.getCauses()),
                profile.getCreatedAt(),
                profile.getUpdatedAt()
        );
    }
}

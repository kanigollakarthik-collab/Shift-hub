package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.VolunteerShiftCreateRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftPatchRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftReplaceRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftResponse;
import edu.sst.volunteershifthub.entity.OrganizerProfile;
import edu.sst.volunteershifthub.entity.VolunteerShift;
import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;
import edu.sst.volunteershifthub.repository.VolunteerShiftRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * Service handling business rules, owner validation, DTO mapping, and persistence for {@link VolunteerShift}.
 */
@Service
public class VolunteerShiftService {

    private final VolunteerShiftRepository volunteerShiftRepository;
    private final OrganizerProfileRepository organizerProfileRepository;

    public VolunteerShiftService(
            VolunteerShiftRepository volunteerShiftRepository,
            OrganizerProfileRepository organizerProfileRepository) {
        this.volunteerShiftRepository = volunteerShiftRepository;
        this.organizerProfileRepository = organizerProfileRepository;
    }

    @Transactional
    public VolunteerShiftResponse create(VolunteerShiftCreateRequest request) {
        ServiceValidationHelper.requireNonNullBody(request, "VolunteerShift");
        String title = ServiceValidationHelper.requireNonBlank(request.getTitle(), "title");
        String description = ServiceValidationHelper.requireNonBlank(request.getDescription(), "description");
        ServiceValidationHelper.requireValidId(request.getOwnerId(), "Field 'ownerId'");
        Set<String> causeTags = ServiceValidationHelper.normalizeTags(request.getCauseTags(), "causeTags");

        OrganizerProfile owner = findOwnerOrThrow(request.getOwnerId());
        VolunteerShift shift = new VolunteerShift(title, description, causeTags, owner);
        VolunteerShift saved = volunteerShiftRepository.save(shift);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<VolunteerShiftResponse> findAll() {
        return volunteerShiftRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public VolunteerShiftResponse findById(Long id) {
        ServiceValidationHelper.requireValidId(id, "Volunteer shift id");
        return toResponse(findShiftOrThrow(id));
    }

    @Transactional
    public VolunteerShiftResponse replace(Long id, VolunteerShiftReplaceRequest request) {
        ServiceValidationHelper.requireValidId(id, "Volunteer shift id");
        ServiceValidationHelper.requireNonNullBody(request, "VolunteerShift");

        String title = ServiceValidationHelper.requireNonBlank(request.getTitle(), "title");
        String description = ServiceValidationHelper.requireNonBlank(request.getDescription(), "description");
        ServiceValidationHelper.requireValidId(request.getOwnerId(), "Field 'ownerId'");
        Set<String> causeTags = ServiceValidationHelper.normalizeTags(request.getCauseTags(), "causeTags");

        VolunteerShift existing = findShiftOrThrow(id);
        OrganizerProfile owner = findOwnerOrThrow(request.getOwnerId());

        existing.setTitle(title);
        existing.setDescription(description);
        existing.setCauseTags(causeTags);
        existing.setOwner(owner);
        // Refresh updatedAt explicitly because element-collection-only changes may not trigger @PreUpdate.
        existing.setUpdatedAt(LocalDateTime.now());

        VolunteerShift saved = volunteerShiftRepository.saveAndFlush(existing);
        return toResponse(saved);
    }

    @Transactional
    public VolunteerShiftResponse patch(Long id, VolunteerShiftPatchRequest request) {
        ServiceValidationHelper.requireValidId(id, "Volunteer shift id");
        ServiceValidationHelper.requireNonNullBody(request, "VolunteerShift");

        VolunteerShift existing = findShiftOrThrow(id);

        if (request.getTitle() != null) {
            existing.setTitle(ServiceValidationHelper.requireNonBlank(request.getTitle(), "title"));
        }
        if (request.getDescription() != null) {
            existing.setDescription(ServiceValidationHelper.requireNonBlank(request.getDescription(), "description"));
        }
        if (request.getOwnerId() != null) {
            existing.setOwner(findOwnerOrThrow(request.getOwnerId()));
        }
        if (request.getCauseTags() != null) {
            existing.setCauseTags(ServiceValidationHelper.normalizeTags(request.getCauseTags(), "causeTags"));
        }
        existing.setUpdatedAt(LocalDateTime.now());

        VolunteerShift saved = volunteerShiftRepository.saveAndFlush(existing);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<VolunteerShiftResponse> searchByTag(String tag) {
        String normalizedTag = ServiceValidationHelper.requireNonBlank(tag, "tag");
        return volunteerShiftRepository.findDistinctByTag(normalizedTag).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<VolunteerShiftResponse> findByOwnerId(Long ownerId) {
        ServiceValidationHelper.requireValidId(ownerId, "Owner id");
        if (!organizerProfileRepository.existsById(ownerId)) {
            throw new EntityNotFoundException("Organizer profile not found with id: " + ownerId);
        }
        return volunteerShiftRepository.findByOwner_Id(ownerId).stream()
                .map(this::toResponse)
                .toList();
    }

    private VolunteerShift findShiftOrThrow(Long id) {
        return volunteerShiftRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Volunteer shift not found with id: " + id));
    }

    private OrganizerProfile findOwnerOrThrow(Long ownerId) {
        return organizerProfileRepository.findById(ownerId)
                .orElseThrow(() -> new EntityNotFoundException("Organizer profile not found with id: " + ownerId));
    }

    private VolunteerShiftResponse toResponse(VolunteerShift shift) {
        OrganizerProfile owner = shift.getOwner();
        return new VolunteerShiftResponse(
                shift.getId(),
                shift.getTitle(),
                shift.getDescription(),
                ServiceValidationHelper.toOrderedList(shift.getCauseTags()),
                owner != null ? owner.getId() : null,
                owner != null ? owner.getOrganizationName() : null,
                shift.getCreatedAt(),
                shift.getUpdatedAt()
        );
    }
}

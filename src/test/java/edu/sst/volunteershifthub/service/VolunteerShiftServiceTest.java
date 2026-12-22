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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VolunteerShiftServiceTest {

    @Mock
    private VolunteerShiftRepository volunteerShiftRepository;

    @Mock
    private OrganizerProfileRepository organizerProfileRepository;

    @InjectMocks
    private VolunteerShiftService volunteerShiftService;

    @Test
    void create_persistsShiftLinkedToExistingOwner() {
        OrganizerProfile owner = buildOwner(1L, "River Cleanup Collective");
        when(organizerProfileRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(volunteerShiftRepository.save(any(VolunteerShift.class))).thenAnswer(invocation -> {
            VolunteerShift saved = invocation.getArgument(0);
            saved.setId(10L);
            LocalDateTime now = LocalDateTime.now();
            saved.setCreatedAt(now);
            saved.setUpdatedAt(now);
            return saved;
        });

        VolunteerShiftCreateRequest request = new VolunteerShiftCreateRequest(
                "  Riverside sorting shift  ",
                "  Saturday 09:00 at the east entrance  ",
                List.of("cleanup", "Cleanup"),
                1L
        );

        VolunteerShiftResponse response = volunteerShiftService.create(request);

        assertEquals(10L, response.getId());
        assertEquals("Riverside sorting shift", response.getTitle());
        assertEquals("Saturday 09:00 at the east entrance", response.getDescription());
        assertEquals(List.of("cleanup"), response.getCauseTags());
        assertEquals(1L, response.getOwnerId());
        assertEquals("River Cleanup Collective", response.getOwnerOrganizationName());
    }

    @Test
    void create_throwsNotFoundWhenOwnerMissing() {
        when(organizerProfileRepository.findById(999L)).thenReturn(Optional.empty());

        VolunteerShiftCreateRequest request = new VolunteerShiftCreateRequest(
                "Riverside sorting shift",
                "Saturday 09:00 at the east entrance",
                List.of("cleanup"),
                999L
        );

        assertThrows(EntityNotFoundException.class, () -> volunteerShiftService.create(request));
    }

    @Test
    void create_throwsBadRequestOnInvalidInput() {
        assertThrows(IllegalArgumentException.class, () -> volunteerShiftService.create(null));
        assertThrows(IllegalArgumentException.class, () -> volunteerShiftService.create(
                new VolunteerShiftCreateRequest("  ", "Details", List.of("cleanup"), 1L)
        ));
        assertThrows(IllegalArgumentException.class, () -> volunteerShiftService.create(
                new VolunteerShiftCreateRequest("Title", "Details", List.of("cleanup"), null)
        ));
        assertThrows(IllegalArgumentException.class, () -> volunteerShiftService.create(
                new VolunteerShiftCreateRequest("Title", "Details", List.of(""), 1L)
        ));
    }

    @Test
    void replace_updatesAllEditableFieldsAndClearsTagsWhenNull() {
        OrganizerProfile oldOwner = buildOwner(1L, "River Cleanup Collective");
        OrganizerProfile newOwner = buildOwner(2L, "Park Stewards");
        LocalDateTime createdAt = LocalDateTime.of(2026, 12, 1, 9, 0);
        VolunteerShift existing = new VolunteerShift(
                "Old shift",
                "Old details",
                new LinkedHashSet<>(Set.of("cleanup")),
                oldOwner
        );
        existing.setId(10L);
        existing.setCreatedAt(createdAt);
        existing.setUpdatedAt(createdAt);

        when(volunteerShiftRepository.findById(10L)).thenReturn(Optional.of(existing));
        when(organizerProfileRepository.findById(2L)).thenReturn(Optional.of(newOwner));
        when(volunteerShiftRepository.saveAndFlush(any(VolunteerShift.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        VolunteerShiftReplaceRequest request = new VolunteerShiftReplaceRequest(
                "Park sorting shift",
                "Sunday 10:00 at north gate",
                null,
                2L
        );

        VolunteerShiftResponse response = volunteerShiftService.replace(10L, request);

        assertEquals(10L, response.getId());
        assertEquals("Park sorting shift", response.getTitle());
        assertEquals("Sunday 10:00 at north gate", response.getDescription());
        assertTrue(response.getCauseTags().isEmpty());
        assertEquals(2L, response.getOwnerId());
        assertEquals("Park Stewards", response.getOwnerOrganizationName());
        assertEquals(createdAt, response.getCreatedAt());
    }

    @Test
    void patch_preservesExplicitNullFieldsAndClearsTagsOnEmptyArray() {
        OrganizerProfile owner = buildOwner(1L, "River Cleanup Collective");
        VolunteerShift existing = new VolunteerShift(
                "Riverside sorting shift",
                "Saturday 09:00 at the east entrance",
                new LinkedHashSet<>(Set.of("cleanup", "sorting")),
                owner
        );
        existing.setId(10L);
        existing.setCreatedAt(LocalDateTime.of(2026, 12, 1, 9, 0));
        existing.setUpdatedAt(LocalDateTime.of(2026, 12, 1, 9, 0));

        when(volunteerShiftRepository.findById(10L)).thenReturn(Optional.of(existing));
        when(volunteerShiftRepository.saveAndFlush(any(VolunteerShift.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        VolunteerShiftPatchRequest partialPatch = new VolunteerShiftPatchRequest(
                "Updated shift title",
                null,
                null,
                null
        );
        VolunteerShiftResponse patched = volunteerShiftService.patch(10L, partialPatch);
        assertEquals("Updated shift title", patched.getTitle());
        assertEquals("Saturday 09:00 at the east entrance", patched.getDescription());
        assertEquals(2, patched.getCauseTags().size());
        assertEquals(1L, patched.getOwnerId());

        VolunteerShiftPatchRequest clearTagsPatch = new VolunteerShiftPatchRequest(
                null,
                null,
                List.of(),
                null
        );
        VolunteerShiftResponse cleared = volunteerShiftService.patch(10L, clearTagsPatch);
        assertTrue(cleared.getCauseTags().isEmpty());
        assertEquals("Updated shift title", cleared.getTitle());
    }

    @Test
    void findByOwnerId_checksOwnerExistsBeforeQueryingListings() {
        when(organizerProfileRepository.existsById(404L)).thenReturn(false);

        assertThrows(EntityNotFoundException.class, () -> volunteerShiftService.findByOwnerId(404L));
        verify(volunteerShiftRepository, never()).findByOwner_Id(404L);

        when(organizerProfileRepository.existsById(1L)).thenReturn(true);
        when(volunteerShiftRepository.findByOwner_Id(1L)).thenReturn(List.of());
        List<VolunteerShiftResponse> listings = volunteerShiftService.findByOwnerId(1L);
        assertTrue(listings.isEmpty());
        verify(volunteerShiftRepository).findByOwner_Id(1L);
    }

    @Test
    void searchByTag_rejectsBlankTag() {
        assertThrows(IllegalArgumentException.class, () -> volunteerShiftService.searchByTag("  "));
    }

    private OrganizerProfile buildOwner(Long id, String name) {
        OrganizerProfile owner = new OrganizerProfile(
                name,
                "team" + id + "@example.test",
                "Mission",
                new LinkedHashSet<>(Set.of("environment"))
        );
        owner.setId(id);
        return owner;
    }
}

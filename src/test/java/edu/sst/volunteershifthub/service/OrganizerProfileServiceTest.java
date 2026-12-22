package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.OrganizerProfileCreateRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfilePatchRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileReplaceRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileResponse;
import edu.sst.volunteershifthub.entity.OrganizerProfile;
import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrganizerProfileServiceTest {

    @Mock
    private OrganizerProfileRepository organizerProfileRepository;

    @InjectMocks
    private OrganizerProfileService organizerProfileService;

    @Test
    void create_persistsNormalizedProfileAndDeduplicatesCausesCaseInsensitively() {
        OrganizerProfileCreateRequest request = new OrganizerProfileCreateRequest(
                "  River Cleanup Collective  ",
                "river-team@example.test",
                "  Organizes riverside cleanups  ",
                List.of("environment", "Environment", "community")
        );

        when(organizerProfileRepository.findByEmailIgnoreCase("river-team@example.test")).thenReturn(Optional.empty());
        when(organizerProfileRepository.save(any(OrganizerProfile.class))).thenAnswer(invocation -> {
            OrganizerProfile saved = invocation.getArgument(0);
            saved.setId(1L);
            LocalDateTime now = LocalDateTime.now();
            saved.setCreatedAt(now);
            saved.setUpdatedAt(now);
            return saved;
        });

        OrganizerProfileResponse response = organizerProfileService.create(request);

        assertEquals(1L, response.getId());
        assertEquals("River Cleanup Collective", response.getOrganizationName());
        assertEquals("river-team@example.test", response.getEmail());
        assertEquals("Organizes riverside cleanups", response.getMission());
        assertEquals(List.of("environment", "community"), response.getCauses());
    }

    @Test
    void create_throwsConflictWhenEmailExistsIgnoringCase() {
        OrganizerProfile existing = buildProfile(1L, "River Cleanup Collective", "river-team@example.test");
        when(organizerProfileRepository.findByEmailIgnoreCase("RIVER-TEAM@example.test"))
                .thenReturn(Optional.of(existing));

        OrganizerProfileCreateRequest request = new OrganizerProfileCreateRequest(
                "Duplicate Group",
                "RIVER-TEAM@example.test",
                "Duplicate mission",
                List.of("environment")
        );

        assertThrows(IllegalStateException.class, () -> organizerProfileService.create(request));
    }

    @Test
    void create_throwsBadRequestForInvalidFields() {
        assertThrows(IllegalArgumentException.class, () -> organizerProfileService.create(null));
        assertThrows(IllegalArgumentException.class, () -> organizerProfileService.create(
                new OrganizerProfileCreateRequest("  ", "river-team@example.test", "Mission", List.of("environment"))
        ));
        assertThrows(IllegalArgumentException.class, () -> organizerProfileService.create(
                new OrganizerProfileCreateRequest("Org", "invalid-email", "Mission", List.of("environment"))
        ));
        assertThrows(IllegalArgumentException.class, () -> organizerProfileService.create(
                new OrganizerProfileCreateRequest("Org", "org@example.test", "Mission", List.of("  "))
        ));
    }

    @Test
    void findById_throwsNotFoundWhenMissing() {
        when(organizerProfileRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> organizerProfileService.findById(999L));
    }

    @Test
    void replace_overwritesAllEditableFieldsAndPreservesIdAndCreatedAt() {
        LocalDateTime createdAt = LocalDateTime.of(2026, 12, 1, 9, 0);
        OrganizerProfile existing = buildProfile(5L, "Old Name", "river-team@example.test");
        existing.setCreatedAt(createdAt);
        existing.setUpdatedAt(createdAt);

        when(organizerProfileRepository.findById(5L)).thenReturn(Optional.of(existing));
        when(organizerProfileRepository.findByEmailIgnoreCase("river-team@example.test"))
                .thenReturn(Optional.of(existing));
        when(organizerProfileRepository.saveAndFlush(any(OrganizerProfile.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        OrganizerProfileReplaceRequest request = new OrganizerProfileReplaceRequest(
                "River Cleanup Collective Updated",
                "river-team@example.test",
                "Updated riverside mission",
                null
        );

        OrganizerProfileResponse response = organizerProfileService.replace(5L, request);

        assertEquals(5L, response.getId());
        assertEquals("River Cleanup Collective Updated", response.getOrganizationName());
        assertEquals("Updated riverside mission", response.getMission());
        assertTrue(response.getCauses().isEmpty());
        assertEquals(createdAt, response.getCreatedAt());
        assertTrue(response.getUpdatedAt().isAfter(createdAt));
    }

    @Test
    void replace_throwsConflictWhenEmailBelongsToDifferentProfile() {
        OrganizerProfile target = buildProfile(5L, "Target Org", "target@example.test");
        OrganizerProfile other = buildProfile(6L, "Other Org", "taken@example.test");

        when(organizerProfileRepository.findById(5L)).thenReturn(Optional.of(target));
        when(organizerProfileRepository.findByEmailIgnoreCase("taken@example.test")).thenReturn(Optional.of(other));

        OrganizerProfileReplaceRequest request = new OrganizerProfileReplaceRequest(
                "Target Org",
                "taken@example.test",
                "Mission",
                List.of("environment")
        );

        assertThrows(IllegalStateException.class, () -> organizerProfileService.replace(5L, request));
    }

    @Test
    void patch_preservesExplicitNullFieldsAndClearsCausesOnlyOnEmptyList() {
        OrganizerProfile existing = buildProfile(3L, "River Cleanup Collective", "river-team@example.test");
        existing.setMission("Original mission");
        existing.setCauses(new LinkedHashSet<>(Set.of("environment", "water")));

        when(organizerProfileRepository.findById(3L)).thenReturn(Optional.of(existing));
        when(organizerProfileRepository.saveAndFlush(any(OrganizerProfile.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        OrganizerProfilePatchRequest patchWithNulls = new OrganizerProfilePatchRequest(
                "River Cleanup Hub",
                null,
                null,
                null
        );
        OrganizerProfileResponse patched = organizerProfileService.patch(3L, patchWithNulls);
        assertEquals("River Cleanup Hub", patched.getOrganizationName());
        assertEquals("river-team@example.test", patched.getEmail());
        assertEquals("Original mission", patched.getMission());
        assertEquals(2, patched.getCauses().size());

        OrganizerProfilePatchRequest clearCausesPatch = new OrganizerProfilePatchRequest(
                null,
                null,
                null,
                List.of()
        );
        OrganizerProfileResponse cleared = organizerProfileService.patch(3L, clearCausesPatch);
        assertTrue(cleared.getCauses().isEmpty());
        assertEquals("River Cleanup Hub", cleared.getOrganizationName());
    }

    @Test
    void searchByTag_trimsInputAndRejectsBlankTag() {
        OrganizerProfile profile = buildProfile(1L, "River Cleanup Collective", "river-team@example.test");
        when(organizerProfileRepository.findDistinctByTag("environment")).thenReturn(List.of(profile));

        List<OrganizerProfileResponse> results = organizerProfileService.searchByTag("  environment  ");
        assertEquals(1, results.size());
        verify(organizerProfileRepository).findDistinctByTag("environment");

        assertThrows(IllegalArgumentException.class, () -> organizerProfileService.searchByTag("   "));
    }

    private OrganizerProfile buildProfile(Long id, String name, String email) {
        OrganizerProfile profile = new OrganizerProfile(
                name,
                email,
                "Organizes riverside cleanups",
                new LinkedHashSet<>(Set.of("environment"))
        );
        profile.setId(id);
        LocalDateTime now = LocalDateTime.of(2026, 12, 10, 10, 0);
        profile.setCreatedAt(now);
        profile.setUpdatedAt(now);
        return profile;
    }
}

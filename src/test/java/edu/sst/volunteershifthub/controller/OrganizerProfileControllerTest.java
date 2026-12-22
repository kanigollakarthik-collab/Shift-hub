package edu.sst.volunteershifthub.controller;

import edu.sst.volunteershifthub.dto.OrganizerProfileResponse;
import edu.sst.volunteershifthub.service.OrganizerProfileService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrganizerProfileController.class)
class OrganizerProfileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrganizerProfileService organizerProfileService;

    @Test
    void create_returns201WithResponseDto() throws Exception {
        OrganizerProfileResponse response = sampleResponse(1L, "River Cleanup Collective");
        when(organizerProfileService.create(any())).thenReturn(response);

        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "organizationName": "River Cleanup Collective",
                                  "email": "river-team@example.test",
                                  "mission": "Organizes riverside cleanups",
                                  "causes": ["environment"]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.organizationName").value("River Cleanup Collective"))
                .andExpect(jsonPath("$.email").value("river-team@example.test"))
                .andExpect(jsonPath("$.causes[0]").value("environment"));
    }

    @Test
    void create_returns409OnDuplicateEmail() throws Exception {
        when(organizerProfileService.create(any()))
                .thenThrow(new IllegalStateException("An organizer profile with email 'river-team@example.test' already exists"));

        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "organizationName": "River Cleanup Collective",
                                  "email": "river-team@example.test",
                                  "mission": "Organizes riverside cleanups",
                                  "causes": ["environment"]
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void create_returns400OnInvalidInput() throws Exception {
        when(organizerProfileService.create(any()))
                .thenThrow(new IllegalArgumentException("Field 'organizationName' must not be blank"));

        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void findAllAndSearch_return200EmptyArrayWhenNoMatches() throws Exception {
        when(organizerProfileService.findAll()).thenReturn(List.of());
        mockMvc.perform(get("/api/profiles"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        when(organizerProfileService.searchByTag("unknown")).thenReturn(List.of());
        mockMvc.perform(get("/api/profiles/search").param("tag", "unknown"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void findById_returns404WhenMissingAnd400WhenInvalidPathType() throws Exception {
        when(organizerProfileService.findById(999L))
                .thenThrow(new EntityNotFoundException("Organizer profile not found with id: 999"));

        mockMvc.perform(get("/api/profiles/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        mockMvc.perform(get("/api/profiles/abc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void replaceAndPatch_return200WithUpdatedDto() throws Exception {
        OrganizerProfileResponse updated = sampleResponse(1L, "River Cleanup Hub");
        when(organizerProfileService.replace(eq(1L), any())).thenReturn(updated);
        when(organizerProfileService.patch(eq(1L), any())).thenReturn(updated);

        mockMvc.perform(put("/api/profiles/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "organizationName": "River Cleanup Hub",
                                  "email": "river-team@example.test",
                                  "mission": "Organizes riverside cleanups",
                                  "causes": ["environment"]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.organizationName").value("River Cleanup Hub"));

        mockMvc.perform(patch("/api/profiles/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "organizationName": "River Cleanup Hub",
                                  "mission": null
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.organizationName").value("River Cleanup Hub"));
    }

    @Test
    void searchByTag_returns400WhenTagBlank() throws Exception {
        when(organizerProfileService.searchByTag(""))
                .thenThrow(new IllegalArgumentException("Field 'tag' must not be blank"));

        mockMvc.perform(get("/api/profiles/search").param("tag", ""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    private OrganizerProfileResponse sampleResponse(Long id, String name) {
        LocalDateTime now = LocalDateTime.of(2026, 12, 22, 12, 0);
        return new OrganizerProfileResponse(
                id,
                name,
                "river-team@example.test",
                "Organizes riverside cleanups",
                List.of("environment"),
                now,
                now
        );
    }
}

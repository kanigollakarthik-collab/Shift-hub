package edu.sst.volunteershifthub.controller;

import edu.sst.volunteershifthub.dto.VolunteerShiftResponse;
import edu.sst.volunteershifthub.service.VolunteerShiftService;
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

@WebMvcTest(VolunteerShiftController.class)
class VolunteerShiftControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private VolunteerShiftService volunteerShiftService;

    @Test
    void create_returns201WithResponseDto() throws Exception {
        VolunteerShiftResponse response = sampleResponse(10L, "Riverside sorting shift");
        when(volunteerShiftService.create(any())).thenReturn(response);

        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Riverside sorting shift",
                                  "description": "Saturday 09:00 at the east entrance",
                                  "causeTags": ["cleanup"],
                                  "ownerId": 1
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.title").value("Riverside sorting shift"))
                .andExpect(jsonPath("$.causeTags[0]").value("cleanup"))
                .andExpect(jsonPath("$.ownerId").value(1));
    }

    @Test
    void create_returns404WhenOwnerMissing() throws Exception {
        when(volunteerShiftService.create(any()))
                .thenThrow(new EntityNotFoundException("Organizer profile not found with id: 999"));

        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Riverside sorting shift",
                                  "description": "Saturday 09:00 at the east entrance",
                                  "causeTags": ["cleanup"],
                                  "ownerId": 999
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void create_returns400WhenInvalid() throws Exception {
        when(volunteerShiftService.create(any()))
                .thenThrow(new IllegalArgumentException("Field 'title' must not be blank"));

        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void findAllSearchAndOwnerLookup_return200EmptyArrayOr404() throws Exception {
        when(volunteerShiftService.findAll()).thenReturn(List.of());
        mockMvc.perform(get("/api/listings"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        when(volunteerShiftService.searchByTag("unknown")).thenReturn(List.of());
        mockMvc.perform(get("/api/listings/search").param("tag", "unknown"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        when(volunteerShiftService.findByOwnerId(1L)).thenReturn(List.of(sampleResponse(10L, "Riverside sorting shift")));
        mockMvc.perform(get("/api/listings/by-owner/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(10));

        when(volunteerShiftService.findByOwnerId(999L))
                .thenThrow(new EntityNotFoundException("Organizer profile not found with id: 999"));
        mockMvc.perform(get("/api/listings/by-owner/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void replaceAndPatch_return200WithUpdatedDto() throws Exception {
        VolunteerShiftResponse updated = sampleResponse(10L, "Updated sorting shift");
        when(volunteerShiftService.replace(eq(10L), any())).thenReturn(updated);
        when(volunteerShiftService.patch(eq(10L), any())).thenReturn(updated);

        mockMvc.perform(put("/api/listings/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Updated sorting shift",
                                  "description": "Saturday 09:00 at the east entrance",
                                  "causeTags": ["cleanup"],
                                  "ownerId": 1
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated sorting shift"));

        mockMvc.perform(patch("/api/listings/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Updated sorting shift",
                                  "description": null
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated sorting shift"));
    }

    private VolunteerShiftResponse sampleResponse(Long id, String title) {
        LocalDateTime now = LocalDateTime.of(2026, 12, 22, 12, 0);
        return new VolunteerShiftResponse(
                id,
                title,
                "Saturday 09:00 at the east entrance",
                List.of("cleanup"),
                1L,
                "River Cleanup Collective",
                now,
                now
        );
    }
}

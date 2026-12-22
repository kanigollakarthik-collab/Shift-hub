package edu.sst.volunteershifthub;

import edu.sst.volunteershifthub.dto.OrganizerProfileResponse;
import edu.sst.volunteershifthub.dto.VolunteerShiftResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class VolunteerShiftHubApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Test
	void contextLoads() {
	}

	@Test
	@Transactional
	void endToEndLab02WorkflowAcrossProfilesAndListings() throws Exception {
		MvcResult profileCreateResult = mockMvc.perform(post("/api/profiles")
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
				.andExpect(jsonPath("$.id").isNumber())
				.andExpect(jsonPath("$.organizationName").value("River Cleanup Collective"))
				.andReturn();

		OrganizerProfileResponse createdProfile = objectMapper.readValue(
				profileCreateResult.getResponse().getContentAsString(),
				OrganizerProfileResponse.class
		);
		Long ownerId = createdProfile.getId();

		// Duplicate email (case-insensitive) returns 409 Conflict
		mockMvc.perform(post("/api/profiles")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "organizationName": "Another Group",
								  "email": "RIVER-TEAM@example.test",
								  "mission": "Duplicate email check",
								  "causes": ["environment"]
								}
								"""))
				.andExpect(status().isConflict());

		// Create shift under that profile
		MvcResult shiftCreateResult = mockMvc.perform(post("/api/listings")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "title": "Riverside sorting shift",
								  "description": "Saturday 09:00 at the east entrance",
								  "causeTags": ["cleanup"],
								  "ownerId": %d
								}
								""".formatted(ownerId)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").isNumber())
				.andExpect(jsonPath("$.ownerId").value(ownerId))
				.andReturn();

		VolunteerShiftResponse createdShift = objectMapper.readValue(
				shiftCreateResult.getResponse().getContentAsString(),
				VolunteerShiftResponse.class
		);
		Long shiftId = createdShift.getId();

		// Mixed-case tag search for both modules
		mockMvc.perform(get("/api/profiles/search").param("tag", "ENVIRONMENT"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].id", hasItem(ownerId.intValue())));

		mockMvc.perform(get("/api/listings/search").param("tag", "CleanUp"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].id", hasItem(shiftId.intValue())));

		// No-match searches return 200 OK with empty array
		mockMvc.perform(get("/api/profiles/search").param("tag", "nonexistent-tag"))
				.andExpect(status().isOk())
				.andExpect(content().json("[]"));

		// Owner lookup returns listings for valid owner and 404 for unknown owner
		mockMvc.perform(get("/api/listings/by-owner/{ownerId}", ownerId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].title").value("Riverside sorting shift"));

		mockMvc.perform(get("/api/listings/by-owner/999999"))
				.andExpect(status().isNotFound());

		// PATCH with explicit null preserves untouched fields
		mockMvc.perform(patch("/api/profiles/{id}", ownerId)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "mission": "Organizes weekly riverside cleanups",
								  "organizationName": null,
								  "causes": null
								}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.organizationName").value("River Cleanup Collective"))
				.andExpect(jsonPath("$.mission").value("Organizes weekly riverside cleanups"))
				.andExpect(jsonPath("$.causes[0]").value("environment"));

		// PUT replaces full editable state
		mockMvc.perform(put("/api/listings/{id}", shiftId)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "title": "Riverside sorting shift - Morning",
								  "description": "Saturday 09:00 at the east entrance (bring gloves)",
								  "causeTags": ["cleanup", "waterways"],
								  "ownerId": %d
								}
								""".formatted(ownerId)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.title").value("Riverside sorting shift - Morning"))
				.andExpect(jsonPath("$.causeTags", hasSize(2)));
	}
}

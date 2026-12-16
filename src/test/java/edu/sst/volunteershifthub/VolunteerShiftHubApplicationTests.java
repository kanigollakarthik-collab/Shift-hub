package edu.sst.volunteershifthub;

import edu.sst.volunteershifthub.entity.OrganizerProfile;
import edu.sst.volunteershifthub.entity.VolunteerShift;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class VolunteerShiftHubApplicationTests {

	@Autowired
	private EntityManager entityManager;

	@Test
	void contextLoads() {
	}

	@Test
	@Transactional
	void persistsOrganizerProfileAndLinkedVolunteerShift() {
		OrganizerProfile profile = new OrganizerProfile(
				"River Cleanup Collective",
				"river-team@example.test",
				"Organizes riverside cleanups",
				Set.of("environment")
		);
		entityManager.persist(profile);

		VolunteerShift shift = new VolunteerShift(
				"Riverside sorting shift",
				"Saturday 09:00 at the east entrance",
				Set.of("cleanup"),
				profile
		);
		profile.addShift(shift);
		entityManager.persist(shift);

		entityManager.flush();
		Long profileId = profile.getId();
		Long shiftId = shift.getId();
		entityManager.clear();

		VolunteerShift reloadedShift = entityManager.find(VolunteerShift.class, shiftId);
		assertNotNull(profileId);
		assertNotNull(shiftId);
		assertNotNull(reloadedShift);
		assertEquals("Riverside sorting shift", reloadedShift.getTitle());
		assertEquals("Saturday 09:00 at the east entrance", reloadedShift.getDescription());
		assertTrue(reloadedShift.getCauseTags().contains("cleanup"));
		assertNotNull(reloadedShift.getCreatedAt());
		assertNotNull(reloadedShift.getUpdatedAt());

		OrganizerProfile reloadedOwner = reloadedShift.getOwner();
		assertNotNull(reloadedOwner);
		assertEquals(profileId, reloadedOwner.getId());
		assertEquals("River Cleanup Collective", reloadedOwner.getOrganizationName());
		assertEquals("river-team@example.test", reloadedOwner.getEmail());
		assertTrue(reloadedOwner.getCauses().contains("environment"));
	}

}

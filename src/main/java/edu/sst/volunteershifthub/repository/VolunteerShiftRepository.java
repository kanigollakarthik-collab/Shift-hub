package edu.sst.volunteershifthub.repository;

import edu.sst.volunteershifthub.entity.VolunteerShift;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Spring Data JPA repository for {@link VolunteerShift} persistence and queries.
 */
public interface VolunteerShiftRepository extends JpaRepository<VolunteerShift, Long> {

    /**
     * Finds distinct shift listings matching a complete cause tag case-insensitively.
     */
    @Query("SELECT DISTINCT s FROM VolunteerShift s JOIN s.causeTags t WHERE LOWER(t) = LOWER(:tag)")
    List<VolunteerShift> findDistinctByTag(@Param("tag") String tag);

    /**
     * Finds all shift listings owned by the organizer profile with the given ID.
     */
    List<VolunteerShift> findByOwner_Id(Long ownerId);
}

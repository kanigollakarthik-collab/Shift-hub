package edu.sst.volunteershifthub.repository;

import edu.sst.volunteershifthub.entity.OrganizerProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for {@link OrganizerProfile} persistence and queries.
 */
public interface OrganizerProfileRepository extends JpaRepository<OrganizerProfile, Long> {

    /**
     * Looks up an organizer profile by contact email without regard to case.
     */
    Optional<OrganizerProfile> findByEmailIgnoreCase(String email);

    /**
     * Finds distinct organizer profiles matching a complete cause tag case-insensitively.
     */
    @Query("SELECT DISTINCT o FROM OrganizerProfile o JOIN o.causes c WHERE LOWER(c) = LOWER(:tag)")
    List<OrganizerProfile> findDistinctByTag(@Param("tag") String tag);
}

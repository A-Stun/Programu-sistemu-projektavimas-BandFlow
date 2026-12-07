package com.bandflow.bandflowbackend.repository;

import com.bandflow.bandflowbackend.model.Band;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BandRepository extends JpaRepository<Band, Integer> {
    List<Band> findByCreatedByUserId(int userId);

    @EntityGraph(attributePaths = {"genresPlaying"})
    @Query("""
        SELECT DISTINCT b FROM Band b
        WHERE b.createdByUserId = :userId
        OR b.id IN (
            SELECT m.bandId FROM BandMember m
            WHERE m.userId = :userId
        )
        """)
    List<Band> findMyBands(@Param("userId") int userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM Band b WHERE b.id = :bandId")
    Optional<Band> findByIdForUpdate(@Param("bandId") int bandId);
}

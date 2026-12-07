package com.bandflow.bandflowbackend.repository;

import com.bandflow.bandflowbackend.model.Listing;
import com.bandflow.bandflowbackend.model.ListingType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ListingRepository extends JpaRepository<Listing, Integer> {
    List<Listing> findByCreatedByUserId(int userId);

    @EntityGraph(attributePaths = {"genres"})
    List<Listing> findByBandId(int bandId);

    @EntityGraph(attributePaths = {"genres"})
    List<Listing> findByListingType(ListingType type);

    void deleteByBandId(int bandId);
}

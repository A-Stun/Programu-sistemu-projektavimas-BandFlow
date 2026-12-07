package com.bandflow.bandflowbackend.repository;

import com.bandflow.bandflowbackend.model.JoinRequest;
import com.bandflow.bandflowbackend.model.JoinRequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface JoinRequestRepository extends JpaRepository<JoinRequest, Integer> {
    List<JoinRequest> findByUserId(int userId);
    List<JoinRequest> findByBandId(int bandId);
    List<JoinRequest> findByListingId(int listingId);
    List<JoinRequest> findByBandIdAndStatus(int bandId, JoinRequestStatus status);
    Optional<JoinRequest> findFirstByUserIdAndBandIdAndStatus(int userId, int bandId, JoinRequestStatus status);
    void deleteByBandId(int bandId);
    boolean existsByListingId(int listingId);
}

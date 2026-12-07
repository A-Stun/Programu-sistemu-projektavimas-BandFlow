package com.bandflow.bandflowbackend.repository;

import com.bandflow.bandflowbackend.model.BandInvitation;
import com.bandflow.bandflowbackend.model.InvitationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BandInvitationRepository extends JpaRepository<BandInvitation, Integer> {
    List<BandInvitation> findByInvitedUserIdOrderByCreatedAtDesc(int invitedUserId);
    List<BandInvitation> findByBandId(int bandId);
    boolean existsByBandIdAndInvitedUserIdAndStatus(int bandId, int invitedUserId, InvitationStatus status);
    void deleteByBandId(int bandId);
}
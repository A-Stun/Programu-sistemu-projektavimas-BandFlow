package com.bandflow.bandflowbackend.service;

import com.bandflow.bandflowbackend.dto.BandInvitationDto;
import com.bandflow.bandflowbackend.model.*;
import com.bandflow.bandflowbackend.repository.*;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BandInvitationService {
    private final BandInvitationRepository invitationRepository;
    private final BandRepository bandRepository;
    private final BandMemberRepository bandMemberRepository;
    private final UserRepository userRepository;
    private final JoinRequestRepository joinRequestRepository;

    @Transactional
    public void sendInvitation(int currentUserId, int bandId, int invitedUserId) {
        Band band = getBandForUpdate(bandId);
        checkAdmin(currentUserId, band);

        if (currentUserId == invitedUserId) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "You cannot invite yourself");
        }

        User invitedUser = userRepository.findByIdForUpdate(invitedUserId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Musician not found"));

        if (!invitedUser.isLookingForBand()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Musician is not looking for a band");
        }

        if (band.getCreatedByUserId() == invitedUserId || bandMemberRepository.findByUserIdAndBandId(invitedUserId, bandId).isPresent()){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Musician is already a band member");
        }

        if (invitationRepository.existsByBandIdAndInvitedUserIdAndStatus(bandId, invitedUserId, InvitationStatus.PENDING)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Invitation already sent");
        }

        if (joinRequestRepository.findFirstByUserIdAndBandIdAndStatus(invitedUserId, bandId, JoinRequestStatus.PENDING).isPresent()){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Musician already requested to join this band");
        }

        BandInvitation invitation = new BandInvitation();
        invitation.setBandId(bandId);
        invitation.setInvitedUserId(invitedUserId);
        invitation.setInvitedByUserId(currentUserId);
        invitation.setStatus(InvitationStatus.PENDING);
        invitationRepository.save(invitation);
    }

    @Transactional(readOnly = true)
    public List<BandInvitationDto> getMyInvitations(int currentUserId) {
        List<BandInvitation> invitations = invitationRepository.findByInvitedUserIdOrderByCreatedAtDesc(currentUserId);
        if (invitations.isEmpty()) {
            return new ArrayList<>();
        }
        Set<Integer> bandIds = invitations.stream().map(BandInvitation::getBandId).collect(Collectors.toSet());
        Set<Integer> senderIds = invitations.stream().map(BandInvitation::getInvitedByUserId).collect(Collectors.toSet());
        Map<Integer, Band> bands = bandRepository.findAllById(bandIds).stream().collect(Collectors.toMap(Band::getId, b -> b));
        Map<Integer, User> users = userRepository.findAllById(senderIds).stream().collect(Collectors.toMap(User::getId, u -> u));

        List<BandInvitationDto> results = new ArrayList<>();
        for (BandInvitation invitation : invitations) {
            Band band = bands.get(invitation.getBandId());
            User sender = users.get(invitation.getInvitedByUserId());
            if (band == null || sender == null) {
                continue;
            }
            results.add(new BandInvitationDto(invitation.getId(), invitation.getBandId(), band.getName(), band.getLocation(), invitation.getInvitedUserId(), invitation.getInvitedByUserId(), sender.getName(), invitation.getStatus(), invitation.getCreatedAt(), invitation.getRespondedAt()));
        }
        return results;
    }

    @Transactional
    public void acceptInvitation(int currentUserId, int bandId, int invitationId){
        Band band = getBandForUpdate(bandId);
        BandInvitation invitation = getPendingInvitation(currentUserId, bandId, invitationId);

        if (band.getCreatedByUserId() == currentUserId || bandMemberRepository.findByUserIdAndBandId(currentUserId, bandId).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You are already a band member");
        }

        BandMember member = new BandMember();
        member.setUserId(currentUserId);
        member.setBandId(bandId);
        member.setRole(BandRole.MEMBER);
        bandMemberRepository.save(member);

        invitation.setStatus(InvitationStatus.ACCEPTED);
        invitation.setRespondedAt(Instant.now());
        invitationRepository.save(invitation);
    }

    @Transactional
    public void rejectInvitation(int currentUserId, int bandId, int invitationId) {
        getBandForUpdate(bandId);
        BandInvitation invitation = getPendingInvitation(currentUserId, bandId, invitationId);
        invitation.setStatus(InvitationStatus.REJECTED);
        invitation.setRespondedAt(Instant.now());
        invitationRepository.save(invitation);
    }

    private Band getBandForUpdate(int bandId) {
        return bandRepository.findByIdForUpdate(bandId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Band not found"));
    }

    private void checkAdmin(int currentUserId, Band band) {
        if (band.getCreatedByUserId() == currentUserId) {
            return;
        }

        boolean isAdmin = bandMemberRepository.findByUserIdAndBandId(currentUserId, band.getId()).map(member -> member.getRole() == BandRole.ADMIN).orElse(false);
        if (!isAdmin) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only band administrators can invite musicians");
        }
    }

    private BandInvitation getPendingInvitation(int currentUserId, int bandId, int invitationId) {
        BandInvitation invitation = invitationRepository.findById(invitationId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Invitation not found"));
        if (invitation.getBandId() != bandId) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Invitation not found in this band");
        }

        if (invitation.getInvitedUserId() != currentUserId) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This invitation does not belong to you");
        }

        if (invitation.getStatus() != InvitationStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Invitation already answered");
        }
        return invitation;
    }
}
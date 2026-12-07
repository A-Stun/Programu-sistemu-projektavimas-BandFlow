package com.bandflow.bandflowbackend.service;

import com.bandflow.bandflowbackend.model.*;
import com.bandflow.bandflowbackend.repository.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class BandInvitationServiceTest {
    @Autowired
    private BandInvitationService invitationService;
    @Autowired
    private BandInvitationRepository invitationRepository;
    @Autowired
    private BandRepository bandRepository;
    @Autowired
    private BandMemberRepository bandMemberRepository;
    @Autowired
    private UserRepository userRepository;
    private User owner;
    private User musician;
    private User otherUser;
    private Band band;
    @BeforeEach
    void setUp() {

        owner = createUser("Owner", false);
        musician = createUser("Musician", true);
        otherUser = createUser("Other user", true);

        band = new Band();
        band.setName("Test Band");
        band.setLocation("Vilnius");
        band.setCreatedByUserId(owner.getId());
        band.setCreationDate(LocalDate.now());
        band.setGenresPlaying(new ArrayList<>());

        band = bandRepository.save(band);

        BandMember ownerMembership = new BandMember();
        ownerMembership.setUserId(owner.getId());
        ownerMembership.setBandId(band.getId());
        ownerMembership.setRole(BandRole.ADMIN);

        bandMemberRepository.save(ownerMembership);
    }

    private User createUser(String name, boolean lookingForBand) {
        User user = new User();

        user.setUsername("test_" + UUID.randomUUID());
        user.setName(name);
        user.setPassword("test_password");
        user.setLocation("Vilnius");
        user.setFavouriteGenres(new ArrayList<>());
        user.setLookingForBand(lookingForBand);

        return userRepository.save(user);
    }

    private BandInvitation createInvitation() {
        invitationService.sendInvitation(owner.getId(), band.getId(), musician.getId());
        return invitationRepository.findByBandId(band.getId()).get(0);
    }

    @Test
    void ownerCanSendInvitation() {
        BandInvitation invitation = createInvitation();
        assertEquals(InvitationStatus.PENDING, invitation.getStatus());
        assertEquals(musician.getId(), invitation.getInvitedUserId());
        assertEquals(owner.getId(), invitation.getInvitedByUserId());
        assertEquals(band.getId(), invitation.getBandId());
    }

    @Test
    void regularMemberCannotSendInvitation() {
        BandMember membership = new BandMember();
        membership.setUserId(otherUser.getId());
        membership.setBandId(band.getId());
        membership.setRole(BandRole.MEMBER);

        bandMemberRepository.save(membership);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> invitationService.sendInvitation(otherUser.getId(), band.getId(), musician.getId()));
        assertEquals(403, exception.getStatusCode().value());
        assertTrue(invitationRepository.findByBandId(band.getId()).isEmpty());
    }

    @Test
    void duplicatePendingInvitationIsRejected() {
        createInvitation();
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> invitationService.sendInvitation(owner.getId(), band.getId(), musician.getId()));
        assertEquals(409, exception.getStatusCode().value());
        assertEquals(1, invitationRepository.findByBandId(band.getId()).size());
    }

    @Test
    void musicianCanAcceptInvitation() {
        BandInvitation invitation = createInvitation();
        invitationService.acceptInvitation(musician.getId(), band.getId(), invitation.getId());
        BandInvitation updatedInvitation = invitationRepository.findById(invitation.getId()).orElseThrow();
        assertEquals(InvitationStatus.ACCEPTED, updatedInvitation.getStatus());
        assertNotNull(updatedInvitation.getRespondedAt());
        BandMember membership = bandMemberRepository.findByUserIdAndBandId(musician.getId(), band.getId()).orElseThrow();
        assertEquals(BandRole.MEMBER, membership.getRole());
    }

    @Test
    void musicianCanRejectInvitation() {
        BandInvitation invitation = createInvitation();
        invitationService.rejectInvitation(musician.getId(), band.getId(), invitation.getId());
        BandInvitation updatedInvitation = invitationRepository.findById(invitation.getId()).orElseThrow();

        assertEquals(InvitationStatus.REJECTED, updatedInvitation.getStatus());
        assertNotNull(updatedInvitation.getRespondedAt());
        assertTrue(bandMemberRepository.findByUserIdAndBandId(musician.getId(), band.getId()).isEmpty());
    }

    @Test
    void anotherUserCannotAcceptInvitation() {
        BandInvitation invitation = createInvitation();
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> invitationService.acceptInvitation(otherUser.getId(), band.getId(), invitation.getId()));
        assertEquals(403, exception.getStatusCode().value());
        assertEquals(InvitationStatus.PENDING, invitationRepository.findById(invitation.getId()).orElseThrow().getStatus());
        assertTrue(bandMemberRepository.findByUserIdAndBandId(otherUser.getId(), band.getId()).isEmpty());
    }

    @Test
    void musicianNotLookingForBandCannotBeInvited() {
        musician.setLookingForBand(false);
        userRepository.saveAndFlush(musician);
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> invitationService.sendInvitation(owner.getId(), band.getId(), musician.getId()));
        assertEquals(409, exception.getStatusCode().value());
        assertTrue(invitationRepository.findByBandId(band.getId()).isEmpty());
    }
}
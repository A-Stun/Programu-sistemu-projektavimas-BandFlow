package com.bandflow.bandflowbackend.service;

import com.bandflow.bandflowbackend.dto.JoinRequestDto;
import com.bandflow.bandflowbackend.dto.UserInstrumentDto;
import com.bandflow.bandflowbackend.model.*;
import com.bandflow.bandflowbackend.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Service
public class JoinRequestService {

    private final JoinRequestRepository joinRequestRepository;
    private final BandRepository bandRepository;
    private final BandMemberRepository bandMemberRepository;
    private final ListingRepository listingRepository;
    private final UserRepository userRepository;
    private final UserInstrumentRepository userInstrumentRepository;
    private final BandInvitationRepository invitationRepository;

    public JoinRequestService(JoinRequestRepository joinRequestRepository, BandRepository bandRepository, BandMemberRepository bandMemberRepository, ListingRepository listingRepository, UserRepository userRepository, UserInstrumentRepository userInstrumentRepository, BandInvitationRepository invitationRepository) {
        this.joinRequestRepository = joinRequestRepository;
        this.bandRepository = bandRepository;
        this.bandMemberRepository = bandMemberRepository;
        this.listingRepository = listingRepository;
        this.userRepository = userRepository;
        this.userInstrumentRepository = userInstrumentRepository;
        this.invitationRepository = invitationRepository;
    }

    @Transactional
    public JoinRequestDto sendJoinRequest(int currentUserId, int bandId, int listingId) {
        Band band = getBandForUpdate(bandId);
        Listing listing = listingRepository.findById(listingId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Listing not found"));

        if (listing.getBandId() == null || listing.getBandId() != bandId || listing.getListingType() != ListingType.BAND_LOOKING_FOR_A_MUSICIAN) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Listing not found in this band");
        }

        boolean alreadyMember = band.getCreatedByUserId() == currentUserId || bandMemberRepository.findByUserIdAndBandId(currentUserId, bandId).isPresent();

        if (alreadyMember) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You are already a member of this band");
        }

        if (invitationRepository.existsByBandIdAndInvitedUserIdAndStatus(bandId, currentUserId, InvitationStatus.PENDING)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You already have an invitation to this band");
        }

        boolean alreadyRequested = joinRequestRepository.findFirstByUserIdAndBandIdAndStatus(currentUserId,bandId, JoinRequestStatus.PENDING).isPresent();
        if (alreadyRequested) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Join request already sent");
        }

        User user = userRepository.findById(currentUserId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        JoinRequest request = new JoinRequest(currentUserId, bandId, listingId);
        request.setStatus(JoinRequestStatus.PENDING);
        joinRequestRepository.save(request);
        List<UserInstrumentDto> instruments = new ArrayList<>();

        for (UserInstrument instrument : userInstrumentRepository.findByUserId(currentUserId)) {
            instruments.add(new UserInstrumentDto(instrument.getInstrument(), instrument.getExperienceLevel()));
        }
        return toDto(request, user, instruments);
    }

    @Transactional(readOnly = true)
    public List<JoinRequestDto> getJoinRequestsForBand(int currentUserId, int bandId) {
        Band band = bandRepository.findById(bandId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Band not found"));
        checkAdmin(currentUserId, band);
        List<JoinRequest> requests = joinRequestRepository.findByBandIdAndStatus(bandId, JoinRequestStatus.PENDING);

        if (requests.isEmpty()) {
            return List.of();
        }

        Set<Integer> userIds = new HashSet<>();

        for (JoinRequest request : requests) {
            userIds.add(request.getUserId());
        }

        List<User> users = userRepository.findAllById(userIds);

        List<UserInstrument> instruments = userInstrumentRepository.findByUserIdIn(userIds);

        Map<Integer, User> usersById = new HashMap<>();

        for (User user : users) {
            usersById.put(user.getId(), user);
        }

        Map<Integer, List<UserInstrumentDto>> instrumentsByUser = new HashMap<>();

        for (UserInstrument instrument : instruments) {
            instrumentsByUser.computeIfAbsent(instrument.getUserId(), id -> new ArrayList<>()).add(new UserInstrumentDto(instrument.getInstrument(), instrument.getExperienceLevel()));
        }

        List<JoinRequestDto> results = new ArrayList<>();

        for (JoinRequest request : requests) {
            User user = usersById.get(request.getUserId());
            if (user == null) {
                continue;
            }

            results.add(toDto(request, user, instrumentsByUser.getOrDefault(user.getId(), List.of())));
        }

        return results;
    }

    @Transactional
    public void acceptRequest(int currentUserId, int bandId, int requestId) {
        Band band = getBandForUpdate(bandId);
        checkAdmin(currentUserId, band);
        JoinRequest request = getPendingRequest(bandId, requestId);
        boolean alreadyMember = band.getCreatedByUserId() == request.getUserId() || bandMemberRepository.findByUserIdAndBandId(request.getUserId(), bandId).isPresent();

        if (alreadyMember) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "User is already a band member");
        }

        BandMember member = new BandMember();
        member.setUserId(request.getUserId());
        member.setBandId(bandId);
        member.setRole(BandRole.MEMBER);
        bandMemberRepository.save(member);
        request.setStatus(JoinRequestStatus.ACCEPTED);
        joinRequestRepository.save(request);
    }

    @Transactional
    public void rejectRequest(int currentUserId, int bandId, int requestId) {
        Band band = getBandForUpdate(bandId);
        checkAdmin(currentUserId, band);
        JoinRequest request = getPendingRequest(bandId, requestId);
        request.setStatus(JoinRequestStatus.REJECTED);
        joinRequestRepository.save(request);
    }

    private JoinRequest getPendingRequest(int bandId, int requestId) {
        JoinRequest request = joinRequestRepository.findById(requestId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Join request not found"));
        if (request.getBandId() != bandId) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Join request not found in this band");
        }

        if (request.getStatus() != JoinRequestStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Join request already processed");
        }
        return request;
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
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only administrators can manage join requests");
        }
    }

    private JoinRequestDto toDto(JoinRequest request, User user, List<UserInstrumentDto> instruments) {
        return new JoinRequestDto(request.getId(), request.getUserId(), request.getBandId(), request.getListingId(), request.getStatus(), user.getUsername(), user.getName(), instruments);
    }
}
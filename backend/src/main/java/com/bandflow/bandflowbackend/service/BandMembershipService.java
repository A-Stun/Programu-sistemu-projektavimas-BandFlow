package com.bandflow.bandflowbackend.service;

import com.bandflow.bandflowbackend.dto.BandMemberDto;
import com.bandflow.bandflowbackend.dto.JoinRequestDto;
import com.bandflow.bandflowbackend.dto.UserInstrumentDto;
import com.bandflow.bandflowbackend.model.*;
import com.bandflow.bandflowbackend.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Service
public class BandMembershipService {

    private final BandRepository bandRepository;
    private final BandMemberRepository bandMemberRepository;
    private final JoinRequestRepository joinRequestRepository;
    private final ListingRepository listingRepository;
    private final UserRepository userRepository;
    private final UserInstrumentRepository userInstrumentRepository;
    private final BandInvitationRepository invitationRepository;

    public BandMembershipService(BandRepository bandRepository, BandMemberRepository bandMemberRepository, JoinRequestRepository joinRequestRepository, ListingRepository listingRepository, UserRepository userRepository, UserInstrumentRepository userInstrumentRepository, BandInvitationRepository invitationRepository) {
        this.bandRepository = bandRepository;
        this.bandMemberRepository = bandMemberRepository;
        this.joinRequestRepository = joinRequestRepository;
        this.listingRepository = listingRepository;
        this.userRepository = userRepository;
        this.userInstrumentRepository = userInstrumentRepository;
        this.invitationRepository = invitationRepository;
    }

    @Transactional(readOnly = true)
    public List<BandMemberDto> getBandMembers(int currentUserId, int bandId) {
        Band band = getBandOrThrow(bandId);
        List<BandMember> members = bandMemberRepository.findByBandId(bandId);
        Map<Integer, BandRole> roles = new LinkedHashMap<>();
        roles.put(band.getCreatedByUserId(), BandRole.ADMIN);

        for (BandMember member : members) {
            roles.putIfAbsent(member.getUserId(), member.getRole());
        }

        if (!roles.containsKey(currentUserId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not a member of this band");
        }

        boolean currentUserIsAdmin = roles.get(currentUserId) == BandRole.ADMIN;
        List<User> users = userRepository.findAllById(roles.keySet());
        List<UserInstrument> instruments = userInstrumentRepository.findByUserIdIn(roles.keySet());
        Map<Integer, User> usersById = new HashMap<>();
        for (User user : users) {
            usersById.put(user.getId(), user);
        }

        Map<Integer, List<UserInstrumentDto>> instrumentsByUser = new HashMap<>();
        for (UserInstrument instrument : instruments) {
            instrumentsByUser.computeIfAbsent(instrument.getUserId(), id -> new ArrayList<>()).add(new UserInstrumentDto(instrument.getInstrument(), instrument.getExperienceLevel()));
        }

        List<BandMemberDto> results = new ArrayList<>();
        for (Map.Entry<Integer, BandRole> entry : roles.entrySet()) {
            int userId = entry.getKey();
            BandRole role = entry.getValue();
            User user = usersById.get(userId);
            if (user == null) {
                continue;
            }
            boolean creator = band.getCreatedByUserId() == userId;
            boolean canRemove = currentUserIsAdmin && !creator && role != BandRole.ADMIN;
            results.add(new BandMemberDto(userId, user.getUsername(), user.getName(), role, creator, canRemove, instrumentsByUser.getOrDefault(userId, List.of())));
        }
        return results;
    }

    @Transactional
    public void removeMember(int currentUserId, int bandId, int memberUserId){
        Band band = getBandForUpdate(bandId);
        if (!isAdmin(currentUserId, band)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only administrators can remove members");
        }

        if (band.getCreatedByUserId() == memberUserId) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Cannot remove band creator");
        }

        BandMember member = bandMemberRepository.findByUserIdAndBandId(memberUserId, bandId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Member not found"));

        if (member.getRole() == BandRole.ADMIN){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Cannot remove administrator");
        }
        bandMemberRepository.delete(member);
    }

    @Transactional
    public void leaveBand(int currentUserId, int bandId) {
        Band band = getBandForUpdate(bandId);
        if (band.getCreatedByUserId() == currentUserId) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Band creator cannot leave the band");
        }

        BandMember membership = bandMemberRepository.findByUserIdAndBandId(currentUserId, bandId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Membership not found"));
        bandMemberRepository.delete(membership);
    }


    @Transactional
    public void deleteBand(int currentUserId, int bandId) {
        Band band = getBandForUpdate(bandId);
        if (band.getCreatedByUserId() != currentUserId) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only band creator can delete the band");
        }

        joinRequestRepository.deleteByBandId(bandId);
        listingRepository.deleteByBandId(bandId);
        bandMemberRepository.deleteByBandId(bandId);
        invitationRepository.deleteByBandId(bandId);
        bandRepository.delete(band);
    }


    @Transactional(readOnly = true)
    public List<JoinRequestDto> getJoinRequestsForBand(int currentUserId, int bandId) {
        Band band = getBandOrThrow(bandId);
        if (!isAdmin(currentUserId, band)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Cannot access this band's join requests");
        }
        List<JoinRequest> requests = joinRequestRepository.findByBandId(bandId);
        List<JoinRequestDto> results = new ArrayList<>();

        for (JoinRequest request : requests) {
            results.add(new JoinRequestDto(request.getId(), request.getUserId(), request.getBandId(), request.getListingId(), request.getStatus()));
        }

        return results;
    }


    private Band getBandOrThrow(int bandId) {
        return bandRepository.findById(bandId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Band not found"));
    }


    private boolean isAdmin(int currentUserId, Band band) {
        if (band.getCreatedByUserId() == currentUserId) {
            return true;
        }

        return bandMemberRepository.findByUserIdAndBandId(currentUserId, band.getId()).map(member ->
                member.getRole() == BandRole.ADMIN).orElse(false);
    }


    private Band getBandForUpdate(int bandId){
        return bandRepository.findByIdForUpdate(bandId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Band not found"));
    }
}
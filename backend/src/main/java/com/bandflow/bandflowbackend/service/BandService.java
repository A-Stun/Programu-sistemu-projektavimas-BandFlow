package com.bandflow.bandflowbackend.service;

import com.bandflow.bandflowbackend.dto.BandDto;
import com.bandflow.bandflowbackend.dto.BandRequest;
import com.bandflow.bandflowbackend.model.*;
import com.bandflow.bandflowbackend.repository.BandRepository;
import com.bandflow.bandflowbackend.repository.BandMemberRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.*;

@Service
public class BandService {
    private final BandRepository bandRepository;
    private final BandMemberRepository bandMemberRepository;

    public BandService(BandRepository bandRepository, BandMemberRepository bandMemberRepository) {
        this.bandRepository = bandRepository;
        this.bandMemberRepository = bandMemberRepository;
    }

    @Transactional
    public BandDto createBand(int currentUserId, BandRequest request) {
        Band band = new Band();
        band.setName(request.getName().trim());
        band.setLocation(request.getLocation().trim());
        band.setGenresPlaying(new ArrayList<>(new LinkedHashSet<>(request.getGenresPlaying())));
        band.setCreatedByUserId(currentUserId);
        band.setCreationDate(LocalDate.now());
        bandRepository.save(band);

        BandMember membership = new BandMember();
        membership.setBandId(band.getId());
        membership.setUserId(currentUserId);
        membership.setRole(BandRole.ADMIN);
        bandMemberRepository.save(membership);

        return toDto(band, BandRole.ADMIN, currentUserId);
    }

    @Transactional
    public BandDto updateBand(int currentUserId, int bandId, BandRequest request) {
        Band band = bandRepository.findByIdForUpdate(bandId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Band not found"));
        BandRole role = getUserRole(currentUserId, band);
        if (role != BandRole.ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only administrators can edit the band");
        }

        band.setName(request.getName().trim());
        band.setLocation(request.getLocation().trim());
        band.setGenresPlaying(new ArrayList<>(new LinkedHashSet<>(request.getGenresPlaying())));
        bandRepository.save(band);
        return toDto(band, role, currentUserId);
    }


    @Transactional(readOnly = true)
    public List<BandDto> getMyBands(int currentUserId){
        List<Band> bands = bandRepository.findMyBands(currentUserId);
        List<BandMember> memberships = bandMemberRepository.findByUserId(currentUserId);
        Map<Integer, BandRole> roles = new HashMap<>();

        for (BandMember membership : memberships) {
            roles.put(membership.getBandId(), membership.getRole());
        }
        List<BandDto> results = new ArrayList<>();

        for (Band band : bands) {
            BandRole role;
            if (band.getCreatedByUserId() == currentUserId) {
                role = BandRole.ADMIN;
            } else {
                role = roles.get(band.getId());
            }
            results.add(toDto(band, role, currentUserId));
        }
        return results;
    }


    @Transactional(readOnly = true)
    public BandDto getBandDetails(int currentUserId, int bandId) {
        Band band = getBandOrThrow(bandId);
        BandRole role = getUserRole(currentUserId, band);

        if (role == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not a member of this band");
        }
        return toDto(band, role, currentUserId);
    }


    private Band getBandOrThrow(int bandId) {
        return bandRepository.findById(bandId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Band not found"));
    }


    private BandRole getUserRole(int currentUserId, Band band) {
        if (band.getCreatedByUserId() == currentUserId) {
            return BandRole.ADMIN;
        }
        return bandMemberRepository.findByUserIdAndBandId(currentUserId, band.getId()).map(BandMember::getRole).orElse(null);
    }

    private BandDto toDto(Band band, BandRole role, int currentUserId) {
        return new BandDto(band.getId(), band.getName(), new ArrayList<>(band.getGenresPlaying()), band.getLocation(), band.getCreatedByUserId(), band.getCreationDate(), role, band.getCreatedByUserId() == currentUserId);
    }
}
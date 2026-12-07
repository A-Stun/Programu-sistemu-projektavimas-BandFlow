package com.bandflow.bandflowbackend.service;

import com.bandflow.bandflowbackend.dto.ListingDto;
import com.bandflow.bandflowbackend.dto.ListingRequest;
import com.bandflow.bandflowbackend.model.*;
import com.bandflow.bandflowbackend.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

@Service
public class ListingService {
    private final ListingRepository listingRepository;
    private final BandRepository bandRepository;
    private final BandMemberRepository bandMemberRepository;
    private final JoinRequestRepository joinRequestRepository;

    public ListingService(ListingRepository listingRepository, BandRepository bandRepository, BandMemberRepository bandMemberRepository, JoinRequestRepository joinRequestRepository) {
        this.listingRepository = listingRepository;
        this.bandRepository = bandRepository;
        this.bandMemberRepository = bandMemberRepository;
        this.joinRequestRepository = joinRequestRepository;
    }

    @Transactional
    public ListingDto createListing(int currentUserId, int bandId, ListingRequest request) {
        checkAdmin(currentUserId, bandId,true);
        Listing listing = new Listing();
        listing.setCreatedByUserId(currentUserId);
        listing.setBandId(bandId);
        listing.setListingType(ListingType.BAND_LOOKING_FOR_A_MUSICIAN);
        applyRequest(listing, request);
        listingRepository.save(listing);
        return toDto(listing);
    }

    @Transactional(readOnly = true)
    public List<ListingDto> getBandListings(int currentUserId, int bandId){
        checkAdmin(currentUserId, bandId,false);
        List<Listing> listings = listingRepository.findByBandId(bandId);
        List<ListingDto> results = new ArrayList<>();
        for (Listing listing : listings) {
            results.add(toDto(listing));
        }
        return results;
    }


    @Transactional
    public ListingDto updateListing(int currentUserId, int bandId, int listingId, ListingRequest request) {
        checkAdmin(currentUserId, bandId,true);
        Listing listing = getListingOrThrow(bandId, listingId);
        applyRequest(listing, request);
        listingRepository.save(listing);
        return toDto(listing);
    }

    @Transactional
    public void deleteListing(int currentUserId, int bandId, int listingId) {
        checkAdmin(currentUserId, bandId,true);
        Listing listing = getListingOrThrow(bandId, listingId);
        if (joinRequestRepository.existsByListingId(listingId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Listing has existing join requests");
        }
        listingRepository.delete(listing);
    }


    private void checkAdmin(int currentUserId, int bandId, boolean forUpdate) {
        Band band = (forUpdate ? bandRepository.findByIdForUpdate(bandId) : bandRepository.findById(bandId)).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Band not found"));
        if (band.getCreatedByUserId() == currentUserId) {
            return;
        }
        boolean isAdmin = bandMemberRepository.findByUserIdAndBandId(currentUserId, bandId).map(member -> member.getRole() == BandRole.ADMIN).orElse(false);

        if (!isAdmin) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only administrators can manage listings");
        }
    }


    private Listing getListingOrThrow(int bandId, int listingId) {
        Listing listing = listingRepository.findById(listingId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Listing not found"));
        if (listing.getBandId() == null || listing.getBandId() != bandId){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Listing not found in this band");
        }
        return listing;
    }

    private void applyRequest(Listing listing, ListingRequest request) {
        listing.setInstrument(request.getInstrument());
        listing.setExperienceLevel(request.getExperienceLevel());
        listing.setGenres(new ArrayList<>(new LinkedHashSet<>(request.getGenres())));
        listing.setLocation(request.getLocation().trim());
        listing.setDescription(request.getDescription().trim());
    }

    private ListingDto toDto(Listing listing) {
        return new ListingDto(listing.getId(), listing.getBandId(), listing.getCreatedByUserId(), listing.getListingType(), listing.getInstrument(), listing.getExperienceLevel(), new ArrayList<>(listing.getGenres()), listing.getLocation(), listing.getDescription());
    }
}
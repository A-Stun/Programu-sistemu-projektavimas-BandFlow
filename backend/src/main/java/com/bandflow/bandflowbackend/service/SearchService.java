package com.bandflow.bandflowbackend.service;

import com.bandflow.bandflowbackend.dto.SearchResultDto;
import com.bandflow.bandflowbackend.model.*;
import com.bandflow.bandflowbackend.repository.BandRepository;
import com.bandflow.bandflowbackend.repository.ListingRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class SearchService {
    private final ListingRepository listingRepository;
    private final BandRepository bandRepository;

    public SearchService(ListingRepository listingRepository, BandRepository bandRepository) {
        this.listingRepository = listingRepository;
        this.bandRepository = bandRepository;
    }

    @Transactional(readOnly = true)
    public List<SearchResultDto> searchBands(Instrument instrument, ExperienceLevel experienceLevel, List<Genre> genres, String location, int currentUserId){
        List<Listing> listings = listingRepository.findByListingType(ListingType.BAND_LOOKING_FOR_A_MUSICIAN);
        List<SearchResult> results = searchBands(listings, instrument, experienceLevel, genres, location, currentUserId);
        Set<Integer> bandIds = new HashSet<>();

        for (SearchResult result : results) {
            if (result.getListing().getBandId() != null) {
                bandIds.add(result.getListing().getBandId());
            }
        }

        Map<Integer, String> bandNames = new HashMap<>();

        for (Band band : bandRepository.findAllById(bandIds)) {
            bandNames.put(band.getId(), band.getName());
        }

        List<SearchResultDto> dtos = new ArrayList<>();
        for (SearchResult result : results) {
            String bandName = bandNames.get(result.getListing().getBandId());
            dtos.add(toDto(result, bandName));
        }
        return dtos;
    }

    public List<SearchResult> searchBands(List<Listing> listings, Instrument instrument, ExperienceLevel experienceLevel, List<Genre> genres, String location, int currentUserId) {
        List<SearchResult> results = new ArrayList<>();

        for (Listing listing : listings) {
            if (listing.getCreatedByUserId() == currentUserId) {
                continue;
            }
            if (listing.getListingType() != ListingType.BAND_LOOKING_FOR_A_MUSICIAN) {
                continue;
            }
            if (instrument != null && listing.getInstrument() != instrument) {
                continue;
            }

            int score = 0;
            if (experienceLevel != null && listing.getExperienceLevel() == experienceLevel) {
                score++;
            }
            if (genres != null && !genres.isEmpty() && hasCommonGenre(listing.getGenres(), genres)) {
                score++;
            }

            if (location != null && !location.isEmpty() && location.equalsIgnoreCase(listing.getLocation())) {
                score++;
            }

            results.add(new SearchResult(listing, score));
        }

        results.sort(Comparator.comparingInt(SearchResult::getScore).reversed());
        return results;
    }

    private boolean hasCommonGenre(List<Genre> listingGenres, List<Genre> searchedGenres) {
        for (Genre genre : listingGenres) {
            if (searchedGenres.contains(genre)) {
                return true;
            }
        }

        return false;
    }

    private SearchResultDto toDto(SearchResult result, String bandName) {
        Listing listing = result.getListing();
        return new SearchResultDto(listing.getId(), listing.getBandId(), listing.getInstrument(), listing.getExperienceLevel(), new ArrayList<>(listing.getGenres()), listing.getLocation(), listing.getDescription(), result.getScore(), bandName);
    }
}
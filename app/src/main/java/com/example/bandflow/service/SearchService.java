package com.example.bandflow.service;

import com.example.bandflow.model.ExperienceLevel;
import com.example.bandflow.model.Genre;
import com.example.bandflow.model.Instrument;
import com.example.bandflow.model.Listing;
import com.example.bandflow.model.ListingType;
import com.example.bandflow.model.SearchResult;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SearchService {

    public List<SearchResult> searchBands(List<Listing> listings, Instrument instrument, ExperienceLevel experienceLevel, List<Genre> genres, String location, int CurrentUserId){
        List<SearchResult> results = new ArrayList<>();

        for(Listing listing : listings){
            if(listing.getCreatedByUserId() == CurrentUserId){
                continue;
            }
            if (listing.getListingType() != ListingType.BAND_LOOKING_FOR_A_MUSICIAN) {
                continue;
            }
            if(instrument != null && listing.getInstrument() != instrument){
                continue;
            }
            int score = 0;
            if(experienceLevel != null && listing.getExperienceLevel() == experienceLevel){
                score ++;
            }
            if(genres != null && !genres.isEmpty() && hasCommonGenre(listing.getGenres(),genres)){
                score++;
            }
            if(location != null && !location.isEmpty() && listing.getLocation().equalsIgnoreCase(location)){
                score++;
            }
            results.add(new SearchResult(listing,score));
        }

        results.sort(Comparator.comparingInt(SearchResult::getScore).reversed());
        return results;
    }

    private boolean hasCommonGenre(List<Genre> listingGenres, List<Genre> searchedGenres) {
        for(Genre genre : listingGenres){
            if(searchedGenres.contains(genre)){
                return true;
            }
        }
        return false;
    }
}

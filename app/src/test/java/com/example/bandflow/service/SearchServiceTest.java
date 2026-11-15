package com.example.bandflow.service;

import static org.junit.Assert.assertEquals;

import com.example.bandflow.model.ExperienceLevel;
import com.example.bandflow.model.Genre;
import com.example.bandflow.model.Instrument;
import com.example.bandflow.model.Listing;
import com.example.bandflow.model.ListingType;
import com.example.bandflow.model.SearchResult;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

public class SearchServiceTest {

    @Test
    public void searchBands_fullMatch_returnScore3() {
        SearchService searchService = new SearchService();
        Listing listing = new Listing(1, 1, ListingType.BAND_LOOKING_FOR_A_MUSICIAN, Instrument.GUITAR, ExperienceLevel.INTERMEDIATE, Arrays.asList(Genre.ROCK, Genre.METAL), "Vilnius", "Ieskomas gitaristas");
        List<Listing> listings = Arrays.asList(listing);
        List<SearchResult> results = searchService.searchBands(listings, Instrument.GUITAR, ExperienceLevel.INTERMEDIATE, Arrays.asList(Genre.ROCK), "Vilnius", 999);
        assertEquals(1, results.size());
        assertEquals(3, results.get(0).getScore());
    }


    @Test
    public void searchBands_partialMatch_returnsScore2() {
        SearchService searchService = new SearchService();
        Listing listing1 = new Listing(1, 1, ListingType.BAND_LOOKING_FOR_A_MUSICIAN, Instrument.GUITAR, ExperienceLevel.INTERMEDIATE, Arrays.asList(Genre.ROCK, Genre.METAL), "Kaunas", "Ieškomas gitaristas");
        Listing listing2 = new Listing(2, 2, ListingType.BAND_LOOKING_FOR_A_MUSICIAN, Instrument.GUITAR, ExperienceLevel.INTERMEDIATE, Arrays.asList(Genre.JAZZ), "Vilnius", "Ieškomas gitaristas džiazo grupei");
        List<Listing> listings = Arrays.asList(listing1, listing2);
        List<SearchResult> results = searchService.searchBands(listings, Instrument.GUITAR, ExperienceLevel.INTERMEDIATE, Arrays.asList(Genre.ROCK), "Vilnius", 999);
        assertEquals(2, results.size());
        assertEquals(2, results.get(0).getScore());
        assertEquals(2, results.get(1).getScore());
    }


    @Test
    public void searchBands_partialMatch_returnsScore1() {
        SearchService searchService = new SearchService();
        Listing listing1 = new Listing(1, 1, ListingType.BAND_LOOKING_FOR_A_MUSICIAN, Instrument.GUITAR, ExperienceLevel.INTERMEDIATE, Arrays.asList(Genre.JAZZ), "Kaunas", "Sutampa tik patirties lygis");
        Listing listing2 = new Listing(2, 2, ListingType.BAND_LOOKING_FOR_A_MUSICIAN, Instrument.GUITAR, ExperienceLevel.ADVANCED, Arrays.asList(Genre.ROCK), "Kaunas", "Sutampa tik žanras");
        Listing listing3 = new Listing(3, 3, ListingType.BAND_LOOKING_FOR_A_MUSICIAN, Instrument.GUITAR, ExperienceLevel.ADVANCED, Arrays.asList(Genre.JAZZ), "Vilnius", "Sutampa tik lokacija");
        List<Listing> listings = Arrays.asList(listing1, listing2, listing3);
        List<SearchResult> results = searchService.searchBands(listings, Instrument.GUITAR, ExperienceLevel.INTERMEDIATE, Arrays.asList(Genre.ROCK), "Vilnius", 999);
        assertEquals(3, results.size());
        assertEquals(1, results.get(0).getScore());
        assertEquals(1, results.get(1).getScore());
        assertEquals(1, results.get(2).getScore());
    }


    @Test
    public void searchBands_wrongInstrument_returnsNoResults() {
        SearchService searchService = new SearchService();
        Listing listing = new Listing(1, 1, ListingType.BAND_LOOKING_FOR_A_MUSICIAN, Instrument.DRUMS, ExperienceLevel.INTERMEDIATE, Arrays.asList(Genre.ROCK, Genre.METAL), "Vilnius", "Ieškomas būgnininkas");
        List<Listing> listings = Arrays.asList(listing);
        List<SearchResult> results = searchService.searchBands(listings, Instrument.GUITAR, ExperienceLevel.INTERMEDIATE, Arrays.asList(Genre.ROCK), "Vilnius", 999);
        assertEquals(0, results.size());
    }


    @Test
    public void searchBands_resultsAreSortedByScoreDescending() {
        SearchService searchService = new SearchService();
        Listing listing1 = new Listing(1, 1, ListingType.BAND_LOOKING_FOR_A_MUSICIAN, Instrument.GUITAR, ExperienceLevel.ADVANCED, Arrays.asList(Genre.JAZZ), "Vilnius", "Score 1");
        Listing listing3 = new Listing(2, 2, ListingType.BAND_LOOKING_FOR_A_MUSICIAN, Instrument.GUITAR, ExperienceLevel.INTERMEDIATE, Arrays.asList(Genre.ROCK), "Vilnius", "Score 3");
        Listing listing2 = new Listing(3, 3, ListingType.BAND_LOOKING_FOR_A_MUSICIAN, Instrument.GUITAR, ExperienceLevel.INTERMEDIATE, Arrays.asList(Genre.ROCK), "Kaunas", "Score 2");
        List<Listing> listings = Arrays.asList(listing1, listing3, listing2);
        List<SearchResult> results = searchService.searchBands(listings, Instrument.GUITAR, ExperienceLevel.INTERMEDIATE, Arrays.asList(Genre.ROCK), "Vilnius", 999);
        assertEquals(3, results.size());
        assertEquals(3, results.get(0).getScore());
        assertEquals(2, results.get(1).getScore());
        assertEquals(1, results.get(2).getScore());
    }

}
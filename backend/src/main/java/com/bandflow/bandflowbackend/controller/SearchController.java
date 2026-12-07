package com.bandflow.bandflowbackend.controller;

import com.bandflow.bandflowbackend.dto.SearchResultDto;
import com.bandflow.bandflowbackend.model.ExperienceLevel;
import com.bandflow.bandflowbackend.model.Genre;
import com.bandflow.bandflowbackend.model.Instrument;
import com.bandflow.bandflowbackend.service.SearchService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/search")
public class SearchController {
    private final SearchService searchService;
    public SearchController(SearchService searchService) {
        this.searchService = searchService;
    }

    @GetMapping("/bands")
    public List<SearchResultDto> searchBands(@RequestParam(required = false) Instrument instrument, @RequestParam(required = false) ExperienceLevel experienceLevel, @RequestParam(required = false) List<Genre> genres, @RequestParam(required = false) String location, @AuthenticationPrincipal Jwt jwt) {
        int currentUserId = Integer.parseInt(jwt.getSubject());
        return searchService.searchBands(instrument, experienceLevel, genres, location, currentUserId);
    }
}
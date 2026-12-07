package com.bandflow.bandflowbackend.controller;

import com.bandflow.bandflowbackend.dto.MusicianSearchResultDto;
import com.bandflow.bandflowbackend.model.ExperienceLevel;
import com.bandflow.bandflowbackend.model.Genre;
import com.bandflow.bandflowbackend.model.Instrument;
import com.bandflow.bandflowbackend.service.MusicianSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class MusicianSearchController {

    private final MusicianSearchService musicianSearchService;

    @GetMapping("/musicians")
    public List<MusicianSearchResultDto> searchMusicians(@RequestParam(required = false) Instrument instrument, @RequestParam(required = false) ExperienceLevel experienceLevel, @RequestParam(required = false) List<Genre> genres, @RequestParam(required = false) String location, @AuthenticationPrincipal Jwt jwt) {
        int currentUserId = Integer.parseInt(jwt.getSubject());
        return musicianSearchService.searchMusicians(instrument, experienceLevel, genres, location, currentUserId);
    }
}
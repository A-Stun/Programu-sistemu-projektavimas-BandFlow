package com.bandflow.bandflowbackend.controller;

import com.bandflow.bandflowbackend.dto.BandDto;
import com.bandflow.bandflowbackend.dto.BandRequest;
import com.bandflow.bandflowbackend.service.BandService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/bands")
public class BandController {
    private final BandService bandService;

    public BandController(BandService bandService) {
        this.bandService = bandService;
    }

    @PostMapping
    public ResponseEntity<BandDto> createBand(@Valid @RequestBody BandRequest request, @AuthenticationPrincipal Jwt jwt) {
        int currentUserId = Integer.parseInt(jwt.getSubject());
        BandDto band = bandService.createBand(currentUserId, request);
        return ResponseEntity.created(URI.create("/api/bands/" + band.getId())).body(band);
    }


    @PutMapping("/{bandId}")
    public BandDto updateBand(@PathVariable int bandId, @Valid @RequestBody BandRequest request, @AuthenticationPrincipal Jwt jwt) {
        int currentUserId = Integer.parseInt(jwt.getSubject());
        return bandService.updateBand(currentUserId, bandId, request);
    }

    @GetMapping("/my")
    public List<BandDto> getMyBands(@AuthenticationPrincipal Jwt jwt) {
        int currentUserId = Integer.parseInt(jwt.getSubject());
        return bandService.getMyBands(currentUserId);
    }

    @GetMapping("/{bandId}")
    public BandDto getBandDetails(@PathVariable int bandId, @AuthenticationPrincipal Jwt jwt) {
        int currentUserId = Integer.parseInt(jwt.getSubject());
        return bandService.getBandDetails(currentUserId, bandId);
    }
}
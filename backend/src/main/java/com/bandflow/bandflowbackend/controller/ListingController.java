package com.bandflow.bandflowbackend.controller;

import com.bandflow.bandflowbackend.dto.ListingDto;
import com.bandflow.bandflowbackend.dto.ListingRequest;
import com.bandflow.bandflowbackend.service.ListingService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bands/{bandId}/listings")
public class ListingController {
    private final ListingService listingService;

    public ListingController(ListingService listingService) {
        this.listingService = listingService;
    }

    @PostMapping
    public ResponseEntity<ListingDto> createListing(@PathVariable int bandId, @Valid @RequestBody ListingRequest request, @AuthenticationPrincipal Jwt jwt) {
        int currentUserId = Integer.parseInt(jwt.getSubject());
        ListingDto listing = listingService.createListing(currentUserId, bandId, request);
        return ResponseEntity.status(201).body(listing);
    }

    @GetMapping
    public List<ListingDto> getBandListings(@PathVariable int bandId, @AuthenticationPrincipal Jwt jwt) {
        int currentUserId = Integer.parseInt(jwt.getSubject());
        return listingService.getBandListings(currentUserId, bandId);
    }

    @PutMapping("/{listingId}")
    public ListingDto updateListing(@PathVariable int bandId, @PathVariable int listingId, @Valid @RequestBody ListingRequest request, @AuthenticationPrincipal Jwt jwt) {
        int currentUserId = Integer.parseInt(jwt.getSubject());
        return listingService.updateListing(currentUserId, bandId, listingId, request);
    }

    @DeleteMapping("/{listingId}")
    public ResponseEntity<Void> deleteListing(@PathVariable int bandId, @PathVariable int listingId, @AuthenticationPrincipal Jwt jwt) {
        int currentUserId = Integer.parseInt(jwt.getSubject());
        listingService.deleteListing(currentUserId, bandId, listingId);
        return ResponseEntity.noContent().build();
    }
}
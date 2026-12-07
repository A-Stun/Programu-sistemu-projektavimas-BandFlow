package com.bandflow.bandflowbackend.controller;

import com.bandflow.bandflowbackend.dto.JoinRequestDto;
import com.bandflow.bandflowbackend.service.JoinRequestService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bands/{bandId}")
public class JoinRequestController {
    private final JoinRequestService joinRequestService;

    public JoinRequestController(JoinRequestService joinRequestService) {
        this.joinRequestService = joinRequestService;
    }

    @PostMapping("/listings/{listingId}/join-requests")
    public ResponseEntity<JoinRequestDto> sendJoinRequest(
            @PathVariable int bandId,
            @PathVariable int listingId,
            @AuthenticationPrincipal Jwt jwt) {

        int currentUserId = Integer.parseInt(jwt.getSubject());

        JoinRequestDto request =
                joinRequestService.sendJoinRequest(
                        currentUserId, bandId, listingId);

        return ResponseEntity.status(201).body(request);
    }

    @GetMapping("/join-requests")
    public List<JoinRequestDto> getJoinRequests(
            @PathVariable int bandId,
            @AuthenticationPrincipal Jwt jwt) {

        int currentUserId = Integer.parseInt(jwt.getSubject());

        return joinRequestService.getJoinRequestsForBand(
                currentUserId, bandId);
    }

    @PatchMapping("/join-requests/{requestId}/accept")
    public ResponseEntity<Void> acceptRequest(
            @PathVariable int bandId,
            @PathVariable int requestId,
            @AuthenticationPrincipal Jwt jwt) {

        int currentUserId = Integer.parseInt(jwt.getSubject());

        joinRequestService.acceptRequest(
                currentUserId, bandId, requestId);

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/join-requests/{requestId}/reject")
    public ResponseEntity<Void> rejectRequest(
            @PathVariable int bandId,
            @PathVariable int requestId,
            @AuthenticationPrincipal Jwt jwt) {

        int currentUserId = Integer.parseInt(jwt.getSubject());

        joinRequestService.rejectRequest(
                currentUserId, bandId, requestId);

        return ResponseEntity.noContent().build();
    }
}
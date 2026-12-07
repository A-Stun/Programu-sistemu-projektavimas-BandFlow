package com.bandflow.bandflowbackend.controller;

import com.bandflow.bandflowbackend.dto.BandMemberDto;
import com.bandflow.bandflowbackend.dto.JoinRequestDto;
import com.bandflow.bandflowbackend.service.BandMembershipService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bands")
public class BandMembershipController {
    private final BandMembershipService bandMembershipService;

    public BandMembershipController(BandMembershipService bandMembershipService) {
        this.bandMembershipService = bandMembershipService;
    }

    @DeleteMapping("/{bandId}/members/{memberUserId}")
    public ResponseEntity<Void> removeMember(@PathVariable int bandId, @PathVariable int memberUserId, @AuthenticationPrincipal Jwt jwt) {
        int currentUserId = Integer.parseInt(jwt.getSubject());
        bandMembershipService.removeMember(currentUserId, bandId, memberUserId);
        return ResponseEntity.noContent().build();
    }


    @DeleteMapping("/{bandId}/membership")
    public ResponseEntity<Void> leaveBand(@PathVariable int bandId, @AuthenticationPrincipal Jwt jwt) {
        int currentUserId = Integer.parseInt(jwt.getSubject());
        bandMembershipService.leaveBand(currentUserId, bandId);
        return ResponseEntity.noContent().build();
    }


    @DeleteMapping("/{bandId}")
    public ResponseEntity<Void> deleteBand(@PathVariable int bandId, @AuthenticationPrincipal Jwt jwt) {
        int currentUserId = Integer.parseInt(jwt.getSubject());
        bandMembershipService.deleteBand(currentUserId, bandId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{bandId}/members")
    public List<BandMemberDto> getBandMembers(@PathVariable int bandId, @AuthenticationPrincipal Jwt jwt) {
        int currentUserId = Integer.parseInt(jwt.getSubject());
        return bandMembershipService.getBandMembers(currentUserId, bandId);
    }
}
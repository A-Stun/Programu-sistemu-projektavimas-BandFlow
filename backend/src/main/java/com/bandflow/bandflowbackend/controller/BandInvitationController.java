package com.bandflow.bandflowbackend.controller;

import com.bandflow.bandflowbackend.dto.BandInvitationDto;
import com.bandflow.bandflowbackend.service.BandInvitationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class BandInvitationController {

    private final BandInvitationService invitationService;

    @PostMapping("/bands/{bandId}/invitations/{invitedUserId}")
    @ResponseStatus(HttpStatus.CREATED)
    public void sendInvitation(@PathVariable int bandId, @PathVariable int invitedUserId, @AuthenticationPrincipal Jwt jwt) {
        int currentUserId = Integer.parseInt(jwt.getSubject());
        invitationService.sendInvitation(currentUserId, bandId, invitedUserId);
    }

    @GetMapping("/invitations/my")
    public List<BandInvitationDto> getMyInvitations(@AuthenticationPrincipal Jwt jwt) {
        int currentUserId = Integer.parseInt(jwt.getSubject());
        return invitationService.getMyInvitations(currentUserId);
    }

    @PatchMapping("/bands/{bandId}/invitations/{invitationId}/accept")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void acceptInvitation(@PathVariable int bandId, @PathVariable int invitationId, @AuthenticationPrincipal Jwt jwt) {
        int currentUserId = Integer.parseInt(jwt.getSubject());
        invitationService.acceptInvitation(
                currentUserId, bandId, invitationId);
    }

    @PatchMapping("/bands/{bandId}/invitations/{invitationId}/reject")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void rejectInvitation(@PathVariable int bandId, @PathVariable int invitationId, @AuthenticationPrincipal Jwt jwt) {
        int currentUserId = Integer.parseInt(jwt.getSubject());
        invitationService.rejectInvitation(currentUserId, bandId, invitationId);
    }
}
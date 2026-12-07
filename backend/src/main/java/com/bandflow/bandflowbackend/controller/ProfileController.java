package com.bandflow.bandflowbackend.controller;

import com.bandflow.bandflowbackend.dto.ProfileDto;
import com.bandflow.bandflowbackend.dto.ProfileRequest;
import com.bandflow.bandflowbackend.service.ProfileService;

import jakarta.validation.Valid;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {
    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping
    public ProfileDto getProfile(@AuthenticationPrincipal Jwt jwt) {
        int currentUserId = Integer.parseInt(jwt.getSubject());
        return profileService.getProfile(currentUserId);
    }

    @PutMapping
    public ProfileDto updateProfile(@Valid @RequestBody ProfileRequest request, @AuthenticationPrincipal Jwt jwt) {
        int currentUserId = Integer.parseInt(jwt.getSubject());
        return profileService.updateProfile(currentUserId, request);
    }
}
package com.bandflow.bandflowbackend.service;

import com.bandflow.bandflowbackend.dto.*;
import com.bandflow.bandflowbackend.model.*;
import com.bandflow.bandflowbackend.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
public class ProfileService {
    private final UserRepository userRepository;
    private final UserInstrumentRepository userInstrumentRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public ProfileService(UserRepository userRepository, UserInstrumentRepository userInstrumentRepository){
        this.userRepository = userRepository;
        this.userInstrumentRepository = userInstrumentRepository;
    }

    @Transactional(readOnly = true)
    public ProfileDto getProfile(int currentUserId) {
        User user = userRepository.findById(currentUserId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        List<UserInstrument> instruments = userInstrumentRepository.findByUserId(currentUserId);
        return toDto(user, instruments);
    }


    @Transactional
    public ProfileDto updateProfile(int currentUserId, ProfileRequest request){
        User user = userRepository.findByIdForUpdate(currentUserId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        Set<Instrument> selectedInstruments = new HashSet<>();
        for (UserInstrumentRequest instrument : request.getInstruments()) {
            if (!selectedInstruments.add(instrument.getInstrument())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Instrument already added");
            }
        }

        changePasswordIfRequested(user, request);
        user.setName(request.getName().trim());
        user.setLocation(request.getLocation().trim());
        user.setFavouriteGenres(new ArrayList<>(new LinkedHashSet<>(request.getFavouriteGenres())));
        user.setDescription(request.getDescription());
        user.setLookingForBand(request.isLookingForBand());

        userRepository.save(user);
        userInstrumentRepository.deleteByUserId(currentUserId);
        userInstrumentRepository.flush();

        List<UserInstrument> instruments = new ArrayList<>();
        for (UserInstrumentRequest edited : request.getInstruments()) {
            UserInstrument instrument = new UserInstrument();
            instrument.setUserId(currentUserId);
            instrument.setInstrument(edited.getInstrument());
            instrument.setExperienceLevel(edited.getExperienceLevel());
            instruments.add(instrument);
        }

        userInstrumentRepository.saveAll(instruments);
        return toDto(user, instruments);
    }



    private void changePasswordIfRequested(User user, ProfileRequest request) {
        String currentPassword = request.getCurrentPassword();
        String newPassword = request.getNewPassword();
        String confirmPassword = request.getConfirmPassword();

        boolean wantsToChangePassword = hasValue(currentPassword) || hasValue(newPassword) || hasValue(confirmPassword);

        if (!wantsToChangePassword) {
            return;
        }

        if (!hasValue(currentPassword) || currentPassword.getBytes(StandardCharsets.UTF_8).length > 72 || !passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Current password is incorrect");
        }

        if (newPassword == null || newPassword.isBlank() || newPassword.length() < 8 || newPassword.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid new password length");
        }

        if (!newPassword.equals(confirmPassword)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Passwords do not match");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
    }


    private boolean hasValue(String value) {
        return value != null && !value.isEmpty();
    }

    private ProfileDto toDto(User user, List<UserInstrument> instruments) {
        List<UserInstrumentDto> instrumentDtos = new ArrayList<>();
        for (UserInstrument instrument : instruments) {
            instrumentDtos.add(new UserInstrumentDto(instrument.getInstrument(), instrument.getExperienceLevel()));
        }
        return new ProfileDto(user.getId(), user.getUsername(), user.getName(), user.getLocation(), new ArrayList<>(user.getFavouriteGenres()), instrumentDtos, user.getDescription(), user.isLookingForBand());
    }
}
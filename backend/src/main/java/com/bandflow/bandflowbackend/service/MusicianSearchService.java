package com.bandflow.bandflowbackend.service;

import com.bandflow.bandflowbackend.dto.MusicianSearchResultDto;
import com.bandflow.bandflowbackend.dto.UserInstrumentDto;
import com.bandflow.bandflowbackend.model.*;
import com.bandflow.bandflowbackend.repository.UserRepository;
import com.bandflow.bandflowbackend.repository.UserInstrumentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MusicianSearchService {

    private final UserRepository userRepository;
    private final UserInstrumentRepository userInstrumentRepository;

    @Transactional(readOnly = true)
    public List<MusicianSearchResultDto> searchMusicians(Instrument instrument, ExperienceLevel experienceLevel, List<Genre> genres, String location, int currentUserId) {
        List<User> users = userRepository.findByLookingForBandTrueAndIdNot(currentUserId);
        if (users.isEmpty()) {
            return new ArrayList<>();
        }

        List<Integer> userIds = users.stream().map(User::getId).toList();
        Map<Integer, List<UserInstrument>> instrumentsByUser = userInstrumentRepository.findByUserIdIn(userIds).stream().collect(Collectors.groupingBy(UserInstrument::getUserId));
        List<MusicianSearchResultDto> results = new ArrayList<>();
        for (User user : users) {

            List<UserInstrument> instruments = instrumentsByUser.getOrDefault(user.getId(), Collections.emptyList());
            if (instrument != null && instruments.stream().noneMatch(i -> i.getInstrument() == instrument)) {
                continue;
            }
            int score = 0;
            if (experienceLevel != null && instruments.stream().anyMatch(i ->
                    (instrument == null || i.getInstrument() == instrument) && i.getExperienceLevel() == experienceLevel)){
                score++;
            }

            if (genres != null && !genres.isEmpty() && genres.stream().anyMatch(user.getFavouriteGenres()::contains)) {
                score++;
            }

            if (location != null && !location.isBlank() && location.trim().equalsIgnoreCase(user.getLocation())) {
                score++;
            }

            List<UserInstrumentDto> instrumentDtos = instruments.stream().map(i ->
                    new UserInstrumentDto(i.getInstrument(), i.getExperienceLevel())).toList();

            results.add(new MusicianSearchResultDto(user.getId(), user.getUsername(), user.getName(), user.getLocation(), user.getDescription(), user.getFavouriteGenres(), instrumentDtos, score));
        }

        results.sort(Comparator.comparingInt(MusicianSearchResultDto::getScore).reversed().thenComparingInt(MusicianSearchResultDto::getUserId));
        return results;
    }
}
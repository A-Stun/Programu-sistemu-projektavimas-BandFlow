package com.bandflow.bandflowbackend.service;

import com.bandflow.bandflowbackend.model.User;
import com.bandflow.bandflowbackend.dto.ProfileRequest;
import com.bandflow.bandflowbackend.dto.MusicianSearchResultDto;
import com.bandflow.bandflowbackend.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class MusicianSearchServiceTest {
    @Autowired
    private MusicianSearchService musicianSearchService;
    @Autowired
    private ProfileService profileService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private EntityManager entityManager;
    private User firstMusician;
    private User secondMusician;
    private User searchingUser;

    @BeforeEach
    void setUp() {
        firstMusician = createUser("First musician", true);
        secondMusician = createUser("Second musician", true);
        searchingUser = createUser("Searching user", true);
    }

    private User createUser(String name, boolean lookingForBand) {
        User user = new User();

        user.setUsername("test_" + UUID.randomUUID());
        user.setName(name);
        user.setPassword("test_password");
        user.setLocation("Vilnius");
        user.setFavouriteGenres(new ArrayList<>());
        user.setDescription("Test description");
        user.setLookingForBand(lookingForBand);

        return userRepository.save(user);
    }

    private void updateVisibility(User user, boolean visible) {
        ProfileRequest request = new ProfileRequest();

        request.setName(user.getName());
        request.setLocation(user.getLocation());
        request.setFavouriteGenres(new ArrayList<>());
        request.setInstruments(new ArrayList<>());
        request.setDescription(user.getDescription());
        request.setLookingForBand(visible);

        profileService.updateProfile(user.getId(), request);
        entityManager.flush();
        entityManager.clear();
    }

    private List<MusicianSearchResultDto> searchMusicians() {
        return musicianSearchService.searchMusicians(null, null, List.of(), null, searchingUser.getId()
        );
    }

    private boolean containsUser(List<MusicianSearchResultDto> results, int userId) {
        return results.stream().anyMatch(result -> result.getUserId() == userId);
    }

    @Test
    void visibilitySettingIsIsolatedBetweenUsers() {
        assertTrue(firstMusician.isLookingForBand());
        assertTrue(secondMusician.isLookingForBand());
        updateVisibility(firstMusician, false);
        User updatedFirst = userRepository.findById(firstMusician.getId()).orElseThrow();

        User updatedSecond = userRepository.findById(secondMusician.getId()).orElseThrow();

        assertFalse(updatedFirst.isLookingForBand());
        assertTrue(updatedSecond.isLookingForBand());

        assertEquals("Test description", updatedSecond.getDescription());
    }

    @Test
    void hiddenMusicianDoesNotAppearInSearch() {
        updateVisibility(firstMusician, false);
        List<MusicianSearchResultDto> results = searchMusicians();
        assertFalse(containsUser(results, firstMusician.getId()));
        assertTrue(containsUser(results, secondMusician.getId()));
    }

    @Test
    void musicianAppearsAgainAfterEnablingVisibility() {
        updateVisibility(firstMusician, false);
        assertFalse(containsUser(searchMusicians(), firstMusician.getId()));
        updateVisibility(firstMusician, true);
        assertTrue(containsUser(searchMusicians(), firstMusician.getId()));
    }

    @Test
    void currentUserDoesNotAppearInOwnSearch() {
        List<MusicianSearchResultDto> results = searchMusicians();
        assertFalse(containsUser(results, searchingUser.getId()));
        assertTrue(containsUser(results, firstMusician.getId()));
    }
}
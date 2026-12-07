package com.bandflow.bandflowbackend.service;

import com.bandflow.bandflowbackend.model.*;
import com.bandflow.bandflowbackend.repository.*;
import com.bandflow.bandflowbackend.dto.JoinRequestDto;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class BandMembershipServiceTest {

    @Autowired
    private BandMembershipService membershipService;
    @Autowired
    private JoinRequestService joinRequestService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private BandRepository bandRepository;
    @Autowired
    private ListingRepository listingRepository;
    @Autowired
    private JoinRequestRepository joinRequestRepository;

    private int jonasId;
    private int mantasId;
    private int bandId;
    private int requestId;

    @BeforeEach
    void setup() {
        User jonas = createUser("test_jonas", "Jonas");
        User mantas = createUser("test_mantas", "Mantas");

        jonasId = jonas.getId();
        mantasId = mantas.getId();

        Band band = new Band();

        band.setName("Rockers");
        band.setGenresPlaying(new ArrayList<>(List.of(Genre.ROCK)));
        band.setLocation("Vilnius");
        band.setCreatedByUserId(jonasId);
        band.setCreationDate(LocalDate.now());

        bandRepository.save(band);

        bandId = band.getId();

        Listing listing = new Listing();

        listing.setCreatedByUserId(jonasId);
        listing.setBandId(bandId);
        listing.setListingType(ListingType.BAND_LOOKING_FOR_A_MUSICIAN);
        listing.setInstrument(Instrument.GUITAR);
        listing.setExperienceLevel(ExperienceLevel.INTERMEDIATE);
        listing.setGenres(new ArrayList<>(List.of(Genre.ROCK)));
        listing.setLocation("Vilnius");
        listing.setDescription("Ieškomas gitaristas");

        listingRepository.save(listing);

        JoinRequest request = new JoinRequest(mantasId, bandId, listing.getId());

        request.setStatus(JoinRequestStatus.PENDING);

        joinRequestRepository.save(request);

        requestId = request.getId();
    }

    @Test
    void mantasCannotDeleteJonasBand() {
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> membershipService.deleteBand(mantasId, bandId));
        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
        assertTrue(bandRepository.existsById(bandId));
        assertTrue(joinRequestRepository.existsById(requestId));
    }

    @Test
    void mantasCannotReadJonasBandJoinRequests() {
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> joinRequestService.getJoinRequestsForBand(mantasId, bandId));
        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
    }

    @Test
    void jonasCanReadHisBandJoinRequests() {
        List<JoinRequestDto> requests = joinRequestService.getJoinRequestsForBand(jonasId, bandId);
        assertEquals(1, requests.size());
        assertEquals(mantasId, requests.get(0).getUserId());
        assertEquals(requestId, requests.get(0).getId());
        assertEquals(JoinRequestStatus.PENDING, requests.get(0).getStatus());
    }

    private User createUser(String username, String name) {
        User user = new User();
        user.setUsername(username);
        user.setName(name);
        user.setPassword("unused-test-password");
        user.setLocation("Vilnius");
        user.setFavouriteGenres(new ArrayList<>(List.of(Genre.ROCK)));
        return userRepository.save(user);
    }
}
package com.bandflow.bandflowbackend.controller;

import com.bandflow.bandflowbackend.model.*;
import com.bandflow.bandflowbackend.repository.*;
import com.bandflow.bandflowbackend.service.BandInvitationService;
import com.jayway.jsonpath.JsonPath;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class InvitationAuthorizationTest {
    @LocalServerPort
    private int port;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BandRepository bandRepository;

    @Autowired
    private BandMemberRepository bandMemberRepository;

    @Autowired
    private BandInvitationRepository invitationRepository;

    @Autowired
    private BandInvitationService invitationService;

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private User owner;
    private User musician;
    private User otherUser;
    private Band band;
    private BandInvitation invitation;

    @BeforeEach
    void setUp() {
        owner = createUser("Owner");
        musician = createUser("Musician");
        otherUser = createUser("Other user");
        band = new Band();
        band.setName("Authorization Test Band");
        band.setLocation("Vilnius");
        band.setCreationDate(LocalDate.now());
        band.setCreatedByUserId(owner.getId());
        band.setGenresPlaying(new ArrayList<>());

        band = bandRepository.save(band);

        BandMember membership = new BandMember();
        membership.setUserId(owner.getId());
        membership.setBandId(band.getId());
        membership.setRole(BandRole.ADMIN);

        bandMemberRepository.save(membership);
        invitationService.sendInvitation(owner.getId(), band.getId(), musician.getId());
        invitation = invitationRepository.findByBandId(band.getId()).get(0);
    }

    private User createUser(String name) {
        User user = new User();
        user.setUsername("test_" + UUID.randomUUID());
        user.setName(name);
        user.setPassword(new BCryptPasswordEncoder().encode("test1234"));
        user.setLocation("Vilnius");
        user.setFavouriteGenres(new ArrayList<>());
        user.setLookingForBand(true);

        return userRepository.save(user);
    }

    private String login(User user) throws Exception {

        String body = """
                {
                    "username": "%s",
                    "password": "test1234"
                }
                """.formatted(user.getUsername());

        HttpRequest request = HttpRequest.newBuilder().uri(URI.create("http://localhost:" + port + "/api/auth/login")).header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(body)).build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, response.statusCode());
        return JsonPath.read(response.body(), "$.token");
    }

    private HttpResponse<String> sendRequest(String method, String path, String token) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder().uri(URI.create("http://localhost:" + port + path));
        if (token != null) {
            builder.header("Authorization", "Bearer " + token);
        }
        HttpRequest request = builder.method(method, HttpRequest.BodyPublishers.noBody()).build();
        return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private String invitationPath() {
        return "/api/bands/" + band.getId() + "/invitations/" + invitation.getId();
    }

    @Test
    void unauthenticatedUserCannotReadInvitations() throws Exception {
        HttpResponse<String> response = sendRequest("GET", "/api/invitations/my", null);
        assertEquals(401, response.statusCode());
    }

    @Test
    void anotherUserCannotAcceptForeignInvitation() throws Exception {
        String token = login(otherUser);
        HttpResponse<String> response = sendRequest("PATCH", invitationPath() + "/accept", token);
        assertEquals(403, response.statusCode());
        assertEquals(InvitationStatus.PENDING, invitationRepository.findById(invitation.getId()).orElseThrow().getStatus());
        assertTrue(bandMemberRepository.findByUserIdAndBandId(otherUser.getId(), band.getId()).isEmpty());
    }

    @Test
    void userCannotReadAnotherUsersInvitations() throws Exception {
        String token = login(otherUser);
        HttpResponse<String> response = sendRequest("GET", "/api/invitations/my", token);
        assertEquals(200, response.statusCode());
        int count = JsonPath.read(response.body(), "$.length()");
        assertEquals(0, count);
    }

    @Test
    void invitedMusicianCanAcceptInvitation() throws Exception {
        String token = login(musician);
        HttpResponse<String> response = sendRequest("PATCH", invitationPath() + "/accept", token);
        assertEquals(204, response.statusCode());
        assertEquals(InvitationStatus.ACCEPTED, invitationRepository.findById(invitation.getId()).orElseThrow().getStatus());
        assertTrue(bandMemberRepository.findByUserIdAndBandId(musician.getId(), band.getId()).isPresent());
    }

    @AfterEach
    void cleanUp() {
        if (invitation != null) {
            invitationRepository.deleteById(invitation.getId());
        }

        if (band != null) {
            for (BandMember membership : bandMemberRepository.findByBandId(band.getId())) {
                bandMemberRepository.deleteById(membership.getId());
            }
            bandRepository.deleteById(band.getId());
        }
        if (owner != null) {
            userRepository.deleteById(owner.getId());
        }

        if (musician != null) {
            userRepository.deleteById(musician.getId());
        }

        if (otherUser != null) {
            userRepository.deleteById(otherUser.getId());
        }
    }

    @Test
    void concurrentInvitationAcceptanceCreatesOnlyOneMembership() throws Exception {
        String token = login(musician);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch readyLatch = new CountDownLatch(2);
        CountDownLatch startLatch = new CountDownLatch(1);
        try {
            Future<Integer> firstRequest = executor.submit(() -> {
                readyLatch.countDown();
                startLatch.await();
                return sendRequest("PATCH", invitationPath() + "/accept", token).statusCode();
            });

            Future<Integer> secondRequest = executor.submit(() -> {
                readyLatch.countDown();
                startLatch.await();
                return sendRequest("PATCH", invitationPath() + "/accept", token).statusCode();
            });
            assertTrue(readyLatch.await(5, TimeUnit.SECONDS));
            startLatch.countDown();
            int firstStatus = firstRequest.get(15, TimeUnit.SECONDS);
            int secondStatus = secondRequest.get(15, TimeUnit.SECONDS);
            System.out.println("First request status: " + firstStatus);
            System.out.println("Second request status: " + secondStatus);

            assertTrue((firstStatus == 204 && secondStatus == 409) || (firstStatus == 409 && secondStatus == 204));
            BandInvitation updatedInvitation = invitationRepository.findById(invitation.getId()).orElseThrow();
            assertEquals(InvitationStatus.ACCEPTED, updatedInvitation.getStatus());

            long membershipCount = bandMemberRepository.findByBandId(band.getId()).stream().filter(member -> member.getUserId() == musician.getId()).count();
            System.out.println("Musician membership count: " + membershipCount);
            assertEquals(1L, membershipCount);
        } finally {

            executor.shutdownNow();
        }
    }
}
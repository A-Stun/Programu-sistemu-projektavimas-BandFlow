package com.bandflow.bandflowbackend.service;

import com.bandflow.bandflowbackend.model.*;
import com.jayway.jsonpath.JsonPath;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.support.TransactionTemplate;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "spring.datasource.url=jdbc:mysql://localhost:3306/bandflow_perf",
                "spring.jpa.hibernate.ddl-auto=create-drop",
                "spring.jpa.show-sql=false"
        })
@ActiveProfiles("test")
@EnabledIfEnvironmentVariable(named = "RUN_PERFORMANCE_TEST", matches = "true")
class SearchPerformanceTest {

    private static final int COUNT = 10_000;
    private static final int BAND_COUNT = 10_000;
    private static final int REQUESTS_PER_TYPE = 50;
    private static final int WARMUP_PER_TYPE = 10;
    private static final String[] CITIES = {"Vilnius", "Kaunas", "Klaipeda", "Siauliai", "Panevezys"};

    @LocalServerPort
    private int port;

    @PersistenceContext
    private EntityManager em;

    @Autowired
    private TransactionTemplate transactionTemplate;

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10)).build();

    private record Filter(Instrument instrument, ExperienceLevel level,
                          Genre genre, String city) {
        String query() {
            return "instrument=" + instrument.name()
                    + "&experienceLevel=" + level.name()
                    + "&genres=" + genre.name()
                    + "&location=" + city;
        }
    }

    private record Sample(String type, Filter filter, double millis, int status, int results) {
        boolean successful() {
            return status == 200 && results > 0;
        }
        boolean withinLimit() {
            return successful() && millis <= 1000.0;
        }
    }

    @Test
    void searchWithThirtyThousandRecords() throws Exception {
        List<Filter> filters = seedData();
        String token = login();

        for (int i = 0; i < WARMUP_PER_TYPE; i++) {
            assertTrue(search("bands", filters.get(i), token).successful());
            assertTrue(search("musicians", filters.get(i), token).successful());
        }

        List<Sample> samples = new ArrayList<>();
        Random random = new Random(2026);
        for (int i = 0; i < REQUESTS_PER_TYPE; i++) {
            Filter filter = filters.get(random.nextInt(filters.size()));
            samples.add(search("bands", filter, token));
            samples.add(search("musicians", filter, token));
        }

        Path report = Path.of("build", "reports", "performance");
        Files.createDirectories(report);
        StringBuilder csv = new StringBuilder(
                "type,instrument,experience,genre,location,milliseconds,status,results,within_limit\n");
        for (Sample s : samples) {
            csv.append(String.format(Locale.ROOT, "%s,%s,%s,%s,%s,%.3f,%d,%d,%b%n",
                    s.type(), s.filter().instrument(), s.filter().level(), s.filter().genre(),
                    s.filter().city(), s.millis(), s.status(), s.results(), s.withinLimit()));
        }
        Files.writeString(report.resolve("search-results.csv"), csv);
        String summary = "Searchable musician profiles: " + COUNT + " (+1 searching account)\n"
                + "Bands: " + BAND_COUNT + "\n"
                + "Listings: " + COUNT + "\n"
                + "Warm-up: 10 requests per endpoint (excluded)\n"
                + "Measured requests: 50 per endpoint, sequential\n"
                + "Criterion: at least 90% successful responses within 1000 ms\n\n"
                + summarize("Bands", samples.stream().filter(s -> s.type().equals("bands")).toList())
                + summarize("Musicians", samples.stream().filter(s -> s.type().equals("musicians")).toList())
                + summarize("All", samples);
        Files.writeString(report.resolve("summary.txt"), summary);
        System.out.println(summary);

        assertTrue(samples.stream().allMatch(Sample::successful), "Every search must return HTTP 200 and nonempty results");
        assertTrue(samples.stream().filter(Sample::withinLimit).count() >= 90,
                "At least 90 of 100 searches must complete within 1000 ms");
    }

    private List<Filter> seedData() {
        Random random = new Random(42);
        List<Filter> filters = new ArrayList<>();
        String passwordHash = new BCryptPasswordEncoder().encode("performance123");
        transactionTemplate.executeWithoutResult(status -> {
            User searcher = createUser("perf_searcher", "Performance searcher", "Vilnius", Genre.values()[0], passwordHash);
            searcher.setLookingForBand(false);
            em.persist(searcher);
            int[] owners = new int[BAND_COUNT];
            for (int i = 0; i < COUNT; i++) {
                Filter f = new Filter(
                        Instrument.values()[random.nextInt(Instrument.values().length)],
                        ExperienceLevel.values()[random.nextInt(ExperienceLevel.values().length)],
                        Genre.values()[random.nextInt(Genre.values().length)],
                        CITIES[random.nextInt(CITIES.length)]);
                filters.add(f);
                User user = createUser("perf_user_" + i, "Musician " + i, f.city(), f.genre(), passwordHash);
                em.persist(user);
                UserInstrument ui = new UserInstrument();
                ui.setUserId(user.getId());
                ui.setInstrument(f.instrument());
                ui.setExperienceLevel(f.level());
                em.persist(ui);
                if (i < BAND_COUNT) owners[i] = user.getId();
                if ((i + 1) % 250 == 0) { em.flush(); em.clear(); }
            }
            int[] bandIds = new int[BAND_COUNT];
            for (int i = 0; i < BAND_COUNT; i++) {
                Band band = new Band();
                band.setName("Performance band " + i);
                band.setLocation(filters.get(i).city());
                band.setGenresPlaying(new ArrayList<>(List.of(filters.get(i).genre())));
                band.setCreatedByUserId(owners[i]);
                band.setCreationDate(LocalDate.of(2026, 1, 1));
                em.persist(band);
                bandIds[i] = band.getId();
                BandMember member = new BandMember();
                member.setBandId(band.getId());
                member.setUserId(owners[i]);
                member.setRole(BandRole.ADMIN);
                em.persist(member);
                if ((i + 1) % 250 == 0) { em.flush(); em.clear(); }
            }
            for (int i = 0; i < COUNT; i++) {
                Filter f = filters.get(i);
                int b = i % BAND_COUNT;
                Listing listing = new Listing();
                listing.setBandId(bandIds[b]);
                listing.setCreatedByUserId(owners[b]);
                listing.setListingType(ListingType.BAND_LOOKING_FOR_A_MUSICIAN);
                listing.setInstrument(f.instrument());
                listing.setExperienceLevel(f.level());
                listing.setGenres(new ArrayList<>(List.of(f.genre())));
                listing.setLocation(f.city());
                listing.setDescription("Performance test listing " + i);
                em.persist(listing);
                if ((i + 1) % 250 == 0) { em.flush(); em.clear(); }
            }
        });
        transactionTemplate.executeWithoutResult(status -> {
            assertEquals((long) COUNT, em.createQuery(
                    "SELECT COUNT(u) FROM User u WHERE u.lookingForBand = true", Long.class)
                    .getSingleResult().longValue());
            assertEquals((long) BAND_COUNT, em.createQuery(
                    "SELECT COUNT(b) FROM Band b", Long.class)
                    .getSingleResult().longValue());
            assertEquals((long) COUNT, em.createQuery(
                    "SELECT COUNT(l) FROM Listing l", Long.class)
                    .getSingleResult().longValue());
        });
        return filters;
    }

    private User createUser(String username, String name, String city, Genre genre, String passwordHash) {
        User user = new User();
        user.setUsername(username);
        user.setName(name);
        user.setLocation(city);
        user.setPassword(passwordHash);
        user.setFavouriteGenres(new ArrayList<>(List.of(genre)));
        user.setDescription("Performance test profile");
        user.setLookingForBand(true);
        return user;
    }

    private String login() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/api/auth/login"))
                .timeout(Duration.ofSeconds(30))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(
                        "{\"username\":\"perf_searcher\",\"password\":\"performance123\"}"))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, response.statusCode());
        return JsonPath.read(response.body(), "$.token");
    }

    private Sample search(String type, Filter filter, String token) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/api/search/" + type + "?" + filter.query()))
                .timeout(Duration.ofSeconds(30))
                .header("Authorization", "Bearer " + token)
                .GET().build();
        long start = System.nanoTime();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        double millis = (System.nanoTime() - start) / 1_000_000.0;
        int results = response.statusCode() == 200 ? JsonPath.read(response.body(), "$.length()") : 0;
        return new Sample(type, filter, millis, response.statusCode(), results);
    }

    private String summarize(String label, List<Sample> samples) {
        List<Double> times = samples.stream().map(Sample::millis).sorted().toList();
        long passed = samples.stream().filter(Sample::withinLimit).count();
        double avg = times.stream().mapToDouble(Double::doubleValue).average().orElseThrow();
        double p90 = times.get((int) Math.ceil(times.size() * .90) - 1);
        double p95 = times.get((int) Math.ceil(times.size() * .95) - 1);
        return String.format(Locale.ROOT,
                "%s: %d/%d within limit (%.1f%%), avg %.2f ms, P90 %.2f ms, P95 %.2f ms, max %.2f ms%n",
                label, passed, samples.size(), 100.0 * passed / samples.size(), avg, p90, p95,
                times.get(times.size() - 1));
    }
}

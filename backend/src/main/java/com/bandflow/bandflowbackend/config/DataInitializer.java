package com.bandflow.bandflowbackend.config;

import com.bandflow.bandflowbackend.model.*;
import com.bandflow.bandflowbackend.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

@Component
@Profile("dev")
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final BandRepository bandRepository;
    private final BandMemberRepository bandMemberRepository;
    private final ListingRepository listingRepository;
    private final UserInstrumentRepository userInstrumentRepository;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    private final Random random = new Random(42);

    private final String[] cities = {
            "Vilnius", "Kaunas", "Klaipėda",
            "Šiauliai", "Panevėžys", "Alytus"
    };

    private final String[] names = {
            "Lukas", "Ieva", "Tomas", "Gabija",
            "Matas", "Emilija", "Paulius", "Ugnė",
            "Domas", "Austėja", "Rokas", "Greta",
            "Justas", "Monika"
    };

    private final String[] bandNames = {
            "Northern Echo", "Black River", "Midnight",
            "Blue Horizon", "Broken Strings", "Wild Sound",
            "Electric Storm", "Silver Moon", "Dark Waves",
            "Fire Within", "Neon Lights", "Lost Frequencies",
            "Silent Noise", "Red Sky", "The Outsiders",
            "Urban Pulse", "Golden Hour", "After Rain",
            "Iron Soul", "Velvet Road", "Deep Forest",
            "Zero Gravity", "Moonlight Drive", "High Voltage"
    };

    public DataInitializer(
            UserRepository userRepository,
            BandRepository bandRepository,
            BandMemberRepository bandMemberRepository,
            ListingRepository listingRepository,
            UserInstrumentRepository userInstrumentRepository) {

        this.userRepository = userRepository;
        this.bandRepository = bandRepository;
        this.bandMemberRepository = bandMemberRepository;
        this.listingRepository = listingRepository;
        this.userInstrumentRepository = userInstrumentRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {

        if (userRepository.existsByUsername("demo001")) {
            return;
        }

        // Paliekame ankstesnius testinius naudotojus

        User jonas = userRepository.findByUsername("jonas")
                .orElseGet(() -> userRepository.save(
                        new User("jonas",
                                passwordEncoder.encode("123"),
                                "Jonas",
                                List.of(Genre.ROCK, Genre.METAL),
                                "Vilnius")));

        User mantas = userRepository.findByUsername("mantas")
                .orElseGet(() -> userRepository.save(
                        new User("mantas",
                                passwordEncoder.encode("123"),
                                "Mantas",
                                List.of(Genre.ROCK),
                                "Vilnius")));

        addInstrument(jonas, Instrument.GUITAR,
                ExperienceLevel.INTERMEDIATE);

        addInstrument(mantas, Instrument.GUITAR,
                ExperienceLevel.INTERMEDIATE);

        // Sukuriame 98 papildomus naudotojus

        List<User> demoUsers = new ArrayList<>();

        for (int i = 0; i < 98; i++) {

            String username = String.format(
                    Locale.ROOT, "demo%03d", i + 1);

            User user = new User(
                    username,
                    passwordEncoder.encode("123"),
                    pick(names) + " " + (i + 1),
                    randomGenres(),
                    pick(cities)
            );

            userRepository.save(user);
            demoUsers.add(user);

            addRandomInstruments(user);
        }

        // Jono grupė pagrindiniam testavimo scenarijui

        Band rockers = createBand(
                jonas,
                "Rockers",
                List.of(Genre.ROCK, Genre.METAL),
                "Vilnius"
        );

        createListing(
                rockers,
                Instrument.GUITAR,
                ExperienceLevel.INTERMEDIATE,
                "Ieškome gitaristo roko grupei."
        );

        // Sukuriame 24 papildomas grupes

        for (int i = 0; i < 24; i++) {

            User owner = demoUsers.get(i);

            Band band = createBand(
                    owner,
                    bandNames[i],
                    randomGenres(),
                    owner.getLocation()
            );

            // Kiekvienai grupei pridedame po du narius

            addMember(
                    band,
                    demoUsers.get(24 + i * 2),
                    BandRole.MEMBER
            );

            addMember(
                    band,
                    demoUsers.get(25 + i * 2),
                    BandRole.MEMBER
            );

            // Pirmos 20 grupių turės po 6 skelbimus

            if (i < 20) {

                for (int j = 0; j < 6; j++) {

                    Instrument instrument =
                            pick(Instrument.values());

                    ExperienceLevel experience =
                            pick(ExperienceLevel.values());

                    createListing(
                            band,
                            instrument,
                            experience,
                            "Grupė " + band.getName()
                                    + " ieško muzikanto: "
                                    + instrument
                    );
                }
            }
        }

        System.out.println("Demo data created successfully!");
        System.out.println("Users: " + userRepository.count());
        System.out.println("Bands: " + bandRepository.count());
        System.out.println("Listings: " + listingRepository.count());
        System.out.println("Band members: "
                + bandMemberRepository.count());
        System.out.println("User instruments: "
                + userInstrumentRepository.count());
    }

    private Band createBand(
            User owner,
            String name,
            List<Genre> genres,
            String location) {

        Band band = new Band();

        band.setName(name);
        band.setGenresPlaying(new ArrayList<>(genres));
        band.setLocation(location);
        band.setCreatedByUserId(owner.getId());
        band.setCreationDate(
                LocalDate.now().minusDays(random.nextInt(730))
        );

        bandRepository.save(band);

        addMember(band, owner, BandRole.ADMIN);

        return band;
    }

    private void addMember(
            Band band, User user, BandRole role) {

        BandMember member = new BandMember();

        member.setBandId(band.getId());
        member.setUserId(user.getId());
        member.setRole(role);

        bandMemberRepository.save(member);
    }

    private void createListing(
            Band band,
            Instrument instrument,
            ExperienceLevel experience,
            String description) {

        Listing listing = new Listing();

        listing.setCreatedByUserId(band.getCreatedByUserId());
        listing.setBandId(band.getId());
        listing.setListingType(
                ListingType.BAND_LOOKING_FOR_A_MUSICIAN);

        listing.setInstrument(instrument);
        listing.setExperienceLevel(experience);
        listing.setGenres(
                new ArrayList<>(band.getGenresPlaying()));

        listing.setLocation(band.getLocation());
        listing.setDescription(description);

        listingRepository.save(listing);
    }

    private void addInstrument(
            User user,
            Instrument instrument,
            ExperienceLevel experience) {

        if (userInstrumentRepository
                .findFirstByUserIdAndInstrument(
                        user.getId(), instrument).isPresent()) {
            return;
        }

        UserInstrument userInstrument = new UserInstrument();

        userInstrument.setUserId(user.getId());
        userInstrument.setInstrument(instrument);
        userInstrument.setExperienceLevel(experience);

        userInstrumentRepository.save(userInstrument);
    }

    private void addRandomInstruments(User user) {

        List<Instrument> instruments =
                new ArrayList<>(List.of(Instrument.values()));

        Collections.shuffle(instruments, random);

        int count = 1 + random.nextInt(
                Math.min(3, instruments.size()));

        for (int i = 0; i < count; i++) {

            addInstrument(
                    user,
                    instruments.get(i),
                    pick(ExperienceLevel.values())
            );
        }
    }

    private List<Genre> randomGenres() {

        List<Genre> genres =
                new ArrayList<>(List.of(Genre.values()));

        Collections.shuffle(genres, random);

        int count = 1 + random.nextInt(
                Math.min(3, genres.size()));

        return new ArrayList<>(genres.subList(0, count));
    }

    private <T> T pick(T[] values) {
        return values[random.nextInt(values.length)];
    }
}
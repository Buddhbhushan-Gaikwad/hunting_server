package com.huntingtoncare.doctor;

import com.huntingtoncare.config.StartupDataSeederLock;
import com.huntingtoncare.user.AppRole;
import com.huntingtoncare.user.AppUser;
import com.huntingtoncare.user.AppUserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Locale;

@Component
public class DemoDoctorSeeder implements CommandLineRunner {
    private static final ZoneId INDIA = ZoneId.of("Asia/Kolkata");
    private final AppUserRepository users;
    private final DoctorProfileRepository doctors;
    private final DoctorAvailabilityRepository availability;
    private final PasswordEncoder passwordEncoder;
    private final StartupDataSeederLock startupDataSeederLock;

    public DemoDoctorSeeder(AppUserRepository users, DoctorProfileRepository doctors,
                            DoctorAvailabilityRepository availability, PasswordEncoder passwordEncoder,
                            StartupDataSeederLock startupDataSeederLock) {
        this.users = users;
        this.doctors = doctors;
        this.availability = availability;
        this.passwordEncoder = passwordEncoder;
        this.startupDataSeederLock = startupDataSeederLock;
    }

    @Override
    @Transactional
    public void run(String... args) {
        seed();
    }

    @Transactional
    public void seed() {
        startupDataSeederLock.acquire();
        List<String[]> rows = readSeedRows();
        for (int index = 0; index < rows.size(); index++) {
            int demoNumber = index + 1;
            String[] row = rows.get(index);
            String email = row[0].trim().toLowerCase(Locale.ROOT);
            AppUser user = users.findByEmailIgnoreCase(email).orElseGet(() -> users.save(
                    new AppUser(row[2], email, passwordEncoder.encode(row[1]), AppRole.DOCTOR)));
            DoctorProfile profile = doctors.findByUserId(user.getId()).orElseGet(() -> doctors.save(new DoctorProfile(
                    user, row[3], row[4], Integer.parseInt(row[5]),
                    "/assets/doctors/doctor-%02d.svg".formatted(demoNumber), row[6], row[7], row[8],
                    DoctorVerificationStatus.VERIFIED_DEMO)));
            if (!availability.existsByDoctorId(profile.getId())) {
                addDemoAvailability(profile);
            }
        }
    }

    private List<String[]> readSeedRows() {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                new ClassPathResource("demo-doctors.csv").getInputStream(), StandardCharsets.UTF_8))) {
            return reader.lines().skip(1).map(line -> line.split(",", -1)).toList();
        } catch (IOException exception) {
            throw new IllegalStateException("Demo doctor seed file is unavailable", exception);
        }
    }

    private void addDemoAvailability(DoctorProfile doctor) {
        LocalDate date = LocalDate.now(INDIA).plusDays(1);
        int businessDaysAdded = 0;
        while (businessDaysAdded < 7) {
            if (date.getDayOfWeek().getValue() <= 5) {
                for (LocalTime time : List.of(LocalTime.of(10, 0), LocalTime.of(13, 30), LocalTime.of(16, 0))) {
                    var startsAt = date.atTime(time).atZone(INDIA).toInstant();
                    availability.save(new DoctorAvailability(doctor, startsAt, startsAt.plusSeconds(45 * 60L)));
                }
                businessDaysAdded++;
            }
            date = date.plusDays(1);
        }
    }
}
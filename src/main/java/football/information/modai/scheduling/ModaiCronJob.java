package football.information.modai.scheduling;

import football.information.modai.model.Fixture;
import football.information.modai.repository.FixtureRepository;
import football.information.modai.service.FixtureService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static football.information.modai.util.DateUtil.getCurrentDate;
import static football.information.modai.util.DateUtil.getTomorrowDate;

@Component
@Slf4j
public class ModaiCronJob {
    private final FixtureService fixtureService;
    private final FixtureRepository fixtureRepository;

    public ModaiCronJob(FixtureService fixtureService, FixtureRepository fixtureRepository) {
        this.fixtureService = fixtureService;
        this.fixtureRepository = fixtureRepository;
    }

    // Scheduled task to run every 4 hours using the injected cron expression
    @Scheduled(cron = "0 0 0/4 * * ?")
    public void fetchFixtures() {
        String today = getCurrentDate();
        String tomorrow = getTomorrowDate();
        System.out.println("Fetching fixtures for today: " + today);
        fixtureService.getFixtures(today);

        System.out.println("Fetching fixtures for tomorrow: " + tomorrow);
        fixtureService.getFixtures(tomorrow);
    }

    @Scheduled(cron = "0 0/15 * * * ?")
    public void updateFixture() {
        System.out.println("Updating fixtures...");

        Optional<List<Fixture>> optionalFixtures = fixtureRepository.findByStatus("NS");
        if (optionalFixtures.isEmpty()) {
            return;
        }

        Date currentDate = new Date();
        LocalDateTime currentTime = currentDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();

        List<Fixture> filteredFixtures = optionalFixtures.get().stream()
                .filter(fixture -> {
                    Date fixtureDate = fixture.getTimeStart();
                    LocalDateTime fixtureTime = fixtureDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
                    return fixtureTime.isBefore(currentTime.minusHours(2));
                })
                .toList();

        for (Fixture fixture : filteredFixtures) {
            Fixture fixtureUpdated = fixtureService.getFixtureByIdFromAPI(fixture.getFixtureId(), false);
            // Call method to fetch force fixture from API
            if (fixtureUpdated == null) {
                continue;
            }
            fixture.setStatus(fixtureUpdated.getStatus());
            if (fixtureUpdated.getStatus().equals("FT")) {
                fixture.setScoreHome(fixtureUpdated.getScoreHome());
                fixture.setScoreAway(fixtureUpdated.getScoreAway());
            }
            System.out.println("Fixture with ID " + fixture.getFixtureId() + " updated.");
        }
    }
}
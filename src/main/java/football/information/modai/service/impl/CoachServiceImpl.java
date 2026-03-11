package football.information.modai.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import football.information.modai.model.Coach;
import football.information.modai.repository.CoachRepository;
import football.information.modai.service.CoachService;
import football.information.modai.service.FootballApiService;
import football.information.modai.util.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
public class CoachServiceImpl implements CoachService {

    private final FootballApiService footballApiService;
    private final ObjectMapper objectMapper;
    private final CoachRepository coachRepository;

    public CoachServiceImpl(FootballApiService footballApiService, CoachRepository coachRepository) {
        this.footballApiService = footballApiService;
        this.coachRepository = coachRepository;
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public Coach getCoachByTeam(int teamId) {
        // Check the database first
        Optional<Coach> existingCoach = coachRepository.findByTeamId(teamId);

        // If found, return the existing coach
        return existingCoach.orElseGet(() -> getCoachByAPI(teamId));
    }

    private Coach getCoachByAPI(int teamId) {
        // If not found, make the API call to fetch the coach
        Map<String, String> params = new HashMap<>();
        params.put("team", String.valueOf(teamId));
        String response = footballApiService.callApi("coachs", params);

        try {
            // Parse the JSON response
            JsonNode jsonNode = objectMapper.readTree(response);
            JsonNode responseNode = jsonNode.path("response");

            // Check if responseNode is empty
            if (responseNode.isEmpty()) {
                log.info("No Coach found for the given team ID");
                return new Coach();
            }
            Coach selectedCoach = new Coach();

            responseNode.forEach(coachNode -> {
                JsonNode careerNodes = coachNode.path("career");
                careerNodes.forEach(career -> {
                    int teamIdResponse = career.path("team").path("id").asInt();
                    String startDateStr = career.path("start").asText();
                    boolean isCurrent = career.path("end").isNull();

                    if (teamIdResponse == teamId && isCurrent) {
                        Date startDate;
                        try {
                            startDate = DateUtil.convertToDate(startDateStr);
                        } catch (ParseException e) {
                            throw new RuntimeException("Invalid date format: " + e.getMessage());
                        }

                        // Check if this coach should replace the currently selected coach
                        if (selectedCoach.getCoachId() == 0 || startDate.compareTo(selectedCoach.getStartDate()) > 0) {
                            selectedCoach.setCoachId(coachNode.path("id").asInt());
                            selectedCoach.setName(coachNode.path("name").asText());
                            selectedCoach.setAge(coachNode.path("age").asInt());
                            selectedCoach.setNationality(coachNode.path("nationality").asText());
                            selectedCoach.setPhoto(coachNode.path("photo").asText());
                            selectedCoach.setTeamId(teamId);
                            selectedCoach.setTeamName(career.path("team").path("name").asText());
                            selectedCoach.setTeamLogo(career.path("team").path("logo").asText());
                            selectedCoach.setStartDate(startDate);
                        }
                    }
                });
            });

            // Save the new coach to the database and return it
            return coachRepository.save(selectedCoach);

        } catch (Exception e) {
            throw new RuntimeException("Error processing coach response", e);
        }
    }
}
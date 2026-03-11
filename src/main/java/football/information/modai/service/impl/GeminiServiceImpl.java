package football.information.modai.service.impl;

import football.information.modai.model.AIAnalysis;
import football.information.modai.model.Fixture;
import football.information.modai.model.request.GeminiRequest;
import football.information.modai.repository.AIAnalysisRepository;
import football.information.modai.service.CoachService;
import football.information.modai.service.FixtureService;
import football.information.modai.service.GeminiService;
import football.information.modai.service.InjuredPlayerService;
import football.information.modai.service.PlayerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static football.information.modai.util.DateUtil.formatDate;

@Slf4j
@Service
@RequiredArgsConstructor
public class GeminiServiceImpl implements GeminiService {

    private final FixtureService fixtureService;
    private final CoachService coachService;
    private final PlayerService playerService;
    private final InjuredPlayerService injuredPlayerService;
    private final AIAnalysisRepository aiAnalysisRepository;
    @Value("${gemini.api.cotent-url}")
    private String geminiApiContentUrl;
    @Value("${gemini.api.key}")
    private String geminiApiKey;

    @Override
    public AIAnalysis generateAnalysis(Integer fixtureId) {

        Optional<AIAnalysis> existingAIAnalysis = aiAnalysisRepository.findByFixtureId(fixtureId);

        // If found, return the existing injuredPlayer
        if (existingAIAnalysis.isPresent() && !ObjectUtils.isEmpty(existingAIAnalysis.get())) {
            return existingAIAnalysis.get();
        }

        RestTemplate restTemplate = new RestTemplate();
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            GeminiRequest request = new GeminiRequest();
            GeminiRequest.Content content = new GeminiRequest.Content();
            GeminiRequest.Part part = new GeminiRequest.Part();

            Fixture fixture = fixtureService.getFixtureById(fixtureId);
            String fixtureDate = formatDate(fixture.getTimeStart());
            String home = fixture.getNameHome();
            String away = fixture.getNameAway();
            String homeCoach = coachService.getCoachByTeam(fixture.getIdHome()).getName();
            String awayCoach = coachService.getCoachByTeam(fixture.getIdAway()).getName();

            String homePlayers = playerService.getPlayersByTeam(fixture.getIdHome()).stream()
                    .map(player -> String.format("%s(%s)",
                            player.getName(), player.getPosition())) // Map the Player object to just the player's name (if necessary)
                    .collect(Collectors.joining(", "));

            String awayPlayers = playerService.getPlayersByTeam(fixture.getIdAway()).stream()
                    .map(player -> String.format("%s(%s)",
                            player.getName(), player.getPosition())) // Map the Player object to just the player's name (if necessary)
                    .collect(Collectors.joining(", "));

            String injuredPlayers = injuredPlayerService.getInjuredPlayersByFixture(fixtureId).stream()
                    .map(injuredPlayer ->
                            injuredPlayer.getName() + "-" +
                                    injuredPlayer.getTeamName() + "-" +
                                    injuredPlayer.getReasonInjure())
                    .collect(Collectors.joining(", "));

            List<Fixture> listHeadToHead = fixtureService.getListHeadToHead(fixtureId);
            String h2h = "NEVER FACED";
            if (!CollectionUtils.isEmpty(listHeadToHead)) {
                h2h = listHeadToHead.stream().map(fixture1 -> String.format("%s %s - %s %s",
                        fixture1.getNameHome(), fixture1.getScoreHome(),
                        fixture1.getScoreAway(), fixture1.getNameAway())
                ).collect(Collectors.joining(", "));
            }
            String betOdds = "No odds data";
            if (!StringUtils.isEmpty(fixture.getOddHome()) || !StringUtils.isEmpty(fixture.getOddAway())) {
                betOdds = String.format("%s : %s, %s : %s",
                        home, fixture.getOddHome(),
                        away, fixture.getOddAway());
            }
            String prompt = "Please provide an analysis of the " + home + " (Home) - coached by " + homeCoach +
                    " vs " + away + " - coached by " + awayCoach +
                    " match in the " + fixture.getLeagueName() + " at " + fixtureDate +
                    ". Players in contract: " + home + " - " + homePlayers + ", " +
                    away + " - " + awayPlayers +
                    ". Players injured in the match: " + injuredPlayers +
                    ". Head to head : " + h2h +
                    ". " + betOdds +
                    ". The player and coach information is accurate as above; no assumptions made. " +
                    "Provide the best title for the match and a short paragraph summarizing the match in Vietnamese. " +
                    "Format the response in JSON with keys in English and values in Vietnamese. " +
                    "Include the following: " +
                    "- more than 5 strengths and more than 5 weaknesses for each team (encourage more values if accurate). " +
                    "- more than 5 perspectives for each team, including detailed comments on: recent performance, current issues, head-to-head record, and the impact of key players. " +
                    "Ensure each perspective is supported by specific data and analysis relevant to the match. " +
                    "- Predictions (JSON 'bet') must include more than 11 answers based on accurate and specific data. " +
                    "Provide detailed predictions for the match as follows: "
                    + "1. Goals: Specify whether the total goals scored will be greater than or less than a specific threshold. "
                    + "Ensure logical consistency: if the predicted result implies a certain number of goals (e.g., 1-2, 2-2, 2-1, 3-0, 4-0, 3-3, 4-4, 3-2,...), the total goals prediction ('greater than' or 'less than') must align with this. "
                    + "For example, a result of 1-2, 2-2, 2-1, 3-0, 4-0, 3-3, 4-4, 3-2,... must correspond to a prediction of 'greater than 2.5 goals.' "
                    + "2. Handicap: Provide the handicap values for each half and the whole match. Clearly justify why the suggested handicap is appropriate based on team strengths, tactics, or recent trends. "
                    + "3. First Goal: Indicate which team is likely to score first, supported by evidence such as attacking momentum, defensive vulnerabilities, or historical data. "
                    + "4. Half-by-Half Goals: Predict whether there will be more goals in the first half or the second half, and explain your reasoning (e.g., teams' playstyles, fitness levels, or historical patterns). "
                    + "5. Yellow Cards: Estimate the number of yellow cards (e.g., 'more than 3' or 'less than 5') with justifications like referee tendencies, match tension, or players' disciplinary records. "
                    + "6. Corners: Predict which team will earn more corners, specify the expected difference (e.g., 'Home will have 2–3 more corners than their opponent'), "
                    + "and predict whether the total corners for both teams will be greater than or less than a specific threshold (e.g., 'more than 8 corners in total'). "
                    + "Justify this with reliable data, such as average corners per game, attacking tendencies, or historical matchups. "
                    + "7. Both Teams to Score: Indicate whether both teams are likely to score in the match (Yes/No), and provide reasons based on attacking and defensive statistics. "
                    + "Key Rule: Ensure the predictions are logically consistent: "
                    + "- The 'result' must match all other predictions. For example, if the result is 1-2, 2-2, 2-1, 3-0, 4-0, 3-3, 4-4, 3-2,..., the total goals must be predicted as 'greater than 2.5,' and not 'less than 2.5.' "
                    + "- When comparing metrics like corners, specify the expected difference (e.g., 'more than 2 corners') instead of general statements like 'will have more.' "
                    + "- Predictions for handicaps, cards, corners, and both teams to score must align with the match context and statistical evidence. "
                    + "Focus: Provide predictions in relative terms (e.g., 'greater than,' 'less than,' or specific ranges) rather than exact figures. Only include well-supported, data-driven insights." +
                    "and my information about coaches and players is accurate, no use \"If\" " +
                    "Provide a response for the available squad of both teams , ensuring exactly 11 players per team, chosen only from the " + homePlayers + "," + awayPlayers + " and not from the \"injured players\"" + injuredPlayers + "." +
                    "Do not add any players beyond those listed. Ensure that no unlisted or irrelevant players are added. Can refer https://www.fotmob.com/ to get predict squads. " +
                    "The JSON structure should be: " +
                    "{\"ai\":{" +
                        "\"general\":\"value in Vietnamese\"," +
                        "\"home\":" +
                        "{" +
                            "\"strengths\":\"array with more than 5 values, each value on a new line in Vietnamese\"," +
                            "\"weaknesses\":\"array with more than 5 values, each value on a new line in Vietnamese\"" +
                        "}," +
                        "\"away\":" +
                        "{" +
                            "\"strengths\":\"array with more than 5 values, each value on a new line in Vietnamese\"," +
                            "\"weaknesses\":\"array with more than 5 values, each value on a new line in Vietnamese\"" +
                        "}," +
                        "\"perspectives\":" +
                        "{" +
                            "\"home\":\"array with more than 5 values, each value on a new line in Vietnamese\"," +
                            "\"away\":\"array with more than 5 values, each value on a new line in Vietnamese\"" +
                        "}," +
                        "\"title\":\"value in Vietnamese\"," +
                        "\"result\":\"value in Vietnamese (format like number-number), predict smart please\"," +
                        "\"bet\":\"array values, more than 11 values only single text prediction (predict - reason based on accurate data) in Vietnamese, capitalize the bets you are pretty sure about.\"," +
                        "\"squads\": " +
                        "{" +
                            "\"home\": " +
                            "{" +
                                "\"formation\": \"formation name\", " +
                                "\"players\": " +
                                "[{" +
                                    "\"name\": \"player name(must exists in the list of players in contract (in prompt), but is not in the list of injured players (in prompt))\", " +
                                    "\"position\": \"player position\"" +
                                "]}, " +
                            "\"away\": " +
                             "{" +
                                "\"formation\": \"formation name\", " +
                                "\"players\": " +
                                "[{" +
                                    "\"name\": \"player name(must exists in the list of players in contract (in prompt), but is not in the list of injured players (in prompt))\", " +
                                    "\"position\": \"player position\"" +
                                "}]" +
                            "}" +
                        "}" +
                    "}.";
            log.info(prompt);
            part.setText(prompt);
            content.setParts(Collections.singletonList(part));
            request.setContents(Collections.singletonList(content));

            HttpEntity<GeminiRequest> entity = new HttpEntity<>(request, headers);

            String reponse = restTemplate
                    .exchange(geminiApiContentUrl + geminiApiKey, HttpMethod.POST, entity, String.class).getBody();
            if (StringUtils.isEmpty(reponse)) {
                return new AIAnalysis();
            }
            String jsonText = reponse.substring(reponse.indexOf("json") + 5, reponse.lastIndexOf("```"));
            jsonText = jsonText.trim().replace("\\n", "").replace("\\\"", "\"");
            jsonText = jsonText.substring(1);
            AIAnalysis analysis = new AIAnalysis();
            analysis.setFixtureId(fixtureId);
            analysis.setPrompt(prompt);
            analysis.setAnalysis(jsonText);
            return aiAnalysisRepository.saveAndFlush(analysis);
        } catch (Exception e) {
            log.error("Error occurred while calling GEMINI API", e);
            throw new RuntimeException("Failed to process GEMINI API request", e);
        }
    }
}

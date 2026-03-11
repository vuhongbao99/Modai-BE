package football.information.modai.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import football.information.modai.model.bet.Bet;
import football.information.modai.model.bet.BetValue;
import football.information.modai.model.bet.Bookmaker;
import football.information.modai.repository.BetRepository;
import football.information.modai.repository.BetValueRepository;
import football.information.modai.repository.BookmakerRepository;
import football.information.modai.service.FootballApiService;
import football.information.modai.service.OddsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import java.util.*;

@Slf4j
@Service
public class OddsServiceImpl implements OddsService {

    private final FootballApiService footballApiService;
    private final ObjectMapper objectMapper;
    private final BookmakerRepository bookmakerRepository;
    private final BetRepository betRepository;
    private final BetValueRepository betValueRepository;

    public OddsServiceImpl(FootballApiService footballApiService, ObjectMapper objectMapper, BookmakerRepository bookmakerRepository, BetRepository betRepository, BetValueRepository betValueRepository) {
        this.footballApiService = footballApiService;
        this.objectMapper = objectMapper;
        this.bookmakerRepository = bookmakerRepository;
        this.betRepository = betRepository;
        this.betValueRepository = betValueRepository;
    }

    @Override
    public List<Bookmaker> getOddsWithFixtureId(int fixtureId) {
        // Check the database first
        Optional<List<Bookmaker>> existingBookmakers = bookmakerRepository.findByFixtureId(fixtureId);

        // If found, return the existing injuredPlayer
        if (existingBookmakers.isPresent() && !CollectionUtils.isEmpty(existingBookmakers.get())) {
            return existingBookmakers.get();
        }

        // If not found, make the API call to fetch the injuredPlayer
        Map<String, String> params = new HashMap<>();
        params.put("fixture", String.valueOf(fixtureId));

        // Call the API and block to get the result synchronously
        String response = footballApiService.callApi("odds", params);

        List<Bookmaker> bookmakerList = new ArrayList<>();
        try {
            // Parse the JSON response
            JsonNode jsonNode = objectMapper.readTree(response);
            JsonNode responseNode = jsonNode.path("response");
            // Check if responseNode is empty
            if (responseNode.isEmpty()) {
                log.info("No odds found for the given fixture ID");
                return Collections.emptyList();
            }
            responseNode = responseNode.get(0);

            // Extract the betting odds
            JsonNode bookmakers = responseNode.path("bookmakers");
            if (!ObjectUtils.isEmpty(bookmakers) && bookmakers.isArray() && !bookmakers.isEmpty()) {
                for (JsonNode bookmakerNode : bookmakers) {
                    if (bookmakerNode.path("name").asText().equalsIgnoreCase("Bwin")) {
                        Bookmaker bookmaker = new Bookmaker();
                        bookmaker.setFixtureId(fixtureId);
                        bookmaker.setName(bookmakerNode.path("name").asText());
                        List<Bet> bets = new ArrayList<>();
                        JsonNode betsNode = bookmakerNode.path("bets");

                        for (JsonNode betNode : betsNode) {
                            Bet bet = new Bet();
                            bet.setName(betNode.path("name").asText());

                            List<BetValue> betValues = new ArrayList<>();
                            JsonNode valuesNode = betNode.path("values");

                            for (JsonNode valueNode : valuesNode) {
                                BetValue betValue = new BetValue();
                                betValue.setValue(valueNode.path("value").asText());
                                betValue.setOdd(valueNode.path("odd").asText());
                                betValues.add(betValue);
                            }

                            bet.setValues(betValues);
                            bets.add(bet);
                        }

                        bookmaker.setBets(bets);
                        bookmakerList.add(bookmaker);
                        return bookmakerRepository.saveAllAndFlush(bookmakerList);
                    }
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Error processing odds response", e);
        }
        return null;
    }
}
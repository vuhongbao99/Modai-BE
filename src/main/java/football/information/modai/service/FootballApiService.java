package football.information.modai.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;

@Service
public class FootballApiService {

    @Value("${football.api.base-url}")
    private String apiBaseUrl;

    @Value("${football.api.key}")
    private String apiKey;


    public String callApi(String endpoint, Map<String, String> params) {
        RestTemplate restTemplate = new RestTemplate();

        // Build the URI with the base URL, endpoint, and parameters
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromHttpUrl(apiBaseUrl + endpoint);
        if (params != null) {
            params.forEach(uriBuilder::queryParam);
        }

        String uri = uriBuilder.toUriString();

        // Create headers and add the API key
        HttpHeaders headers = new HttpHeaders();
        headers.set("x-apisports-key", apiKey);

        // Create an HttpEntity with headers
        HttpEntity<String> entity = new HttpEntity<>(headers);

        // Make a synchronous (blocking) HTTP GET request with headers
        try {
            return restTemplate.exchange(uri, HttpMethod.GET, entity, String.class).getBody();
        } catch (Exception e) {
            throw new RuntimeException("API error: " + e.getMessage(), e);
        }
    }

}

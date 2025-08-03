package com.ali.equipe.Controller;

import com.ali.equipe.Service.MatchService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@RestController
@RequestMapping("/api/superset")
@RequiredArgsConstructor
public class SupersetController {

    private final MatchService matchService;
    private final RestTemplate restTemplate = new RestTemplate();

    private static final String SUPERSET_URL = "http://4.212.8.238:8088/api/v1/rls_auth_api/";
    private static final String API_KEY = "rNzMXgcMlMlHYzZ1GJHwW7uxUVRlLVZGhO4U1Hg-HDs"; // ← utilise le vrai token

    @GetMapping("/token/general")
    public ResponseEntity<String> getGeneralToken(@RequestParam String userId) {
        List<String> topics = matchService.getTopicsByUser(userId);
        String allowedMatches = String.join(",", topics);

        String url = SUPERSET_URL + "fetch_guest_token_all_matchs?allowed_matches=" + allowedMatches;
        HttpHeaders headers = new HttpHeaders();
        headers.set("x-api-key", API_KEY);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
        return ResponseEntity.ok(response.getBody());
    }

    @GetMapping("/token/match")
    public ResponseEntity<String> getSpecificToken(@RequestParam String topic) {
        String url = SUPERSET_URL + "fetch_guest_token_specific_match?allowed_matches=" + topic;
        HttpHeaders headers = new HttpHeaders();
        headers.set("x-api-key", API_KEY);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
        return ResponseEntity.ok(response.getBody());
    }
}

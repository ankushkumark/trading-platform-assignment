package com.trading.service;

import com.trading.model.AuthResponse;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
public class AuthService {

    private String token;

    private static final String AUTH_URL =
            "http://s138.sysfx.com:10001/api/v2/auth/token";

    @Value("${acttrader.user-id}")
    private String userId;

    @Value("${acttrader.account-id}")
    private String accountId;

    @Value("${acttrader.password}")
    private String password;

    @PostConstruct
    public void init() {
        fetchTokenFromServer();
    }

    public synchronized void fetchTokenFromServer() {
        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(java.util.List.of(MediaType.APPLICATION_JSON));

        Map<String, Object>[] payloads = new Map[] {
                Map.of("userId", userId, "accountId", accountId, "password", password),
                Map.of("username", userId, "accountId", accountId, "password", password),
                Map.of("user_id", userId, "account_id", accountId, "password", password),
                Map.of("UserId", userId, "AccountId", accountId, "Password", password),
                Map.of("login", userId, "accountId", accountId, "password", password),
                Map.of("userid", userId, "accountid", accountId, "password", password)
        };

        for (Map<String, Object> payload : payloads) {
            try {
                System.out.println("Trying auth payload fields: " + payload.keySet());

                HttpEntity<Map<String, Object>> request =
                        new HttpEntity<>(payload, headers);

                ResponseEntity<AuthResponse> response =
                        restTemplate.postForEntity(AUTH_URL, request, AuthResponse.class);

                if (response.getBody() != null &&
                        response.getBody().getToken() != null &&
                        !response.getBody().getToken().isBlank()) {

                    this.token = response.getBody().getToken();
                    System.out.println("✅ Real token received");
                    return;
                }

            } catch (Exception e) {
                System.out.println("❌ Payload failed: " + payload.keySet());
                System.out.println("Reason: " + e.getMessage());
            }
        }

        this.token = null;
        System.out.println("⚠️ All auth payload formats failed. App will continue without token.");
    }

    public synchronized String getToken() {
        if (token == null || token.isBlank()) {
            fetchTokenFromServer();
        }
        return token;
    }
}
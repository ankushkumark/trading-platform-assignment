package com.trading.model;

import com.fasterxml.jackson.annotation.JsonAlias;

public class AuthResponse {

    @JsonAlias({"token", "access_token", "accessToken"})
    private String token;

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }
}
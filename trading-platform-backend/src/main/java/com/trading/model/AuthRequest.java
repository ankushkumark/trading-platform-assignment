package com.trading.model;

public class AuthRequest {

    private String username;
    private String accountId;
    private String password;

    public AuthRequest(String userId, String accountId, String password) {
        this.username = userId;
        this.accountId = accountId;
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public String getAccountId() {
        return accountId;
    }

    public String getPassword() {
        return password;
    }
}
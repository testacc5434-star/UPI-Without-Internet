package com.payplus.app.api.model;

public class LoginRequest {
    public String vpa;
    public String password;

    public LoginRequest(String vpa, String password) {
        this.vpa = vpa;
        this.password = password;
    }
}

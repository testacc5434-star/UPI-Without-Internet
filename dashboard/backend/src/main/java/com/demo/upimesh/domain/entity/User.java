package com.demo.upimesh.domain.entity;

import com.demo.upimesh.domain.enums.UserRole;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "users")
public class User {

    @Id
    private String vpa;

    private String holderName;
    private String passwordHash;
    private UserRole role;

    public User() {}

    public User(String vpa, String holderName, String passwordHash, UserRole role) {
        this.vpa = vpa;
        this.holderName = holderName;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    public String getVpa() { return vpa; }
    public void setVpa(String vpa) { this.vpa = vpa; }

    public String getHolderName() { return holderName; }
    public void setHolderName(String holderName) { this.holderName = holderName; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public UserRole getRole() { return role; }
    public void setRole(UserRole role) { this.role = role; }
}

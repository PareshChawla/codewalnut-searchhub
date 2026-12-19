package com.codewalnut.auth_service.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb
    .core.mapping.Document;

@Document(collection = "users")
public class User {

    @Id
    private String username;

    private String passwordHash;

    private Role role;

    public User() {
    }

    public User(
            String username,
            String passwordHash,
            Role role) {

        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public Role getRole() {
        return role;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPasswordHash(
            String passwordHash) {

        this.passwordHash = passwordHash;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}
package com.fitness.auth;

public class Admin {
    private String id;
    private String name;
    private String username;
    private String passwordHash;

    public Admin(String id, String name, String username, String passwordHash) {
        this.id = id;
        this.name = name;
        this.username = username;
        this.passwordHash = passwordHash;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
}

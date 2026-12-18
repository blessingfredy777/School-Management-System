package com.school.model;

import jakarta.persistence.*;

@Entity
@Table(name = "admins")
public class Admin {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String username;

    @Column(nullable = false, length = 60)
    private String password;

    protected Admin() {}

    public Admin(String username, String passwordHash) {
        this.username = username;
        this.password = passwordHash;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }
}

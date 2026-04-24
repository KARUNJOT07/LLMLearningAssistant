package com.learningassistant.app.models;

import java.io.Serializable;

public class User implements Serializable {
    private int id;
    private String username;
    private String email;
    private String password;
    private String phone;

    public User() {}

    public User(String username, String email, String password, String phone) {
        this.username = username;
        this.email    = email;
        this.password = password;
        this.phone    = phone;
    }

    public int    getId()       { return id; }
    public void   setId(int id) { this.id = id; }
    public String getUsername() { return username; }
    public String getEmail()    { return email; }
    public String getPassword() { return password; }
    public String getPhone()    { return phone; }
}

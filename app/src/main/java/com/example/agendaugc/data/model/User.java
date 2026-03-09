package com.example.agendaugc.data.model;


public class User {
    public long id;
    public String email;
    public String password;

    public User() {}

    public User(String email, String password) {
        this.email = email;
        this.password = password;
    }
}
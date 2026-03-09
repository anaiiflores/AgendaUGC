package com.example.agendaugc.data.model;


public class Contact {
    public long id;       // SQLite ID
    public String name;
    public String company;
    public String email;
    public String phone;

    public Contact() {}

    public Contact(String name, String company, String email, String phone) {
        this.name = name;
        this.company = company;
        this.email = email;
        this.phone = phone;
    }
}
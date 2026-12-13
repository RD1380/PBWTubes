package com.example.demo;

public class AuthUser {

    private final String idUser;
    private final String email;
    private final String username;
    private final String fullname;
    private final String role;

    public AuthUser(String idUser, String email, String username, String fullname, String role) {
        this.idUser = idUser;
        this.email = email;
        this.username = username;
        this.fullname = fullname;
        this.role = role;
    }
    
    public String getId(){ return idUser; }
    public String getEmail(){ return email; }
    public String getUsername(){ return username; }
    public String getFullname(){ return fullname; }
    public String getRole(){ return role; }
}

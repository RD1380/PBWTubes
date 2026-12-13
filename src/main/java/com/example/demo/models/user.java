package com.example.demo.models;

public class User{
    
    private final String idUser;
    private final String email;
    private final String username;
    private final String fullname;
    private final String password;
    private final String role;


    public User(String idUser, String email, String username, 
                String fullName, String password, String role){
        
        this.idUser = idUser;
        this.email = email;
        this.username = username;
        this.fullname = fullName;
        this.password = password;
        this.role = role;
    }

    public String getId(){ return idUser; }
    public String getEmail(){ return email; }
    public String getUsername(){ return username; }
    public String getFullname(){ return fullname; }
    public String getPassword(){ return password; }
    public String getRole(){ return role; }
}
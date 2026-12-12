package com.example.demo;

public class AuthUser {

    public static String idUser;
    public static String email;
    public static String username;
    public static String fullname;
    public static String role;

    public static void setAuthUser(String idUser, String email, 
                            String username, String fullname, String role){
        
        AuthUser.idUser = idUser;
        AuthUser.email = email;
        AuthUser.username = username;
        AuthUser.fullname = fullname;
        AuthUser.role = role;
    }

    public String getId(){ return idUser; }
    public String getEmail(){ return email; }
    public String getUsername(){ return username; }
    public String getFullname(){ return fullname; }
    public String getRole(){ return role; }
}

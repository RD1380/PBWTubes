package com.example.demo.view;

public class UserRow {
    private final String id;
    private final String username;
    private final String fullname;
    private final int imageCount;

    public UserRow(String id, String username, String fullname, int imageCount) {
        this.id = id;
        this.username = username;
        this.fullname = fullname;
        this.imageCount = imageCount;
    }

    public String getId() { return id; }
    public String getUsername() { return username; }
    public String getFullname() { return fullname; }
    public int getImageCount() { return imageCount; }
}
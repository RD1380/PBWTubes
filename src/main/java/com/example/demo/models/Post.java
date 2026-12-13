package com.example.demo.models;
import java.time.LocalDate;

public class Post {

    private final String idPost;
    private final String idUser;
    private final String imageUrl;
    private final String description;
    private final LocalDate createdDate;

    public Post(String idPost, String idUser, String imageUrl,
                String description, LocalDate createdDate) {
        this.idPost = idPost;
        this.idUser = idUser;
        this.imageUrl = imageUrl;
        this.description = description;
        this.createdDate = createdDate;
    }

    public String getId() { return idPost; }
    public String getIdUser() { return idUser; }
    public String getImageUrl() { return imageUrl; }
    public String getDescription() { return description; }
    public LocalDate getCreatedDate() { return createdDate; }
}
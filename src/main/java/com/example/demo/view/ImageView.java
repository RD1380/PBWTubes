package com.example.demo.view;

import java.util.List;

public class ImageView {
    private final String id;
    private final String url;
    private final String caption;
    private final String description;
    private final String authorName;
    private final String createdAt;
    private final List<TagView> tags;

    public ImageView(String id, String url, String caption, String description,
                     String authorName, String createdAt, List<TagView> tags) {
        this.id = id;
        this.url = normalizeUrl(url);
        this.caption = caption;
        this.description = description;
        this.authorName = authorName;
        this.createdAt = createdAt;
        this.tags = tags;
    }

    private static String normalizeUrl(String url) {
        if (url == null) return "";
        if (url.startsWith("/") || url.startsWith("http://") || url.startsWith("https://")) return url;
        return "/" + url;
    }

    public String getId() { return id; }
    public String getUrl() { return url; }
    public String getCaption() { return caption; }
    public String getDescription() { return description; }
    public String getAuthorName() { return authorName; }
    public String getCreatedAt() { return createdAt; }
    public List<TagView> getTags() { return tags; }
}
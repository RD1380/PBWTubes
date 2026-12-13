package com.example.demo.view;

public class TagView {
    private final String id;
    private final String name;

    public TagView(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() { return id; }
    public String getName() { return name; }
}
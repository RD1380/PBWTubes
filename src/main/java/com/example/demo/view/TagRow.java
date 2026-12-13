package com.example.demo.view;

public class TagRow {
    private final String id;
    private final String name;
    private final int count;

    public TagRow(String id, String name, int count) {
        this.id = id;
        this.name = name;
        this.count = count;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public int getCount() { return count; }
}
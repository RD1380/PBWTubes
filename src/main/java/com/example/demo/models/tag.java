package com.example.demo.models;

public class Tag{

    private final String idTag;
    private final String tagName;

    public Tag(String idTag, String tagName){
        this.idTag = idTag;
        this.tagName = tagName;
    }

    public String getId(){ return idTag; }
    public String getTagName(){ return tagName; }      
}
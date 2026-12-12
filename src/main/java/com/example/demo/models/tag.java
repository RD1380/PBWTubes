package com.example.demo.models;

public class tag{

    private final String idTag;
    private final String tagName;

    public tag(String idTag, String tagName){
        this.idTag = idTag;
        this.tagName = tagName;
    }

    public String getId(){ return idTag; }
    public String getTagName(){ return tagName; }      
}
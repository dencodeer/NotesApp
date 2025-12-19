package com.example.notesapp;

public class Note {
    private String title;
    private String description;
    private String date;
    private boolean isFavorite;

    public Note() {
    }

    public Note(String title, String description, String date, boolean isFavorite) {
        this.title = title;
        this.description = description;
        this.date = date;
        this.isFavorite = isFavorite;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getDate() {
        return date;
    }

    public boolean isFavorite() {
        return isFavorite;
    }
}
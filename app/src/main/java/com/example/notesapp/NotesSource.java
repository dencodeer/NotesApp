package com.example.notesapp;

public interface NotesSource {
    Note getNote(int position);
    int size();
}
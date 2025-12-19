package com.example.notesapp;

import android.content.res.Resources;
import android.content.res.TypedArray;

import java.util.ArrayList;
import java.util.List;

public class NotesSourceImpl implements NotesSource {
    private List<Note> dataSource;
    private Resources resources;

    public NotesSourceImpl(Resources resources) {
        dataSource = new ArrayList<>();
        this.resources = resources;
    }

    public NotesSourceImpl init() {
        String[] titles = resources.getStringArray(R.array.titles);
        String[] descriptions = resources.getStringArray(R.array.descriptions);
        String[] dates = resources.getStringArray(R.array.dates);
        int[] favorites = getFavoritesArray();
        for (int i = 0; i < titles.length; i++) {
            dataSource.add(new Note(titles[i], descriptions[i], dates[i], favorites[i] == 1));
        }
        return this;
    }

    private int[] getFavoritesArray() {
        TypedArray favorites = resources.obtainTypedArray(R.array.favorites);
        int length = favorites.length();
        int[] answer = new int[length];
        for (int i = 0; i < length; i++) {
            answer[i] = favorites.getInt(i, 0);
        }
        favorites.recycle();
        return answer;
    }

    @Override
    public Note getNote(int position) {
        return dataSource.get(position);
    }

    @Override
    public int size() {
        return dataSource.size();
    }

    @Override
    public void deleteNote(int position) {
        dataSource.remove(position);
    }

    @Override
    public void updateNote(int position, Note note) {
        dataSource.set(position, note);
    }

    @Override
    public void addNote(Note note) {
        dataSource.add(note);
    }

    @Override
    public void clearNotes() {
        dataSource.clear();
    }

    @Override
    public void loadFromDatabase() {
    }
}
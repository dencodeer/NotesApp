package com.example.notesapp;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class NotesRepository {
    private static final String PREF_NAME = "NotesPrefs";
    private static final String KEY = "notes_data";

    private SharedPreferences sharedPref;
    private Gson gson;
    private List<Note> notes;

    public NotesRepository(Context context) {
        sharedPref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
        notes = new ArrayList<>();
        loadNotes();
    }

    private void loadNotes() {
        String json = sharedPref.getString(KEY, null);
        if (json != null) {
            Type type = new TypeToken<ArrayList<Note>>(){}.getType();
            List<Note> savedNotes = gson.fromJson(json, type);
            if (savedNotes != null) {
                notes.clear();
                notes.addAll(savedNotes);
            }
        }

        if (notes.isEmpty()) {
            initializeDefaultNotes();
        }
    }

    private void saveNotes() {
        String json = gson.toJson(notes);
        sharedPref.edit().putString(KEY, json).apply();
    }

    private void initializeDefaultNotes() {
        notes.add(new Note("Покупки", "Купить молоко, хлеб и яйца", getCurrentDate(), true));
        notes.add(new Note("Работа", "Завершить отчет к пятнице", getCurrentDate(), false));
        notes.add(new Note("Учеба", "Подготовиться к экзамену по Java", getCurrentDate(), true));
        notes.add(new Note("Идеи", "Новая фича для приложения заметок", getCurrentDate(), false));
        saveNotes();
    }

    private String getCurrentDate() {
        return new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(new Date());
    }

    public List<Note> getAllNotes() {
        return new ArrayList<>(notes);
    }

    public void addNote(Note note) {
        notes.add(note);
        saveNotes();
    }

    public void updateNote(int position, Note note) {
        if (position >= 0 && position < notes.size()) {
            notes.set(position, note);
            saveNotes();
        }
    }

    public void deleteNote(int position) {
        if (position >= 0 && position < notes.size()) {
            notes.remove(position);
            saveNotes();
        }
    }

    public void clearAllNotes() {
        notes.clear();
        saveNotes();
    }

    public Note getNote(int position) {
        if (position >= 0 && position < notes.size()) {
            return notes.get(position);
        }
        return null;
    }
}
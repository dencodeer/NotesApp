package com.example.notesapp;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class NotesSourceSharedPref implements NotesSource {
    private List<Note> dataSource;
    private SharedPreferences sharedPref;
    private static final String KEY = "notes_data";
    private Gson gson;

    public NotesSourceSharedPref(Context context) {
        dataSource = new ArrayList<>();
        sharedPref = context.getSharedPreferences("NotesPrefs", Context.MODE_PRIVATE);
        gson = new Gson();
        loadFromDatabase();
        initializeDefaultNotes();
    }

    @Override
    public void loadFromDatabase() {
        String json = sharedPref.getString(KEY, null);
        if (json != null) {
            Type type = new TypeToken<ArrayList<Note>>(){}.getType();
            List<Note> savedNotes = gson.fromJson(json, type);
            if (savedNotes != null) {
                dataSource.clear();
                dataSource.addAll(savedNotes);
            }
        }
    }

    private void saveToPrefs() {
        String json = gson.toJson(dataSource);
        sharedPref.edit().putString(KEY, json).apply();
    }

    private void initializeDefaultNotes() {
        if (dataSource.isEmpty()) {
            dataSource.add(new Note("Покупки", "Купить молоко, хлеб и яйца", "15.04.2024", true));
            dataSource.add(new Note("Работа", "Завершить отчет к пятнице", "16.04.2024", false));
            dataSource.add(new Note("Учеба", "Подготовиться к экзамену по Java", "17.04.2024", true));
            dataSource.add(new Note("Идеи", "Новая фича для приложения заметок", "18.04.2024", false));
            dataSource.add(new Note("Спорт", "Пробежка в парке в 18:00", "19.04.2024", true));
            dataSource.add(new Note("Финансы", "Оплатить счета за коммуналку", "20.04.2024", false));
            dataSource.add(new Note("Отдых", "Сходить в кино на выходных", "21.04.2024", true));
            saveToPrefs();
        }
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
        saveToPrefs();
    }

    @Override
    public void updateNote(int position, Note note) {
        dataSource.set(position, note);
        saveToPrefs();
    }

    @Override
    public void addNote(Note note) {
        dataSource.add(note);
        saveToPrefs();
    }

    @Override
    public void clearNotes() {
        dataSource.clear();
        saveToPrefs();
    }
}
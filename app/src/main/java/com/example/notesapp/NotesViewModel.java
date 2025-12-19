package com.example.notesapp;

import android.app.Application;
import android.content.Context;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import java.util.List;

public class NotesViewModel extends AndroidViewModel {
    private NotesRepository repository;
    private MutableLiveData<List<Note>> notesLiveData = new MutableLiveData<>();
    private SingleLiveEvent<String> messageLiveData = new SingleLiveEvent<>();
    private SingleLiveEvent<NoteAction> noteActionLiveData = new SingleLiveEvent<>();

    public NotesViewModel(@NonNull Application application) {
        super(application);
        repository = new NotesRepository(application);
        loadNotes();
    }

    public LiveData<List<Note>> getNotes() {
        return notesLiveData;
    }

    public LiveData<String> getMessage() {
        return messageLiveData;
    }

    public LiveData<NoteAction> getNoteAction() {
        return noteActionLiveData;
    }

    private void loadNotes() {
        List<Note> notes = repository.getAllNotes();
        notesLiveData.setValue(notes);
    }

    public void addNote(String title, String description, boolean isFavorite) {
        String date = new java.text.SimpleDateFormat("dd.MM.yyyy",
                java.util.Locale.getDefault()).format(new java.util.Date());
        Note note = new Note(title, description, date, isFavorite);
        repository.addNote(note);
        loadNotes();
        messageLiveData.setValue("Заметка добавлена");
    }

    public void updateNote(int position, String title, String description, boolean isFavorite) {
        String date = new java.text.SimpleDateFormat("dd.MM.yyyy",
                java.util.Locale.getDefault()).format(new java.util.Date());
        Note note = new Note(title, description, date, isFavorite);
        repository.updateNote(position, note);
        loadNotes();
        messageLiveData.setValue("Заметка обновлена");
    }

    public void deleteNote(int position) {
        repository.deleteNote(position);
        loadNotes();
        messageLiveData.setValue("Заметка удалена");
    }

    public void clearAllNotes() {
        repository.clearAllNotes();
        loadNotes();
        messageLiveData.setValue("Все заметки удалены");
    }

    public void requestEditNote(int position) {
        Note note = repository.getNote(position);
        if (note != null) {
            NoteAction action = new NoteAction(position, note);
            noteActionLiveData.setValue(action);
        }
    }

    public static class NoteAction {
        public int position;
        public Note note;

        public NoteAction(int position, Note note) {
            this.position = position;
            this.note = note;
        }
    }
}
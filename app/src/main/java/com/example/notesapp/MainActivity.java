package com.example.notesapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class MainActivity extends AppCompatActivity {
    private static final int REQUEST_CODE_ADD_NOTE = 100;
    private static final int REQUEST_CODE_EDIT_NOTE = 101;
    private NotesSource data;
    private NotesAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        RecyclerView recyclerView = findViewById(R.id.recycler_view);
        data = new NotesSourceSharedPref(this);

        initRecyclerView(recyclerView, data);

        FloatingActionButton fab = findViewById(R.id.fab);
        fab.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, EditNoteActivity.class);
            startActivityForResult(intent, REQUEST_CODE_ADD_NOTE);
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.notes_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_clear) {
            data.clearNotes();
            adapter.notifyDataSetChanged();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent dataIntent) {
        super.onActivityResult(requestCode, resultCode, dataIntent);
        if (resultCode == RESULT_OK && dataIntent != null) {
            int position = dataIntent.getIntExtra("note_position", -1);
            String title = dataIntent.getStringExtra("note_title");
            String description = dataIntent.getStringExtra("note_description");
            boolean favorite = dataIntent.getBooleanExtra("note_favorite", false);
            String currentDate = new java.text.SimpleDateFormat("dd.MM.yyyy", java.util.Locale.getDefault()).format(new java.util.Date());
            Note newNote = new Note(title, description, currentDate, favorite);

            if (requestCode == REQUEST_CODE_ADD_NOTE) {
                data.addNote(newNote);
                adapter.notifyItemInserted(data.size() - 1);
                RecyclerView recyclerView = findViewById(R.id.recycler_view);
                recyclerView.smoothScrollToPosition(data.size() - 1);
            } else if (requestCode == REQUEST_CODE_EDIT_NOTE && position != -1) {
                data.updateNote(position, newNote);
                adapter.notifyItemChanged(position);
            }
        }
    }

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.context_menu, menu);
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        int position = adapter.getMenuPosition();
        if (item.getItemId() == R.id.action_edit) {
            Note note = data.getNote(position);
            Intent intent = new Intent(MainActivity.this, EditNoteActivity.class);
            intent.putExtra("note_position", position);
            intent.putExtra("note_title", note.getTitle());
            intent.putExtra("note_description", note.getDescription());
            intent.putExtra("note_favorite", note.isFavorite());
            startActivityForResult(intent, REQUEST_CODE_EDIT_NOTE);
            return true;
        } else if (item.getItemId() == R.id.action_delete) {
            data.deleteNote(position);
            adapter.notifyItemRemoved(position);
            return true;
        }
        return super.onContextItemSelected(item);
    }

    private void initRecyclerView(RecyclerView recyclerView, NotesSource data) {
        recyclerView.setHasFixedSize(true);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        recyclerView.setLayoutManager(layoutManager);
        adapter = new NotesAdapter(data, MainActivity.this);
        recyclerView.setAdapter(adapter);
        DividerItemDecoration itemDecoration = new DividerItemDecoration(this, LinearLayoutManager.VERTICAL);
        itemDecoration.setDrawable(getResources().getDrawable(R.drawable.separator, null));
        recyclerView.addItemDecoration(itemDecoration);
        adapter.setOnItemClickListener(new NotesAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(View view, int position) {
                Toast.makeText(MainActivity.this, "Заметка: " + position, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
package com.example.notesapp;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class MainActivity extends AppCompatActivity {
    private static final int REQUEST_CODE_ADD_NOTE = 100;
    private static final int REQUEST_CODE_EDIT_NOTE = 101;
    private static final int PERMISSION_REQUEST_CODE = 200;

    private NotesSource data;
    private NotesAdapter adapter;
    private NotificationHelper notificationHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        notificationHelper = new NotificationHelper(this);
        checkNotificationPermission();

        RecyclerView recyclerView = findViewById(R.id.recycler_view);
        data = new NotesSourceSharedPref(this);

        initRecyclerView(recyclerView, data);

        FloatingActionButton fab = findViewById(R.id.fab);
        fab.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, EditNoteActivity.class);
            startActivityForResult(intent, REQUEST_CODE_ADD_NOTE);
        });
    }

    private void checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this,
                    Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        PERMISSION_REQUEST_CODE);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Разрешение на уведомления получено", Toast.LENGTH_SHORT).show();
            }
        }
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
            Toast.makeText(this, "Все заметки удалены", Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent dataIntent) {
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

                notificationHelper.showNoteAddedNotification(title);

                RecyclerView recyclerView = findViewById(R.id.recycler_view);
                recyclerView.smoothScrollToPosition(data.size() - 1);

                Toast.makeText(this, "Заметка добавлена", Toast.LENGTH_SHORT).show();
            } else if (requestCode == REQUEST_CODE_EDIT_NOTE && position != -1) {
                data.updateNote(position, newNote);
                adapter.notifyItemChanged(position);
                Toast.makeText(this, "Заметка обновлена", Toast.LENGTH_SHORT).show();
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
            Toast.makeText(this, "Заметка удалена", Toast.LENGTH_SHORT).show();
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
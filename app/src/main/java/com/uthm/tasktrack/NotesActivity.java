package com.uthm.tasktrack;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class NotesActivity extends AppCompatActivity {

    private TextInputEditText etNoteCourse, etNoteContent;
    private TextView tvNotesList;
    private DatabaseReference notesRef;
    private LocalStorageManager localStorage;
    private final List<NoteItem> notesList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notes);

        localStorage = new LocalStorageManager(this);

        ImageButton btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        etNoteCourse = findViewById(R.id.etNoteCourse);
        etNoteContent = findViewById(R.id.etNoteContent);
        tvNotesList = findViewById(R.id.tvNotesList);
        MaterialButton btnSaveNote = findViewById(R.id.btnSaveNote);

        loadLocalNotes();

        btnSaveNote.setOnClickListener(v -> {
            String content = etNoteContent.getText() != null ? etNoteContent.getText().toString().trim() : "";
            String course = etNoteCourse.getText() != null ? etNoteCourse.getText().toString().trim() : "";

            if (TextUtils.isEmpty(content)) {
                etNoteContent.setError("Note cannot be empty");
                return;
            }

            String noteId = String.valueOf(System.currentTimeMillis());
            if (notesRef != null) {
                try {
                    String pushKey = notesRef.push().getKey();
                    if (pushKey != null) noteId = pushKey;
                } catch (Exception ignored) {}
            }

            NoteItem note = new NoteItem(noteId, content, course, System.currentTimeMillis());

            // Save locally
            localStorage.addNote(note);
            loadLocalNotes();

            // Save to Firebase if available
            if (notesRef != null) {
                try {
                    notesRef.child(noteId).setValue(note);
                } catch (Exception ignored) {}
            }

            etNoteContent.setText("");
            Toast.makeText(this, "Note saved!", Toast.LENGTH_SHORT).show();
        });

        initFirebaseNotes();
    }

    private void loadLocalNotes() {
        notesList.clear();
        notesList.addAll(localStorage.loadNotes());
        displayNotes();
    }

    private void displayNotes() {
        if (notesList.isEmpty()) {
            tvNotesList.setText(getString(R.string.no_notes_yet));
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (NoteItem note : notesList) {
            String tag = !TextUtils.isEmpty(note.getCourseTag()) ? "[" + note.getCourseTag() + "] " : "";
            sb.append("• ").append(tag).append(note.getContent()).append("\n\n");
        }
        tvNotesList.setText(sb.toString().trim());
    }

    private void initFirebaseNotes() {
        try {
            notesRef = FirebaseDatabase.getInstance().getReference("tasktrack_notes");
            notesRef.addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    List<NoteItem> remoteNotes = new ArrayList<>();
                    for (DataSnapshot child : snapshot.getChildren()) {
                        NoteItem note = child.getValue(NoteItem.class);
                        if (note != null) {
                            if (note.getId() == null) note.setId(child.getKey());
                            remoteNotes.add(note);
                        }
                    }
                    if (!remoteNotes.isEmpty()) {
                        localStorage.saveNotes(remoteNotes);
                        notesList.clear();
                        notesList.addAll(remoteNotes);
                        displayNotes();
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    // Keep local notes if Firebase fails
                }
            });
        } catch (Exception ignored) {
            // Firebase unavailable or google-services.json missing - fallback to local storage
        }
    }
}

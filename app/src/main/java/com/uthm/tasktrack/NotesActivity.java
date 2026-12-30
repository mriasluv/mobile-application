package com.uthm.tasktrack;

import android.os.Bundle;
import android.text.TextUtils;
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

public class NotesActivity extends AppCompatActivity {

    private TextInputEditText etNoteCourse, etNoteContent;
    private TextView tvNotesList;
    private DatabaseReference notesRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notes);

        etNoteCourse = findViewById(R.id.etNoteCourse);
        etNoteContent = findViewById(R.id.etNoteContent);
        tvNotesList = findViewById(R.id.tvNotesList);
        MaterialButton btnSaveNote = findViewById(R.id.btnSaveNote);

        notesRef = FirebaseDatabase.getInstance().getReference("tasktrack_notes");

        btnSaveNote.setOnClickListener(v -> {
            String content = etNoteContent.getText() != null ? etNoteContent.getText().toString().trim() : "";
            String course = etNoteCourse.getText() != null ? etNoteCourse.getText().toString().trim() : "";

            if (TextUtils.isEmpty(content)) {
                etNoteContent.setError("Note cannot be empty");
                return;
            }

            String noteId = notesRef.push().getKey();
            if (noteId == null) noteId = String.valueOf(System.currentTimeMillis());

            NoteItem note = new NoteItem(noteId, content, course, System.currentTimeMillis());
            notesRef.child(noteId).setValue(note);
            etNoteContent.setText("");
            Toast.makeText(this, "Note saved!", Toast.LENGTH_SHORT).show();
        });

        notesRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                StringBuilder sb = new StringBuilder();
                for (DataSnapshot child : snapshot.getChildren()) {
                    NoteItem note = child.getValue(NoteItem.class);
                    if (note != null) {
                        String tag = !TextUtils.isEmpty(note.getCourseTag()) ? "[" + note.getCourseTag() + "] " : "";
                        sb.append("• ").append(tag).append(note.getContent()).append("\n\n");
                    }
                }
                tvNotesList.setText(sb.length() > 0 ? sb.toString().trim() : "No notes yet.");
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(NotesActivity.this, error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}

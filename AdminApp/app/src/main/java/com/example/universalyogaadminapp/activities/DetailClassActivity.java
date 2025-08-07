package com.example.universalyogaadminapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.universalyogaadminapp.R;
import com.example.universalyogaadminapp.database.YogaDatabaseHelper;
import com.example.universalyogaadminapp.models.ClassInstance;

public class DetailClassActivity extends AppCompatActivity {

    private ImageButton buttonBackDetail;
    private Button btnEdit, btnDelete;
    private TextView tvName, tvTeacherName, tvDate, tvComment;
    private ImageView imageView;

    private YogaDatabaseHelper dbHelper;
    private int classId, courseId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail_class);

        // --- DB
        dbHelper = new YogaDatabaseHelper(this);

        // --- Views
        buttonBackDetail = findViewById(R.id.buttonBackDetail);
        btnEdit = findViewById(R.id.btnEdit);
        btnDelete = findViewById(R.id.btnDelete);
        tvName = findViewById(R.id.tvName);
        tvTeacherName = findViewById(R.id.tvTeacherName);
        tvDate = findViewById(R.id.tvDate);
        tvComment = findViewById(R.id.tvComment);
        imageView = findViewById(R.id.imageView);

        // --- Get IDs
        classId = getIntent().getIntExtra("class_id", -1);
        courseId = getIntent().getIntExtra("course_id", -1);

        if (classId == -1) {
            Toast.makeText(this, "Invalid class!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // --- Load details
        loadClassDetails();

        // --- Back button
        buttonBackDetail.setOnClickListener(v -> {
            Intent intent = new Intent(this, DetailCourseActivity.class);
            intent.putExtra("course_id", courseId);
            startActivity(intent);
            finish();
        });

        // --- Edit button
        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(this, EditClassActivity.class);
            intent.putExtra("class_id", classId);
            intent.putExtra("course_id", courseId);
            startActivity(intent);
            finish();
        });

        // --- Delete button
        btnDelete.setOnClickListener(v -> confirmDeleteClass());

    }

    private void loadClassDetails() {
        ClassInstance instance = dbHelper.getClassById(classId);
        if (instance != null) {
            tvName.setText(instance.getClassName());
            tvTeacherName.setText(instance.getTeacherName());
            tvDate.setText(instance.getDate());
            tvComment.setText(instance.getComments());
            imageView.setImageResource(R.drawable.default_class);
        } else {
            Toast.makeText(this, "Class not found", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void confirmDeleteClass() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Delete Class")
                .setMessage("Are you sure you want to delete this class?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    boolean deleted = dbHelper.deleteClassById(classId);
                    if (deleted) {
                        Toast.makeText(this, "Class deleted successfully", Toast.LENGTH_SHORT).show();

                        Intent intent = new Intent(this, DetailCourseActivity.class);
                        intent.putExtra("course_id", courseId);
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(this, "Failed to delete class", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("No", (dialog, which) -> dialog.dismiss())
                .show();
    }

}

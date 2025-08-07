package com.example.universalyogaadminapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.universalyogaadminapp.R;
import com.example.universalyogaadminapp.adapters.ClassAdapter;
import com.example.universalyogaadminapp.database.YogaDatabaseHelper;
import com.example.universalyogaadminapp.models.ClassInstance;
import com.example.universalyogaadminapp.models.Course;

import java.util.ArrayList;
import java.util.List;

public class DetailCourseActivity extends AppCompatActivity {

    private ImageButton buttonBackDetail;
    private ImageView imageView;
    private TextView tvDay, tvTime, tvCapacity, tvDuration, tvType, tvDescription, tvNoData;
    private Button btnEdit, btnDelete, btnAdd;
    private GridView gridClasses;
    private int courseId;
    private YogaDatabaseHelper dbHelper;



    EditText editTextSearchTeacher;
    Button buttonSearch;
//    GridView gridClasses;
    List<ClassInstance> classList;
    ClassAdapter adapter;  // Use your existing adapter




    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_detail_course);
//
//        // Bind views
//        buttonBackDetail = findViewById(R.id.buttonBackDetail);
//        imageView = findViewById(R.id.imageView2);
//        tvDay = findViewById(R.id.tvDay);
//        tvTime = findViewById(R.id.tvTime);
//        tvCapacity = findViewById(R.id.tvCapacity);
//        tvDuration = findViewById(R.id.tvDuration);
//        tvType = findViewById(R.id.tvType);
//        tvDescription = findViewById(R.id.tvDescription);
//        tvNoData = findViewById(R.id.tvNoClass);
//        btnEdit = findViewById(R.id.btnEdit);
//        btnDelete = findViewById(R.id.btnDelete);
//        btnAdd = findViewById(R.id.btnAdd);
//        buttonSearch = findViewById(R.id.buttonSearch);
//        editTextSearchTeacher = findViewById(R.id.editTextSearchTeacher);
//        gridClasses = findViewById(R.id.gridClasses);
//
//        dbHelper = new YogaDatabaseHelper(this);
//
//        // Get course ID
//        courseId = getIntent().getIntExtra("course_id", -1);
//
//        if (courseId != -1) {
//            loadCourseDetails(courseId);
//            loadClasses(courseId);
//        } else {
//            Toast.makeText(this, "Invalid course data", Toast.LENGTH_SHORT).show();
//            finish();
//        }
//
//        // Back button
//        buttonBackDetail.setOnClickListener(v -> finish());
//
//        // Edit button
//        btnEdit.setOnClickListener(v -> {
//            Intent intent = new Intent(DetailCourseActivity.this, EditCourseActivity.class);
//            intent.putExtra("course_id", courseId);
//            startActivity(intent);
//        });
//
//        // Delete button
//        btnDelete.setOnClickListener(v -> confirmDeleteCourse());
//
//
//        btnAdd.setOnClickListener(v -> {
//            Intent intent = new Intent(DetailCourseActivity.this, AddClassActivity.class);
//            intent.putExtra("course_id", courseId);
//            startActivityForResult(intent, 1001);  // <-- Use request code
//        });
//
//
//        // GridView item click -> navigate to class detail
//        gridClasses.setOnItemClickListener((parent, view, position, id) -> {
//            ClassInstance selectedClass = (ClassInstance) parent.getItemAtPosition(position);
//            Intent intent = new Intent(DetailCourseActivity.this, DetailClassActivity.class);
//            intent.putExtra("class_id", selectedClass.getId());
//            intent.putExtra("course_id", courseId);   // <--- ADD THIS
//            startActivity(intent);
//        });
//
//    }

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail_course);

        // Bind views
        buttonBackDetail = findViewById(R.id.buttonBackDetail);
        imageView = findViewById(R.id.imageView2);
        tvDay = findViewById(R.id.tvDay);
        tvTime = findViewById(R.id.tvTime);
        tvCapacity = findViewById(R.id.tvCapacity);
        tvDuration = findViewById(R.id.tvDuration);
        tvType = findViewById(R.id.tvType);
        tvDescription = findViewById(R.id.tvDescription);
        tvNoData = findViewById(R.id.tvNoClass);
        btnEdit = findViewById(R.id.btnEdit);
        btnDelete = findViewById(R.id.btnDelete);
        btnAdd = findViewById(R.id.btnAdd);
        buttonSearch = findViewById(R.id.buttonSearch);
        editTextSearchTeacher = findViewById(R.id.editTextSearchTeacher);
        gridClasses = findViewById(R.id.gridClasses);

        dbHelper = new YogaDatabaseHelper(this);

        // Get course ID
        courseId = getIntent().getIntExtra("course_id", -1);

        if (courseId != -1) {
            loadCourseDetails(courseId);
            loadClasses(courseId);   // Initial load of all classes
        } else {
            Toast.makeText(this, "Invalid course data", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Back button
        buttonBackDetail.setOnClickListener(v -> finish());

        // Edit button
        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(DetailCourseActivity.this, EditCourseActivity.class);
            intent.putExtra("course_id", courseId);
            startActivity(intent);
        });

        // Delete button
        btnDelete.setOnClickListener(v -> confirmDeleteCourse());

        // Add button
        btnAdd.setOnClickListener(v -> {
            Intent intent = new Intent(DetailCourseActivity.this, AddClassActivity.class);
            intent.putExtra("course_id", courseId);
            startActivityForResult(intent, 1001);
        });

        // Search button → reload grid with filtered list
        buttonSearch.setOnClickListener(v -> {
            String keyword = editTextSearchTeacher.getText().toString().trim();
            List<ClassInstance> filteredList = dbHelper.searchClassesByTeacher(keyword, courseId);

            if (filteredList.isEmpty()) {
                tvNoData.setVisibility(View.VISIBLE);
            } else {
                tvNoData.setVisibility(View.GONE);
            }

            ClassAdapter adapter = new ClassAdapter(DetailCourseActivity.this, filteredList);
            gridClasses.setAdapter(adapter);
        });

        // GridView item click -> navigate to class detail
        gridClasses.setOnItemClickListener((parent, view, position, id) -> {
            ClassInstance selectedClass = (ClassInstance) parent.getItemAtPosition(position);
            Intent intent = new Intent(DetailCourseActivity.this, DetailClassActivity.class);
            intent.putExtra("class_id", selectedClass.getId());
            intent.putExtra("course_id", courseId);
            startActivity(intent);
        });
    }


    private void loadCourseDetails(int id) {
        Course course = dbHelper.getCourseById(id);
        if (course != null) {
            tvDay.setText(course.getDayOfWeek());
            tvTime.setText(course.getTime());
            tvCapacity.setText(course.getCapacity() + " pax");
            tvDuration.setText(course.getDuration() + " min");
            tvType.setText("Type: " + course.getType());
            tvDescription.setText(course.getDescription());
        } else {
            Toast.makeText(this, "Course not found", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void loadClasses(int courseId) {
        List<ClassInstance> classList = dbHelper.getClassesByCourse(this.courseId);
        Log.d("UI_DEBUG", "Classes fetched: " + classList.size());

        if (classList.isEmpty()) {
            tvNoData.setVisibility(View.VISIBLE);
            gridClasses.setVisibility(View.GONE);
        } else {
            tvNoData.setVisibility(View.GONE);
            gridClasses.setVisibility(View.VISIBLE);

            ClassAdapter adapter = new ClassAdapter(this, classList);
            gridClasses.setAdapter(adapter);

            gridClasses.setOnItemClickListener((parent, view, position, id) -> {
                ClassInstance selected = classList.get(position);
                Intent intent = new Intent(DetailCourseActivity.this, DetailClassActivity.class);
                intent.putExtra("class_id", selected.getId());
                startActivity(intent);
            });
        }
    }


    private void confirmDeleteCourse() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Course")
                .setMessage("Are you sure you want to delete this course?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    boolean deleted = dbHelper.deleteCourse(courseId);
                    if (deleted) {
                        Toast.makeText(this, "Course deleted successfully", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(this, ViewCourseActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(this, "Failed to delete course", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("No", null)
                .show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1001 && resultCode == RESULT_OK) {
            loadClasses(courseId); // <-- Reload the classes
        }
    }

}

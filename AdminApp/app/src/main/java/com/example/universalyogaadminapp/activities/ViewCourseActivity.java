package com.example.universalyogaadminapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.GridView;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.universalyogaadminapp.R;
import com.example.universalyogaadminapp.adapters.CourseAdapter;
import com.example.universalyogaadminapp.database.YogaDatabaseHelper;
import com.example.universalyogaadminapp.models.Course;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.example.universalyogaadminapp.FirebaseSyncHelper;
import android.widget.Button;


import java.util.List;
import java.util.concurrent.Executors;

public class ViewCourseActivity extends AppCompatActivity {

    private GridView gridCourses;
    private TextView tvNoData;
    private FloatingActionButton addButton;
    private ImageButton syncButton;
    private YogaDatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_course);

        gridCourses = findViewById(R.id.gridCourses);
        tvNoData = findViewById(R.id.tvNoData);
        addButton = findViewById(R.id.addButton);
        syncButton = findViewById(R.id.buttonUpload);

        dbHelper = new YogaDatabaseHelper(this);

        loadCourses();

        addButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ViewCourseActivity.this, AddCourseActivity.class);
                startActivity(intent);
            }
        });

        syncButton.setOnClickListener(v -> {
            FirebaseSyncHelper syncHelper = new FirebaseSyncHelper(this);
            syncHelper.uploadAllCourses();
        });

    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCourses();
    }

//    private void loadCourses() {
//        List<Course> courseList = dbHelper.getAllCourses();
//
//        if (courseList.isEmpty()) {
//            tvNoData.setVisibility(View.VISIBLE);
//            gridCourses.setVisibility(View.GONE);
//        } else {
//            tvNoData.setVisibility(View.GONE);
//            gridCourses.setVisibility(View.VISIBLE);
//            CourseAdapter adapter = new CourseAdapter(this, courseList);
//            gridCourses.setAdapter(adapter);
//
//            gridCourses.setOnItemClickListener((parent, view, position, id) -> {
//                Course selectedCourse = (Course) parent.getItemAtPosition(position);
//                Intent intent = new Intent(ViewCourseActivity.this, DetailCourseActivity.class);
//                intent.putExtra("course_id", selectedCourse.getId());
//                startActivity(intent);
//            });
//        }
//    }

    private void loadCourses() {
        Executors.newSingleThreadExecutor().execute(() -> {
            List<Course> courseList = dbHelper.getAllCourses();
            runOnUiThread(() -> {
                if (courseList.isEmpty()) {
                    tvNoData.setVisibility(View.VISIBLE);
                    gridCourses.setVisibility(View.GONE);
                } else {
                    tvNoData.setVisibility(View.GONE);
                    gridCourses.setVisibility(View.VISIBLE);
                    CourseAdapter adapter = new CourseAdapter(this, courseList);
                    gridCourses.setAdapter(adapter);

                    gridCourses.setOnItemClickListener((parent, view, position, id) -> {
                        Course selectedCourse = (Course) parent.getItemAtPosition(position);
                        Intent intent = new Intent(ViewCourseActivity.this, DetailCourseActivity.class);
                        intent.putExtra("course_id", selectedCourse.getId());
                        startActivity(intent);
                    });
                }
            });
        });
    }

}

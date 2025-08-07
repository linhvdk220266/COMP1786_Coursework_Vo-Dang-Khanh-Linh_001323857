package com.example.universalyogaadminapp.activities;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.universalyogaadminapp.R;
import com.example.universalyogaadminapp.database.YogaDatabaseHelper;
import com.example.universalyogaadminapp.models.ClassInstance;
import com.example.universalyogaadminapp.models.Course;

import java.util.Calendar;
import java.util.Locale;

public class EditClassActivity extends AppCompatActivity {

    private EditText etClassName, etDate, etComments;
    private Spinner spinnerTeacher;
    private Button buttonUpdate, buttonCancel;
    private ImageButton buttonBack;

    private YogaDatabaseHelper dbHelper;
    private int classId, courseId;
    private String courseDay;

    private final String[] teachers = {
            "Mr. James Thompson",
            "Ms. Emily Carter",
            "Mrs. Sarah Whitmore",
            "Mr. Oliver Bennett",
            "Mrs. Charlotte Hughes"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_class);

        dbHelper = new YogaDatabaseHelper(this);

        // --- Find views
        etClassName = findViewById(R.id.etClassName);
        etDate = findViewById(R.id.etDate);
        etComments = findViewById(R.id.etComments);
        spinnerTeacher = findViewById(R.id.spinnerTeacher);
        buttonUpdate = findViewById(R.id.buttonUpdate);
        buttonCancel = findViewById(R.id.buttonCancel);
        buttonBack = findViewById(R.id.buttonBack);

        // --- Teacher spinner
        ArrayAdapter<String> teacherAdapter =
                new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, teachers);
        teacherAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTeacher.setAdapter(teacherAdapter);

        // --- Get IDs
        classId = getIntent().getIntExtra("class_id", -1);
        courseId = getIntent().getIntExtra("course_id", -1);

        if (classId == -1 || courseId == -1) {
            Toast.makeText(this, "Invalid class or course!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // --- Get course day
        Course course = dbHelper.getCourseById(courseId);
        if (course != null) {
            courseDay = course.getDayOfWeek(); // e.g., "Monday"
        } else {
            Toast.makeText(this, "Course not found!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // --- Load existing class data
        loadClassData();

        // --- Date picker
        etDate.setOnClickListener(v -> showDatePicker());

        // --- Update
        buttonUpdate.setOnClickListener(v -> updateClass());

        // --- Cancel
        buttonCancel.setOnClickListener(v -> goBack());

        // --- Back button
        buttonBack.setOnClickListener(v -> goBack());
    }

    private void loadClassData() {
        ClassInstance instance = dbHelper.getClassById(classId);
        if (instance != null) {
            etClassName.setText(instance.getClassName());
            etDate.setText(instance.getDate());
            etComments.setText(instance.getComments());
            selectSpinnerValue(spinnerTeacher, instance.getTeacherName());
        } else {
            Toast.makeText(this, "Class not found!", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dialog = new DatePickerDialog(this, (view, y, m, d) -> {
            Calendar selectedCal = Calendar.getInstance();
            selectedCal.set(y, m, d);

            String selectedDayOfWeek = selectedCal.getDisplayName(
                    Calendar.DAY_OF_WEEK,
                    Calendar.LONG,
                    Locale.getDefault()
            );

            if (selectedDayOfWeek.equalsIgnoreCase(courseDay)) {
                String selectedDate = String.format(Locale.getDefault(), "%02d/%02d/%04d", d, (m + 1), y);
                etDate.setText(selectedDate);
            } else {
                Toast.makeText(this,
                        "Please select a date that falls on " + courseDay,
                        Toast.LENGTH_SHORT).show();
            }
        }, year, month, day);

        dialog.show();
    }

    private void updateClass() {
        String className = etClassName.getText().toString().trim();
        String date = etDate.getText().toString().trim();
        String teacherName = spinnerTeacher.getSelectedItem().toString();
        String comments = etComments.getText().toString().trim();

        if (className.isEmpty() || date.isEmpty()) {
            Toast.makeText(this, "Please fill required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        ClassInstance updatedInstance = new ClassInstance(
                classId,
                courseId,
                className,
                date,
                teacherName,
                comments
        );

        boolean success = dbHelper.updateClassInstance(updatedInstance);
        if (success) {
            Toast.makeText(this, "Class updated successfully", Toast.LENGTH_SHORT).show();
            goBackToDetailCourse();
        } else {
            Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show();
        }
    }

    private void goBack() {
        // Just return to detail course, no update
        goBackToDetailCourse();
    }

    private void goBackToDetailCourse() {
        Intent intent = new Intent(this, DetailCourseActivity.class);
        intent.putExtra("course_id", courseId);
        startActivity(intent);
        finish();
    }

    private void selectSpinnerValue(Spinner spinner, String value) {
        for (int i = 0; i < spinner.getCount(); i++) {
            if (spinner.getItemAtPosition(i).toString().equalsIgnoreCase(value)) {
                spinner.setSelection(i);
                break;
            }
        }
    }
}

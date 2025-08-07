package com.example.universalyogaadminapp.activities;

import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.example.universalyogaadminapp.R;
import com.example.universalyogaadminapp.database.YogaDatabaseHelper;
import com.example.universalyogaadminapp.models.Course;

import java.util.Calendar;
import java.util.Locale;

public class EditCourseActivity extends AppCompatActivity {

    Spinner spinnerDay, spinnerDuration, spinnerType;
    EditText editTextTime, editTextPrice, editTextDescription, editTextCapacity;
    Button buttonUpdate, buttonCancel;
    ImageButton buttonBack;

    YogaDatabaseHelper dbHelper;
    int courseId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_course);

        dbHelper = new YogaDatabaseHelper(this);

        // --- Find views
        spinnerDay = findViewById(R.id.spinnerDay);
        spinnerDuration = findViewById(R.id.spinnerDuration);
        spinnerType = findViewById(R.id.spinnerClassType);
        editTextTime = findViewById(R.id.editTextTime);
        editTextPrice = findViewById(R.id.editTextPrice);
        editTextDescription = findViewById(R.id.editTextDescription);
        editTextCapacity = findViewById(R.id.editTextCapacity);
        buttonUpdate = findViewById(R.id.buttonUpdate);
        buttonCancel = findViewById(R.id.buttonCancel);
        buttonBack = findViewById(R.id.buttonBack);

        setupSpinners();

        // --- Get course id
        courseId = getIntent().getIntExtra("course_id", -1);
        if (courseId == -1) {
            Toast.makeText(this, "Invalid course!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // --- Load data
        Course course = dbHelper.getCourseById(courseId);
        if (course != null) {
            populateFields(course);
        }

        // --- Time picker
        editTextTime.setOnClickListener(v -> showTimePicker());

        // --- Update button
        buttonUpdate.setOnClickListener(v -> updateCourse());

        // --- Cancel button
        buttonCancel.setOnClickListener(v -> finish());

        // --- Back button
        buttonBack.setOnClickListener(v -> finish());
    }

    private void setupSpinners() {
        String[] days = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"};
        ArrayAdapter<String> dayAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, days);
        dayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDay.setAdapter(dayAdapter);

        String[] durations = {"60", "90", "120"};
        ArrayAdapter<String> durationAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, durations);
        durationAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDuration.setAdapter(durationAdapter);

        String[] types = {"Flow Yoga", "Aerial Yoga", "Family Yoga", "Yin Yoga", "Power Yoga"};
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, types);
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerType.setAdapter(typeAdapter);
    }

    private void populateFields(Course course) {
        editTextTime.setText(course.getTime());
        editTextCapacity.setText(String.valueOf(course.getCapacity()));
        editTextPrice.setText(String.valueOf(course.getPrice()));
        editTextDescription.setText(course.getDescription());

        // Select spinner values
        selectSpinnerValue(spinnerDay, course.getDayOfWeek());
        selectSpinnerValue(spinnerDuration, course.getDuration());
        selectSpinnerValue(spinnerType, course.getType());
    }

    private void selectSpinnerValue(Spinner spinner, String value) {
        for (int i = 0; i < spinner.getCount(); i++) {
            if (spinner.getItemAtPosition(i).toString().equalsIgnoreCase(value)) {
                spinner.setSelection(i);
                break;
            }
        }
    }

    private void showTimePicker() {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(this,
                (view, hourOfDay, minuteOfHour) -> {
                    String time = String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minuteOfHour);
                    editTextTime.setText(time);
                }, hour, minute, true);
        timePickerDialog.show();
    }

    private void updateCourse() {
        String day = spinnerDay.getSelectedItem().toString();
        String duration = spinnerDuration.getSelectedItem().toString();
        String type = spinnerType.getSelectedItem().toString();
        String time = editTextTime.getText().toString().trim();
        String capacityStr = editTextCapacity.getText().toString().trim();
        String priceStr = editTextPrice.getText().toString().trim();
        String description = editTextDescription.getText().toString().trim();

        if (time.isEmpty() || capacityStr.isEmpty() || priceStr.isEmpty()) {
            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        int capacity = Integer.parseInt(capacityStr);
        double price = Double.parseDouble(priceStr);

        Course updatedCourse = new Course(courseId, day, time, capacity, duration, price, type, description);

        boolean success = dbHelper.updateCourse(updatedCourse);
        if (success) {
            Toast.makeText(this, "Course updated successfully", Toast.LENGTH_SHORT).show();
            // After update, return to detail page
            Intent intent = new Intent(this, DetailCourseActivity.class);
            intent.putExtra("course_id", courseId);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Update failed!", Toast.LENGTH_SHORT).show();
        }
    }
}

package com.example.universalyogaadminapp.activities;

import android.annotation.SuppressLint;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.universalyogaadminapp.R;
import com.example.universalyogaadminapp.database.YogaDatabaseHelper;
import com.example.universalyogaadminapp.models.Course;

import java.util.Calendar;
import java.util.Locale;

public class AddCourseActivity extends AppCompatActivity {

    Spinner spinnerDay, spinnerDuration, spinnerType;
    EditText editTextTime, editTextPrice, editTextDescription, editTextCapacity;
    Button buttonAdd, buttonClear;
    ImageButton buttonBack;
    TextView textViewMessage;

    @SuppressLint("WrongViewCast")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_course);

        spinnerDay = findViewById(R.id.spinnerDay);
        spinnerDuration = findViewById(R.id.spinnerDuration);
        spinnerType = findViewById(R.id.spinnerClassType);
        editTextTime = findViewById(R.id.editTextTime);
        editTextPrice = findViewById(R.id.editTextPrice);
        editTextDescription = findViewById(R.id.editTextDescription);
        editTextCapacity = findViewById(R.id.editTextCapacity);
        buttonAdd = findViewById(R.id.buttonAdd);
        buttonClear = findViewById(R.id.buttonClear);
        buttonBack = findViewById(R.id.buttonBack);
        textViewMessage = findViewById(R.id.textViewMessage);

        setupSpinners();
        editTextTime.setOnClickListener(v -> showTimePicker());

        buttonAdd.setOnClickListener(v -> {
            if (validateFields()) {
                showConfirmationDialog();
            }
        });

        buttonClear.setOnClickListener(v -> clearFields());

        buttonBack.setOnClickListener(v -> {
            Intent intent = new Intent(AddCourseActivity.this, ViewCourseActivity.class);
            startActivity(intent);
            finish();
        });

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

    private boolean validateFields() {
        textViewMessage.setText("");

        if (editTextTime.getText().toString().trim().isEmpty()) {
            textViewMessage.setText("Please select a time.");
            return false;
        }
        if (editTextCapacity.getText().toString().trim().isEmpty()) {
            textViewMessage.setText("Please enter capacity.");
            return false;
        }
        if (editTextPrice.getText().toString().trim().isEmpty()) {
            textViewMessage.setText("Please enter a price.");
            return false;
        }
        return true;
    }

    private void showConfirmationDialog() {
        String day = spinnerDay.getSelectedItem().toString();
        String duration = spinnerDuration.getSelectedItem().toString();
        String type = spinnerType.getSelectedItem().toString();
        String time = editTextTime.getText().toString().trim();
        String capacity = editTextCapacity.getText().toString().trim();
        String price = editTextPrice.getText().toString().trim();
        String description = editTextDescription.getText().toString().trim();

        String message = "Day: " + day + "\n"
                + "Time: " + time + "\n"
                + "Capacity: " + capacity + "\n"
                + "Duration: " + duration + " mins\n"
                + "Price: £" + price + "\n"
                + "Type: " + type + "\n"
                + "Description: " + (description.isEmpty() ? "N/A" : description);

        new AlertDialog.Builder(this)
                .setTitle("Confirm Course Details")
                .setMessage(message)
                .setPositiveButton("Save", (dialog, which) -> saveCourseToDatabase(
                        day, time, capacity, duration, price, type, description))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void saveCourseToDatabase(String day, String time, String capacity,
                                      String duration, String price, String type,
                                      String description) {

        YogaDatabaseHelper dbHelper = new YogaDatabaseHelper(this);

        Course yogaCourse = new Course(
                0,
                day,
                time,
                Integer.parseInt(capacity),
                duration,
                Double.parseDouble(price),
                type,
                description
        );

        boolean success = dbHelper.insertCourse(yogaCourse);
        if (success) {
            Toast.makeText(this, "Course saved successfully!", Toast.LENGTH_SHORT).show();
            clearFields();
        } else {
            Toast.makeText(this, "Error saving to database!", Toast.LENGTH_SHORT).show();
        }
    }

    private void clearFields() {
        spinnerDay.setSelection(0);
        spinnerDuration.setSelection(0);
        spinnerType.setSelection(0);
        editTextTime.setText("");
        editTextCapacity.setText("");
        editTextPrice.setText("");
        editTextDescription.setText("");
        textViewMessage.setText("");
    }
}

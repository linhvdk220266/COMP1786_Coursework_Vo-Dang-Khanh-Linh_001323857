package com.example.universalyogaadminapp.activities;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.example.universalyogaadminapp.R;
import com.example.universalyogaadminapp.database.YogaDatabaseHelper;
import com.example.universalyogaadminapp.models.ClassInstance;
import com.example.universalyogaadminapp.models.Course;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class AddClassActivity extends AppCompatActivity {

    private EditText etClassName, etDate, etComments;
    private Spinner spinnerTeacher;
    private Button buttonAdd, buttonClear;
    private ImageButton buttonBack;
    private TextView textViewMessage;

    private int courseId;
    private String courseDay;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_class);

        // Bind views
        etClassName = findViewById(R.id.etClassName);
        etDate = findViewById(R.id.etDate);
        etComments = findViewById(R.id.etComments);
        spinnerTeacher = findViewById(R.id.spinnerTeacher);
        buttonAdd = findViewById(R.id.buttonAdd);
        buttonClear = findViewById(R.id.buttonClear);
        buttonBack = findViewById(R.id.buttonBack);
        textViewMessage = findViewById(R.id.textViewMessage);

        // Get courseId
        courseId = getIntent().getIntExtra("course_id", -1);

        // Fetch course day
        YogaDatabaseHelper dbHelper = new YogaDatabaseHelper(this);
        Course course = dbHelper.getCourseById(courseId);
        if (course != null) {
            courseDay = course.getDayOfWeek();
        }

        setupTeacherSpinner();

        etDate.setOnClickListener(v -> showDatePicker());

        buttonAdd.setOnClickListener(v -> saveClass());
        buttonClear.setOnClickListener(v -> clearFields());

        buttonBack.setOnClickListener(v -> {
            setResult(RESULT_OK);
            finish();
        });

    }

    private void setupTeacherSpinner() {
        String[] teachers = {
                "Mr. James Thompson",
                "Ms. Emily Carter",
                "Mrs. Sarah Whitmore",
                "Mr. Oliver Bennett",
                "Mrs. Charlotte Hughes"
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, teachers);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTeacher.setAdapter(adapter);
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(year, month, dayOfMonth);
                    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

                    // Validate day of week
                    String selectedDay = new SimpleDateFormat("EEEE", Locale.getDefault()).format(calendar.getTime());
                    if (!selectedDay.equalsIgnoreCase(courseDay)) {
                        Toast.makeText(this, "Please select a " + courseDay + " date", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    etDate.setText(sdf.format(calendar.getTime()));
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        datePickerDialog.show();
    }

    private void saveClass() {
        textViewMessage.setText("");

        String className = etClassName.getText().toString().trim();
        String date = etDate.getText().toString().trim();
        String teacher = spinnerTeacher.getSelectedItem().toString();
        String comments = etComments.getText().toString().trim();

        if (className.isEmpty()) {
            textViewMessage.setText("Class name is required.");
            return;
        }
        if (date.isEmpty()) {
            textViewMessage.setText("Please select a valid date.");
            return;
        }

        ClassInstance classInstance = new ClassInstance(
                0, courseId, className, date, teacher, comments
        );

        YogaDatabaseHelper dbHelper = new YogaDatabaseHelper(this);
        boolean success = dbHelper.insertClassInstance(classInstance);

        if (success) {
            Toast.makeText(this, "Class instance added!", Toast.LENGTH_SHORT).show();
            clearFields();
        } else {
            Toast.makeText(this, "Failed to add class instance", Toast.LENGTH_SHORT).show();
        }
    }

    private void clearFields() {
        etClassName.setText("");
        etDate.setText("");
        etComments.setText("");
        spinnerTeacher.setSelection(0);
        textViewMessage.setText("");
    }
}

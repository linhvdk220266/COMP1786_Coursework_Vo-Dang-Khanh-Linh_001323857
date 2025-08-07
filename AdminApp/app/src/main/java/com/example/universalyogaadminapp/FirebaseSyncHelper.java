package com.example.universalyogaadminapp;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.widget.Toast;

import com.example.universalyogaadminapp.database.YogaDatabaseHelper;
import com.example.universalyogaadminapp.models.ClassInstance;
import com.example.universalyogaadminapp.models.Course;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

public class FirebaseSyncHelper {

    private final Context context;
    private final YogaDatabaseHelper dbHelper;
    private final DatabaseReference coursesRef;

    public FirebaseSyncHelper(Context context) {
        this.context = context;
        dbHelper = new YogaDatabaseHelper(context);
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        coursesRef = database.getReference("courses");
    }

    public void uploadAllCourses() {
        if (!isConnected()) {
            Toast.makeText(context, "No internet connection", Toast.LENGTH_SHORT).show();
            return;
        }

        List<Course> localCourses = dbHelper.getAllCourses();
        for (Course c : localCourses) {
            String courseKey = String.valueOf(c.getId());
            coursesRef.child(courseKey).setValue(c);

            // --- Get all classes for this course
            List<ClassInstance> classList = dbHelper.getClassesByCourse(c.getId());
            DatabaseReference classRef = coursesRef.child(courseKey).child("classes");
            for (ClassInstance ci : classList) {
                String classKey = String.valueOf(ci.getId());
                classRef.child(classKey).setValue(ci);
            }
        }
        Toast.makeText(context, "All courses uploaded successfully!", Toast.LENGTH_SHORT).show();
    }

    private boolean isConnected() {
        ConnectivityManager cm =
                (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
        return activeNetwork != null && activeNetwork.isConnectedOrConnecting();
    }
}

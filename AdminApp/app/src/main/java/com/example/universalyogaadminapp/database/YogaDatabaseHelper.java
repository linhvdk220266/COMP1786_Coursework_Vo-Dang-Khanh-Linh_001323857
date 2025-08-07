package com.example.universalyogaadminapp.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.example.universalyogaadminapp.models.ClassInstance;
import com.example.universalyogaadminapp.models.Course;

import java.util.ArrayList;
import java.util.List;

public class YogaDatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "yoga.db";
    public static final int DATABASE_VERSION = 1;

    // Table: Course
    public static final String TABLE_COURSE = "courses";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_DAY = "day";
    public static final String COLUMN_TIME = "time";
    public static final String COLUMN_CAPACITY = "capacity";
    public static final String COLUMN_DURATION = "duration";
    public static final String COLUMN_PRICE = "price";
    public static final String COLUMN_TYPE = "type";
    public static final String COLUMN_DESCRIPTION = "description";

    // Table: Class
    private static final String TABLE_CLASS_INSTANCE = "class_instance";
    private static final String COLUMN_CLASS_ID = "id"; // PK
    private static final String COLUMN_COURSE_ID_FK = "course_id"; // FK to course
    private static final String COLUMN_CLASS_NAME = "class_name";
    private static final String COLUMN_DATE = "date";
    private static final String COLUMN_TEACHER_NAME = "teacher_name";
    private static final String COLUMN_COMMENT = "comment";

    public YogaDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_COURSE_TABLE =
                "CREATE TABLE " + TABLE_COURSE + " (" +
                        COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        COLUMN_DAY + " TEXT NOT NULL, " +
                        COLUMN_TIME + " TEXT NOT NULL, " +
                        COLUMN_CAPACITY + " INTEGER NOT NULL, " +
                        COLUMN_DURATION + " TEXT NOT NULL, " +
                        COLUMN_PRICE + " REAL NOT NULL, " +
                        COLUMN_TYPE + " TEXT NOT NULL, " +
                        COLUMN_DESCRIPTION + " TEXT)";

        db.execSQL(CREATE_COURSE_TABLE);

        String CREATE_CLASS_INSTANCE_TABLE = "CREATE TABLE " + TABLE_CLASS_INSTANCE + "("
                + COLUMN_CLASS_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_COURSE_ID_FK + " INTEGER,"
                + COLUMN_CLASS_NAME + " TEXT,"
                + COLUMN_DATE + " TEXT,"
                + COLUMN_TEACHER_NAME + " TEXT,"
                + COLUMN_COMMENT + " TEXT,"
                + "FOREIGN KEY(" + COLUMN_COURSE_ID_FK + ") REFERENCES "
                + TABLE_COURSE + "(" + COLUMN_ID + ")"
                + ")";
        db.execSQL(CREATE_CLASS_INSTANCE_TABLE);

    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_COURSE);
        onCreate(db);
    }

    // Course Start
    public boolean insertCourse(Course course) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_DAY, course.getDayOfWeek());
        values.put(COLUMN_TIME, course.getTime());
        values.put(COLUMN_CAPACITY, course.getCapacity());
        values.put(COLUMN_DURATION, course.getDuration()); // now string
        values.put(COLUMN_PRICE, course.getPrice());
        values.put(COLUMN_TYPE, course.getType());
        values.put(COLUMN_DESCRIPTION, course.getDescription());

        long result = db.insert(TABLE_COURSE, null, values);
        db.close();
        return result != -1;
    }

    public List<Course> getAllCourses() {
        List<Course> courseList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_COURSE, null);

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String day = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DAY));
                String time = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TIME));
                int capacity = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CAPACITY));
                String duration = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DURATION));
                double price = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_PRICE));
                String type = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TYPE));
                String description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION));

                Course course = new Course(id, day, time, capacity, duration, price, type, description);
                courseList.add(course);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return courseList;
    }

    public Course getCourseById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM courses WHERE id = ?", new String[]{String.valueOf(id)});
        Course course = null;
        if (cursor.moveToFirst()) {
            String day = cursor.getString(cursor.getColumnIndexOrThrow("day"));
            String time = cursor.getString(cursor.getColumnIndexOrThrow("time"));
            int capacity = cursor.getInt(cursor.getColumnIndexOrThrow("capacity"));
            String duration = cursor.getString(cursor.getColumnIndexOrThrow("duration"));
            double price = cursor.getDouble(cursor.getColumnIndexOrThrow("price"));
            String type = cursor.getString(cursor.getColumnIndexOrThrow("type"));
            String description = cursor.getString(cursor.getColumnIndexOrThrow("description"));

            course = new Course(id, day, time, capacity, duration, price, type, description);
        }
        cursor.close();
        db.close();
        return course;
    }

    public boolean updateCourse(Course course) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("day", course.getDayOfWeek());
        values.put("time", course.getTime());
        values.put("capacity", course.getCapacity());
        values.put("duration", course.getDuration());
        values.put("price", course.getPrice());
        values.put("type", course.getType());
        values.put("description", course.getDescription());

        int rowsAffected = db.update("courses", values, "id = ?", new String[]{String.valueOf(course.getId())});
        db.close();
        return rowsAffected > 0;
    }

    public boolean deleteCourse(int courseId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsAffected = db.delete("courses", "id=?", new String[]{String.valueOf(courseId)});
        db.close();
        return rowsAffected > 0;
    }

    // Class Instance Start
    public boolean insertClassInstance(ClassInstance classInstance) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_COURSE_ID_FK, classInstance.getCourseId());
        values.put(COLUMN_CLASS_NAME, classInstance.getClassName());
        values.put(COLUMN_DATE, classInstance.getDate());
        values.put(COLUMN_TEACHER_NAME, classInstance.getTeacherName());
        values.put(COLUMN_COMMENT, classInstance.getComments());

        long result = db.insert(TABLE_CLASS_INSTANCE, null, values);
        db.close();
        return result != -1;
    }

    public List<ClassInstance> getClassesByCourse(int courseId) {
        List<ClassInstance> classList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Log.d("DB_DEBUG", "Fetching classes for courseId: " + courseId);

        Cursor cursor = db.query(
                TABLE_CLASS_INSTANCE,
                null,
                COLUMN_COURSE_ID_FK + " = ?",
                new String[]{String.valueOf(courseId)},
                null,
                null,
                null
        );

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String className = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CLASS_NAME));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE));
                String teacherName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TEACHER_NAME));
                String comment = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COMMENT));

                ClassInstance classInstance = new ClassInstance(id, courseId, className, date, teacherName, comment);
                classList.add(classInstance);

            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return classList;
    }

    public ClassInstance getClassById(int classId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_CLASS_INSTANCE +
                " WHERE " + COLUMN_ID + "=?", new String[]{String.valueOf(classId)});

        ClassInstance classInstance = null;
        if (cursor.moveToFirst()) {
            classInstance = new ClassInstance(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_COURSE_ID_FK)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CLASS_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TEACHER_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COMMENT))
            );
        }
        cursor.close();
        db.close();
        return classInstance;
    }

    public boolean updateClassInstance(ClassInstance instance) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_CLASS_NAME, instance.getClassName());
        values.put(COLUMN_DATE, instance.getDate());
        values.put(COLUMN_TEACHER_NAME, instance.getTeacherName());
        values.put(COLUMN_COMMENT, instance.getComments());

        int rows = db.update(TABLE_CLASS_INSTANCE, values, COLUMN_ID + "=?",
                new String[]{String.valueOf(instance.getId())});
        db.close();
        return rows > 0;
    }

    public boolean deleteClassById(int classId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_CLASS_INSTANCE, COLUMN_CLASS_ID + "=?",
                new String[]{String.valueOf(classId)});
        db.close();
        return rows > 0;
    }

    public List<ClassInstance> searchClassesByTeacher(String teacherName, int courseId) {
        List<ClassInstance> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_CLASS_INSTANCE,
                null,
                COLUMN_TEACHER_NAME + " LIKE ? AND " + COLUMN_COURSE_ID_FK + "=?",
                new String[]{"%" + teacherName + "%", String.valueOf(courseId)},
                null, null, null);

        if (cursor.moveToFirst()) {
            do {
                ClassInstance ci = new ClassInstance(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CLASS_ID)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_COURSE_ID_FK)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CLASS_NAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TEACHER_NAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COMMENT))
                );
                list.add(ci);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }
}

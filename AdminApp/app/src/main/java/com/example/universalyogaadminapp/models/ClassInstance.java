package com.example.universalyogaadminapp.models;

public class ClassInstance {
    private int id;
    private int courseId;
    private String className;
    private String date;
    private String teacherName;
    private String comments;

    public ClassInstance(int id, int courseId, String className, String date, String teacherName, String comments) {
        this.id = id;
        this.courseId = courseId;
        this.className = className;
        this.date = date;
        this.teacherName = teacherName;
        this.comments = comments;
    }

    public int getId() { return id; }
    public int getCourseId() { return courseId; }
    public String getClassName() { return className; }
    public String getDate() { return date; }
    public String getTeacherName() { return teacherName; }
    public String getComments() { return comments; }

    public void setId(int id) {

    }
}

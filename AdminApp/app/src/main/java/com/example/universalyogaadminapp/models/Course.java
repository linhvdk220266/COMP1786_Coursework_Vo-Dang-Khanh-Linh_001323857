package com.example.universalyogaadminapp.models;

public class Course {
    private int id;
    private String day;
    private String time;
    private int capacity;
    private String duration;
    private double price;
    private String type;
    private String description;

    public Course(int id, String day, String time, int capacity, String duration,
                  double price, String type, String description) {
        this.id = id;
        this.day = day;
        this.time = time;
        this.capacity = capacity;
        this.duration = duration;
        this.price = price;
        this.type = type;
        this.description = description;
    }

    public int getId() { return id; }
    public String getDayOfWeek() { return day; }
    public String getTime() { return time; }
    public int getCapacity() { return capacity; }
    public String getDuration() { return duration; }
    public double getPrice() { return price; }
    public String getType() { return type; }
    public String getDescription() { return description; }

    @Override
    public String toString() {
        return "Course{" +
                "id=" + id +
                ", day='" + day + '\'' +
                ", time='" + time + '\'' +
                ", capacity=" + capacity +
                ", duration='" + duration + '\'' +
                ", price=" + price +
                ", type='" + type + '\'' +
                ", description='" + description + '\'' +
                '}';
    }
}


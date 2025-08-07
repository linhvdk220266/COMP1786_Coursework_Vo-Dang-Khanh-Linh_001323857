package com.example.universalyogaadminapp.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.example.universalyogaadminapp.R;
import com.example.universalyogaadminapp.models.Course;

import java.util.List;

public class CourseAdapter extends BaseAdapter {

    private Context context;
    private List<Course> courseList;

    public CourseAdapter(Context context, List<Course> courseList) {
        this.context = context;
        this.courseList = courseList;
    }

    @Override
    public int getCount() {
        return courseList.size();
    }

    @Override
    public Object getItem(int position) {
        return courseList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return courseList.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            LayoutInflater inflater = LayoutInflater.from(context);
            convertView = inflater.inflate(R.layout.item_course, parent, false);
        }

        TextView tvType = convertView.findViewById(R.id.tvType);
        TextView tvPrice = convertView.findViewById(R.id.tvPrice);
        TextView tvTime = convertView.findViewById(R.id.tvTime);

        Course course = courseList.get(position);

        tvType.setText(course.getType());
        tvPrice.setText("£" + course.getPrice());
        tvTime.setText(course.getTime());

        return convertView;
    }
}

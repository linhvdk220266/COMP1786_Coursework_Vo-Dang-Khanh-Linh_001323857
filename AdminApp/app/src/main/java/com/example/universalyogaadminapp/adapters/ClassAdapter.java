package com.example.universalyogaadminapp.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.universalyogaadminapp.R;
import com.example.universalyogaadminapp.models.ClassInstance;

import java.util.List;

public class ClassAdapter extends ArrayAdapter<ClassInstance> {

    private Context context;
    private List<ClassInstance> classList;

    public ClassAdapter(Context context, List<ClassInstance> classList) {
        super(context, 0, classList);
        this.context = context;
        this.classList = classList;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_class, parent, false);
        }

        ClassInstance classInstance = classList.get(position);

        TextView tvClassName = convertView.findViewById(R.id.tvClassName);
        TextView tvTeacherDate = convertView.findViewById(R.id.tvTeacherDate);

        tvClassName.setText(classInstance.getClassName());
        tvTeacherDate.setText(classInstance.getTeacherName() + " - " + classInstance.getDate());

        return convertView;
    }
}


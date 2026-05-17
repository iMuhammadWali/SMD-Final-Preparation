package com.example.smdfinalpreparation;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;

public class ListViewAdapter extends ArrayAdapter<String> {
    Context c;
    ArrayList<String> data;
    public ListViewAdapter(Context c, ArrayList<String> data){
        super(c, 0, data);
        this.c = c;
        this.data = data;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null){
            convertView = LayoutInflater.from(c)
                    .inflate(R.layout.single_user_message, parent, false);
        }
        TextView tvText = convertView.findViewById(R.id.tvText);
        tvText.setText(data.get(position));
        return convertView;
    }
    // This is it for a list view adapter.
}

package com.example.final_add_new_ticket;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.google.android.material.button.MaterialButton; // Phải có MaterialButton

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class StatsEventAdapter extends ArrayAdapter<Event> {

    private ArrayList<Event> eventList;
    private OnEventStatsClickListener listener;

    public interface OnEventStatsClickListener {
        void onEventClick(Event event);
    }

    public StatsEventAdapter(Context ctx, ArrayList<Event> events, OnEventStatsClickListener l) {
        super(ctx, 0, events);
        this.eventList = events;
        this.listener = l;
    }

    @NonNull
    @Override
    public View getView(int pos, @Nullable View convertView, @NonNull ViewGroup parent) {

        if (convertView == null)
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_event_management, parent, false);

        Event event = eventList.get(pos);

        TextView tvEventTitle = convertView.findViewById(R.id.tvEventTitle);
        TextView tvEventDate = convertView.findViewById(R.id.tvEventDate);
        TextView tvEventTicket = convertView.findViewById(R.id.tvSalesRatio); // vé 4500/10000
        TextView tvEventStatus = convertView.findViewById(R.id.tvStatus); // Sắp diễ
        MaterialButton btnDetail = convertView.findViewById(R.id.btnDetail);
        MaterialButton btnEdit = convertView.findViewById(R.id.btnEdit);
        MaterialButton btnDelete = convertView.findViewById(R.id.btnDelete);

        btnEdit.setVisibility(View.GONE);
        btnDelete.setVisibility(View.GONE);
        tvEventDate.setVisibility(View.GONE);
        tvEventTicket.setVisibility(View.GONE);
        tvEventStatus.setVisibility(View.GONE);
        tvEventTitle.setText(event.getName());
        tvEventDate.setText("Date: " + event.getDate());

        btnDetail.setOnClickListener(v -> listener.onEventClick(event));

        return convertView;
    }
}

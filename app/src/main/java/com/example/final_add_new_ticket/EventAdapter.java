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
import com.google.android.material.button.MaterialButton;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class EventAdapter extends ArrayAdapter<Event> {

    private Context context;
    private ArrayList<Event> eventList;
    private OnEventActionListener listener;

    public interface OnEventActionListener {
        void onDetail(Event event);
        void onEdit(Event event);
        void onDelete(Event event);
    }

    public EventAdapter(Context context, ArrayList<Event> events, OnEventActionListener listener) {
        super(context, 0, events);
        this.context = context;
        this.eventList = events;
        this.listener = listener;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_event_management, parent, false);
        }

        Event event = eventList.get(position);
        TextView tvEventTitle = convertView.findViewById(R.id.tvEventTitle);
        TextView tvEventDate = convertView.findViewById(R.id.tvEventDate);
        //TextView tvEventGuests = convertView.findViewById(R.id.tvEventGuests);
        TextView tvStatus = convertView.findViewById(R.id.tvStatus);
        TextView tvSalesRatio = convertView.findViewById(R.id.tvSalesRatio);
        MaterialButton btnDetail = convertView.findViewById(R.id.btnDetail);
        MaterialButton btnEdit = convertView.findViewById(R.id.btnEdit);
        MaterialButton btnDelete = convertView.findViewById(R.id.btnDelete);
        tvEventTitle.setText(event.getName());
        tvEventDate.setText("Date: " + event.getDate() + " - " + event.getTime());
        tvSalesRatio.setText("Seats: " + event.getTotalSeats());


        updateEventStatus(tvStatus, event.getDate(), event.getTime());
        btnDetail.setOnClickListener(v -> listener.onDetail(event));
        btnEdit.setOnClickListener(v -> listener.onEdit(event));
        btnDelete.setOnClickListener(v -> listener.onDelete(event));

        return convertView;
    }
    private void updateEventStatus(TextView tvStatus, String dateStr, String timeStr) {

        try {
            String cleanDate = dateStr.split("T")[0];  // → 2025-11-30
            String dateTimeString = cleanDate + " " + timeStr; // 2025-11-30 19:00:00
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            Date eventDate = sdf.parse(dateTimeString);
            if (eventDate == null) {
                tvStatus.setText("Unknown");
                tvStatus.setTextColor(Color.GRAY);
                return;
            }
            long nowMillis = System.currentTimeMillis();
            long eventMillis = eventDate.getTime();
            long diffDays = (eventMillis - nowMillis) / (1000 * 60 * 60 * 24);

            String statusText;
            int color;
            if (diffDays == 0) {
                statusText = "Đang diễn ra";
                color = Color.parseColor("#4CAF50");
            }
            else if (diffDays == 1) {
                statusText = "Sắp diễn ra";
                color = Color.parseColor("#2196F3");
            }
            else if (diffDays > 1) {
                statusText = "Chưa diễn ra";
                color = Color.parseColor("#FF9800");
            }
            else {
                statusText = "Đã diễn ra";
                color = Color.parseColor("#F44336");
            }

            tvStatus.setText(statusText);
            tvStatus.setTextColor(color);

        } catch (Exception e) {
            tvStatus.setText("Unknown");
            tvStatus.setTextColor(Color.GRAY);
            e.printStackTrace();
        }
    }

}
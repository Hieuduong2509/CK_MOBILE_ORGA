package com.example.final_add_new_ticket;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.final_add_new_ticket.R;
import com.example.final_add_new_ticket.Event;
import java.util.List;

public class RecentEventAdapter extends RecyclerView.Adapter<RecentEventAdapter.EventViewHolder> {

    private Context context;
    private List<Event> eventList;

    public RecentEventAdapter(Context context, List<Event> eventList) {
        this.context = context;
        this.eventList = eventList;
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_event_horizontal, parent, false);
        return new EventViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position) {
        Event event = eventList.get(position);
        holder.tvEventName.setText(event.getName());
        holder.tvEventDate.setText(event.getDate());
        holder.tvEventLocation.setText(event.getPlace());
    }

    @Override
    public int getItemCount() {
        return eventList.size();
    }

    public static class EventViewHolder extends RecyclerView.ViewHolder {
        ImageView imgEvent;
        TextView tvEventName, tvEventDate, tvEventLocation;

        public EventViewHolder(@NonNull View itemView) {
            super(itemView);

        }
    }
}

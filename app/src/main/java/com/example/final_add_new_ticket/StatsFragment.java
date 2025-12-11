package com.example.final_add_new_ticket;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.final_add_new_ticket.Network.ApiClient;
import com.example.final_add_new_ticket.Network.ApiResponse;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StatsFragment extends Fragment {

    private ListView listViewStatsEvents;
    private ArrayList<Event> events = new ArrayList<>();
    private StatsEventAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.activity_manage_event, container, false);

        listViewStatsEvents = view.findViewById(R.id.listViewEvents);

        adapter = new StatsEventAdapter(requireContext(), events, event -> {
            Intent intent = new Intent(requireContext(), EventStatsDetailActivity.class);
            intent.putExtra("EVENT_DATA", event);
            startActivity(intent);
        });

        listViewStatsEvents.setAdapter(adapter);

        loadEventsFromApi();

        return view;
    }

    private void loadEventsFromApi() {

        // LẤY ORGANIZER ID TỪ SharedPreferences
        SharedPreferences prefs = requireActivity().getSharedPreferences("USER_DATA", Context.MODE_PRIVATE);
        String organizerId = prefs.getString("USER_ID", null);

        if (organizerId == null) {
            Toast.makeText(requireContext(), "Cannot find organizer ID!", Toast.LENGTH_SHORT).show();
            return;
        }

        ApiClient.getApiService().getEventsByUserId(organizerId)
                .enqueue(new Callback<ApiResponse<List<Event>>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<List<Event>>> call, Response<ApiResponse<List<Event>>> response) {

                        if (!response.isSuccessful() || response.body() == null) return;

                        List<Event> data = response.body().getData();
                        events.clear();
                        events.addAll(data);

                        sortEventsByDate();
                        adapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<List<Event>>> call, Throwable t) {
                        Toast.makeText(requireContext(), "API Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void sortEventsByDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

        Collections.sort(events, (e1, e2) -> {
            try {
                Date d1 = sdf.parse(e1.getDate().split(" ")[0]);
                Date d2 = sdf.parse(e2.getDate().split(" ")[0]);
                return d1.compareTo(d2);
            } catch (Exception ignored) { }
            return 0;
        });
    }
}
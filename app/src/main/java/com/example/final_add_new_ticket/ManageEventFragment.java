package com.example.final_add_new_ticket;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.example.final_add_new_ticket.Network.ApiClient;
import com.example.final_add_new_ticket.Network.ApiResponse;
import com.example.final_add_new_ticket.Network.ApiService;
import com.google.android.material.button.MaterialButton;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ManageEventFragment extends Fragment {

    private ListView listViewEvents;
    private ArrayList<Event> events;
    private EventAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {



        View view = inflater.inflate(R.layout.activity_manage_event, container, false);

        listViewEvents = view.findViewById(R.id.listViewEvents);
        events = new ArrayList<>();

        adapter = new EventAdapter(requireContext(), events, new EventAdapter.OnEventActionListener() {
            @Override
            public void onDetail(Event event) {
                Intent intent = new Intent(requireContext(), EventDetailActivity.class);
                intent.putExtra("EVENT_ID", event.getId());
                intent.putExtra("EVENT_NAME", event.getName());
                intent.putExtra("EVENT_DATE", event.getDate());
                intent.putExtra("EVENT_TIME", event.getTime());
                intent.putExtra("EVENT_LOCATION", event.getPlace());
                intent.putExtra("EVENT_DESCRIPTION", event.getDescription());
                intent.putExtra("EVENT_POSTER", event.getImageRes());
                startActivity(intent);
            }

            @Override
            public void onEdit(Event event) {
                showEditDialog(event);
            }

            @Override
            public void onDelete(Event event) {
                showConfirmDelete(event);
            }
        });

        listViewEvents.setAdapter(adapter);
        SharedPreferences prefs = requireContext().getSharedPreferences("USER_DATA", Context.MODE_PRIVATE);
        String userId = prefs.getString("USER_ID", null);

        if (userId == null) {
            Toast.makeText(requireContext(), "Không tìm thấy userId", Toast.LENGTH_SHORT).show();
            return view;
        }

        fetchEventsFromServer(userId);

        return view;
    }

    private void fetchEventsFromServer(String userId) {
        ApiService apiService = ApiClient.getApiService();

        apiService.getEventsByUserId(userId).enqueue(new Callback<ApiResponse<List<Event>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Event>>> call,
                                   Response<ApiResponse<List<Event>>> response) {

                if (response.isSuccessful() && response.body() != null) {
                    events.clear();
                    events.addAll(response.body().getData());
                    adapter.notifyDataSetChanged();

                    for (Event e : events) {
                        loadTotalSeatsForEvent(e);
                    }
                } else {
                    Toast.makeText(requireContext(), "Failed to load events", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Event>>> call, Throwable t) {
                Toast.makeText(requireContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }

        });
    }

    private void loadTotalSeatsForEvent(Event event) {
        ApiClient.getApiService().getSeatTypes(event.getId())
                .enqueue(new Callback<ApiResponse<SeatTypeResponseWrapper>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<SeatTypeResponseWrapper>> call,
                                           Response<ApiResponse<SeatTypeResponseWrapper>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            SeatTypeResponseWrapper wrapper = response.body().getData();
                            int total = wrapper.getTotalAvailableSeats();  // <-- LẤY TỔNG GHẾ
                            event.setTotalSeats(total);                   // <-- GÁN VÀO EVENT

                            adapter.notifyDataSetChanged();              // update lại UI
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<SeatTypeResponseWrapper>> call, Throwable t) {}
                });
    }

    private void showConfirmDelete(Event event) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Confirm Delete")
                .setMessage("Are you sure you want to delete this event?")
                .setPositiveButton("Delete", (dialog, which) -> deleteEvent(event))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteEvent(Event event) {

        ApiClient.getApiService().deleteEvent(event.getId())
                .enqueue(new Callback<ApiResponse<Void>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<Void>> call,
                                           Response<ApiResponse<Void>> response) {

                        if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                            events.remove(event);
                            adapter.notifyDataSetChanged();
                            Toast.makeText(requireContext(), "Event deleted successfully", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(requireContext(), "Failed to delete", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
                        Toast.makeText(requireContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void showEditDialog(Event event) {

        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_edit_event, null);

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .create();

        if (dialog.getWindow() != null)
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        EditText editName = dialogView.findViewById(R.id.editEventName);
        EditText editDate = dialogView.findViewById(R.id.editEventDate);
        EditText editTime = dialogView.findViewById(R.id.editEventTime);
        EditText editLocation = dialogView.findViewById(R.id.editEventLocation);
        Button btnSave = dialogView.findViewById(R.id.btnSaveEdit);
        Button btnCancel = dialogView.findViewById(R.id.btnCancelEdit);

        ListView listSeats = dialogView.findViewById(R.id.listViewEditTickets);
        MaterialButton btnAdd = dialogView.findViewById(R.id.btnAddNewTicketType);

        List<SeatType> seatList = new ArrayList<>();
        SeatTypeEditAdapter seatAdapter = new SeatTypeEditAdapter(requireContext(), seatList);
        listSeats.setAdapter(seatAdapter);

        Set<String> originalIds = new HashSet<>();

        // LOAD SEATS
        ApiClient.getApiService().getSeatTypes(event.getId())
                .enqueue(new Callback<ApiResponse<SeatTypeResponseWrapper>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<SeatTypeResponseWrapper>> call,
                                           Response<ApiResponse<SeatTypeResponseWrapper>> response) {

                        if (!response.isSuccessful() || response.body() == null) {
                            Toast.makeText(requireContext(), "Failed load seats", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        SeatTypeResponseWrapper wrapper = response.body().getData();
                        List<SeatType> server = wrapper.getData();

                        seatList.clear();
                        seatList.addAll(server);

                        for (SeatType s : server) {
                            if (s.getSeatTypeId() != null) originalIds.add(s.getSeatTypeId());
                        }

                        seatAdapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<SeatTypeResponseWrapper>> call, Throwable t) {
                        Toast.makeText(requireContext(), "Failed load seats", Toast.LENGTH_SHORT).show();
                    }
                });

        btnAdd.setOnClickListener(v -> {
            SeatType s = new SeatType();
            s.setSeatName("");
            s.setAvailableSeats(0);
            s.setPrice(0);
            s.setEventId(null);
            seatList.add(s);
            seatAdapter.notifyDataSetChanged();
        });

        editName.setText(event.getName());
        editLocation.setText(event.getPlace());
        editTime.setText(event.getTime());
        editDate.setText(event.getDate().split("T")[0]);

        editDate.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new DatePickerDialog(requireContext(),
                    (view, y, m, d) ->
                            editDate.setText(y + "-" + (m + 1) + "-" + d),
                    c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)
            ).show();
        });

        editTime.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new TimePickerDialog(requireContext(),
                    (view, h, m) ->
                            editTime.setText(String.format("%02d:%02d", h, m)),
                    c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true
            ).show();
        });

        btnSave.setOnClickListener(v -> {

            Event updated = new Event();
            updated.setId(event.getId());
            updated.setName(editName.getText().toString());
            updated.setPlace(editLocation.getText().toString());
            updated.setTime(editTime.getText().toString());
            updated.setDate(editDate.getText().toString() + "T00:00:00.000Z");

            ApiClient.getApiService().updateEvent(event.getId(), updated)
                    .enqueue(new Callback<ApiResponse<Event>>() {
                        @Override
                        public void onResponse(Call<ApiResponse<Event>> call,
                                               Response<ApiResponse<Event>> response) {

                            if (!response.isSuccessful() || response.body() == null) {
                                Toast.makeText(requireContext(), "Failed update event", Toast.LENGTH_SHORT).show();
                                return;
                            }

                            // UPDATE SUCCESS
                            event.setName(updated.getName());
                            event.setDate(updated.getDate());
                            event.setTime(updated.getTime());
                            event.setPlace(updated.getPlace());
                            adapter.notifyDataSetChanged();

                            handleSeatUpdate(event, seatList, originalIds);

                            Toast.makeText(requireContext(), "Saved!", Toast.LENGTH_SHORT).show();
                            dialog.dismiss();
                        }

                        @Override
                        public void onFailure(Call<ApiResponse<Event>> call, Throwable t) {
                            Toast.makeText(requireContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void handleSeatUpdate(Event event, List<SeatType> seatList, Set<String> originalIds) {

        for (SeatType seat : seatList) {

            // CASE 1 — ADD
            if (seat.getSeatTypeId() == null) {
                SeatType payload = new SeatType();
                payload.setSeatName(seat.getSeatName());
                payload.setAvailableSeats(seat.getAvailableSeats());
                payload.setPrice(seat.getPrice());
                Log.d("ADD_SEAT_JSON", new Gson().toJson(payload));
                List<SeatType> list = new ArrayList<>();
                list.add(payload);
                ApiClient.getApiService().addSeatType(event.getId(), list)
                        .enqueue(new Callback<ApiResponse<List<SeatType>>>() {
                            @Override
                            public void onResponse(Call<ApiResponse<List<SeatType>>> call,
                                                   Response<ApiResponse<List<SeatType>>> response) {

                                if (!response.isSuccessful() || response.body() == null) {
                                    Toast.makeText(requireContext(), "Add seat failed", Toast.LENGTH_SHORT).show();
                                    return;
                                }

                                Toast.makeText(requireContext(), "Seat added!", Toast.LENGTH_SHORT).show();
                            }

                            @Override
                            public void onFailure(Call<ApiResponse<List<SeatType>>> call, Throwable t) {
                                Toast.makeText(requireContext(), "Add seat error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        });
                continue;
            }

            // CASE 2 — UPDATE
            ApiClient.getApiService().updateSeatType(
                    event.getId(),
                    seat.getSeatTypeId(),
                    seat
            ).enqueue(new Callback<ApiResponse<SeatType>>() {
                @Override public void onResponse(Call<ApiResponse<SeatType>> call, Response<ApiResponse<SeatType>> response) {}
                @Override public void onFailure(Call<ApiResponse<SeatType>> call, Throwable t) {}
            });

            originalIds.remove(seat.getSeatTypeId());
        }

        // CASE 3 — DELETE
        for (String removedId : originalIds) {
            ApiClient.getApiService().deleteSeatType(event.getId(), removedId)
                    .enqueue(new Callback<ApiResponse<SeatType>>() {
                        @Override public void onResponse(Call<ApiResponse<SeatType>> call, Response<ApiResponse<SeatType>> response) {}
                        @Override public void onFailure(Call<ApiResponse<SeatType>> call, Throwable t) {}
                    });
        }
    }



}

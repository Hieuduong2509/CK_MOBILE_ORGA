package com.example.final_add_new_ticket;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.final_add_new_ticket.Network.ApiClient;
import com.example.final_add_new_ticket.Network.ApiResponse;
import com.example.final_add_new_ticket.Network.ApiService;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EventDetailActivity extends AppCompatActivity {

    private RecyclerView recyclerGuests;
    private ImageView imgBanner;
    private Button btnViewBuyerList;
    private TextView tvDetailTickets;
    private ArrayList<Inviters> finalGuestList = new ArrayList<>();
    private GuestDisplayAdapter guestAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_detail);

        Toolbar toolbar = findViewById(R.id.toolbarDetail);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        recyclerGuests = findViewById(R.id.recyclerDetailGuests);
        recyclerGuests.setLayoutManager(new LinearLayoutManager(this));
        recyclerGuests.setNestedScrollingEnabled(false);

        imgBanner = findViewById(R.id.imgEventDetailBanner);

        TextView tvTitle = findViewById(R.id.tvDetailTitle);
        TextView tvDateTime = findViewById(R.id.tvDetailDateTime);
        TextView tvLocation = findViewById(R.id.tvDetailLocation);
        TextView tvDesc = findViewById(R.id.tvDetailDesc);
        tvDetailTickets = findViewById(R.id.tvDetailTickets);

        btnViewBuyerList = findViewById(R.id.btnViewBuyerList);

        // Get event data from Intent
        String name = getIntent().getStringExtra("EVENT_NAME");
        String date = getIntent().getStringExtra("EVENT_DATE");
        String time = getIntent().getStringExtra("EVENT_TIME");
        String location = getIntent().getStringExtra("EVENT_LOCATION");
        String description = getIntent().getStringExtra("EVENT_DESCRIPTION");
        String eventId = getIntent().getStringExtra("EVENT_ID");
        String posterBase64 = getIntent().getStringExtra("EVENT_POSTER");

        // Set UI data
        tvTitle.setText(name);
        tvDateTime.setText(date + " - " + time);
        tvLocation.setText(location);
        tvDesc.setText(description);

        // Default placeholder until seat types API works
        tvDetailTickets.setText("Loading ticket configuration...");
        loadSeatTypes(eventId);
        // Load image
        if (posterBase64 != null && !posterBase64.isEmpty()) {
            Bitmap bmp = decodeBase64ToBitmap(posterBase64);
            if (bmp != null) imgBanner.setImageBitmap(bmp);
        }

        // Load inviter (artists)
        if (eventId != null) {
            loadInviters(eventId);
        }

        // Navigate to Buyer List
        btnViewBuyerList.setOnClickListener(v -> {
            Intent i = new Intent(EventDetailActivity.this, BuyerListActivity.class);
            i.putExtra("EVENT_ID", eventId);
            startActivity(i);
        });
    }
    private void loadSeatTypes(String eventId) {

        ApiClient.getApiService().getSeatTypes(eventId)
                .enqueue(new Callback<ApiResponse<SeatTypeResponseWrapper>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<SeatTypeResponseWrapper>> call,
                                           Response<ApiResponse<SeatTypeResponseWrapper>> response) {

                        if (!response.isSuccessful() || response.body() == null) {
                            tvDetailTickets.setText("Cannot load seat types");
                            return;
                        }

                        List<SeatType> seatList = response.body().getData().getData();

                        StringBuilder sb = new StringBuilder();
                        for (SeatType s : seatList) {
                            sb.append("• ")
                                    .append(s.getSeatName())
                                    .append(": ")
                                    .append(s.getAvailableSeats())
                                    .append(" seats\n");
                        }

                        tvDetailTickets.setText(sb.toString());
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<SeatTypeResponseWrapper>> call, Throwable t) {
                        tvDetailTickets.setText("Failed to load seat types");
                    }
                });
    }


    private void loadInviters(String eventId) {
        ApiService api = ApiClient.getApiService();
        api.getInviterByEventId(eventId)
                .enqueue(new Callback<ApiResponse<List<InviterEvent>>>() {

                    @Override
                    public void onResponse(Call<ApiResponse<List<InviterEvent>>> call,
                                           Response<ApiResponse<List<InviterEvent>>> response) {

                        if (!response.isSuccessful() || response.body() == null) {
                            Toast.makeText(EventDetailActivity.this, "Cannot load inviter list", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        List<InviterEvent> inviterList = response.body().getData();
                        guestAdapter = new GuestDisplayAdapter(finalGuestList);
                        recyclerGuests.setAdapter(guestAdapter);

                        for (InviterEvent item : inviterList) {
                            loadInviterDetail(item.getInviterId());
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<List<InviterEvent>>> call, Throwable t) {
                        Toast.makeText(EventDetailActivity.this, t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void loadInviterDetail(String inviterId) {

        ApiClient.getApiService().getInviters(inviterId)
                .enqueue(new Callback<ApiResponse<Inviters>>() {

                    @Override
                    public void onResponse(Call<ApiResponse<Inviters>> call,
                                           Response<ApiResponse<Inviters>> response) {

                        if (response.isSuccessful() && response.body() != null) {
                            Inviters fullInfo = response.body().getData();
                            if (fullInfo != null) {
                                finalGuestList.add(fullInfo);
                                guestAdapter.notifyItemInserted(finalGuestList.size() - 1);
                            }
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<Inviters>> call, Throwable t) {
                        Toast.makeText(EventDetailActivity.this, t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private Bitmap decodeBase64ToBitmap(String base64) {
        try {
            if (base64.contains(",")) {
                base64 = base64.substring(base64.indexOf(",") + 1);
            }
            byte[] decoded = android.util.Base64.decode(base64, android.util.Base64.DEFAULT);
            return BitmapFactory.decodeByteArray(decoded, 0, decoded.length);
        } catch (Exception e) {
            return null;
        }
    }


}

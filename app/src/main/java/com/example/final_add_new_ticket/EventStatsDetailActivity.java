package com.example.final_add_new_ticket;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.final_add_new_ticket.Network.ApiClient;
import com.example.final_add_new_ticket.Network.ApiResponse;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EventStatsDetailActivity extends AppCompatActivity {

    private Event event;
    private TextView tvTotalRevenue;
    private ListView listViewTicketInventory;
    private PieChart pieChart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_stats_detail);

        event = (Event) getIntent().getSerializableExtra("EVENT_DATA");

        Toolbar toolbar = findViewById(R.id.toolbarStatsDetail);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Stats: " + event.getName());
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(v -> finish());

        tvTotalRevenue = findViewById(R.id.tvTotalRevenue);
        pieChart = findViewById(R.id.pieChartTicketSales);
        listViewTicketInventory = findViewById(R.id.listViewTicketInventory);

        loadStatsFromApi(event.getId());
    }

    private void loadStatsFromApi(String eventId) {

        ApiClient.getApiService().getParticipants(eventId)
                .enqueue(new Callback<ApiResponse<List<Participant>>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<List<Participant>>> call,
                                           Response<ApiResponse<List<Participant>>> resp) {

                        if (!resp.isSuccessful() || resp.body() == null) return;

                        List<Participant> list = resp.body().getData();

                        Map<String, Integer> seatSales = new HashMap<>();
                        Map<String, Double> seatPrice = new HashMap<>();

                        double totalRevenue = 0;

                        for (Participant p : list) {
                            int qty = p.getQuantity();
                            String seat = p.getSeat_name();
                            double price = p.getTotal_amount();
                            if (Double.isNaN(price) || price <= 0) {
                                price = 0; // hoặc lấy giá seat_type từ bảng seat_types
                            }


                            seatSales.put(seat, seatSales.getOrDefault(seat, 0) + qty);
                            seatPrice.put(seat, price);

                            totalRevenue += qty * price;
                        }

                        tvTotalRevenue.setText(
                                String.format(Locale.getDefault(),
                                        "Total Revenue: ₫%,.0f", totalRevenue)
                        );

                        showPieChart(seatSales);
                        showInventory(seatSales, seatPrice);
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<List<Participant>>> call, Throwable t) { }
                });
    }

    private void showPieChart(Map<String, Integer> ticketMap) {

        ArrayList<PieEntry> entries = new ArrayList<>();
        for (String key : ticketMap.keySet()) {
            entries.add(new PieEntry(ticketMap.get(key), key));
        }
        if (ticketMap == null || ticketMap.isEmpty()) {
            pieChart.clear();
            pieChart.setNoDataText("No chart data available.");
            return;
        }

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setSliceSpace(2f);

        ArrayList<Integer> colors = new ArrayList<>();
        colors.add(Color.parseColor("#4CAF50"));
        colors.add(Color.parseColor("#2196F3"));
        colors.add(Color.parseColor("#FFC107"));
        colors.add(Color.parseColor("#FF5722"));

        dataSet.setColors(colors);

        PieData data = new PieData(dataSet);
        data.setValueTextSize(12f);

        pieChart.setData(data);
        pieChart.setUsePercentValues(true);
        pieChart.setDrawHoleEnabled(false);
        pieChart.getDescription().setEnabled(false);
        pieChart.invalidate();
    }

    private void showInventory(Map<String, Integer> map, Map<String, Double> priceMap) {

        List<String> rows = new ArrayList<>();
        rows.add("TYPE | SOLD | PRICE");

        for (String key : map.keySet()) {
            rows.add(String.format(Locale.getDefault(),
                    "%s | %d | ₫%,.0f",
                    key, map.get(key), priceMap.get(key)));
        }

        listViewTicketInventory.setAdapter(
                new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, rows)
        );
    }
}

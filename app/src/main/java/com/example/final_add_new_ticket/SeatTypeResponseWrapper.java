package com.example.final_add_new_ticket;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class SeatTypeResponseWrapper {

    @SerializedName("data")
    private List<SeatType> data;

    @SerializedName("totalAvailableSeats")
    private int totalAvailableSeats;

    @SerializedName("totalValue")
    private long totalValue;

    public List<SeatType> getData() {
        return data;
    }

    public int getTotalAvailableSeats() {
        return totalAvailableSeats;
    }

    public long getTotalValue() {
        return totalValue;
    }
}

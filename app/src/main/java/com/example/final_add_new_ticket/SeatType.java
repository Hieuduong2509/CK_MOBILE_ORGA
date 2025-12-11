package com.example.final_add_new_ticket;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class SeatType implements Serializable {

    @SerializedName("seatTypeId")
    private String seatTypeId;

    @SerializedName("eventId")
    private String eventId;

    @SerializedName("seatName")
    private String seatName;

    @SerializedName("availableSeats")
    private int availableSeats;

    @SerializedName("price")
    private double price;

    public SeatType() {}

    public SeatType(String seatName, int availableSeats, double price) {
        this.seatName = seatName;
        this.availableSeats = availableSeats;
        this.price = price;
    }

    public String getSeatTypeId() { return seatTypeId; }
    public void setSeatTypeId(String seatTypeId) { this.seatTypeId = seatTypeId; }

    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }

    public String getSeatName() { return seatName; }
    public void setSeatName(String seatName) { this.seatName = seatName; }

    public int getAvailableSeats() { return availableSeats; }
    public void setAvailableSeats(int availableSeats) { this.availableSeats = availableSeats; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
}

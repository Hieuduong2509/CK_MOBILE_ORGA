package com.example.final_add_new_ticket;
import android.util.Log;

import java.io.Serializable;
public class Ticket implements Serializable {
    private String seatTypeId;
    private String seatName;

    private int availableSeats;
    private String type;
    private int quantity;
    private double price;
    public Ticket() {
        Log.d("DEBUG_TICKET_MODEL", "Ticket model created");}
    public Ticket(String type, int quantity, double price) {
        this.type = type;
        this.quantity = quantity;
        this.price = price;
    }

    public String getSeatName(){return  seatName;}
    public  String getSeatTypeId(){return  seatTypeId;}
    public  int getAvailableSeats(){ return  availableSeats;}
    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public  void setSeatName(String seatName) {this.seatName= seatName;}
    public  void setAvailableSeats(int availableSeats){this.availableSeats = availableSeats ;}

    public void setSeatTypeId(String seatTypeId) {
        Log.d("DEBUG_TICKET_MODEL", "seatTypeId = " + seatTypeId);
        this.seatTypeId = seatTypeId;
    }

}
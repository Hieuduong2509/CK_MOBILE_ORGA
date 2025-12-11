package com.example.final_add_new_ticket;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.ArrayList;

public class Event implements Serializable {


    @SerializedName("event_id")
    private String id;

    @SerializedName("title")
    private String name;

    @SerializedName("description")
    private String description;

    @SerializedName("place")
    private String place;

    @SerializedName("date")
    private String date;

    @SerializedName("time")
    private String time;

    @SerializedName("price")
    private String price;

    @SerializedName("status")
    private String status;

    @SerializedName("PosterBase64")
    private String posterBase64;

    public String getPosterBase64() {
        return posterBase64;
    }

    public void setPosterBase64(String posterBase64) {
        this.posterBase64 = posterBase64;
    }
    private String imageRes;
    private int totalTickets;
    private int ticketsSold;

    private ArrayList<Ticket> ticketList;
    private ArrayList<User> guestList;

    private int totalSeats = 0;
    public int getTotalSeats() { return totalSeats; }
    public void setTotalSeats(int totalSeats) { this.totalSeats = totalSeats; }
    public Event() {
        this.ticketList = new ArrayList<>();
        this.guestList = new ArrayList<>();
    }
    private String organizerId;

    public void setOrganizerId(String organizerId) {
        this.organizerId = organizerId;
    }
    public Event(String name, String date, String time, String place,
                 String imageRes, int totalTickets, int ticketsSold) {

        this.name = name;
        this.date = date;
        this.time = time;
        this.place = place;

        this.imageRes = imageRes;
        this.totalTickets = totalTickets;
        this.ticketsSold = ticketsSold;

        this.ticketList = new ArrayList<>();
        this.guestList = new ArrayList<>();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getPlace() { return place; }
    public void setPlace(String place) { this.place = place; }
    public void setplace(String place) { this.place = place; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }

    public String getPrice() { return price; }
    public void setPrice(String price) { this.price = price; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }


    public String getImageRes() { return imageRes; }
    public void setImageRes(String imageRes) { this.imageRes = imageRes; }

    public int getTotalTickets() { return totalTickets; }
    public void setTotalTickets(int totalTickets) { this.totalTickets = totalTickets; }

    public int getTicketsSold() { return ticketsSold; }
    public void setTicketsSold(int ticketsSold) { this.ticketsSold = ticketsSold; }
    public ArrayList<Ticket> getTicketList() { return ticketList; }
    public void setTicketList(ArrayList<Ticket> ticketList) { this.ticketList = ticketList; }

    public void addTicket(String type, int qty, double price) {
        this.ticketList.add(new Ticket(type, qty, price));
    }
    public ArrayList<User> getGuestList() { return guestList; }
    public void setGuestList(ArrayList<User> guestList) { this.guestList = guestList; }

    public void addGuest(User user) {
        this.guestList.add(user);
    }
}

package com.example.final_add_new_ticket;

// Participant.java
public class Participant {
    private String user_id;
    private String full_name;
    private String phone;
    private String order_id;
    private String seat_type_id;
    private String seat_name;
    private int quantity;
    private double price;
    private String order_created_at;
    private double total_amount;

    // getters & setters
    public String getUser_id() { return user_id; }
    public void setUser_id(String user_id) { this.user_id = user_id; }

    public String getFull_name() { return full_name; }
    public void setFull_name(String full_name) { this.full_name = full_name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getOrder_id() { return order_id; }
    public void setOrder_id(String order_id) { this.order_id = order_id; }

    public String getSeat_type_id() { return seat_type_id; }
    public void setSeat_type_id(String seat_type_id) { this.seat_type_id = seat_type_id; }

    public String getSeat_name() { return seat_name; }
    public void setSeat_name(String seat_name) { this.seat_name = seat_name; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getOrder_created_at() { return order_created_at; }
    public void setOrder_created_at(String order_created_at) { this.order_created_at = order_created_at; }

    public double getTotal_amount() { return total_amount; }
    public void setTotal_amount(double total_amount) { this.total_amount = total_amount; }
}

package com.example.final_add_new_ticket;

import com.google.gson.annotations.SerializedName;

public class UserRequest {

    @SerializedName("full_name")
    private String fullName;

    private String email;
    private String role;

    public UserRequest(String fullName, String email, String role) {
        this.fullName = fullName;
        this.email = email;
        this.role = role;
    }
}

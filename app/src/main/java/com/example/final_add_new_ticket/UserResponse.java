package com.example.final_add_new_ticket;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class UserResponse {
    @SerializedName("success")
    private boolean success;

    @SerializedName("message")
    private String message;

    @SerializedName("data")
    private List<User> users;

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public List<User> getUsers() { return users; }
}

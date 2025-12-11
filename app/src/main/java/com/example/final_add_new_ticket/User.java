package com.example.final_add_new_ticket;

import com.google.gson.annotations.SerializedName;

public class User {

    @SerializedName("userId")
    private String id;

    @SerializedName("full_name")
    private String full_name;

    @SerializedName("email")
    private String email;

    @SerializedName("role")
    private String role;

    @SerializedName("phone")
    private String phone;

    @SerializedName("follow")
    private int follow;

    @SerializedName("verified")
    private boolean verified;

    @SerializedName("image")
    private String image;

    @SerializedName("createdAt")
    private String createdAt;

    @SerializedName("updatedAt")
    private String updatedAt;
    @SerializedName("password")
    private String password;

    public User() {}

    public User(String full_name, String email, String role, String phone) {
        this.full_name = full_name;
        this.email = email;
        this.role = role;
        this.phone = phone;
    }

    // ===== Getter =====
    public String getId() { return id; }
    public String getFull_name() { return full_name; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
    public String getPhone() { return phone; }
    public int getFollow() { return follow; }
    public boolean isVerified() { return verified; }
    public String getImage() { return image; }
    public String getCreatedAt() { return createdAt; }
    public String getUpdatedAt() { return updatedAt; }

    public String getPassword() { return password; }

    public void setFull_name(String full_name) { this.full_name = full_name; }   // ✔ FIXED
    public void setEmail(String email) { this.email = email; }
    public void setRole(String role) { this.role = role; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setImage(String image) { this.image = image; }

    public void setPassword(String password) { this.password = password; }
}

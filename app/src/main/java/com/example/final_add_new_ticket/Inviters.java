package com.example.final_add_new_ticket;

import com.google.gson.annotations.SerializedName;

public class Inviters {

    @SerializedName("inviterId")
    private String inviterId;

    @SerializedName("fullName")
    private String fullName;

    @SerializedName("email")
    private String email;

    @SerializedName("roleId")
    private String roleId;

    @SerializedName("follower")
    private int follower;

    @SerializedName("image")
    private String image;

    public Inviters() {}

    public String getInviterId() { return inviterId; }
    public void setInviterId(String inviterId) { this.inviterId = inviterId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getRoleId() { return roleId; }
    public void setRoleId(String roleId) { this.roleId = roleId; }

    public int getFollower() { return follower; }
    public void setFollower(int follower) { this.follower = follower; }

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }
}

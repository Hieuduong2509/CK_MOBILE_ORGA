package com.example.final_add_new_ticket;

import com.google.gson.annotations.SerializedName;

public class Role {
    @SerializedName("roleId")
    private String roleId;
    @SerializedName("roleName")
    private String roleName;

    public String getRoleId() { return roleId; }
    public String getRoleName() { return roleName; }
}

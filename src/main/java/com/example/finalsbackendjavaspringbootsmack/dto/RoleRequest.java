package com.example.finalsbackendjavaspringbootsmack.dto;

import com.example.finalsbackendjavaspringbootsmack.entity.Role;

// The JSON body of PUT /api/rooms/{roomId}/members/{userId}
public class RoleRequest {

    private Role role;

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}

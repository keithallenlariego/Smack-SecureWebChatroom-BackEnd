package com.example.finalsbackendjavaspringbootsmack.dto;

import com.example.finalsbackendjavaspringbootsmack.entity.Visibility;


public class RoomRequest {

    private String name;
    private String description;
    private Visibility visibility;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Visibility getVisibility() {
        return visibility;
    }

    public void setVisibility(Visibility visibility) {
        this.visibility = visibility;
    }
}

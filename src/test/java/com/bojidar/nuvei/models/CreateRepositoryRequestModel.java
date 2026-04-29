package com.bojidar.nuvei.models;

public class CreateRepositoryRequestModel {

    private String name;
    private String description;
    private boolean isPrivate;

    public CreateRepositoryRequestModel(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public boolean isPrivate() {
        return isPrivate;
    }

    public void setPrivate(boolean isPrivate) {
        this.isPrivate = isPrivate;
    }
}

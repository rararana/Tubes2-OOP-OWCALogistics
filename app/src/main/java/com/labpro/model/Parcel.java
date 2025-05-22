package com.labpro.model;

import java.util.Map;

public class Parcel {
    private String idp;
    private Map<String, Double> dimension; // Length, Width, Height in cm
    private String type;

    // Constructor
    public Parcel(String idp, Map<String, Double> dimension, String type) {
        this.idp = idp;
        this.dimension = dimension;
        this.type = type;
    }

    // Getter for idp (no setter)
    public String getIdp() {
        return idp;
    }

    // Getter and Setter for dimension
    public Map<String, Double> getDimension() {
        return dimension;
    }

    public void setDimension(Map<String, Double> dimension) {
        this.dimension = dimension;
    }

    // Getter and Setter for type
    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}
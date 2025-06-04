package com.labpro.model;

import com.labpro.base.Identifiable;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.labpro.enums.ParcelStatus;

import java.util.HashMap;
import java.util.Map;

public class Parcel implements Identifiable<Integer> {
    private Integer id;
    private Map<String, Double> dimension; // Length, Width, Height in cm
    private double weight; // in grams
    private String type;
    private ParcelStatus status;

    public Parcel(){}

    // constructor for system (new parcel)
    public Parcel(double length, double width, double height,  double weight, String type) {
        this.weight = weight;
        this.type = type;
        this.status = ParcelStatus.Unregistered;
        this.dimension = new HashMap<>();
        dimension.put("length",length);
        dimension.put("width", width);
        dimension.put("height", height);
    }

    public void setID(Integer newID){ this.id = newID; }
    public Integer getID() {
        return id;
    }

    public void setStatus(ParcelStatus newStatus) { this.status = newStatus; }
    public ParcelStatus getStatus() { return this.status; }

    public Map<String, Double> getDimension() {
        return dimension;
    }
    public void setDimension(Map<String, Double> dimension) {
        this.dimension = dimension;
    }

    public void setLength(double newL) { dimension.put("length", newL);}
    public void setWidth(double newW) { dimension.put("width", newW);}
    public void setHeight(double newH) { dimension.put("height", newH);}
    @JsonIgnore
    public double getLength() { return dimension.get("length");}
    @JsonIgnore
    public double getWidth() { return dimension.get("width");}
    @JsonIgnore
    public double getHeight() { return dimension.get("height");}

    public double getWeight() {
        return weight;
    }
    public void setWeight(double weight) {
        this.weight = weight;
    }

    public String getType() {
        return type;
    }
    public void setType(String type) {
        this.type = type;
    }

    public String toString(){
        return id + ", " + getLength() + "-" + getWeight() + "-" + getHeight() + " cm, " + weight + " gr, " + type + ", " + status;
    }
}

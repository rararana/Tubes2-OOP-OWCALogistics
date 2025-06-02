package com.labpro.model;

import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.labpro.base.Identifiable;

public class Parcel implements Identifiable<Integer> {
    private Integer id;
    private Map<String, Double> dimension; // Length, Width, Height in cm
    private double weight; // in grams
    private String type;

    public Parcel(){}

    // constructor for system (new parcel)
    public Parcel(double length, double width, double height,  double weight, String type) {
        this.weight = weight;
        this.type = type;
        this.dimension = new HashMap<>();
        dimension.put("length",length);
        dimension.put("width", width);
        dimension.put("height", height);
    }

    public void setID(Integer newID){ this.id = newID; }
    public Integer getID() {
        return id;
    }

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
    public double getLength() {
        return dimension != null ? dimension.getOrDefault("length", 0.0) : 0.0;
    }

    @JsonIgnore
    public double getWidth() {
        return dimension != null ? dimension.getOrDefault("width", 0.0) : 0.0;
    }

    @JsonIgnore
    public double getHeight() {
        return dimension != null ? dimension.getOrDefault("height", 0.0) : 0.0;
    }

    public double getWeight() {
        return dimension.getOrDefault("weight", 0.0);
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
        return id + ", " + getLength() + "-" + getWeight() + "-" + getHeight() + " cm, " + weight + " gr, " + type;
    }
}

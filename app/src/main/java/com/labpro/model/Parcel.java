package com.labpro.model;

import com.labpro.base.Identifiable;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class Parcel implements Identifiable<Integer> {
    private static int historyParcelCounter = 0;
    private Integer idp;
    private Map<String, Double> dimension; // Length, Width, Height in cm
    private double weight; // in grams
    private String type;

    public Parcel(){}

    // constructor for system (new parcel)
    public Parcel(double length, double width, double height,  double weight, String type) {
        historyParcelCounter++;
        this.idp = historyParcelCounter;
        this.weight = weight;
        this.type = type;
        this.dimension = new HashMap<>();
        dimension.put("length",length);
        dimension.put("width", width);
        dimension.put("height", height);
    }

    // constructor for file
    public Parcel(int idp, Map<String, Double> dimension,  double weight, String type) {
        this.idp = idp;
        this.dimension = new HashMap<>(dimension);
        this.weight = weight;
        this.type = type;
    }

    // Getter for idp (no setter)
    public Integer getID() {
        return idp;
    }

    // Getter and Setter for dimension
    public Map<String, Double> getDimension() {
        return dimension;
    }

    public void setDimension(Map<String, Double> dimension) {
        this.dimension = dimension;
    }

    public void setLength(double newL) { dimension.put("length", newL);}
    public void setWidth(double newW) { dimension.put("width", newW);}
    public void setHeight(double newH) { dimension.put("height", newH);}
    public double getLength() { return dimension.get("length");}
    public double getWidth() { return dimension.get("width");}
    public double getHeight() { return dimension.get("height");}

    // Getter and Setter for weight
    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

    // Getter and Setter for type
    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public int getHistoryParcelCounter() { return historyParcelCounter;}
    public void setHistoryParcelCounter(int num) {
        historyParcelCounter = num;
    }
}

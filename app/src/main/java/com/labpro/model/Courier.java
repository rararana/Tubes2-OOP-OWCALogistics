package com.labpro.model;

public class Courier {
    private int idc;
    private String courierName;
    private String gender;
    private String photo;
    private String birthDate; // Format: yyyy-MM-dd HH:mm
    private static int historyCountCourier = 10;

    // Constructor
    public Courier(int idc, String courierName, String gender, String photo, String birthDate) {
        this.idc = idc;
        this.courierName = courierName;
        this.gender = gender;
        this.photo = photo;
        this.birthDate = birthDate;
        historyCountCourier++;
    }

    // Getter for idc (no setter)
    public int getIdc() {
        return idc;
    }

    // Getter and Setter for courierName
    public String getCourierName() {
        return courierName;
    }

    public void setCourierName(String courierName) {
        this.courierName = courierName;
    }

    // Getter and Setter for gender
    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    // Getter and Setter for photo
    public String getPhoto() {
        return photo;
    }

    public void setPhoto(String photo) {
        this.photo = photo;
    }

    // Getter and Setter for birthDate
    public String getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(String birthDate) {
        this.birthDate = birthDate;
    }

    // Getter for historyCountCourier
    public int getHistoryCountCourier() {
        return historyCountCourier;
    }
}

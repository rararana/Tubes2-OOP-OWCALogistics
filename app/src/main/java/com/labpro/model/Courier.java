package com.labpro.model;

import com.labpro.base.Identifiable;
import com.labpro.enums.Gender;

import java.time.LocalDate;

public class Courier implements Identifiable<Integer> {
    private Integer idc;
    private String courierName;
    private Gender gender;
    private String photo;
    private LocalDate birthDate; // Format: yyyy-MM-dd
    private static int historyCountCourier = 0;

    public Courier() {}

    // constructor for system (new courier)
    public Courier(String courierName, Gender gender, String photo, LocalDate birthDate) {
        historyCountCourier++;
        this.idc = historyCountCourier;
        this.courierName = courierName;
        this.gender = gender;
        this.photo = photo;
        this.birthDate = birthDate;
        
    }

    // constructor for file
    public Courier(int idc, String courierName, Gender gender, String photo, LocalDate birthDate) {
        this.idc = idc;
        this.courierName = courierName;
        this.gender = gender;
        this.photo = photo;
        this.birthDate = birthDate;
        historyCountCourier++;
    }

    // Getter for idc (no setter)
    public Integer getID() {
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
    public Gender getGender() {
        return gender;
    }

    public void setGender(Gender gender) {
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
    public LocalDate getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    // Getter for historyCountCourier
    public int getHistoryCountCourier() {
        return historyCountCourier;
    }
    
    public void setHistoryCountCourier(int num) {
        historyCountCourier = num;
    }
}

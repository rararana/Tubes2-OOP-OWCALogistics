package com.labpro.model;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.labpro.base.Identifiable;
import com.labpro.enums.Gender;

public class Courier implements Identifiable<Integer> {
    private Integer id;
    private String courierName;
    private Gender gender;
    private String photo;
    private boolean deleted = false; // for soft delete

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    @JacksonXmlProperty(localName = "birthDate")
    private LocalDate birthDate; // Format: yyyy-MM-dd

    public Courier() {}

    // constructor for system (new courier)
    public Courier(String courierName, Gender gender, String photo, LocalDate birthDate) {
        this.courierName = courierName;
        this.gender = gender;
        this.photo = photo;
        this.birthDate = birthDate;
        
    }

    public Courier(Courier other) {
        this.courierName = other.courierName;
        this.gender = other.gender;
        this.photo = other.photo;
        this.birthDate = other.birthDate;
    }

    @Override
    public void setID(Integer newID){ this.id = newID;}

    @Override
    public Integer getID() { return id; }

    public String getCourierName() {
        return courierName;
    }

    public void setCourierName(String courierName) {
        this.courierName = courierName;
    }

    public Gender getGender() {
        return gender;
    }
    public void setGender(Gender gender) {
        this.gender = gender;
    }

    public String getPhoto() {
        return photo;
    }
    public void setPhoto(String photo) {
        this.photo = photo;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }
    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    public boolean getDeleted() {
        return deleted;
    }

    public void setDeleted(boolean delete) {
        this.deleted = delete;
    }

    public String toString(){
        String genderStr = (gender != null) ? gender.toString() : "Unknown";
        String birthStr = (birthDate != null) ? birthDate.toString() : "Unknown";
        String photoStr = (photo != null) ? photo : "No photo";
        String nameStr = (courierName != null) ? courierName : "Unknown";

        return id + ", " + nameStr + ", " + genderStr + ", " + photoStr + ", " + birthStr;
    }
}

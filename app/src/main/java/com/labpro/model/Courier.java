package com.labpro.model;

import com.labpro.base.Identifiable;
import com.labpro.enums.Gender;

import java.time.LocalDate;

public class Courier implements Identifiable<Integer> {
    private Integer id;
    private String courierName;
    private Gender gender;
    private String photo;
    private LocalDate birthDate; // Format: yyyy-MM-dd

    public Courier() {}

    // constructor for system (new courier)
    public Courier(String courierName, Gender gender, String photo, LocalDate birthDate) {
        this.courierName = courierName;
        this.gender = gender;
        this.photo = photo;
        this.birthDate = birthDate;
        
    }

    public void setId(Integer newId){ this.id = newId;}
    public Integer getId() { return id; }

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

    public String toString(){
        return id + ", " + courierName + ", " + gender.toString() + ", " + photo + ", " + birthDate.toString();
    }
}

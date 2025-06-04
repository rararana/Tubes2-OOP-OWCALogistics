package com.labpro.enums;

public enum Gender {
    Man("Man"),
    Woman("Woman");
    
    private final String gender;
    Gender(String gender) {this.gender = gender;}
    public String getString() {return this.gender;}
}

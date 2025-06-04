package com.labpro.enums;

public enum Role {
    Admin("Admin"),
    Courier("Courier");

    private final String role;
    Role(String role) {this.role = role;}
    public String getString() {return this.role;}
}

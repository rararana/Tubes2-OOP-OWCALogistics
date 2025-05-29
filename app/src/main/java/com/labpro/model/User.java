package com.labpro.model;
import com.labpro.enums.Role;

public class User {
    private String username;
    private Role role;

    public User(){}

    public User(String username, Role role){
        this.username = username;
        this.role = role;
    }

    public String getUsername(){
        return username;
    }

    public Role getRole(){
        return role;
    }

    public String toString(){
        return username + " - " + role.getString();
    }
}


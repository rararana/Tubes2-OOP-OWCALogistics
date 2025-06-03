package com.labpro.model;

import com.labpro.enums.Role;

public class User {
    private Role role;
    private Courier courier;

    public User(){}

    public User(Role role, Courier courier){
        this.role = role;
        this.courier = courier;
    }
    public User(Role role){
        this.role = role;
        this.courier = null;
    }

    public Courier getCourier(){
        return courier;
    }

    public Role getRole(){
        return role;
    }

}


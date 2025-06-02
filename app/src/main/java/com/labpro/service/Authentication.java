package com.labpro.service;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

import com.labpro.enums.Role;
import com.labpro.model.Courier;
import com.labpro.model.User;
import com.labpro.repository.CourierRepository;

public class Authentication {
    public static final String adminUsername = "admin";
    private final CourierRepository courierRepo = new CourierRepository();

    public void login(String username) throws IOException {
        if (SessionManager.getInstance().isLoggedIn()){
            System.err.println("Anda sudah log in!");
            return;
        }
        List<Courier> couriers = courierRepo.getAllCouriers(); 
        List<String> courierNames = couriers.stream()
            .map(Courier::getCourierName)         
            .collect(Collectors.toList());
        if (username.equals(adminUsername)){
            User u = new User(username, Role.Admin);
            SessionManager.getInstance().setCurrentUser(u);
            System.out.println("Welcome, Admin!");
        } else if (courierNames.contains(username)) {
            User u = new User(username, Role.Courier);
            SessionManager.getInstance().setCurrentUser(u);
            System.out.println("Welcome, " + username + "!");
        } else {
            System.err.println("Username tidak ada!");
        }
    }

    public void logout(){
        if (!SessionManager.getInstance().isLoggedIn()){
            System.err.println("Anda sudah log out!");
            return;
        }
        SessionManager.getInstance().clear();
        System.out.println("Anda berhasil logout!");
    }
}

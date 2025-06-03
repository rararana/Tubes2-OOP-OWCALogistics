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
    private final CourierManager courierMgr = new CourierManager();

    public void login(String username) throws IOException {
        if (SessionManager.getInstance().isLoggedIn()){
            System.err.println("Anda sudah log in!");
            return;
        }
        List<Courier> couriers = courierRepo.getAllCouriers(); 
        List<String> courierNames = couriers.stream()
            .map(Courier::getCourierName)         
            .collect(Collectors.toList());
        System.out.println("Daftar courier yang tersedia:");
        for (String name : courierNames) {
            System.out.println("- " + name);
        }
        if (username.equals(adminUsername)){
            User u = new User(Role.Admin);
            SessionManager.getInstance().setCurrentUser(u);
            System.out.println("Welcome, Admin!");
        } else if (courierNames.contains(username)) {
            int courierId = 0;
            for(Courier courier : couriers){
                if (courier.getCourierName().equals(username)){
                    courierId = courier.getID();
                }
            }
            Courier currCourier = courierMgr.getCourierByID(courierId);
            User u = new User(Role.Courier, currCourier);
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

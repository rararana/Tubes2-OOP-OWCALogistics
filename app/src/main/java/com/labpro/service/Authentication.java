package com.labpro.service;
import java.util.List;
import java.util.stream.Collectors;

import com.labpro.enums.Role;
import com.labpro.model.Courier;
import com.labpro.model.User;
import com.labpro.repository.CourierRepository;
import com.labpro.service.Notification;

public class Authentication {
    public static final String adminUsername = "admin";
    private CourierRepository courierRepo = RepositoryManager.getInstance().getCourierRepository();
    private CourierManager courierMgr = new CourierManager();

    public void login(String username) {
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

        // case insensitive
        if (username.equalsIgnoreCase(adminUsername)){
            User u = new User(Role.Admin);
            SessionManager.getInstance().setCurrentUser(u);
            System.out.println("Welcome, Admin!");
        } else {
            Courier matchedCourier = couriers.stream()
                    .filter(courier -> courier.getCourierName().equalsIgnoreCase(username))
                    .findFirst()
                    .orElse(null);

            if (matchedCourier != null) {
                Courier currCourier = courierMgr.getCourierByID(matchedCourier.getID());
                User u = new User(Role.Courier, currCourier);
                SessionManager.getInstance().setCurrentUser(u);
                System.out.println("Welcome, " + matchedCourier.getCourierName() + "!");
            } else {
                System.err.println("Username tidak ada!");
            }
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

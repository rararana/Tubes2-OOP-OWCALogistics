package com.labpro.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.labpro.enums.Role;
import com.labpro.model.Courier;
import com.labpro.model.User;
import com.labpro.repository.CourierRepository;
import com.labpro.service.SessionManager;

public class CourierDashboard implements Dashboard{
    private final CourierRepository courierRepo = new CourierRepository();
    private final int couriersPerPage = 8;

    @Override
    public User getCurrentUser(){
        return SessionManager.getInstance().getCurrentUser();
    }

    public String getCurrentUserName(){
        return getCurrentUser().getUsername();
    }

    public Role getCurrentUserRole(){
        return getCurrentUser().getRole();
    }

    public List<Courier> getPage(int pageNum) throws IOException {
        List<Courier> couriers = courierRepo.getAllCouriers();
        int startIndex = (pageNum - 1) * couriersPerPage;

        if (startIndex >= couriers.size() || pageNum <= 0) {
            return new ArrayList<>();
        }

        int endIndex = Math.min(startIndex + couriersPerPage, couriers.size());
        return couriers.subList(startIndex, endIndex);
    }

    
}

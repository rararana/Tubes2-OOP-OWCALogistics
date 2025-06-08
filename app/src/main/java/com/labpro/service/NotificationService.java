package com.labpro.service;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import com.labpro.enums.Role;
import com.labpro.model.Courier;
import com.labpro.model.Shipment;
import com.labpro.model.User;


public class NotificationService {
    private final SessionManager sessionManager;
    private final ShipmentManager shipmentManager;
    private final ScheduledExecutorService scheduler;
    private LocalDateTime lastNotificationCheckTime;
    private final Consumer<List<Shipment>> newAssignmentConsumer;

    private static final int NOTIFICATION_CHECK_INTERVAL_SECONDS = 5;

    public NotificationService(SessionManager sessionManager, ShipmentManager shipmentManager, Consumer<List<Shipment>> newAssignmentConsumer) {
        System.out.println("NotificationService: Constructor called.");
        this.sessionManager = sessionManager;
        this.shipmentManager = shipmentManager;
        this.scheduler = Executors.newSingleThreadScheduledExecutor();
        this.newAssignmentConsumer = newAssignmentConsumer;
        this.lastNotificationCheckTime = sessionManager.getLastLoginTime() != null ?
                                         sessionManager.getLastLoginTime() :
                                         LocalDateTime.MIN;
        System.out.println("NotificationService: Initial lastNotificationCheckTime = " + this.lastNotificationCheckTime);
    }

    public void startNotificationService() {
        System.out.println("NotificationService: Starting scheduler. Interval: " + NOTIFICATION_CHECK_INTERVAL_SECONDS + " seconds.");
        scheduler.scheduleAtFixedRate(this::checkForNewAssignments,
                                      0,
                                      NOTIFICATION_CHECK_INTERVAL_SECONDS,
                                      TimeUnit.SECONDS);
    }

    public void stopNotificationService() {
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdown();
            try {
                if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                    scheduler.shutdownNow();
                }
            } catch (InterruptedException e) {
                scheduler.shutdownNow();
                Thread.currentThread().interrupt();
            }
            System.out.println("NotificationService: Scheduler stopped.");
        }
    }

    protected void checkForNewAssignments() {
        System.out.println("\nNotificationService: Checking for new assignments at " + LocalDateTime.now());
        User currentUser = sessionManager.getCurrentUser();

        if (currentUser != null && currentUser.getRole() == Role.Courier && currentUser.getCourier() != null) {
            Courier loggedInCourier = currentUser.getCourier();
            System.out.println("NotificationService: Courier logged in: " + loggedInCourier.getCourierName() + " (ID: " + loggedInCourier.getID() + ")");
            System.out.println("NotificationService: Current lastNotificationCheckTime: " + lastNotificationCheckTime);

            LocalDateTime currentCheckTime = LocalDateTime.now();

            List<Shipment> allShipments;
            try {
                allShipments = shipmentManager.getAllShipments();
                System.out.println("NotificationService: Found " + allShipments.size() + " total shipments.");
            } catch (IOException e) {
                System.err.println("NotificationService: Error fetching shipments for notification: " + e.getMessage());
                return;
            }

            List<Shipment> newAssignments = allShipments.stream()
                .filter(shipment -> {
                    boolean isAssignedToCourier = shipment.getIdc() == loggedInCourier.getID();
                    boolean hasAssignmentDate = shipment.getAssignmentDate() != null;
                    boolean isNew = hasAssignmentDate && shipment.getAssignmentDate().isAfter(lastNotificationCheckTime);

                    if (isAssignedToCourier && hasAssignmentDate) {
                        System.out.println("NotificationService: Checking shipment #" + shipment.getID() + 
                                           " (Assigned: " + shipment.getIdc() + ", Date: " + shipment.getAssignmentDate() + ") " +
                                           "isAfter(" + lastNotificationCheckTime + ")? " + isNew);
                    } else if (isAssignedToCourier && !hasAssignmentDate) {
                        System.out.println("NotificationService: Warning - Shipment #" + shipment.getID() + " assigned to courier " + shipment.getIdc() + " but has no assignment date.");
                    }
                    return isAssignedToCourier && isNew;
                })
                .collect(Collectors.toList());

            if (!newAssignments.isEmpty()) {
                System.out.println("\n--- NOTIFIKASI TUGAS BARU UNTUK " + loggedInCourier.getCourierName().toUpperCase() + " (" + newAssignments.size() + " new assignments) ---");
                for (Shipment shipment : newAssignments) {
                    System.out.println("- Pengiriman #" + shipment.getID() + " ke " + shipment.getDestination() + " di-assign pada " + shipment.getAssignmentDate().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")));
                }
                System.out.println("------------------------------------------");
                
                if (newAssignmentConsumer != null) {
                    System.out.println("NotificationService: Calling newAssignmentConsumer.accept() for " + newAssignments.size() + " new assignments.");
                    newAssignmentConsumer.accept(newAssignments);
                } else {
                    System.out.println("NotificationService: newAssignmentConsumer is NULL. UI will not be updated.");
                }
            } else {
                System.out.println("NotificationService: No new assignments found for " + loggedInCourier.getCourierName());
            }
            lastNotificationCheckTime = currentCheckTime;
            System.out.println("NotificationService: Updated lastNotificationCheckTime to: " + lastNotificationCheckTime);
        } else {
            System.out.println("NotificationService: No courier logged in or current user is not a courier.");
            if (sessionManager.getLastLoginTime() != null) {
                this.lastNotificationCheckTime = sessionManager.getLastLoginTime();
                System.out.println("NotificationService: lastNotificationCheckTime reset to last login time: " + lastNotificationCheckTime);
            }
        }
    }
}

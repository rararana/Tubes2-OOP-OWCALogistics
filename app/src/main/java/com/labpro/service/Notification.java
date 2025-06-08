package com.labpro.service;

import com.labpro.model.Courier;
import com.labpro.model.Shipment;
import com.labpro.repository.ShipmentRepository;
import javafx.application.Platform;
import javafx.concurrent.Task;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

public class Notification {
    private static final Notification INSTANCE = new Notification();
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
    private final ShipmentRepository shipmentRepo;
    private LocalDateTime lastLoginTime;
    private Integer currentCourierId;
    private Consumer<List<Shipment>> notificationCallback;
    private boolean isRunning = false;

    private Notification() {
        this.shipmentRepo = RepositoryManager.getInstance().getShipmentRepository();
    }

    public static Notification getInstance() {
        return INSTANCE;
    }

    /**
     * Static wrapper - Start notification service for a courier
     * @param courier The courier to monitor
     * @param loginTime The time when courier logged in
     * @param callback Function to call when new shipments are found
     */
    public static void startNotification(Courier courier, LocalDateTime loginTime,
                                         Consumer<List<Shipment>> callback) {
        getInstance().startNotificationInstance(courier, loginTime, callback);
    }

    /**
     * Static wrapper - Manually check for new shipments now
     */
    public static void checkNow() {
        getInstance().checkForNewShipments();
    }

    /**
     * Static wrapper - Stop the notification service
     */
    public static void stopNotificationStatic() {
        getInstance().stopNotification();
    }

    /**
     * Instance method - Start notification service for a courier
     * @param courier The courier to monitor
     * @param loginTime The time when courier logged in
     * @param callback Function to call when new shipments are found
     */
    public void startNotificationInstance(Courier courier, LocalDateTime loginTime,
                                          Consumer<List<Shipment>> callback) {
        if (courier == null) return;

        this.currentCourierId = courier.getID();
        this.lastLoginTime = loginTime;
        this.notificationCallback = callback;

        if (!isRunning) {
            isRunning = true;
            // Check for notifications every 30 seconds
            scheduler.scheduleAtFixedRate(this::checkForNewShipments, 0, 30, TimeUnit.SECONDS);
            System.out.println("Notification service started for courier: " + courier.getCourierName());
        }
    }

    /**
     * Stop the notification service
     */
    public void stopNotification() {
        if (isRunning) {
            isRunning = false;
            scheduler.shutdown();
            System.out.println("Notification service stopped");
        }
    }

    /**
     * Check for new shipments assigned to the current courier since last login
     */
    private void checkForNewShipments() {
        if (currentCourierId == null || lastLoginTime == null) return;

        Task<List<Shipment>> task = new Task<List<Shipment>>() {
            @Override
            protected List<Shipment> call() throws Exception {
                return findNewShipmentsForCourier(currentCourierId, lastLoginTime);
            }

            @Override
            protected void succeeded() {
                List<Shipment> newShipments = getValue();
                if (newShipments != null && !newShipments.isEmpty() && notificationCallback != null) {
                    Platform.runLater(() -> {
                        notificationCallback.accept(newShipments);
                        // Update last check time to avoid showing same notifications
                        lastLoginTime = LocalDateTime.now();
                    });
                }
            }

            @Override
            protected void failed() {
                System.err.println("Error checking for new shipments: " + getException().getMessage());
            }
        };

        // Run in background thread
        Thread backgroundThread = new Thread(task);
        backgroundThread.setDaemon(true);
        backgroundThread.start();
    }

    /**
     * Find new shipments assigned to courier since last login
     */
    private List<Shipment> findNewShipmentsForCourier(Integer courierId, LocalDateTime since) {
        List<Shipment> newShipments = new ArrayList<>();

        try {
            List<Shipment> allShipments = shipmentRepo.findAll();

            for (Shipment shipment : allShipments) {
                // Check if shipment is assigned to this courier
                // Use == for primitive int comparison
                if (shipment.getIdc() == courierId.intValue()) {
                    // Check if shipment was created or updated after last login
                    if (shipment.getCreateDate() != null && shipment.getCreateDate().isAfter(since)) {
                        newShipments.add(shipment);
                    } else if (shipment.getUpdateDate() != null && shipment.getUpdateDate().isAfter(since)) {
                        // Also check if courier was recently assigned (update date after login)
                        newShipments.add(shipment);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading shipments for notification check: " + e.getMessage());
        }

        return newShipments;
    }


    /**
     * Update login time (call this when courier logs in)
     */
    public void updateLoginTime(LocalDateTime loginTime) {
        this.lastLoginTime = loginTime;
    }

    /**
     * Check if service is currently running
     */
    public boolean isRunning() {
        return isRunning;
    }

    /**
     * Get current courier ID being monitored
     */
    public Integer getCurrentCourierId() {
        return currentCourierId;
    }
}
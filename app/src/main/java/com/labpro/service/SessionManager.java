package com.labpro.service;

import java.time.LocalDateTime;

import com.labpro.model.User;

public class SessionManager {
    private static final SessionManager INSTANCE = new SessionManager();
    
    private User currentUser;
    private LocalDateTime lastLoginTime;

    private SessionManager() {
        this.currentUser = null;
        this.lastLoginTime = null;
    }

    public static SessionManager getInstance() {
        return INSTANCE;
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
        if (user != null) {
            this.lastLoginTime = LocalDateTime.now(); 
        } else {
            this.lastLoginTime = null;
        }
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public LocalDateTime getLastLoginTime() {
        return lastLoginTime;
    }

    public void clear() {
        this.currentUser = null;
        this.lastLoginTime = null;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }
}

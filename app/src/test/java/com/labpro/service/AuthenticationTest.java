package com.labpro.service;

import com.labpro.model.Courier;
import com.labpro.model.User;
import com.labpro.enums.Role;
import com.labpro.enums.Gender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

public class AuthenticationTest {

    private Authentication auth;

    @BeforeEach
    void setUp() {
        auth = new Authentication();
        // Clear any existing session
        SessionManager.getInstance().clear();
    }

    @Test
    void testSessionManagerSingleton() {
        SessionManager instance1 = SessionManager.getInstance();
        SessionManager instance2 = SessionManager.getInstance();

        assertSame(instance1, instance2);
    }

    @Test
    void testInitialSessionState() {
        assertFalse(SessionManager.getInstance().isLoggedIn());
        assertNull(SessionManager.getInstance().getCurrentUser());
    }

    @Test
    void testSetAndGetCurrentUser() {
        assertFalse(SessionManager.getInstance().isLoggedIn());

        Courier courier = new Courier("Test Courier", Gender.Man, "photo.jpg", LocalDate.of(1990, 1, 1));
        User user = new User(Role.Courier, courier);

        SessionManager.getInstance().setCurrentUser(user);

        assertTrue(SessionManager.getInstance().isLoggedIn());
        assertEquals(user, SessionManager.getInstance().getCurrentUser());
        assertEquals(Role.Courier, SessionManager.getInstance().getCurrentUser().getRole());
        assertNotNull(SessionManager.getInstance().getCurrentUser().getCourier());
    }

    @Test
    void testAdminUser() {
        User adminUser = new User(Role.Admin);

        SessionManager.getInstance().setCurrentUser(adminUser);

        assertTrue(SessionManager.getInstance().isLoggedIn());
        assertEquals(Role.Admin, SessionManager.getInstance().getCurrentUser().getRole());
        assertNull(SessionManager.getInstance().getCurrentUser().getCourier());
    }

    @Test
    void testClearSession() {
        User user = new User(Role.Admin);
        SessionManager.getInstance().setCurrentUser(user);
        assertTrue(SessionManager.getInstance().isLoggedIn());

        SessionManager.getInstance().clear();

        assertFalse(SessionManager.getInstance().isLoggedIn());
        assertNull(SessionManager.getInstance().getCurrentUser());
    }

    @Test
    void testCourierUser() {
        Courier courier = new Courier("John Doe", Gender.Man, "john.jpg", LocalDate.of(1985, 5, 15));
        courier.setID(1);
        User courierUser = new User(Role.Courier, courier);

        SessionManager.getInstance().setCurrentUser(courierUser);

        assertTrue(SessionManager.getInstance().isLoggedIn());
        assertEquals(Role.Courier, SessionManager.getInstance().getCurrentUser().getRole());
        assertNotNull(SessionManager.getInstance().getCurrentUser().getCourier());
        assertEquals("John Doe", SessionManager.getInstance().getCurrentUser().getCourier().getCourierName());
        assertEquals(Gender.Man, SessionManager.getInstance().getCurrentUser().getCourier().getGender());
        assertEquals(1, SessionManager.getInstance().getCurrentUser().getCourier().getID().intValue());
    }

    @Test
    void testMultipleUserSessions() {
        // Test switching between different users
        Courier courier1 = new Courier("First Courier", Gender.Woman, "first.jpg", LocalDate.of(1990, 1, 1));
        courier1.setID(1);
        User courierUser = new User(Role.Courier, courier1);

        // Login as courier
        SessionManager.getInstance().setCurrentUser(courierUser);
        assertTrue(SessionManager.getInstance().isLoggedIn());
        assertEquals(Role.Courier, SessionManager.getInstance().getCurrentUser().getRole());
        assertEquals("First Courier", SessionManager.getInstance().getCurrentUser().getCourier().getCourierName());

        // Switch to admin
        User adminUser = new User(Role.Admin);
        SessionManager.getInstance().setCurrentUser(adminUser);
        assertTrue(SessionManager.getInstance().isLoggedIn());
        assertEquals(Role.Admin, SessionManager.getInstance().getCurrentUser().getRole());
        assertNull(SessionManager.getInstance().getCurrentUser().getCourier());

        // Switch to different courier
        Courier courier2 = new Courier("Second Courier", Gender.Man, "second.jpg", LocalDate.of(1995, 12, 25));
        courier2.setID(2);
        User courierUser2 = new User(Role.Courier, courier2);
        SessionManager.getInstance().setCurrentUser(courierUser2);
        assertEquals("Second Courier", SessionManager.getInstance().getCurrentUser().getCourier().getCourierName());
        assertEquals(2, SessionManager.getInstance().getCurrentUser().getCourier().getID().intValue());
    }

    @Test
    void testSessionPersistence() {
        // Test that session data persists across multiple operations
        Courier courier = new Courier("Persistent User", Gender.Woman, "persistent.jpg", LocalDate.of(1988, 7, 14));
        courier.setID(100);
        User user = new User(Role.Courier, courier);

        SessionManager.getInstance().setCurrentUser(user);

        // Verify session data multiple times
        for (int i = 0; i < 5; i++) {
            assertTrue(SessionManager.getInstance().isLoggedIn());
            assertEquals(Role.Courier, SessionManager.getInstance().getCurrentUser().getRole());
            assertEquals("Persistent User", SessionManager.getInstance().getCurrentUser().getCourier().getCourierName());
            assertEquals(100, SessionManager.getInstance().getCurrentUser().getCourier().getID().intValue());
        }
    }

    @Test
    void testNullUserHandling() {
        // Test setting null user
        SessionManager.getInstance().setCurrentUser(null);

        assertFalse(SessionManager.getInstance().isLoggedIn());
        assertNull(SessionManager.getInstance().getCurrentUser());
    }

    @Test
    void testUserWithNullCourier() {
        // Test admin user (which has null courier) behavior
        User adminUser = new User(Role.Admin, null);

        SessionManager.getInstance().setCurrentUser(adminUser);

        assertTrue(SessionManager.getInstance().isLoggedIn());
        assertEquals(Role.Admin, SessionManager.getInstance().getCurrentUser().getRole());
        assertNull(SessionManager.getInstance().getCurrentUser().getCourier());
    }

    @Test
    void testCourierUserValidation() {
        // Test courier user with all properties
        Courier fullCourier = new Courier("Complete Courier", Gender.Man, "complete.jpg", LocalDate.of(1992, 3, 15));
        fullCourier.setID(42);
        fullCourier.setDeleted(false);

        User courierUser = new User(Role.Courier, fullCourier);
        SessionManager.getInstance().setCurrentUser(courierUser);

        assertTrue(SessionManager.getInstance().isLoggedIn());
        assertEquals(Role.Courier, SessionManager.getInstance().getCurrentUser().getRole());

        Courier sessionCourier = SessionManager.getInstance().getCurrentUser().getCourier();
        assertNotNull(sessionCourier);
        assertEquals("Complete Courier", sessionCourier.getCourierName());
        assertEquals(Gender.Man, sessionCourier.getGender());
        assertEquals("complete.jpg", sessionCourier.getPhoto());
        assertEquals(LocalDate.of(1992, 3, 15), sessionCourier.getBirthDate());
        assertEquals(42, sessionCourier.getID().intValue());
        assertFalse(sessionCourier.getDeleted());
    }

    @Test
    void testSessionStateAfterClear() {
        // Set up a session
        User user = new User(Role.Admin);
        SessionManager.getInstance().setCurrentUser(user);
        assertTrue(SessionManager.getInstance().isLoggedIn());

        // Clear the session
        SessionManager.getInstance().clear();

        // Verify everything is cleared
        assertFalse(SessionManager.getInstance().isLoggedIn());
        assertNull(SessionManager.getInstance().getCurrentUser());

        // Verify we can set a new session after clearing
        Courier newCourier = new Courier("New User", Gender.Woman, "new.jpg", LocalDate.of(1993, 8, 20));
        User newUser = new User(Role.Courier, newCourier);
        SessionManager.getInstance().setCurrentUser(newUser);

        assertTrue(SessionManager.getInstance().isLoggedIn());
        assertEquals("New User", SessionManager.getInstance().getCurrentUser().getCourier().getCourierName());
    }
}
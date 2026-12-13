package com.dailydose.util;

import com.dailydose.model.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SessionManagerTest {

    @AfterEach
    void tearDown() {
        SessionManager.getInstance().logout();
    }

    @Test
    void getInstanceReturnsSingleton() {
        assertSame(SessionManager.getInstance(), SessionManager.getInstance());
    }

    @Test
    void adminRoleGrantsAdminAccess() {
        SessionManager session = SessionManager.getInstance();
        session.setCurrentUser(new User(1, "admin", "secret", "Admin"));

        assertTrue(session.isAdmin());
        assertEquals("admin", session.getCurrentUser().getUsername());
    }

    @Test
    void staffRoleDoesNotGrantAdminAccess() {
        SessionManager session = SessionManager.getInstance();
        session.setCurrentUser(new User(2, "kasir1", "secret", "Staf"));

        assertFalse(session.isAdmin());
        assertNotNull(session.getCurrentUser());
    }

    @Test
    void logoutClearsSessionState() {
        SessionManager session = SessionManager.getInstance();
        session.setCurrentUser(new User(1, "admin", "secret", "Admin"));
        assertTrue(session.isAdmin());

        session.logout();

        assertNull(session.getCurrentUser());
        assertFalse(session.isAdmin());
    }
}

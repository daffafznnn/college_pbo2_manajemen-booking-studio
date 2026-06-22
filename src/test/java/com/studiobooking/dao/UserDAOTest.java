package com.studiobooking.dao;

import com.studiobooking.auth.GoogleProfile;
import com.studiobooking.model.User;
import com.studiobooking.util.DatabaseConnection;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.DisabledIfSystemProperty;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

@DisabledIfSystemProperty(named = "skip.db.tests", matches = "true")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class UserDAOTest {

    private static final String TEST_GOOGLE_ID = "test-google-sub-12345";
    private static final String TEST_EMAIL     = "testuser@studiobooking.test";
    private static final String TEST_NAME      = "Test User";
    private static final String TEST_PICTURE   = "https://example.com/pic.jpg";

    private final UserDAO dao = new UserDAO();

    @BeforeEach
    void cleanup() throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("DELETE FROM user WHERE google_id = '" + TEST_GOOGLE_ID + "'");
        }
    }

    @Test
    @Order(1)
    void upsert_createsNewUser() {
        GoogleProfile profile = new GoogleProfile(TEST_GOOGLE_ID, TEST_EMAIL, TEST_NAME, TEST_PICTURE, true);
        User user = dao.upsertByGoogleId(profile);

        assertNotNull(user);
        assertTrue(user.getId() > 0);
        assertEquals(TEST_GOOGLE_ID, user.getGoogleId());
        assertEquals(TEST_EMAIL, user.getEmail());
        assertEquals(TEST_NAME, user.getFullName());
        assertEquals(TEST_PICTURE, user.getPictureUrl());
    }

    @Test
    @Order(2)
    void upsert_sameGoogleId_updatesProfileNotDuplicates() {
        GoogleProfile first = new GoogleProfile(TEST_GOOGLE_ID, TEST_EMAIL, TEST_NAME, TEST_PICTURE, true);
        User u1 = dao.upsertByGoogleId(first);

        String updatedName    = "Updated Name";
        String updatedPicture = "https://example.com/new-pic.jpg";
        GoogleProfile second = new GoogleProfile(TEST_GOOGLE_ID, TEST_EMAIL, updatedName, updatedPicture, true);
        User u2 = dao.upsertByGoogleId(second);

        assertEquals(u1.getId(), u2.getId(), "Must not create a second row for same google_id");
        assertEquals(updatedName, u2.getFullName());
        assertEquals(updatedPicture, u2.getPictureUrl());
    }

    @Test
    @Order(3)
    void getById_returnsCorrectUser() {
        GoogleProfile profile = new GoogleProfile(TEST_GOOGLE_ID, TEST_EMAIL, TEST_NAME, TEST_PICTURE, true);
        User created = dao.upsertByGoogleId(profile);

        User fetched = dao.getById(created.getId());
        assertNotNull(fetched);
        assertEquals(created.getId(), fetched.getId());
        assertEquals(TEST_GOOGLE_ID, fetched.getGoogleId());
    }

    @Test
    @Order(4)
    void getById_returnsNull_whenNotFound() {
        User user = dao.getById(Integer.MAX_VALUE);
        assertNull(user);
    }
}

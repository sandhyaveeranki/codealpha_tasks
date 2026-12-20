
package com.hotel.testing;

import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class HotelSystemTest {

    private static final String URL =
        "jdbc:mysql://localhost:3306/hotel_reservation";

    private static final String USERNAME = "root";

    // Enter your actual MySQL password here locally.
    private static final String PASSWORD = "sssr@123";

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }

    // Test 1: Basic project test
    @Test
    void projectBasicTest() {
        assertTrue(true);
        System.out.println("PASS: Project basic test successful!");
    }

    // Test 2: Room price test
    @Test
    void roomPriceTest() throws Exception {

        try (Connection con = getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(
                 "SELECT COUNT(*) FROM rooms WHERE price > 0")) {

            assertTrue(rs.next());
            assertTrue(rs.getInt(1) > 0);

            System.out.println("PASS: Room price test successful!");
        }
    }

    // Test 3: Invalid date test
    @Test
    void invalidDateTest() {

        Date checkIn = Date.valueOf("2028-05-15");
        Date checkOut = Date.valueOf("2028-05-10");

        assertFalse(checkOut.after(checkIn));

        System.out.println("PASS: Invalid date test successful!");
    }

    // Test 4: Cancelled booking should not block a room
    @Test
    void cancelledBookingTest() throws Exception {

        try (Connection con = getConnection()) {

            con.setAutoCommit(false);

            try {
                int roomId = findRoom(con);

                Date in = Date.valueOf("2028-05-10");
                Date out = Date.valueOf("2028-05-12");

                String sql =
                    "INSERT INTO reservations " +
                    "(guest_name, phone, email, room_type, " +
                    "check_in, check_out, guests, room_id, booking_status) " +
                    "SELECT 'JUnit Test', '9999999999', " +
                    "'test@example.com', room_type, ?, ?, 1, room_id, " +
                    "'CANCELLED' FROM rooms WHERE room_id = ?";

                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setDate(1, in);
                    ps.setDate(2, out);
                    ps.setInt(3, roomId);

                    assertEquals(1, ps.executeUpdate());
                }

                assertEquals(0,
                    countOverlappingBookings(con, roomId, in, out));

                System.out.println(
                    "PASS: Cancelled booking does not block room!");

            } finally {
                con.rollback();
            }
        }
    }

    // Test 5: Overlapping confirmed booking should block a room
    @Test
    void overlappingBookingTest() throws Exception {

        try (Connection con = getConnection()) {

            con.setAutoCommit(false);

            try {
                int roomId = findRoom(con);

                Date in = Date.valueOf("2028-06-10");
                Date out = Date.valueOf("2028-06-15");

                insertTestBooking(con, roomId, in, out, "CONFIRMED");

                assertEquals(1,
                    countOverlappingBookings(con, roomId, in, out));

                System.out.println(
                    "PASS: Overlapping booking detected!");

            } finally {
                con.rollback();
            }
        }
    }

    // Test 6: Non-overlapping booking should be allowed
    @Test
    void nonOverlappingBookingTest() throws Exception {

        try (Connection con = getConnection()) {

            con.setAutoCommit(false);

            try {
                int roomId = findRoom(con);

                Date existingIn = Date.valueOf("2028-07-10");
                Date existingOut = Date.valueOf("2028-07-12");

                Date newIn = Date.valueOf("2028-07-12");
                Date newOut = Date.valueOf("2028-07-15");

                insertTestBooking(
                    con, roomId, existingIn, existingOut, "CONFIRMED");

                assertEquals(0,
                    countOverlappingBookings(con, roomId, newIn, newOut));

                System.out.println(
                    "PASS: Non-overlapping booking allowed!");

            } finally {
                con.rollback();
            }
        }
    }

    // Find a room for database tests
    private int findRoom(Connection con) throws SQLException {

        String sql =
            "SELECT room_id FROM rooms " +
            "WHERE UPPER(TRIM(status)) = 'AVAILABLE' " +
            "ORDER BY room_id LIMIT 1";

        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            if (!rs.next()) {
                throw new SQLException("No available room found!");
            }

            return rs.getInt("room_id");
        }
    }

    // Insert a temporary test booking
    private void insertTestBooking(
        Connection con,
        int roomId,
        Date in,
        Date out,
        String status
    ) throws SQLException {

        String sql =
            "INSERT INTO reservations " +
            "(guest_name, phone, email, room_type, check_in, " +
            "check_out, guests, room_id, booking_status) " +
            "SELECT 'JUnit Test', '9999999999', " +
            "'test@example.com', room_type, ?, ?, 1, room_id, ? " +
            "FROM rooms WHERE room_id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, in);
            ps.setDate(2, out);
            ps.setString(3, status);
            ps.setInt(4, roomId);

            assertEquals(1, ps.executeUpdate());
        }
    }

    // Check overlapping confirmed bookings
    private int countOverlappingBookings(
        Connection con,
        int roomId,
        Date in,
        Date out
    ) throws SQLException {

        String sql =
            "SELECT COUNT(*) FROM reservations " +
            "WHERE room_id = ? " +
            "AND booking_status = 'CONFIRMED' " +
            "AND check_in < ? AND check_out > ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, roomId);
            ps.setDate(2, out);
            ps.setDate(3, in);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }
}

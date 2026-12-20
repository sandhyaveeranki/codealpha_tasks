
package com.hotel.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

@WebServlet("/ReservationServlet")
public class ReservationServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String URL =
            "jdbc:mysql://localhost:3306/hotel_reservation";

    private static final String USERNAME = "root";

    // Use your existing MySQL password here.
    private static final String PASSWORD = "sssr@123";

    public ReservationServlet() {
        super();
    }

    // Display reservations
    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        PrintWriter out = response.getWriter();

        out.println("<!DOCTYPE html>");
        out.println("<html><head><title>Hotel Reservations</title></head>");
        out.println("<body>");

        out.println("<h2>Hotel Reservations</h2>");

        out.println("<table border='1' cellpadding='10'>");

        out.println("<tr>");
        out.println("<th>ID</th>");
        out.println("<th>Guest Name</th>");
        out.println("<th>Phone</th>");
        out.println("<th>Email</th>");
        out.println("<th>Room Type</th>");
        out.println("<th>Check In</th>");
        out.println("<th>Check Out</th>");
        out.println("<th>Room ID</th>");
        out.println("</tr>");

        String sql =
                "SELECT * FROM reservations ORDER BY id DESC";

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            try (Connection con = DriverManager.getConnection(
                    URL, USERNAME, PASSWORD);

                 Statement st = con.createStatement();

                 ResultSet rs = st.executeQuery(sql)) {

                while (rs.next()) {

                    out.println("<tr>");

                    out.println("<td>" + rs.getInt("id") + "</td>");
                    out.println("<td>" + rs.getString("guest_name") + "</td>");
                    out.println("<td>" + rs.getString("phone") + "</td>");
                    out.println("<td>" + rs.getString("email") + "</td>");
                    out.println("<td>" + rs.getString("room_type") + "</td>");
                    out.println("<td>" + rs.getDate("check_in") + "</td>");
                    out.println("<td>" + rs.getDate("check_out") + "</td>");

                    int roomId = rs.getInt("room_id");

                    if (rs.wasNull()) {
                        out.println("<td>Not assigned</td>");
                    } else {
                        out.println("<td>" + roomId + "</td>");
                    }

                    out.println("</tr>");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();

            out.println("<tr><td colspan='8'>Error: "
                    + e.getMessage() + "</td></tr>");
        }

        out.println("</table>");

        out.println("<br><a href='index.html'>Back to Home</a>");

        out.println("</body></html>");
    }

    // Create reservation and automatically assign a room
    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        PrintWriter out = response.getWriter();

        String guestName = request.getParameter("guest_name");
        String phone = request.getParameter("phone");
        String email = request.getParameter("email");

        String roomType = request.getParameter("room_type");

        String checkIn = request.getParameter("check_in");
        String checkOut = request.getParameter("check_out");

        String guests = request.getParameter("guests");

        // Print submitted booking details
        System.out.println("========== BOOKING DETAILS ==========");
        System.out.println("Guest Name: " + guestName);
        System.out.println("Selected Room Type: [" + roomType + "]");
        System.out.println("Check-in: " + checkIn);
        System.out.println("Check-out: " + checkOut);
        System.out.println("=====================================");

        try {

            // Validate input
            if (guestName == null || phone == null ||
                    email == null || roomType == null ||
                    checkIn == null || checkOut == null ||
                    guests == null ||
                    guestName.isBlank() || phone.isBlank() ||
                    email.isBlank() || roomType.isBlank() ||
                    checkIn.isBlank() || checkOut.isBlank() ||
                    guests.isBlank()) {

                showMessage(out,
                        "Invalid Booking Details",
                        "Please fill all booking fields.");

                return;
            }

            java.sql.Date inDate =
                    java.sql.Date.valueOf(checkIn);

            java.sql.Date outDate =
                    java.sql.Date.valueOf(checkOut);

            int guestCount = Integer.parseInt(guests);

            if (guestCount <= 0) {
                showMessage(out,
                        "Invalid Guest Count",
                        "Number of guests must be greater than zero.");
                return;
            }

            if (!outDate.after(inDate)) {
                showMessage(out,
                        "Invalid Dates",
                        "Check-out must be after check-in.");
                return;
            }

            Class.forName("com.mysql.cj.jdbc.Driver");

            try (Connection con = DriverManager.getConnection(
                    URL, USERNAME, PASSWORD)) {

                con.setAutoCommit(false);

                try {

                    int selectedRoomId = -1;

                    String selectedRoomNumber = "";

                    // Find available rooms of selected type
                    String roomSql =
                            "SELECT room_id, room_number FROM rooms " +
                            "WHERE LOWER(TRIM(room_type)) = LOWER(TRIM(?)) " +
                            "AND UPPER(TRIM(status)) = 'AVAILABLE' " +
                            "ORDER BY room_id FOR UPDATE";

                    try (PreparedStatement roomPs =
                            con.prepareStatement(roomSql)) {

                        roomPs.setString(1, roomType.trim());

                        System.out.println(
                                "Searching rooms for: [" +
                                roomType.trim() + "]");

                        try (ResultSet roomRs =
                                roomPs.executeQuery()) {

                            int roomCount = 0;

                            while (roomRs.next()) {

                                roomCount++;

                                int roomId =
                                        roomRs.getInt("room_id");

                                String roomNumber =
                                        roomRs.getString("room_number");

                                System.out.println(
                                        "Found room: " + roomNumber);

                                // Check whether this room is already
                                // reserved during the requested dates
                                String checkSql =
                                	    "SELECT COUNT(*) FROM reservations " +
                                	    "WHERE room_id = ? " +
                                	    "AND booking_status = 'CONFIRMED' " +
                                	    "AND check_in < ? " +
                                	    "AND check_out > ?";

                                try (PreparedStatement checkPs =
                                        con.prepareStatement(checkSql)) {

                                    checkPs.setInt(1, roomId);
                                    checkPs.setDate(2, outDate);
                                    checkPs.setDate(3, inDate);

                                    try (ResultSet checkRs =
                                            checkPs.executeQuery()) {

                                        checkRs.next();

                                        int overlappingBookings =
                                                checkRs.getInt(1);

                                        System.out.println(
                                                "Room " + roomNumber +
                                                " overlapping bookings: " +
                                                overlappingBookings);

                                        if (overlappingBookings == 0) {

                                            selectedRoomId = roomId;

                                            selectedRoomNumber =
                                                    roomNumber;

                                            break;
                                        }
                                    }
                                }
                            }

                            System.out.println(
                                    "Total matching rooms found: " +
                                    roomCount);
                        }
                    }

                    // No matching room found
                    if (selectedRoomId == -1) {

                        con.rollback();

                        showMessage(out,
                                "Sorry! No rooms available.",
                                "Please select another room category or dates.");

                        return;
                    }

                    // Insert reservation
                    String insertSql =
                            "INSERT INTO reservations " +
                            "(guest_name, phone, email, room_type, " +
                            "check_in, check_out, guests, room_id) " +
                            "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

                    try (PreparedStatement ps =
                            con.prepareStatement(insertSql)) {

                        ps.setString(1, guestName);
                        ps.setString(2, phone);
                        ps.setString(3, email);
                        ps.setString(4, roomType.trim());
                        ps.setDate(5, inDate);
                        ps.setDate(6, outDate);
                        ps.setInt(7, guestCount);
                        ps.setInt(8, selectedRoomId);

                        ps.executeUpdate();
                    }

                    con.commit();

                    System.out.println(
                            "Booking successful. Assigned room: " +
                            selectedRoomNumber);

                    // Display success page
                    out.println("<!DOCTYPE html>");
                    out.println("<html><head>");
                    out.println("<title>Reservation Successful</title>");

                    out.println("<style>");
                    out.println("*{box-sizing:border-box;}");
                    out.println("body{font-family:Arial;background:#101827;"
                            + "color:white;text-align:center;padding:60px 15px;}");
                    out.println(".card{background:#1b2638;padding:40px;"
                            + "border-radius:14px;max-width:550px;margin:auto;"
                            + "border:1px solid #354258;}");
                    out.println("h1{color:#d6b46a;}");
                    out.println("p{color:#cbd5e1;line-height:1.8;}");
                    out.println("a{display:inline-block;background:#d6b46a;"
                            + "color:#172033;padding:12px 20px;margin:10px;"
                            + "text-decoration:none;border-radius:6px;"
                            + "font-weight:bold;}");
                    out.println("</style>");

                    out.println("</head><body>");

                    out.println("<div class='card'>");

                    out.println("<h1>Reservation Successful!</h1>");

                    out.println("<p>Your reservation has been saved successfully.</p>");

                    out.println("<h2>Room Number: "
                            + selectedRoomNumber + "</h2>");

                    out.println("<p>Room Type: " + roomType + "</p>");

                    out.println("<a href='ViewReservationServlet'>"
                            + "View Reservations</a>");

                    out.println("<a href='index.html'>Back to Home</a>");

                    out.println("</div>");

                    out.println("</body></html>");

                } catch (Exception e) {

                    con.rollback();

                    throw e;
                }
            }

        } catch (IllegalArgumentException e) {

            showMessage(out,
                    "Invalid Booking Details",
                    "Please check your dates and number of guests.");

        } catch (Exception e) {

            e.printStackTrace();

            showMessage(out,
                    "Booking Error",
                    e.getMessage());
        }
    }

    // Display error messages
    private void showMessage(PrintWriter out,
            String heading, String message) {

        out.println("<!DOCTYPE html>");
        out.println("<html><head><title>Booking Status</title></head>");

        out.println("<body style='font-family:Arial;text-align:center;"
                + "background:#101827;color:white;padding:60px;'>");

        out.println("<h2 style='color:#d6b46a;'>"
                + heading + "</h2>");

        out.println("<p>" + message + "</p>");

        out.println("<a href='index.html' style='color:#d6b46a;'>"
                + "Back to Home</a>");

        out.println("</body></html>");
    }
}

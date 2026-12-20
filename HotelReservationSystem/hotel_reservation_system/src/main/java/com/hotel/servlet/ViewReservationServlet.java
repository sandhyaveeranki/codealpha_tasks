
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

@WebServlet("/ViewReservationServlet")
public class ViewReservationServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        PrintWriter out = response.getWriter();

        String url = "jdbc:mysql://localhost:3306/hotel_reservation";
        String username = "root";
        String password = "sssr@123";

        out.println("<!DOCTYPE html>");
        out.println("<html><head>");
        out.println("<title>Paradise Hotel | Reservations</title>");
        out.println("<meta name='viewport' content='width=device-width, initial-scale=1'>");

        out.println("<style>");
        out.println("*{box-sizing:border-box;margin:0;padding:0;}");
        out.println("body{font-family:Arial,sans-serif;background:#101827;color:#fff;padding:30px;}");
        out.println(".container{max-width:1250px;margin:auto;}");
        out.println(".header{display:flex;justify-content:space-between;align-items:center;margin-bottom:30px;flex-wrap:wrap;gap:15px;}");
        out.println(".header h1{color:#d6b46a;font-size:30px;}");
        out.println(".header p{color:#aab3c2;margin-top:8px;}");
        out.println(".card{background:#1b2638;padding:25px;border-radius:14px;border:1px solid #354258;box-shadow:0 8px 25px rgba(0,0,0,.25);overflow-x:auto;}");
        out.println("table{width:100%;border-collapse:collapse;min-width:950px;}");
        out.println("th{background:#26364d;color:#e5c47b;padding:15px;text-align:left;font-size:13px;}");
        out.println("td{padding:15px;border-bottom:1px solid #354258;color:#e0e5ed;font-size:13px;}");
        out.println("tr:hover{background:#25344a;}");
        out.println(".btn{display:inline-block;padding:8px 12px;text-decoration:none;border-radius:6px;font-size:12px;font-weight:bold;margin:3px;}");
        out.println(".update{background:#d6b46a;color:#172033;}");
        out.println(".cancel{background:#dc5555;color:white;}");
        out.println(".pay{background:#258b70;color:white;}");
        out.println(".home{background:#d6b46a;color:#172033;padding:11px 18px;border-radius:7px;text-decoration:none;font-weight:bold;}");
        out.println(".empty{text-align:center;padding:30px;color:#aab3c2;}");
        out.println("@media(max-width:600px){body{padding:15px;}.header h1{font-size:23px;}}");
        out.println("</style></head><body>");

        out.println("<div class='container'>");
        out.println("<div class='header'>");
        out.println("<div>");
        out.println("<h1>PARADISE HOTEL</h1>");
        out.println("<p>Reservation Management Dashboard</p>");
        out.println("</div>");
        out.println("<a class='home' href='index.html'>Back to Home</a>");
        out.println("</div>");

        out.println("<div class='card'>");
        out.println("<h2 style='color:#e5c47b;margin-bottom:22px;'>Active Reservations</h2>");

        out.println("<table>");
        out.println("<tr>");
        out.println("<th>ID</th>");
        out.println("<th>Guest Name</th>");
        out.println("<th>Phone</th>");
        out.println("<th>Email</th>");
        out.println("<th>Room Type</th>");
        out.println("<th>Check In</th>");
        out.println("<th>Check Out</th>");
        out.println("<th>Guests</th>");
        out.println("<th>Actions</th>");
        out.println("</tr>");

        boolean found = false;

        try {

            Class.forName("com.mysql.cj.jdbc.Driver");

            try (Connection con = DriverManager.getConnection(
                    url, username, password);

                 PreparedStatement ps = con.prepareStatement(
                    "SELECT * FROM reservations " +
                    "WHERE booking_status = 'CONFIRMED' " +
                    "ORDER BY id DESC");

                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    found = true;

                    int id = rs.getInt("id");

                    out.println("<tr>");
                    out.println("<td>" + id + "</td>");
                    out.println("<td>" + rs.getString("guest_name") + "</td>");
                    out.println("<td>" + rs.getString("phone") + "</td>");
                    out.println("<td>" + rs.getString("email") + "</td>");
                    out.println("<td>" + rs.getString("room_type") + "</td>");
                    out.println("<td>" + rs.getDate("check_in") + "</td>");
                    out.println("<td>" + rs.getDate("check_out") + "</td>");
                    out.println("<td>" + rs.getInt("guests") + "</td>");

                    out.println("<td>");

                    out.println("<a class='btn update' href='EditReservationServlet?id="
                            + id + "'>Edit</a>");

                    out.println("<a class='btn cancel' href='DeleteReservationServlet?id="
                            + id + "' onclick=\"return confirm('Are you sure you want to cancel this booking?');\">Cancel Booking</a>");

                    out.println("<a class='btn pay' href='payment.jsp?bookingId="
                            + id + "'>Pay Now</a>");

                    out.println("</td>");
                    out.println("</tr>");
                }
            }

            if (!found) {
                out.println("<tr><td colspan='9' class='empty'>No active reservations found.</td></tr>");
            }

        } catch (Exception e) {

            e.printStackTrace();

            out.println("<tr><td colspan='9'>Error: "
                    + e.getMessage() + "</td></tr>");
        }

        out.println("</table>");
        out.println("</div>");

        out.println("<p style='text-align:center;color:#8895a8;margin-top:25px;'>© 2026 Paradise Hotel | Reservation Management</p>");

        out.println("</div></body></html>");
    }
}

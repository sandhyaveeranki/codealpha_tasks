
package com.hotel.servlet;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/payment")
public class PaymentServlet extends HttpServlet {

    private static final String URL =
            "jdbc:mysql://localhost:3306/hotel_reservation";

    private static final String USER = "root";

    private static final String PASSWORD =
            "sssr@123";

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        String bookingId = request.getParameter("bookingId");
        String paymentMethod = request.getParameter("paymentMethod");

        try {
            // Validate booking ID
            if (bookingId == null || bookingId.trim().isEmpty()) {
                throw new Exception("Booking ID is missing");
            }

            int id = Integer.parseInt(bookingId);

            // Validate payment method
            if (paymentMethod == null ||
                    !paymentMethod.matches("UPI|Card|Cash")) {
                throw new Exception("Invalid payment method");
            }

            Class.forName("com.mysql.cj.jdbc.Driver");

            try (Connection con = DriverManager.getConnection(
                    URL, USER, PASSWORD)) {

                con.setAutoCommit(false);

                try {
                    // Lock the booking row to prevent
                    // simultaneous payment requests.
                    String bookingSql =
                            "SELECT id FROM reservations WHERE id=? FOR UPDATE";

                    try (PreparedStatement ps =
                            con.prepareStatement(bookingSql)) {

                        ps.setInt(1, id);

                        try (ResultSet rs = ps.executeQuery()) {

                            if (!rs.next()) {
                                throw new Exception("Booking not found");
                            }
                        }
                    }

                    // Check whether payment already exists
                    String checkPayment =
                            "SELECT payment_id FROM payments WHERE booking_id=?";

                    try (PreparedStatement ps =
                            con.prepareStatement(checkPayment)) {

                        ps.setInt(1, id);

                        try (ResultSet rs = ps.executeQuery()) {

                            if (rs.next()) {

                                con.commit();

                                request.setAttribute(
                                        "bookingId", id);

                                request.setAttribute(
                                        "paymentMethod", paymentMethod);

                                request.setAttribute(
                                        "paymentStatus", "ALREADY PAID");

                                request.getRequestDispatcher(
                                        "payment-success.jsp")
                                        .forward(request, response);

                                return;
                            }
                        }
                    }

                    // Insert new payment
                    String insertSql =
                            "INSERT INTO payments " +
                            "(booking_id, payment_method, payment_status) " +
                            "VALUES (?, ?, ?)";

                    try (PreparedStatement ps =
                            con.prepareStatement(insertSql)) {

                        ps.setInt(1, id);
                        ps.setString(2, paymentMethod);
                        ps.setString(3, "SUCCESS");

                        ps.executeUpdate();
                    }

                    con.commit();

                    request.setAttribute("bookingId", id);
                    request.setAttribute("paymentMethod", paymentMethod);
                    request.setAttribute("paymentStatus", "SUCCESS");

                    request.getRequestDispatcher(
                            "payment-success.jsp")
                            .forward(request, response);

                } catch (Exception e) {

                    con.rollback();

                    // Handle duplicate payment constraint
                    if (e instanceof SQLException &&
                            "23000".equals(
                                    ((SQLException) e).getSQLState())) {

                        request.setAttribute("bookingId", id);
                        request.setAttribute(
                                "paymentMethod", paymentMethod);
                        request.setAttribute(
                                "paymentStatus", "ALREADY PAID");

                        request.getRequestDispatcher(
                                "payment-success.jsp")
                                .forward(request, response);

                    } else {
                        throw e;
                    }
                }
            }

        } catch (Exception e) {

            e.printStackTrace();

            response.getWriter().println(
                    "<h2>Payment Failed: " +
                    e.getMessage() + "</h2>");
        }
    }
}

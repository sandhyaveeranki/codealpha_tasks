
package com.hotel.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;

@WebServlet("/DeleteReservationServlet")
public class DeleteReservationServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        try {

            int id = Integer.parseInt(request.getParameter("id"));

            Class.forName("com.mysql.cj.jdbc.Driver");

            String url = "jdbc:mysql://localhost:3306/hotel_reservation";
            String username = "root";
            String password = "sssr@123";

            Connection con = DriverManager.getConnection(
                    url, username, password);

            String sql = "UPDATE reservations " +
                         "SET booking_status = 'CANCELLED' " +
                         "WHERE id = ? AND booking_status = 'CONFIRMED'";

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, id);

            int rowsUpdated = ps.executeUpdate();

            if (rowsUpdated > 0) {

                response.sendRedirect("ViewReservationServlet");

            } else {

                response.getWriter().println(
                        "<h2>Reservation not found or already cancelled</h2>");
            }

            ps.close();
            con.close();

        } catch (Exception e) {

            e.printStackTrace();

            response.getWriter().println(
                    "<h2>Error occurred while cancelling reservation</h2>");

            response.getWriter().println(
                    "<p>" + e.getMessage() + "</p>");
        }
    }
}

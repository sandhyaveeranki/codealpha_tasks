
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

@WebServlet("/UpdateReservationServlet")
public class UpdateReservationServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        PrintWriter out = response.getWriter();

        String id = request.getParameter("id");
        String guestName = request.getParameter("guestName");
        String phone = request.getParameter("phone");
        String email = request.getParameter("email");
        String roomType = request.getParameter("roomType");
        String checkIn = request.getParameter("checkIn");
        String checkOut = request.getParameter("checkOut");
        String guests = request.getParameter("guests");

        try {

            Class.forName("com.mysql.cj.jdbc.Driver");

            String url = "jdbc:mysql://localhost:3306/hotel_reservation";
            String username = "root";
            String password = "sssr@123";

            Connection con = DriverManager.getConnection(
                    url, username, password);

            String sql = "UPDATE reservations SET " +
                    "guest_name=?, phone=?, email=?, room_type=?, " +
                    "check_in=?, check_out=?, guests=? " +
                    "WHERE id=?";

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, guestName);
            ps.setString(2, phone);
            ps.setString(3, email);
            ps.setString(4, roomType);
            ps.setString(5, checkIn);
            ps.setString(6, checkOut);
            ps.setInt(7, Integer.parseInt(guests));
            ps.setInt(8, Integer.parseInt(id));

            int result = ps.executeUpdate();

            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<title>Reservation Update | Paradise Hotel</title>");

            out.println("<style>");

            out.println("* { box-sizing: border-box; }");

            out.println("body {");
            out.println("margin: 0;");
            out.println("font-family: Arial, sans-serif;");
            out.println("background: linear-gradient(135deg, #071629, #142c48);");
            out.println("min-height: 100vh;");
            out.println("display: flex;");
            out.println("flex-direction: column;");
            out.println("color: white;");
            out.println("}");

            out.println(".navbar {");
            out.println("background: #061222;");
            out.println("padding: 22px 8%;");
            out.println("}");

            out.println(".navbar h2 {");
            out.println("margin: 0;");
            out.println("color: #d4af37;");
            out.println("letter-spacing: 2px;");
            out.println("}");

            out.println(".container {");
            out.println("background: white;");
            out.println("color: #17283d;");
            out.println("width: 90%;");
            out.println("max-width: 550px;");
            out.println("margin: auto;");
            out.println("padding: 45px 35px;");
            out.println("border-radius: 15px;");
            out.println("text-align: center;");
            out.println("box-shadow: 0 12px 35px rgba(0,0,0,0.35);");
            out.println("}");

            out.println(".check {");
            out.println("width: 75px;");
            out.println("height: 75px;");
            out.println("border-radius: 50%;");
            out.println("background: #e8f5ec;");
            out.println("color: #228b50;");
            out.println("font-size: 42px;");
            out.println("line-height: 75px;");
            out.println("margin: 0 auto 22px;");
            out.println("}");

            out.println("h1 {");
            out.println("color: #10243e;");
            out.println("font-size: 27px;");
            out.println("}");

            out.println("p {");
            out.println("color: #687789;");
            out.println("line-height: 1.6;");
            out.println("}");

            out.println(".btn {");
            out.println("display: inline-block;");
            out.println("padding: 13px 24px;");
            out.println("margin: 12px 5px 0;");
            out.println("background: #c49b28;");
            out.println("color: #071629;");
            out.println("text-decoration: none;");
            out.println("border-radius: 7px;");
            out.println("font-weight: bold;");
            out.println("}");

            out.println(".btn:hover {");
            out.println("background: #ad841b;");
            out.println("}");

            out.println(".secondary {");
            out.println("background: #10243e;");
            out.println("color: white;");
            out.println("}");

            out.println("</style>");
            out.println("</head>");

            out.println("<body>");

            out.println("<div class='navbar'>");
            out.println("<h2>PARADISE HOTEL</h2>");
            out.println("</div>");

            out.println("<div class='container'>");

            if (result > 0) {

                out.println("<div class='check'>&#10003;</div>");
                out.println("<h1>Reservation Updated Successfully!</h1>");
                out.println("<p>Your reservation details have been updated.");
                out.println(" Thank you for choosing Paradise Hotel.</p>");

                out.println("<a class='btn' href='ViewReservationServlet'>View Bookings</a>");

                out.println("<a class='btn secondary' href='index.jsp'>Home</a>");

            } else {

                out.println("<h1>Reservation Not Found</h1>");
                out.println("<p>We could not find the reservation you wanted to update.</p>");

                out.println("<a class='btn' href='ViewReservationServlet'>View Bookings</a>");
            }

            out.println("</div>");
            out.println("</body>");
            out.println("</html>");

            ps.close();
            con.close();

        } catch (Exception e) {

            e.printStackTrace();

            out.println("<h2>Error occurred while updating reservation.</h2>");
        }
    }
}

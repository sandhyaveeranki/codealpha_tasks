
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

@WebServlet("/EditReservationServlet")
public class EditReservationServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        PrintWriter out = response.getWriter();

        String id = request.getParameter("id");

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            String url = "jdbc:mysql://localhost:3306/hotel_reservation";
            String username = "root";
            String password = "sssr@123";

            Connection con = DriverManager.getConnection(
                    url, username, password);

            String sql = "SELECT * FROM reservations WHERE id=?";

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, Integer.parseInt(id));

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                String guestName = rs.getString("guest_name");
                String phone = rs.getString("phone");
                String email = rs.getString("email");
                String roomType = rs.getString("room_type");
                String checkIn = rs.getDate("check_in").toString();
                String checkOut = rs.getDate("check_out").toString();
                int guests = rs.getInt("guests");

                out.println("<!DOCTYPE html>");
                out.println("<html>");
                out.println("<head>");
                out.println("<title>Update Reservation | Paradise Hotel</title>");

                out.println("<style>");

                out.println("* { box-sizing: border-box; }");

                out.println("body {");
                out.println("margin: 0;");
                out.println("font-family: Arial, sans-serif;");
                out.println("background: linear-gradient(135deg, #071629, #142c48);");
                out.println("color: white;");
                out.println("min-height: 100vh;");
                out.println("}");

                out.println(".navbar {");
                out.println("background: #061222;");
                out.println("padding: 20px 8%;");
                out.println("display: flex;");
                out.println("justify-content: space-between;");
                out.println("align-items: center;");
                out.println("}");

                out.println(".navbar h2 {");
                out.println("color: #d4af37;");
                out.println("margin: 0;");
                out.println("letter-spacing: 1px;");
                out.println("}");

                out.println(".navbar a {");
                out.println("color: white;");
                out.println("text-decoration: none;");
                out.println("}");

                out.println(".container {");
                out.println("width: 90%;");
                out.println("max-width: 650px;");
                out.println("margin: 45px auto;");
                out.println("background: #ffffff;");
                out.println("color: #17283d;");
                out.println("padding: 35px 40px;");
                out.println("border-radius: 14px;");
                out.println("box-shadow: 0 12px 35px rgba(0,0,0,0.35);");
                out.println("}");

                out.println("h1 {");
                out.println("text-align: center;");
                out.println("color: #10243e;");
                out.println("margin-top: 0;");
                out.println("}");

                out.println(".subtitle {");
                out.println("text-align: center;");
                out.println("color: #777;");
                out.println("margin-bottom: 28px;");
                out.println("}");

                out.println("label {");
                out.println("display: block;");
                out.println("margin-bottom: 7px;");
                out.println("font-weight: bold;");
                out.println("color: #26384e;");
                out.println("}");

                out.println("input, select {");
                out.println("width: 100%;");
                out.println("padding: 12px;");
                out.println("margin-bottom: 18px;");
                out.println("border: 1px solid #ccd3dc;");
                out.println("border-radius: 7px;");
                out.println("font-size: 15px;");
                out.println("background: #f8fafc;");
                out.println("}");

                out.println("input:focus, select:focus {");
                out.println("outline: none;");
                out.println("border-color: #c49b28;");
                out.println("box-shadow: 0 0 5px rgba(196,155,40,0.3);");
                out.println("}");

                out.println(".update-btn {");
                out.println("width: 100%;");
                out.println("padding: 14px;");
                out.println("background: #c49b28;");
                out.println("color: #071629;");
                out.println("border: none;");
                out.println("border-radius: 7px;");
                out.println("font-size: 16px;");
                out.println("font-weight: bold;");
                out.println("cursor: pointer;");
                out.println("margin-top: 5px;");
                out.println("}");

                out.println(".update-btn:hover {");
                out.println("background: #ad841b;");
                out.println("}");

                out.println(".back-btn {");
                out.println("display: block;");
                out.println("text-align: center;");
                out.println("margin-top: 20px;");
                out.println("color: #173453;");
                out.println("text-decoration: none;");
                out.println("font-weight: bold;");
                out.println("}");

                out.println(".back-btn:hover {");
                out.println("color: #c49b28;");
                out.println("}");

                out.println("@media(max-width: 600px) {");
                out.println(".container { padding: 25px 20px; }");
                out.println(".navbar { padding: 18px 5%; }");
                out.println("}");

                out.println("</style>");
                out.println("</head>");

                out.println("<body>");

                out.println("<div class='navbar'>");
                out.println("<h2>PARADISE HOTEL</h2>");
                out.println("<a href='ViewReservationServlet'>My Bookings</a>");
                out.println("</div>");

                out.println("<div class='container'>");

                out.println("<h1>Update Reservation</h1>");
                out.println("<p class='subtitle'>Modify your booking details below</p>");

                out.println("<form action='UpdateReservationServlet' method='post'>");

                out.println("<input type='hidden' name='id' value='" + id + "'>");

                out.println("<label>Guest Name</label>");
                out.println("<input type='text' name='guestName' value='" + guestName + "' required>");

                out.println("<label>Phone Number</label>");
                out.println("<input type='text' name='phone' value='" + phone + "' required>");

                out.println("<label>Email Address</label>");
                out.println("<input type='email' name='email' value='" + email + "' required>");

                out.println("<label>Room Type</label>");
                out.println("<select name='roomType' required>");

                out.println("<option value='Standard' " +
                        (roomType.equals("Standard") ? "selected" : "") +
                        ">Standard</option>");

                out.println("<option value='Deluxe' " +
                        (roomType.equals("Deluxe") ? "selected" : "") +
                        ">Deluxe</option>");

                out.println("<option value='Suite' " +
                        (roomType.equals("Suite") ? "selected" : "") +
                        ">Suite</option>");

                out.println("</select>");

                out.println("<label>Check-In Date</label>");
                out.println("<input type='date' name='checkIn' value='" + checkIn + "' required>");

                out.println("<label>Check-Out Date</label>");
                out.println("<input type='date' name='checkOut' value='" + checkOut + "' required>");

                out.println("<label>Number of Guests</label>");
                out.println("<input type='number' name='guests' value='" + guests + "' min='1' required>");

                out.println("<button type='submit' class='update-btn'>Update Reservation</button>");

                out.println("</form>");

                out.println("<a class='back-btn' href='ViewReservationServlet'>← Back to Reservations</a>");

                out.println("</div>");
                out.println("</body>");
                out.println("</html>");

            } else {
                out.println("<h2>Booking Not Found</h2>");
                out.println("<a href='ViewReservationServlet'>View Bookings</a>");
            }

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {
            e.printStackTrace();
            out.println("<h2>Error occurred: " + e.getMessage() + "</h2>");
        }
    }
}

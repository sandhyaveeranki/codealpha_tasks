
<%@ page contentType="text/html;charset=UTF-8" %>

<!DOCTYPE html>
<html>
<head>
    <title>Payment Status - Paradise Hotel</title>

    <meta name="viewport"
          content="width=device-width, initial-scale=1">

    <style>
        * {
            box-sizing: border-box;
        }

        body {
            margin: 0;
            background: #101827;
            color: white;
            font-family: Arial, sans-serif;
            display: flex;
            justify-content: center;
            align-items: center;
            min-height: 100vh;
        }

        .success-box {
            background: #1b2638;
            padding: 40px;
            width: 430px;
            max-width: 92%;
            text-align: center;
            border-radius: 15px;
            border: 1px solid #354258;
            box-shadow: 0 10px 30px rgba(0,0,0,.4);
        }

        .check {
            font-size: 65px;
            color: #43c58a;
        }

        .warning {
            font-size: 65px;
            color: #d6b46a;
        }

        h1 {
            color: #d6b46a;
        }

        p {
            color: #c3cbd7;
            line-height: 1.8;
        }

        .details {
            background: #26364d;
            padding: 18px;
            border-radius: 8px;
            margin: 25px 0;
            text-align: left;
        }

        a {
            display: inline-block;
            padding: 13px 22px;
            background: #d6b46a;
            color: #101827;
            text-decoration: none;
            border-radius: 7px;
            font-weight: bold;
        }

        a:hover {
            background: #f0d18b;
        }
    </style>
</head>

<body>

    <div class="success-box">

        <% 
            String status = (String) request.getAttribute("paymentStatus");

            boolean alreadyPaid =
                "ALREADY PAID".equals(status);
        %>

        <% if (alreadyPaid) { %>

            <div class="warning">&#9888;</div>

            <h1>Already Paid!</h1>

            <p>This booking has already been paid.
               No additional payment was processed.</p>

        <% } else { %>

            <div class="check">&#10004;</div>

            <h1>Payment Successful!</h1>

            <p>Your payment simulation has been completed.</p>

        <% } %>

        <div class="details">

            <p>Booking ID: ${bookingId}</p>

            <p>Payment Method: ${paymentMethod}</p>

            <p>Payment Status: ${paymentStatus}</p>

        </div>

        <a href="ViewReservationServlet">
            View My Bookings
        </a>

    </div>

</body>
</html>

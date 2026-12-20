
<!DOCTYPE html>
<html>
<head>
    <title>Paradise Hotel - Payment</title>

    <meta name="viewport" content="width=device-width, initial-scale=1">

    <style>
        * {
            box-sizing: border-box;
        }

        body {
            margin: 0;
            font-family: Arial, sans-serif;
            background: #101827;
            color: white;
            display: flex;
            justify-content: center;
            align-items: center;
            min-height: 100vh;
        }

        .payment-box {
            background: #1b2638;
            width: 420px;
            max-width: 92%;
            padding: 35px;
            border-radius: 15px;
            border: 1px solid #354258;
            box-shadow: 0 10px 30px rgba(0,0,0,0.4);
        }

        h1 {
            text-align: center;
            color: #d6b46a;
            font-size: 25px;
        }

        .subtitle {
            text-align: center;
            color: #aab3c2;
            margin-bottom: 30px;
        }

        label {
            display: block;
            margin-bottom: 10px;
            color: #e5c47b;
        }

        select {
            width: 100%;
            padding: 13px;
            border-radius: 7px;
            border: 1px solid #46546a;
            background: #101827;
            color: white;
            margin-bottom: 25px;
        }

        .booking-id {
            background: #26364d;
            padding: 15px;
            border-radius: 7px;
            margin-bottom: 25px;
            color: #e5c47b;
        }

        button {
            width: 100%;
            padding: 14px;
            background: #d6b46a;
            color: #101827;
            border: none;
            border-radius: 7px;
            font-size: 16px;
            font-weight: bold;
            cursor: pointer;
        }

        button:hover {
            background: #f0d18b;
        }

        .footer {
            text-align: center;
            color: #8995a6;
            margin-top: 25px;
            font-size: 12px;
        }
    </style>
</head>

<body>

    <div class="payment-box">

        <h1>PARADISE HOTEL</h1>

        <p class="subtitle">Secure Payment Simulation</p>

        <div class="booking-id">
            Booking ID:
            <strong><%= request.getParameter("bookingId") %></strong>
        </div>

        <form action="payment" method="post">

            <input type="hidden" name="bookingId"
                   value="<%= request.getParameter("bookingId") %>">

            <label>Select Payment Method</label>

            <select name="paymentMethod" required>
                <option value="">Choose Payment Method</option>
                <option value="UPI">UPI Payment</option>
                <option value="Card">Credit / Debit Card</option>
                <option value="Cash">Cash Payment</option>
            </select>

            <button type="submit">Pay Now</button>

        </form>

        <div class="footer">
            © 2026 Paradise Hotel
        </div>

    </div>

</body>
</html>

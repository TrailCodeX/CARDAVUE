package com.cardavue;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/pendingCustomerOrders")
public class PendingCustomerOrders extends HttpServlet {
    private static final long serialVersionUID = 1L;

    final String driver = "com.mysql.cj.jdbc.Driver";
    final String url = "jdbc:mysql://localhost:3306/farm_flavour?useSSL=false&allowPublicKeyRetrieval=true";
    final String user = "merin";
    final String password = "merin";

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        Connection con = null;
        PreparedStatement pst = null;
        ResultSet rs = null;

        try {
            Class.forName(driver);
            con = DriverManager.getConnection(url, user, password);

            String shipOrderId = request.getParameter("shipOrder");
            if (shipOrderId != null) {
                try (PreparedStatement shipPst = con.prepareStatement(
                        "UPDATE orders SET order_status='shipped' WHERE order_id=?")) {
                    shipPst.setInt(1, Integer.parseInt(shipOrderId));
                    shipPst.executeUpdate();
                }
            }

            String orderQuery = "SELECT o.order_id, o.order_date, o.order_status, o.total_amount, " +
                    "o.delivery_address, o.order_building, o.order_pin, c.customer_name " +
                    "FROM orders o JOIN customers c ON o.customer_id = c.customer_id " +
                    "WHERE o.order_status='Placed' ORDER BY o.order_date DESC";

            pst = con.prepareStatement(orderQuery);
            rs = pst.executeQuery();

            if (!rs.isBeforeFirst()) {
                out.println("<html><head><title>No Pending Orders</title></head>");
                out.println("<body style='font-family:Arial,sans-serif; text-align:center; padding:50px;'>");
                out.println("<h2>No pending orders found.</h2>");
                out.println("<button onclick=\"window.location='admin'\" " +
                        "style='padding:10px 20px; background:#2980b9; color:white; border:none; " +
                        "border-radius:5px; cursor:pointer;'>Back to Home Page</button>");
                out.println("</body></html>");
                return;
            }

            out.println("<html><head><title>Pending Customer Orders</title>");
            out.println("<style>");
            out.println("body {font-family: Arial, sans-serif; background: #f9f9f9; margin: 0; padding: 20px;}");
            out.println("h2 {text-align: center; color: #2c3e50; margin-bottom: 20px;}");
            out.println("table {border-collapse: collapse; width: 98%; margin: 20px auto; background: white; border-radius: 8px; overflow: hidden; box-shadow: 0px 4px 8px rgba(0,0,0,0.1);}");
            out.println("th, td {padding: 10px; text-align: center; border: 1px solid #ddd;}");
            out.println("th {background-color: #2980b9; color: white;}");
            out.println("tr:nth-child(even) {background-color: #f2f2f2;}");
            out.println("tr:hover {background-color: #eaf2f8;}");
            out.println(".ship-btn {padding:6px 12px; background:#27ae60; color:white; border:none; border-radius:4px; cursor:pointer;}");
            out.println(".ship-btn:hover {background:#2ecc71;}");
            out.println("</style></head><body>");

            out.println("<h2>Pending Customer Orders</h2>");
            out.println("<table>");
            out.println("<tr>"
                    + "<th>Sl No</th>"
                    + "<th>Customer</th>"
                    + "<th>Date</th>"
                    + "<th>Delivery Address</th>"
                    + "<th>Building</th>"
                    + "<th>Pin</th>"
                    + "<th>Product</th>"
                    + "<th>Quantity</th>"
                    + "<th>Unit Price</th>"
                    + "<th>Total Price</th>"
                    + "<th>Status</th>"
                    + "<th>Action</th>"
                    + "</tr>");

            int slNo = 1;

            while (rs.next()) {
                int orderId = rs.getInt("order_id");
                String orderDate = rs.getString("order_date");
                String status = rs.getString("order_status");
                double total = rs.getDouble("total_amount");
                String customerName = rs.getString("customer_name");
                String deliveryAddress = rs.getString("delivery_address");
                String orderBuilding = rs.getString("order_building");
                String orderPin = rs.getString("order_pin");

                int productCount = 0;
                try (PreparedStatement productCountPst = con.prepareStatement(
                        "SELECT COUNT(*) AS product_count FROM order_items WHERE order_id=?")) {
                    productCountPst.setInt(1, orderId);
                    try (ResultSet productCountRs = productCountPst.executeQuery()) {
                        if (productCountRs.next()) {
                            productCount = productCountRs.getInt("product_count");
                        }
                    }
                }

                try (PreparedStatement itemPst = con.prepareStatement(
                        "SELECT oi.quantity, oi.price, p.product_name " +
                        "FROM order_items oi JOIN product p ON oi.product_id = p.product_id " +
                        "WHERE oi.order_id=?")) {
                    itemPst.setInt(1, orderId);
                    try (ResultSet itemRs = itemPst.executeQuery()) {
                        boolean firstRow = true;
                        while (itemRs.next()) {
                            String productName = itemRs.getString("product_name");
                            int qty = itemRs.getInt("quantity");
                            double price = itemRs.getDouble("price");

                            out.println("<tr>");
                            if (firstRow) {
                                out.println("<td rowspan='" + productCount + "'>" + slNo + "</td>");
                                slNo++;
                                out.println("<td rowspan='" + productCount + "'>" + customerName + "</td>");
                                out.println("<td rowspan='" + productCount + "'>" + orderDate + "</td>");
                                out.println("<td rowspan='" + productCount + "'>" + deliveryAddress + "</td>");
                                out.println("<td rowspan='" + productCount + "'>" + orderBuilding + "</td>");
                                out.println("<td rowspan='" + productCount + "'>" + orderPin + "</td>");
                            }
                            out.println("<td>" + productName + "</td>");
                            out.println("<td>" + qty + "</td>");
                            out.println("<td>Rs." + price + "</td>");
                            if (firstRow) {
                                out.println("<td rowspan='" + productCount + "'>Rs." + total + "</td>");
                                out.println("<td rowspan='" + productCount + "'>" + status + "</td>");
                                out.println("<td rowspan='" + productCount + "'>");
                                out.println("<form method='get' action='pendingCustomerOrders'>");
                                out.println("<input type='hidden' name='shipOrder' value='" + orderId + "'>");
                                out.println("<input type='submit' class='ship-btn' value='Mark as Shipped'>");
                                out.println("</form>");
                                out.println("</td>");
                                firstRow = false;
                            }
                            out.println("</tr>");
                        }
                    }
                }
            }

            out.println("</table>");
            out.println("</body></html>");

        } catch (Exception e) {
            e.printStackTrace();
            out.println("<p style='color:red; text-align:center;'>Error loading pending orders.</p>");
        } finally {
            try { if (rs != null) rs.close(); } catch (Exception e) {}
            try { if (pst != null) pst.close(); } catch (Exception e) {}
            try { if (con != null) con.close(); } catch (Exception e) {}
        }
    }
}

package com.cardavue;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/orderHistory")
public class OrderHistory extends HttpServlet {
    private static final long serialVersionUID = 1L;

    final String driver = "com.mysql.cj.jdbc.Driver";
    final String url = "jdbc:mysql://localhost:3306/farm_flavour";
    final String user = "merin";
    final String password = "merin";

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("customer_id") == null) {
            response.sendRedirect("login");
            return;
        }

        int customerId = (int) session.getAttribute("customer_id");

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        out.println("<html><head><title>Order History</title>");
        out.println("<style>");
        out.println("table {border-collapse: collapse; width: 90%; margin: 20px auto;}");
        out.println("th, td {border: 1px solid #ccc; padding: 10px; text-align: center;}");
        out.println("th {background-color: #f2f2f2;}");
        out.println("h2 {text-align: center; margin-bottom: 10px;}");
        out.println(".go-back {text-align: right; width: 90%; margin: 0 auto 20px auto;}");
        out.println(".btn {padding: 8px 16px; background-color: #007bff; color: white; border: none; border-radius: 5px; cursor: pointer;}");
        out.println(".btn:hover {background-color: #0056b3;}");
        out.println("</style></head><body>");

        out.println("<h2>Your Order History</h2>");
        out.println("<div class='go-back'>");
        out.println("<button class='btn' onclick=\"window.location.href='customer'\">Go Back</button>");
        out.println("</div>");

        try {
            Class.forName(driver);
            Connection con = DriverManager.getConnection(url, user, password);

            String orderQuery = "SELECT * FROM orders WHERE customer_id=? ORDER BY order_date DESC";
            PreparedStatement pst = con.prepareStatement(orderQuery);
            pst.setInt(1, customerId);
            ResultSet rs = pst.executeQuery();

            boolean hasOrders = false;
            int orderCount = 1;

            while (rs.next()) {
                hasOrders = true;
                String orderDate = rs.getString("order_date");
                String status = rs.getString("order_status");
                double total = rs.getDouble("total_amount");
                int orderId = rs.getInt("order_id");

                out.println("<h3>Sl No: " + (orderCount++) +
                        " | Date: " + orderDate +
                        " | Status: " + status +
                        " | Total: Rs." + total + "</h3>");

                String itemQuery = "SELECT oi.quantity, oi.price, p.product_name " +
                        "FROM order_items oi JOIN product p ON oi.product_id = p.product_id " +
                        "WHERE oi.order_id=?";
                PreparedStatement itemPst = con.prepareStatement(itemQuery);
                itemPst.setInt(1, orderId);
                ResultSet itemRs = itemPst.executeQuery();

                out.println("<table>");
                out.println("<tr><th>Product</th><th>Quantity</th><th>Unit Price</th><th>Total</th></tr>");
                while (itemRs.next()) {
                    String productName = itemRs.getString("product_name");
                    int qty = itemRs.getInt("quantity");
                    double price = itemRs.getDouble("price");
                    double itemTotal = qty * price;

                    out.println("<tr>");
                    out.println("<td>" + productName + "</td>");
                    out.println("<td>" + qty + "</td>");
                    out.println("<td>Rs." + price + "</td>");
                    out.println("<td>Rs." + itemTotal + "</td>");
                    out.println("</tr>");
                }
                out.println("</table><br>");

                itemRs.close();
                itemPst.close();
            }

            if (!hasOrders) {
                out.println("<p style='text-align:center;'>You have no past orders.</p>");
            }

            rs.close();
            pst.close();
            con.close();

        } catch (Exception e) {
            e.printStackTrace();
            out.println("<p style='color:red; text-align:center;'>Error loading order history.</p>");
        }

        out.println("</body></html>");
    }
}

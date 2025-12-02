package com.cardavue;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/customerOrders")
public class CustomerOrders extends HttpServlet {
    private static final long serialVersionUID = 1L;

    final String driver = "com.mysql.cj.jdbc.Driver";
    final String url = "jdbc:mysql://localhost:3306/farm_flavour";
    final String user = "merin";
    final String password = "merin";

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        out.println("<html><head><title>All Customer Orders</title>");
        out.println("<style>");
        out.println("body {font-family: Arial, sans-serif; background: #f9f9f9; margin: 0; padding: 20px;}");
        out.println("h2 {text-align: center; color: #2c3e50; margin-bottom: 20px;}");
        out.println("table {border-collapse: collapse; width: 98%; margin: 20px auto; background: white; border-radius: 8px; overflow: hidden; box-shadow: 0px 4px 8px rgba(0,0,0,0.1);}");
        out.println("th, td {padding: 10px; text-align: center; border: 1px solid #ddd;}");
        out.println("th {background-color: #2980b9; color: white;}");
        out.println("tr:nth-child(even) {background-color: #f2f2f2;}");
        out.println("tr:hover {background-color: #eaf2f8;}");
        out.println("</style></head><body>");

        out.println("<h2>All Customer Orders</h2>");
        out.println("<table>");
        out.println("<tr>"
                + "<th>Sl No</th>"
                + "<th>Customer</th>"
                + "<th>Date</th>"
                + "<th>Product</th>"
                + "<th>Quantity</th>"
                + "<th>Unit Price </th>"
                + "<th>Total Price</th>"
                + "<th>Status</th>"
                + "</tr>");

        try {
            Class.forName(driver);
            Connection con = DriverManager.getConnection(url, user, password);

            String countQuery = "SELECT COUNT(*) AS total_orders FROM orders";
            PreparedStatement countPst = con.prepareStatement(countQuery);
            ResultSet countRs = countPst.executeQuery();
            int slNo = 1;
            
            countRs.close();
            countPst.close();

            // Fetch all orders
            String orderQuery = "SELECT o.order_id, o.order_date, o.order_status, o.total_amount, c.customer_name " +
                                "FROM orders o JOIN customers c ON o.customer_id = c.customer_id " +
                                "ORDER BY o.order_date DESC";
            PreparedStatement pst = con.prepareStatement(orderQuery);
            ResultSet rs = pst.executeQuery();

            boolean hasOrders = false;

            while (rs.next()) {
                hasOrders = true;
                int orderId = rs.getInt("order_id");
                String orderDate = rs.getString("order_date");
                String status = rs.getString("order_status");
                double total = rs.getDouble("total_amount");
                String customerName = rs.getString("customer_name");

               
                String productCountQuery = "SELECT COUNT(*) AS product_count FROM order_items WHERE order_id=?";
                PreparedStatement productCountPst = con.prepareStatement(productCountQuery);
                productCountPst.setInt(1, orderId);
                ResultSet productCountRs = productCountPst.executeQuery();
                int productCount = 0;
                if (productCountRs.next()) {
                    productCount = productCountRs.getInt("product_count");
                }
                productCountRs.close();
                productCountPst.close();

                
                String itemQuery = "SELECT oi.quantity, oi.price, p.product_name " +
                                   "FROM order_items oi JOIN product p ON oi.product_id = p.product_id " +
                                   "WHERE oi.order_id=?";
                PreparedStatement itemPst = con.prepareStatement(itemQuery);
                itemPst.setInt(1, orderId);
                ResultSet itemRs = itemPst.executeQuery();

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
                    }
                    out.println("<td>" + productName + "</td>");
                    out.println("<td>" + qty + "</td>");
                    out.println("<td>Rs." + price + "</td>");
                    if (firstRow) {
                        out.println("<td rowspan='" + productCount + "'>Rs." + total + "</td>");
                        out.println("<td rowspan='" + productCount + "'>" + status + "</td>");
                        firstRow = false;
                    }
                    out.println("</tr>");
                }

                itemRs.close();
                itemPst.close();
            }

            if (!hasOrders) {
                out.println("<tr><td colspan='8' style='color:#e74c3c;'>No orders found.</td></tr>");
            }

            out.println("</table>");
            rs.close();
            pst.close();
            con.close();

        } catch (Exception e) {
            e.printStackTrace();
            out.println("<p style='color:red; text-align:center;'>Error loading customer orders.</p>");
        }

        out.println("</body></html>");
    }
}

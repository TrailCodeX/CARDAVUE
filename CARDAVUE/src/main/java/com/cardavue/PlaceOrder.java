package com.cardavue;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/placeOrder")
public class PlaceOrder extends HttpServlet {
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

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        out.println("<!DOCTYPE html>");
        out.println("<html><head><title>Place Order</title>");
        out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
        out.println("<style>");
        out.println("body{font-family:'Segoe UI',Tahoma,sans-serif;background:#f4f6f9;margin:0;padding:0;}");
        out.println(".container{max-width:500px;margin:60px auto;background:white;padding:30px;border-radius:12px;box-shadow:0 4px 12px rgba(0,0,0,0.1);}");
        out.println("h2{text-align:center;margin-bottom:20px;color:#333;}");
        out.println("label{display:block;margin-bottom:8px;font-weight:500;color:#111;}");
        out.println("input,textarea,select{width:100%;padding:10px;margin-bottom:15px;border:1px solid #ccc;border-radius:6px;font-size:15px;}");
        out.println("input:focus,textarea:focus,select:focus{border-color:#007bff;outline:none;}");
        out.println("input[type=submit]{background:black;color:white;font-weight:bold;cursor:pointer;transition:0.3s;border:none;}");
        out.println("input[type=submit]:hover{background:#007bff;}");
        out.println("</style>");
        out.println("</head><body>");

        out.println("<div class='container'>");
        out.println("<h2>Confirm Your Order</h2>");
        out.println("<form method='post' action='placeOrder'>");

        out.println("<label>Customer Name:</label>");
        out.println("<input type='text' name='customerName' required placeholder='Enter your name'>");

        out.println("<label>Building Name:</label>");
        out.println("<input type='text' name='building' required placeholder='Enter your building name'>");

        out.println("<label>PIN Code:</label>");
        out.println("<input type='text' name='pin' required pattern='[0-9]{6}' placeholder='Enter 6-digit PIN'>");

        out.println("<label>Delivery Address:</label>");
        out.println("<textarea name='address' rows='4' required placeholder='Enter your delivery address'></textarea>");

        out.println("<label>Payment Method:</label>");
        out.println("<select name='payment' required>");
        out.println("<option value='Cash'>Cash</option>");
        //out.println("<option value='Card'>Card</option>");
        //out.println("<option value='UPI'>UPI</option>");
        out.println("</select>");

        out.println("<input type='submit' value='Place Order'/>");
        out.println("</form>");
        out.println("</div>");

        out.println("</body></html>");
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("customer_id") == null) {
            response.sendRedirect("login");
            return;
        }

        int customerId = (int) session.getAttribute("customer_id");
        String customerName = request.getParameter("customerName");
        String building = request.getParameter("building");
        String pin = request.getParameter("pin");
        String address = request.getParameter("address");
        String payment = request.getParameter("payment");

        Connection con = null;
        PreparedStatement pst = null;
        ResultSet rs = null;

        try {
            Class.forName(driver);
            con = DriverManager.getConnection(url, user, password);
            con.setAutoCommit(false);

            String totalQuery = "SELECT SUM(c.quantity * p.product_price) AS total " +
                    "FROM cart c JOIN product p ON c.product_id=p.product_id WHERE c.customer_id=?";
            pst = con.prepareStatement(totalQuery);
            pst.setInt(1, customerId);
            rs = pst.executeQuery();
            double totalAmount = 0;
            if (rs.next()) totalAmount = rs.getDouble("total");
            totalAmount += 60;
            rs.close();
            pst.close();

            String insertOrder = "INSERT INTO orders (customer_id, customer_name, delivery_address, order_building, order_pin, total_amount, payment_method, order_status, order_date) VALUES (?, ?, ?, ?, ?, ?, ?, 'Placed', NOW())";
            pst = con.prepareStatement(insertOrder, Statement.RETURN_GENERATED_KEYS);
            pst.setInt(1, customerId);
            pst.setString(2, customerName);
            pst.setString(3, address);
            pst.setString(4, building);
            pst.setString(5, pin);
            pst.setDouble(6, totalAmount);
            pst.setString(7, payment);
            pst.executeUpdate();
            rs = pst.getGeneratedKeys();
            int orderId = 0;
            if (rs.next()) orderId = rs.getInt(1);
            rs.close();
            pst.close();

            String cartQuery = "SELECT c.product_id, p.grade_id, c.quantity, p.product_price, p.product_quantity " +
                    "FROM cart c JOIN product p ON c.product_id=p.product_id WHERE c.customer_id=?";
            pst = con.prepareStatement(cartQuery);
            pst.setInt(1, customerId);
            rs = pst.executeQuery();

            String insertItem = "INSERT INTO order_items (order_id, product_id, grade_id, quantity, price) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement itemPst = con.prepareStatement(insertItem);

            String updateStock = "UPDATE product SET product_quantity = product_quantity - ? WHERE product_id=? AND product_quantity >= ?";
            PreparedStatement stockPst = con.prepareStatement(updateStock);

            while (rs.next()) {
                int productId = rs.getInt("product_id");
                int gradeId = rs.getInt("grade_id");
                int qty = rs.getInt("quantity");
                double unitPrice = rs.getDouble("product_price");
                int currentStock = rs.getInt("product_quantity");

                if (currentStock < qty) {
                    con.rollback();
                    response.setContentType("text/html");
                    PrintWriter out = response.getWriter();
                    out.println("<script>alert('Not enough stock for product ID: " + productId + "'); window.location='customer';</script>");
                    return;
                }

                itemPst.setInt(1, orderId);
                itemPst.setInt(2, productId);
                itemPst.setInt(3, gradeId);
                itemPst.setInt(4, qty);
                itemPst.setDouble(5, unitPrice);
                itemPst.addBatch();

                stockPst.setInt(1, qty);
                stockPst.setInt(2, productId);
                stockPst.setInt(3, qty);
                stockPst.addBatch();
            }

            itemPst.executeBatch();
            stockPst.executeBatch();
            itemPst.close();
            stockPst.close();
            rs.close();
            pst.close();

            String clearCart = "DELETE FROM cart WHERE customer_id=?";
            pst = con.prepareStatement(clearCart);
            pst.setInt(1, customerId);
            pst.executeUpdate();
            pst.close();

            con.commit();
            con.close();

            response.setContentType("text/html");
            PrintWriter out = response.getWriter();
            out.println("<script>alert('Order placed successfully!'); window.location='customer';</script>");

        } catch (Exception e) {
            try {
                if (con != null) con.rollback();
            } catch (SQLException se) {
                se.printStackTrace();
            }
            e.printStackTrace();
            response.setContentType("text/html");
            PrintWriter out = response.getWriter();
            out.println("<script>alert('Something went wrong while placing your order. Please try again.'); window.location='customer';</script>");
        } finally {
            try { if (rs != null) rs.close(); } catch (Exception e) {}
            try { if (pst != null) pst.close(); } catch (Exception e) {}
            try { if (con != null) con.close(); } catch (Exception e) {}
        }
    }
}

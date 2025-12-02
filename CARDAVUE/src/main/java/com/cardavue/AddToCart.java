package com.cardavue;

import java.io.IOException;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/addToCart")
public class AddToCart extends HttpServlet {
    private static final long serialVersionUID = 1L;

    final String driver = "com.mysql.cj.jdbc.Driver";
    final String url = "jdbc:mysql://localhost:3306/farm_flavour";
    final String user = "merin";
    final String password = "merin";

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("customer_id") == null) {
            response.sendRedirect("login");
            return;
        }

        int customerId = (int) session.getAttribute("customer_id");
        String productIdStr = request.getParameter("productId");
        String quantityStr = request.getParameter("quantity");

        if (productIdStr == null || quantityStr == null || productIdStr.isEmpty() || quantityStr.isEmpty()) {
            response.sendRedirect("customer?error=missingProductOrQuantity");
            return;
        }

        int productId = Integer.parseInt(productIdStr);
        int quantity = Integer.parseInt(quantityStr);

        try {
            Class.forName(driver);
            Connection conn = DriverManager.getConnection(url, user, password);

            PreparedStatement pst = conn.prepareStatement(
                "SELECT product_quantity FROM product WHERE product_id=?"
            );
            pst.setInt(1, productId);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                float availableQty = rs.getFloat("product_quantity");
                if (quantity > availableQty) {
                    rs.close();
                    pst.close();
                    conn.close();
                    response.sendRedirect("customer?error=exceedsStock");
                    return;
                }
            } else {
                rs.close();
                pst.close();
                conn.close();
                response.sendRedirect("customer?error=productNotFound");
                return;
            }

            String sql = "INSERT INTO cart (customer_id, product_id, quantity) VALUES (?, ?, ?) "
                       + "ON DUPLICATE KEY UPDATE quantity = quantity + ?";
            pst = conn.prepareStatement(sql);
            pst.setInt(1, customerId);
            pst.setInt(2, productId);
            pst.setInt(3, quantity);
            pst.setInt(4, quantity);
            pst.executeUpdate();

            rs.close();
            pst.close();
            conn.close();

            response.sendRedirect("viewCart");

        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            response.sendRedirect("customer?error=databaseError");
        }
    }
}

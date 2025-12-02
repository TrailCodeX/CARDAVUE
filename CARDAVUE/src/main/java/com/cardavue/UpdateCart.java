package com.cardavue;

import java.io.IOException;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/updateCartQuantity")
public class UpdateCart extends HttpServlet {
    private static final long serialVersionUID = 1L;

    final String driver = "com.mysql.cj.jdbc.Driver";
    final String url = "jdbc:mysql://localhost:3306/farm_flavour";
    final String user = "merin";
    final String password = "merin";

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if(session == null || session.getAttribute("customer_id") == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Not logged in");
            return;
        }

        int customerId = (int) session.getAttribute("customer_id");
        String productIdStr = request.getParameter("productId");
        String quantityStr = request.getParameter("quantity");

        if(productIdStr == null || quantityStr == null || productIdStr.isEmpty() || quantityStr.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing parameters");
            return;
        }

        int productId = Integer.parseInt(productIdStr);
        double quantity = Double.parseDouble(quantityStr);

        try {
            Class.forName(driver);
            Connection conn = DriverManager.getConnection(url, user, password);

            // Check available stock
            PreparedStatement pst1 = conn.prepareStatement("SELECT product_quantity FROM product WHERE product_id=?");
            pst1.setInt(1, productId);
            ResultSet rs = pst1.executeQuery();
            if(rs.next()) {
                double maxQty = rs.getDouble("product_quantity");
                if(quantity > maxQty) {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Maximum quantity is " + maxQty);
                    rs.close();
                    pst1.close();
                    conn.close();
                    return;
                }
            }
            rs.close();
            pst1.close();

            // Update cart quantity
            PreparedStatement pst = conn.prepareStatement("UPDATE cart SET quantity=? WHERE customer_id=? AND product_id=?");
            pst.setDouble(1, quantity);
            pst.setInt(2, customerId);
            pst.setInt(3, productId);
            pst.executeUpdate();
            pst.close();
            conn.close();

            response.setStatus(HttpServletResponse.SC_OK); // success
        } catch(Exception e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }
}

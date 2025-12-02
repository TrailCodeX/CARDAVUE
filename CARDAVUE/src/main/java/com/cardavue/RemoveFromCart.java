package com.cardavue;

import java.io.IOException;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/removeFromCart")
public class RemoveFromCart extends HttpServlet {
    private static final long serialVersionUID = 1L;

    final String driver = "com.mysql.cj.jdbc.Driver";
    final String url = "jdbc:mysql://localhost:3306/farm_flavour";
    final String user = "merin";
    final String password = "merin";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String cartIdParam = request.getParameter("cartId");

        if (cartIdParam == null) {
            response.sendRedirect("viewCart?error=Missing cartId");
            return;
        }

        try {
            int cartId = Integer.parseInt(cartIdParam);

            Class.forName(driver);
            try (Connection con = DriverManager.getConnection(url, user, password)) {
                PreparedStatement ps = con.prepareStatement("DELETE FROM cart WHERE cart_id=?");
                ps.setInt(1, cartId);
                int deleted = ps.executeUpdate();

                if (deleted > 0) {
                    response.sendRedirect("viewCart?message=Item removed from cart");
                } else {
                    response.sendRedirect("viewCart?error=Failed to remove item");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("viewCart?error=" + e.getMessage());
        }
    }
}

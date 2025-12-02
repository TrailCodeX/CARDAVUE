package com.cardavue;

import java.io.IOException;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/productSave")
public class ProductSave extends HttpServlet {

    private static final long serialVersionUID = 1L;
    final String driver = "com.mysql.cj.jdbc.Driver";
    final String url = "jdbc:mysql://localhost:3306/farm_flavour";
    final String user = "merin";
    final String password = "merin";

    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        try (Connection con = DriverManager.getConnection(url, user, password)) {
            Class.forName(driver);

            String productName = request.getParameter("productName");
            float productPrice = Float.parseFloat(request.getParameter("productPrice"));
            String productGrade = request.getParameter("productGrade");
            float productQty = Float.parseFloat(request.getParameter("productQty"));

            int gradeId = 0;

            // 1️⃣ Check if grade exists
            try (PreparedStatement pst = con.prepareStatement("SELECT grade_id FROM grade WHERE grade_name=?")) {
                pst.setString(1, productGrade);
                try (ResultSet rs = pst.executeQuery()) {
                    if (rs.next()) {
                        gradeId = rs.getInt("grade_id");
                    }
                }
            }

            // 2️⃣ Insert grade if not exists
            if (gradeId == 0) {
                try (PreparedStatement pst = con.prepareStatement(
                        "INSERT INTO grade(grade_name) VALUES(?)", Statement.RETURN_GENERATED_KEYS)) {
                    pst.setString(1, productGrade);
                    pst.executeUpdate();
                    try (ResultSet rs = pst.getGeneratedKeys()) {
                        if (rs.next()) {
                            gradeId = rs.getInt(1);
                        }
                    }
                }
            }

            // 3️⃣ Insert product using grade_id
            try (PreparedStatement pst = con.prepareStatement(
                    "INSERT INTO product(product_name, product_price, grade_id, product_quantity) VALUES (?,?,?,?)")) {
                pst.setString(1, productName);
                pst.setFloat(2, productPrice);
                pst.setInt(3, gradeId);
                pst.setFloat(4, productQty);
                pst.executeUpdate();
            }

            // Redirect to product page
            response.sendRedirect("product");

        } catch (IOException | SQLException | ClassNotFoundException ex) {
            ex.printStackTrace();
        }
    }
}

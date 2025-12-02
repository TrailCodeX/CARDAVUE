package com.cardavue;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/updateProduct")
@MultipartConfig(maxFileSize = 16177215) // 16MB max
public class ProductUpdate extends HttpServlet {

    private static final long serialVersionUID = 1L;
    final String driver = "com.mysql.cj.jdbc.Driver";
    final String url = "jdbc:mysql://localhost:3306/farm_flavour?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    final String user = "merin";
    final String password = "merin";

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            Class.forName(driver);
            Connection con = DriverManager.getConnection(url, user, password);

            int productId = Integer.parseInt(request.getParameter("productId"));
            String productName = request.getParameter("productName");
            float productPrice = Float.parseFloat(request.getParameter("productPrice"));
            int gradeId = Integer.parseInt(request.getParameter("gradeId"));
            float productQty = Float.parseFloat(request.getParameter("productQty"));
            Part filePart = request.getPart("productImage"); // uploaded image

            String updateQuery;
            PreparedStatement pst;

            if (filePart != null && filePart.getSize() > 0) {
                // Update including image
                updateQuery = "UPDATE product SET product_name=?, product_price=?, grade_id=?, product_quantity=?, product_image=? WHERE product_id=?";
                pst = con.prepareStatement(updateQuery);
                pst.setString(1, productName);
                pst.setFloat(2, productPrice);
                pst.setInt(3, gradeId);
                pst.setFloat(4, productQty);
                InputStream inputStream = filePart.getInputStream();
                pst.setBlob(5, inputStream);
                pst.setInt(6, productId);
            } else {
                // Update without changing image
                updateQuery = "UPDATE product SET product_name=?, product_price=?, grade_id=?, product_quantity=? WHERE product_id=?";
                pst = con.prepareStatement(updateQuery);
                pst.setString(1, productName);
                pst.setFloat(2, productPrice);
                pst.setInt(3, gradeId);
                pst.setFloat(4, productQty);
                pst.setInt(5, productId);
            }

            pst.executeUpdate();
            pst.close();
            con.close();

            response.sendRedirect("product"); // redirect back to product page

        } catch (Exception ex) {
            ex.printStackTrace();
            response.getWriter().println("Error updating product: " + ex.getMessage());
        }
    }
}

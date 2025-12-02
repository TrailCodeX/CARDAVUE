package com.cardavue;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/editProduct")
@MultipartConfig(maxFileSize = 16177215)
public class ProductEdit extends HttpServlet {
    private static final long serialVersionUID = 1L;
    final String driver = "com.mysql.cj.jdbc.Driver";
    final String url = "jdbc:mysql://localhost:3306/farm_flavour";
    final String user = "merin";
    final String password = "merin";

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        doPost(request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();
        HttpSession session = request.getSession(false);
        String name = (session != null) ? (String) session.getAttribute("user") : "Admin";

        Connection con = null;
        PreparedStatement pst = null;
        ResultSet rs = null;

        try {
            Class.forName(driver);
            con = DriverManager.getConnection(url, user, password);
            int pid = Integer.parseInt(request.getParameter("productId"));

            pst = con.prepareStatement("SELECT product_name, product_price, grade_id, product_quantity, product_image FROM product WHERE product_id=?");
            pst.setInt(1, pid);
            rs = pst.executeQuery();

            if (!rs.next()) {
                out.println("<script>alert('Product not found'); window.location.href='product';</script>");
                return;
            }

            String productName = rs.getString("product_name");
            double productPrice = rs.getDouble("product_price");
            int currentGradeId = rs.getInt("grade_id");
            double productQty = rs.getDouble("product_quantity");
            boolean hasImage = rs.getBytes("product_image") != null;

            out.println("<html><head><title>Edit Product</title>");
            out.println("<style>");
            out.println("body {font-family: Arial, sans-serif; background-color:#f9f9f9; padding:20px;}");
            out.println("h1, h2 {text-align:center; color:#333;}");
            out.println("form {background-color:white; padding:20px; border-radius:8px; width:400px; margin:0 auto; box-shadow:0 0 10px rgba(0,0,0,0.1);}");
            out.println("input[type=text], input[type=file], select {width:100%; padding:8px; margin:10px 0; border:1px solid #ccc; border-radius:4px;}");
            out.println("input[type=submit] {background-color:#007BFF; color:white; padding:10px 20px; border:none; border-radius:5px; cursor:pointer; width:100%;}");
            out.println("input[type=submit]:hover {background-color:#0056b3;}");
            out.println("img {display:block; margin:10px auto; border-radius:4px;}");
            out.println("</style></head><body>");

            out.println("<h1>Welcome " + name + "</h1>");
            out.println("<h2>Update Product</h2>");
            out.println("<form method='post' action='updateProduct' enctype='multipart/form-data'>");
            out.println("<input type='hidden' name='productId' value='" + pid + "'>");
            out.println("Product Name:<input type='text' name='productName' value='" + productName + "' required>");
            out.println("Product Price:<input type='text' name='productPrice' value='" + productPrice + "' required>");
            out.println("Grade:<select name='gradeId' required>");
            Statement stmt = con.createStatement();
            ResultSet rsGrades = stmt.executeQuery("SELECT grade_id, grade_name FROM grade");
            while (rsGrades.next()) {
                int gradeId = rsGrades.getInt("grade_id");
                String gradeName = rsGrades.getString("grade_name");
                String selected = (gradeId == currentGradeId) ? "selected" : "";
                out.println("<option value='" + gradeId + "' " + selected + ">" + gradeName + "</option>");
            }
            rsGrades.close();
            stmt.close();
            out.println("</select>");
            out.println("Quantity:<input type='text' name='productQty' value='" + productQty + "' required>");
            out.println("Current Image:<br>");
            if (hasImage) {
                out.println("<img src='imageServlet?productId=" + pid + "' width='150' height='150' style='object-fit:cover;'>");
            } else {
                out.println("<img src='images/default-product.jpg' width='150' height='150' style='object-fit:cover;'>");
            }
            out.println("Upload New Image:<input type='file' name='productImage' accept='image/*'>");
            out.println("<input type='submit' value='Update'>");
            out.println("</form>");
            out.println("</body></html>");

        } catch (ClassNotFoundException | SQLException ex) {
            ex.printStackTrace();
        } finally {
            try {
                if (rs != null) rs.close();
                if (pst != null) pst.close();
                if (con != null) con.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}

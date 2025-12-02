package com.cardavue;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/ourProducts")
public class OurProducts extends HttpServlet {
    private static final long serialVersionUID = 1L;

    final String driver = "com.mysql.cj.jdbc.Driver";
    final String url = "jdbc:mysql://localhost:3306/farm_flavour";
    final String user = "merin";
    final String password = "merin";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();
        generateHTML(out, request);
    }

    private void generateHTML(PrintWriter out, HttpServletRequest request) {
        out.println("<!DOCTYPE html>");
        out.println("<html lang='en'>");
        out.println("<head>");
        out.println("<meta charset='UTF-8'>");
        out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
        out.println("<title>Our Products</title>");
        out.println("<link rel='stylesheet' type='text/css' href='css/products.css'>");
        out.println("</head>");
        out.println("<body>");
        out.println("<h1 style='text-align:center;'>Our Products</h1>");
        out.println("<div class='container' style='display:flex; flex-wrap:wrap; justify-content:center; gap:20px;'>");
        fetchAndDisplayProducts(out, request);
        out.println("</div>");
        out.println("</body>");
        out.println("</html>");
    }

    private void fetchAndDisplayProducts(PrintWriter out, HttpServletRequest request) {
        Connection con = null;
        PreparedStatement pst = null;
        ResultSet rs = null;

        try {
            Class.forName(driver);
            con = DriverManager.getConnection(url, user, password);

            String query = "SELECT p.product_id, p.product_name, g.grade_name, p.product_quantity, p.product_price " +
                           "FROM product p JOIN grade g ON p.grade_id = g.grade_id ORDER BY p.product_name";

            pst = con.prepareStatement(query);
            rs = pst.executeQuery();

            boolean hasProducts = false;
            while (rs.next()) {
                hasProducts = true;
                int productId = rs.getInt("product_id");
                String pname = rs.getString("product_name");
                String grade = rs.getString("grade_name");
                float qty = rs.getFloat("product_quantity");
                float price = rs.getFloat("product_price");

                String imageUrl = "imageServlet?productId=" + productId;

                out.println("<div class='card' style='border:1px solid #ccc; border-radius:8px; padding:15px; width:250px; text-align:center;'>");
                out.println("<img src='" + imageUrl + "' alt='" + pname + "' style='width:100%; height:150px; object-fit:cover; border-radius:5px;' onerror=\"this.src='images/default-product.jpg'\">");
                out.println("<h3>" + pname + "</h3>");
                out.println("<p>Grade: <strong>" + grade + "</strong></p>");
                out.println("<p>Price: <strong>Rs " + String.format("%.2f", price) + " per kg</strong></p>");
                out.println("<p>Available: <strong>" + String.format("%.1f", qty) + " kg</strong></p>");

                
                if (qty <= 0) {
                    out.println("<p style='color:red; font-weight:bold;'>Out of Stock</p>");
                } else {
                    out.println("<form action='login.html' method='post'>"); 
                    out.println("<input type='hidden' name='productId' value='" + productId + "'>");
                    out.println("<input type='submit' value='Buy Now' style='background-color:blue;color:white;padding:8px 15px;border:none;border-radius:5px;cursor:pointer;'>");
                    out.println("</form>");
                }

                out.println("</div>");
            }

            if (!hasProducts) {
                out.println("<p style='text-align:center; margin:50px;'>No products available at the moment.</p>");
            }

        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
            out.println("<p style='color:red; text-align:center;'>Error: " + e.getMessage() + "</p>");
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

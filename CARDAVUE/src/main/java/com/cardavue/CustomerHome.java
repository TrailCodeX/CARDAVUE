package com.cardavue;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/customer")
public class CustomerHome extends HttpServlet {
    private static final long serialVersionUID = 1L;

    final String driver = "com.mysql.cj.jdbc.Driver";
    final String url = "jdbc:mysql://localhost:3306/farm_flavour";
    final String user = "merin";
    final String password = "merin";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doPost(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login");
            return;
        }

        String name = (String) session.getAttribute("user");
        generateHTML(out, name, request);
    }

    private void generateHTML(PrintWriter out, String name, HttpServletRequest request) {
        out.println("<!DOCTYPE html>");
        out.println("<html lang='en'>");
        out.println("<head>");
        out.println("<meta charset='UTF-8'>");
        out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
        out.println("<title>Customer Home</title>");
        out.println("<link rel='stylesheet' type='text/css' href='css/customerHome.css'>");
        out.println("<style>");
        out.println("body { font-family: Arial, sans-serif; margin: 0; padding: 20px; background-color: #f5f5f5; }");
        out.println(".header { text-align: center; margin-bottom: 30px; }");
        out.println(".user-info { background: #4CAF50; color: white; padding: 15px; border-radius: 5px; margin-bottom: 20px; }");
        out.println(".container { display: flex; flex-wrap: wrap; gap: 20px; justify-content: center; }");
        out.println(".card { background: white; border-radius: 10px; padding: 20px; box-shadow: 0 4px 8px rgba(0,0,0,0.1); width: 300px; }");
        out.println(".img-box { text-align: center; margin-bottom: 15px; }");
        out.println(".img-box img { max-width: 100%; height: 200px; object-fit: cover; border-radius: 5px; }");
        out.println(".card h3 { color: #333; margin: 10px 0; text-align: center; }");
        out.println(".card p { margin: 8px 0; color: #666; }");
        out.println(".grade { font-weight: bold; color: #2196F3; }");
        out.println(".price { font-weight: bold; color: #FF9800; font-size: 1.1em; }");
        out.println(".qty { color: #4CAF50; }");
        out.println(".actions { margin-top: 15px; display: flex; gap: 10px; justify-content: center; flex-wrap: wrap; }");
        out.println(".btn { padding: 10px 15px; border: none; border-radius: 5px; cursor: pointer; font-weight: bold; transition: all 0.3s; }");
        out.println(".btn-cart { background-color: #2196F3; color: white; }");
        out.println(".btn-cart:hover { background-color: #1976D2; }");
        out.println(".btn-buy { background-color: #FF5722; color: white; }");
        out.println(".btn-buy:hover { background-color: #E64A19; }");
        out.println(".out-of-stock { color: red; font-weight: bold; text-align: center; }");
        out.println(".navigation { text-align: center; margin-bottom: 20px; }");
        out.println(".nav-btn { background-color: #333; color: white; padding: 10px 20px; text-decoration: none; border-radius: 5px; margin: 0 5px; }");
        out.println(".nav-btn:hover { background-color: #555; }");
        out.println("</style>");
        out.println("</head>");
        out.println("<body>");
        out.println("<div class='header'>");
        out.println("<div class='user-info'>");
        out.println("<h1>Welcome, " + name + "!</h1>");
        out.println("<p>Explore our fresh farm products</p>");
        out.println("</div>");
        out.println("<div class='navigation'>");
        out.println("<a href='viewCart' class='nav-btn'>View Cart</a>");
        out.println("<a href='orderHistory' class='nav-btn'>Order History</a>");
        //out.println("<a href='profile' class='nav-btn'>My Profile</a>");
        out.println("<a href='index.html' class='nav-btn'>Logout</a>");
        out.println("</div>");
        out.println("<h2>Available Products</h2>");
        out.println("</div>");
        out.println("<div class='container'>");
        fetchAndDisplayProducts(out, request);
        out.println("</div>");
        out.println("</body></html>");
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

                out.println("<div class='card'>");
                out.println("<div class='img-box'>");
                out.println("<img src='" + imageUrl + "' alt='" + pname + "' onerror=\"this.src='images/default-product.jpg'\">");
                out.println("</div>");
                out.println("<h3>" + pname + "</h3>");
                out.println("<p class='grade'>Grade: " + grade + "</p>");
                out.println("<p class='price'>Rs" + String.format("%.2f", price) + " per kg</p>");
                out.println("<p class='qty'>Available: " + String.format("%.1f", qty) + " kg</p>");
                out.println("<div class='actions'>");

                if (qty > 0) {
                    out.println("<form action='" + request.getContextPath() + "/addToCart' method='post'>");
                    out.println("<input type='hidden' name='productId' value='" + productId + "'/>");
                    out.println("<input type='hidden' name='quantity' value='1' min='1' max='" + (int) qty + "' required/>");
                    out.println("<input type='submit' value='Add to Cart' class='btn btn-cart'/>");
                    out.println("</form>");

                    out.println("<form action='buyNow' method='post' style='margin: 0;'>");
                    out.println("<input type='hidden' name='productId' value='" + productId + "'/>");
                    out.println("<input type='hidden' name='quantity' value='10'/>");
                    out.println("<input type='submit' value='Buy Now' class='btn btn-buy'/>");
                    out.println("</form>");
                } else {
                    out.println("<p class='out-of-stock'>Out of Stock</p>");
                }
                out.println("</div>");
                out.println("</div>");
            }

            if (!hasProducts) {
                out.println("<div style='text-align: center; width: 100%; margin: 50px 0;'>");
                out.println("<h3>No products available at the moment</h3>");
                out.println("<p>Please check back later!</p>");
                out.println("</div>");
            }

        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
            out.println("<div style='color: red; text-align: center; margin: 50px;'>");
            out.println("<h3>Error</h3>");
            out.println("<p>" + e.getMessage() + "</p>");
            out.println("</div>");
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

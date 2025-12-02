package com.cardavue;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/availableProducts")
public class ProductsAvailable extends HttpServlet {
    private static final long serialVersionUID = 1L;

    final String driver = "com.mysql.cj.jdbc.Driver";
    final String url = "jdbc:mysql://localhost:3306/farm_flavour?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    final String user = "merin";
    final String password = "merin";

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        try (PrintWriter out = response.getWriter()) {
            Class.forName(driver);
            try (Connection con = DriverManager.getConnection(url, user, password)) {

                String query = "SELECT p.product_name, g.grade_name, p.product_quantity " +
                               "FROM product p " +
                               "LEFT JOIN grade g ON p.grade_id = g.grade_id " +
                               "ORDER BY p.product_name";

                try (PreparedStatement pst = con.prepareStatement(query);
                     ResultSet rs = pst.executeQuery()) {

                    out.println("<html><head><title>Available Products</title>");
                    out.println("<style>");
                    out.println("body {font-family: Arial, sans-serif; background-color:#f5f5f5; margin:20px;}");
                    out.println("h2 {text-align:center; color:#007BFF;}");
                    out.println("table {border-collapse: collapse; width: 80%; margin: 0 auto; box-shadow: 0 0 10px rgba(0,0,0,0.1);}");
                    out.println("th, td {padding: 12px; border: 1px solid #ddd; text-align: center;}");
                    out.println("th {background-color: #007BFF; color: white;}");
                    out.println("tr:nth-child(even) {background-color: #f2f2f2;}");
                    out.println("tr:hover {background-color: #d1e7ff;}");
                    out.println("button {background-color:#007BFF; color:white; border:none; padding:10px 20px; cursor:pointer; font-size:16px; border-radius:5px;}");
                    out.println("button:hover {background-color:#0056b3;}");
                    out.println("a {text-decoration:none; display:block; width:200px; margin:20px auto;}");
                    out.println("p {text-align:center; font-weight:bold; color:red;}");
                    out.println("</style></head><body>");

                    out.println("<h2>Available Products</h2>");
                    out.println("<table>");
                    out.println("<tr><th>Product Name</th><th>Grade</th><th>Quantity</th></tr>");

                    boolean hasData = false;

                    while (rs.next()) {
                        hasData = true;
                        String productName = rs.getString("product_name");
                        String gradeName = rs.getString("grade_name") != null ? rs.getString("grade_name") : "N/A";
                        double qty = rs.getDouble("product_quantity");

                        out.println("<tr>");
                        out.println("<td>" + productName + "</td>");
                        out.println("<td>" + gradeName + "</td>");
                        out.println("<td>" + qty + " kg</td>");
                        out.println("</tr>");
                    }

                    out.println("</table>");

                    if (!hasData) {
                        out.println("<p>No products available!</p>");
                    }

                    out.println("<a href='sampleStatus'><button type='button'>Back</button></a>");
                    out.println("</body></html>");
                }

            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}

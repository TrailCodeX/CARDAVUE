package com.cardavue;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/checkStock")
public class CheckStock extends HttpServlet {
    private static final long serialVersionUID = 1L;

    final String driver = "com.mysql.cj.jdbc.Driver";
    final String url = "jdbc:mysql://localhost:3306/farm_flavour?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    final String user = "merin";
    final String password = "merin";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html");
        try (PrintWriter out = response.getWriter()) {
            Class.forName(driver);
            try (Connection con = DriverManager.getConnection(url, user, password)) {
                String query = "SELECT p.product_id, p.product_name, p.product_quantity, " +
                               "IFNULL(p.stock_limit, 50) AS stock_limit, " +
                               "IFNULL(g.grade_name, 'Not Set') AS grade_name " +
                               "FROM product p " +
                               "LEFT JOIN grade g ON p.grade_id = g.grade_id " +
                               "ORDER BY p.product_name";
                try (PreparedStatement pst = con.prepareStatement(query);
                     ResultSet rs = pst.executeQuery()) {

                    out.println("<html><head><title>Check Stock</title>");
                    out.println("<style>");
                    out.println("body { font-family: Arial, sans-serif; margin: 20px; }");
                    out.println("h2 { text-align: center; color: #007BFF; }");
                    out.println("table { border-collapse: collapse; width: 100%; margin: 20px 0; }");
                    out.println("th, td { padding: 10px; border: 1px solid #ddd; text-align: center; }");
                    out.println("th { background-color: #007BFF; color: white; }");
                    out.println(".low-stock { background-color: orange; color: white; font-weight: bold; }");
                    out.println(".low-stock:hover { background-color: darkorange; }");
                    out.println("input[type='number'] { padding: 5px; width: 80px; text-align: center; border-radius: 4px; border: 1px solid #ccc; }");
                    out.println("input[type='submit'] { background-color: #28a745; color: white; padding: 10px 20px; border: none; border-radius: 5px; cursor: pointer; font-weight: bold; margin-top: 15px; }");
                    out.println("input[type='submit']:hover { background-color: #218838; }");
                    out.println("</style>");
                    out.println("</head><body>");
                    out.println("<h2>Check Product Stock</h2>");
                    out.println("<form method='post' action='checkStock'>");
                    out.println("<table>");
                    out.println("<tr><th>Product Name</th><th>Grade</th><th>Available Quantity (kg)</th><th>Stock Limit (kg)</th><th>Set New Limit</th></tr>");

                    boolean hasData = false;
                    while (rs.next()) {
                        hasData = true;
                        int productId = rs.getInt("product_id");
                        String productName = rs.getString("product_name");
                        String grade = rs.getString("grade_name");
                        double quantity = rs.getDouble("product_quantity");
                        double stockLimit = rs.getDouble("stock_limit");

                        String rowClass = (quantity < stockLimit) ? "low-stock" : "";

                        out.println("<tr class='" + rowClass + "'>");
                        out.println("<td>" + productName + "</td>");
                        out.println("<td>" + grade + "</td>");
                        out.println("<td>" + quantity + "</td>");
                        out.println("<td>" + stockLimit + "</td>");
                        out.println("<td><input type='number' name='limit_" + productId + "' value='" + stockLimit + "' min='1' step='0.1'></td>");
                        out.println("</tr>");
                    }

                    if (!hasData) {
                        out.println("<tr><td colspan='5'>No products found</td></tr>");
                    }

                    out.println("</table>");
                    out.println("<div style='text-align:center; margin-top:15px;'>");
                    out.println("<input type='submit' value='Update Stock Limits'>");
                    out.println("</div>");
                    out.println("</form>");
                    out.println("</body></html>");

                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            Class.forName(driver);
            try (Connection con = DriverManager.getConnection(url, user, password)) {
                String fetchQuery = "SELECT product_id, IFNULL(stock_limit,50) AS stock_limit FROM product";
                try (PreparedStatement pst = con.prepareStatement(fetchQuery);
                     ResultSet rs = pst.executeQuery()) {

                    while (rs.next()) {
                        int productId = rs.getInt("product_id");
                        double stockLimit = rs.getDouble("stock_limit");
                        String paramName = "limit_" + productId;
                        String newLimitStr = request.getParameter(paramName);

                        if (newLimitStr != null && !newLimitStr.isEmpty()) {
                            stockLimit = Double.parseDouble(newLimitStr);
                        }

                        String updateQuery = "UPDATE product SET stock_limit=? WHERE product_id=?";
                        try (PreparedStatement updatePst = con.prepareStatement(updateQuery)) {
                            updatePst.setDouble(1, stockLimit);
                            updatePst.setInt(2, productId);
                            updatePst.executeUpdate();
                        }
                    }
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        response.setContentType("text/html");
        try (PrintWriter out = response.getWriter()) {
            out.println("<script type='text/javascript'>");
            out.println("alert('Stock updated successfully');");
            out.println("window.location.href='admin';");
            out.println("</script>");
        }
    }
}

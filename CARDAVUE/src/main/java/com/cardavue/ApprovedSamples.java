package com.cardavue;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/approvedSamples")
public class ApprovedSamples extends HttpServlet {
    private static final long serialVersionUID = 1L;
    final String driver = "com.mysql.cj.jdbc.Driver";
    final String url = "jdbc:mysql://localhost:3306/farm_flavour";
    final String user = "merin";
    final String password = "merin";

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();
        String sampleIdStr = request.getParameter("buyId");

        try {
            Class.forName(driver);
            Connection con = DriverManager.getConnection(url, user, password);

            if (sampleIdStr != null) {
                int sampleId = Integer.parseInt(sampleIdStr);

                PreparedStatement pstSample = con.prepareStatement(
                        "SELECT sample_name, grade_id, sample_qty FROM sample WHERE sample_id = ?");
                pstSample.setInt(1, sampleId);
                ResultSet rsSample = pstSample.executeQuery();

                if (rsSample.next()) {
                    String sampleName = rsSample.getString("sample_name");
                    int gradeId = rsSample.getInt("grade_id");
                    float sampleQty = rsSample.getFloat("sample_qty");

                    PreparedStatement pstProduct = con.prepareStatement(
                            "SELECT product_quantity FROM product WHERE product_name = ? AND grade_id = ?");
                    pstProduct.setString(1, sampleName);
                    pstProduct.setInt(2, gradeId);
                    ResultSet rsProduct = pstProduct.executeQuery();

                    if (rsProduct.next()) {
                        float currentQty = rsProduct.getFloat("product_quantity");
                        PreparedStatement updateProduct = con.prepareStatement(
                                "UPDATE product SET product_quantity = ? WHERE product_name = ? AND grade_id = ?");
                        updateProduct.setFloat(1, currentQty + sampleQty);
                        updateProduct.setString(2, sampleName);
                        updateProduct.setInt(3, gradeId);
                        updateProduct.executeUpdate();
                        updateProduct.close();
                    } else {
                        PreparedStatement insertProduct = con.prepareStatement(
                                "INSERT INTO product (product_name, grade_id, product_quantity) VALUES (?, ?, ?)");
                        insertProduct.setString(1, sampleName);
                        insertProduct.setInt(2, gradeId);
                        insertProduct.setFloat(3, sampleQty);
                        insertProduct.executeUpdate();
                        insertProduct.close();
                    }

                    PreparedStatement updateSample = con.prepareStatement(
                            "UPDATE sample SET sample_status = 'Buyed' WHERE sample_id = ?");
                    updateSample.setInt(1, sampleId);
                    updateSample.executeUpdate();
                    updateSample.close();
                }
                rsSample.close();
                pstSample.close();
            }

            PreparedStatement pst = con.prepareStatement(
                    "SELECT s.sample_id, s.sample_name, s.sample_qty, s.sample_price, s.sample_status, " +
                    "v.vendor_name, v.vendor_address, v.vendor_contact_no, g.grade_name " +
                    "FROM sample s " +
                    "JOIN vendors v ON s.vendor_id = v.vendor_id " +
                    "JOIN grade g ON s.grade_id = g.grade_id " +
                    "WHERE s.sample_status = 'Accepted' " +
                    "ORDER BY s.sample_id DESC");
            ResultSet rs = pst.executeQuery();

            if (!rs.isBeforeFirst()) {
                out.println("<script>alert('No approved samples available!');");
                out.println("window.location.href = 'sampleStatus';</script>");
                return;
            }

            out.println("<html><head><title>Approved Samples</title>");
            out.println("<style>");
            out.println("body {font-family: Arial, sans-serif; background: #f9f9f9; margin: 0; padding: 20px;}");
            out.println("h2 {text-align: center; color: #2c3e50; margin-bottom: 20px;}");
            out.println("table {border-collapse: collapse; width: 98%; margin: 20px auto; background: white; border-radius: 8px; overflow: hidden; box-shadow: 0px 4px 8px rgba(0,0,0,0.1);}");
            out.println("th, td {padding: 10px; text-align: center; border: 1px solid #ddd;}");
            out.println("th {background-color: #2980b9; color: white;}");
            out.println("tr:nth-child(even) {background-color: #f2f2f2;}");
            out.println("tr:hover {background-color: #eaf2f8;}");
            out.println("a.buy-btn {padding:6px 12px; background:#27ae60; color:white; border:none; border-radius:4px; text-decoration:none;}");
            out.println("a.buy-btn:hover {background:#2ecc71;}");
            out.println("button {padding:8px 16px; background:#2980b9; color:white; border:none; border-radius:4px; cursor:pointer;}");
            out.println("button:hover {background:#3498db;}");
            out.println("</style></head><body>");

            out.println("<h2>Approved Samples</h2>");
            out.println("<table>");
            out.println("<tr><th>ID</th><th>Vendor</th><th>Contact</th><th>Address</th><th>Sample</th><th>Grade</th><th>Qty</th>" +
                        "<th>Price (per kg)</th><th>Total</th><th>Status</th><th>Action</th></tr>");

            while (rs.next()) {
                float qty = rs.getFloat("sample_qty");
                float price = rs.getFloat("sample_price");
                float total = qty * price;

                out.println("<tr>");
                out.println("<td>" + rs.getInt("sample_id") + "</td>");
                out.println("<td>" + rs.getString("vendor_name") + "</td>");
                out.println("<td>" + rs.getString("vendor_contact_no") + "</td>");
                out.println("<td>" + rs.getString("vendor_address") + "</td>");
                out.println("<td>" + rs.getString("sample_name") + "</td>");
                out.println("<td>" + rs.getString("grade_name") + "</td>");
                out.println("<td>" + qty + "</td>");
                out.println("<td>" + price + "</td>");
                out.println("<td>" + total + "</td>");
                out.println("<td>" + rs.getString("sample_status") + "</td>");
                out.println("<td><a class='buy-btn' href='approvedSamples?buyId=" + rs.getInt("sample_id") + "'>Buy</a></td>");
                out.println("</tr>");
            }

            out.println("</table>");
            out.println("<div style='text-align:center; margin-top:20px;'>");
            out.println("<a href='admin'><button type='button'>Back to Home</button></a>");
            out.println("</div>");
            out.println("</body></html>");

            rs.close();
            pst.close();
            con.close();

        } catch (Exception ex) {
            ex.printStackTrace();
            out.println("<p style='color:red; text-align:center;'>Error: " + ex.getMessage() + "</p>");
        }
    }
}

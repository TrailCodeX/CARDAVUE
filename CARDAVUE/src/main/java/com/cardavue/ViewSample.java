package com.cardavue;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/viewSamples")
public class ViewSample extends HttpServlet {
    private static final long serialVersionUID = 1L;

    final String driver = "com.mysql.cj.jdbc.Driver";
    final String url = "jdbc:mysql://localhost:3306/farm_flavour";
    final String user = "merin";
    final String password = "merin";

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user_id") == null) {
            response.sendRedirect("login");
            return;
        }

        int userId = (Integer) session.getAttribute("user_id");

        response.setContentType("text/html");
        try (PrintWriter out = response.getWriter()) {
            Class.forName(driver);
            try (Connection con = DriverManager.getConnection(url, user, password)) {

                PreparedStatement pstVendor = con.prepareStatement(
                        "SELECT vendor_id, vendor_name FROM vendors WHERE user_id = ?"
                );
                pstVendor.setInt(1, userId);
                ResultSet rsVendor = pstVendor.executeQuery();
                if (!rsVendor.next()) {
                    out.println("<p style='color:red;'>Vendor not found for this user.</p>");
                    return;
                }
                int vendorId = rsVendor.getInt("vendor_id");
                String vendorName = rsVendor.getString("vendor_name");

                PreparedStatement pstSamples = con.prepareStatement(
                        "SELECT s.sample_id, s.sample_name, g.grade_name, s.sample_qty, s.sample_status " +
                        "FROM sample s " +
                        "JOIN grade g ON s.grade_id = g.grade_id " +
                        "WHERE s.vendor_id = ?"
                );
                pstSamples.setInt(1, vendorId);
                ResultSet rs = pstSamples.executeQuery();

                out.println("<!DOCTYPE html>");
                out.println("<html><head><title>View Sample Status</title>");
                out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
                out.println("<style>");
                out.println("*{margin:0;padding:0;box-sizing:border-box;}body{font-family:'Segoe UI',Tahoma,sans-serif;background:#f4f6f9;}");
                out.println(".dashboard{display:flex;min-height:100vh;}");
                out.println(".sidebar{width:280px;background:black;color:white;padding:25px;box-shadow:2px 0 10px rgba(0,0,0,0.1);position:fixed;height:100vh;}");
                out.println(".sidebar h2{margin-bottom:30px;font-size:24px;text-align:center;padding-bottom:15px;border-bottom:2px solid rgba(255,255,255,0.2);}");
                out.println(".sidebar a{display:block;color:white;text-decoration:none;padding:15px 20px;margin:5px 0;border-radius:8px;transition:all 0.3s ease;font-weight:500;}");
                out.println(".sidebar a:hover{background:rgba(255,255,255,0.2);transform:translateX(5px);}");
                out.println(".main{flex:1;margin-left:280px;padding:30px;}");
                out.println("h1{text-align:center;margin-bottom:25px;}");
                out.println("table{width:100%;border-collapse:collapse;background:white;box-shadow:0 4px 12px rgba(0,0,0,0.1);border-radius:8px;overflow:hidden;}");
                out.println("th,td{padding:12px;text-align:center;border-bottom:1px solid #ddd;}");
                out.println("th{background:#111;color:white;}");
                out.println("tr:nth-child(even){background:#f9f9f9;}");
                out.println("tr:hover{background:#f1f1f1;}");
                out.println(".button{display:inline-block;text-decoration:none;color:#fff;background:#111;padding:10px 18px;border-radius:6px;margin-top:20px;}");
                out.println(".button:hover{background:#007bff;}");
                out.println("</style></head><body>");

                out.println("<div class='dashboard'>");

                // Sidebar
                out.println("<div class='sidebar'>");
                out.println("<h2>Welcome " + vendorName + "</h2>");
                out.println("<a href='vendorProfile'>Profile Updation</a>");
                out.println("<a href='addSample'>Add Samples</a>");
                out.println("<a href='viewSamples'>My Samples</a>");
                out.println("<a href='vendorSelledProducts'>Selled Products</a>");
                //out.println("<a href='invoice'>View Invoices</a>");
                out.println("<a href='index.html'>Log out</a>");
                out.println("</div>");

                // Main content
                out.println("<div class='main'>");
                out.println("<h1>My Samples</h1>");
                out.println("<table>");
                out.println("<tr><th>ID</th><th>Product</th><th>Grade</th><th>Qty (kg)</th><th>Status</th></tr>");

                boolean hasData = false;
                int counter = 1;
                while (rs.next()) {
                    hasData = true;
                    out.println("<tr>");
                    out.println("<td>" + counter + "</td>");
                    out.println("<td>" + rs.getString("sample_name") + "</td>");
                    out.println("<td>" + rs.getString("grade_name") + "</td>");
                    out.println("<td>" + rs.getFloat("sample_qty") + "</td>");
                    out.println("<td>" + rs.getString("sample_status") + "</td>");
                    out.println("</tr>");
                    counter++;
                }

                if (!hasData) {
                    out.println("<tr><td colspan='5'>No samples found for you.</td></tr>");
                }

                out.println("</table>");
                out.println("<div style='text-align:center;'>");
                out.println("<a class='button' href='addSample'>+ Add New Sample</a>");
                out.println("</div>");
                out.println("</div>"); // end main

                out.println("</div>"); // end dashboard
                out.println("</body></html>");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

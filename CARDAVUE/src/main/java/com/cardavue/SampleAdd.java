package com.cardavue;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/addSample")
public class SampleAdd extends HttpServlet {
    private static final long serialVersionUID = 1L;

    final String driver = "com.mysql.cj.jdbc.Driver";
    final String url = "jdbc:mysql://localhost:3306/farm_flavour";
    final String user = "merin";
    final String password = "merin";

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user_id") == null) {
            response.sendRedirect("login");
            return;
        }

        String vendorName = (String) session.getAttribute("user");
        int userId = (Integer) session.getAttribute("user_id");

        try {
            Class.forName(driver);
            try (Connection con = DriverManager.getConnection(url, this.user, this.password)) {

                // ✅ Always check vendor by user_id
                PreparedStatement pstVendor = con.prepareStatement(
                        "SELECT vendor_id FROM vendors WHERE user_id = ?"
                );
                pstVendor.setInt(1, userId);
                ResultSet rsVendor = pstVendor.executeQuery();
                if (!rsVendor.next()) {
                    out.println("<p style='color:red;'>Vendor not found for this user.</p>");
                    return;
                }
                int vendorId = rsVendor.getInt("vendor_id");
                session.setAttribute("vendor_id", vendorId);

                PreparedStatement productStmt = con.prepareStatement("SELECT DISTINCT product_name FROM product");
                ResultSet productRs = productStmt.executeQuery();

                PreparedStatement gradeStmt = con.prepareStatement("SELECT grade_id, grade_name FROM grade");
                ResultSet gradeRs = gradeStmt.executeQuery();

                out.println("<!DOCTYPE html>");
                out.println("<html><head><title>Add Sample</title>");
                out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
                out.println("<style>");
                out.println("*{margin:0;padding:0;box-sizing:border-box;}body{font-family:'Segoe UI',Tahoma,sans-serif;background:#f4f6f9;}");
                out.println(".dashboard{display:flex;min-height:100vh;}");
                out.println(".sidebar{width:280px;background:black;color:white;padding:25px;box-shadow:2px 0 10px rgba(0,0,0,0.1);position:fixed;height:100vh;}");
                out.println(".sidebar h2{margin-bottom:30px;font-size:24px;text-align:center;padding-bottom:15px;border-bottom:2px solid rgba(255,255,255,0.2);}");
                out.println(".sidebar a{display:block;color:white;text-decoration:none;padding:15px 20px;margin:5px 0;border-radius:8px;transition:all 0.3s ease;font-weight:500;}");
                out.println(".sidebar a:hover{background:rgba(255,255,255,0.2);transform:translateX(5px);}");
                out.println(".main{flex:1;margin-left:280px;padding:30px;}");
                out.println("h1,h2{text-align:center;margin-bottom:20px;}");
                out.println("form{background:white;max-width:500px;margin:auto;padding:25px;border-radius:12px;box-shadow:0 4px 12px rgba(0,0,0,0.1);}");
                out.println("label{display:block;margin:10px 0 5px;font-weight:600;}");
                out.println("select,input[type='text']{width:100%;padding:10px;margin-bottom:15px;border:1px solid #ccc;border-radius:6px;}");
                out.println("input[type='submit']{width:100%;background:#111;color:white;padding:12px;border:none;border-radius:6px;cursor:pointer;font-size:16px;font-weight:bold;}");
                out.println("input[type='submit']:hover{background:#007bff;}");
                out.println(".error-msg{color:red;text-align:center;margin-bottom:15px;}");
                out.println("</style></head><body>");

                out.println("<div class='dashboard'>");

                out.println("<div class='sidebar'>");
                out.println("<h2>Welcome " + vendorName + "</h2>");
                out.println("<a href='vendorProfile'>Profile Updation</a>");
                out.println("<a href='addSample'>Add Samples</a>");
                out.println("<a href='viewSamples'>My Samples</a>");
                out.println("<a href='vendorSelledProducts'>Selled Products</a>");
                out.println("<a href='index.html'>Log out</a>");
                out.println("</div>");

                out.println("<div class='main'>");
                out.println("<h1>Add Sample</h1>");

                String errorMsg = (String) request.getAttribute("errorMsg");
                if (errorMsg != null) {
                    out.println("<div class='error-msg'>" + errorMsg + "</div>");
                }

                out.println("<form method='post' action='addSample'>");
                out.println("<label>Select Product:</label>");
                out.println("<select name='sampleProductName' required>");
                out.println("<option>---Select---</option>");
                while (productRs.next()) {
                    String pname = productRs.getString("product_name");
                    out.println("<option value='" + pname + "'>" + pname + "</option>");
                }
                out.println("</select>");

                out.println("<label>Select Grade:</label>");
                out.println("<select name='sampleProductGrade' required>");
                out.println("<option>---Select---</option>");
                while (gradeRs.next()) {
                    out.println("<option value='" + gradeRs.getInt("grade_id") + "'>" + gradeRs.getString("grade_name") + "</option>");
                }
                out.println("</select>");

                out.println("<label>Sample Qty (kg):</label>");
                out.println("<input type='text' name='sampleQty' required>");

                out.println("<input type='submit' value='Add Sample'>");
                out.println("</form>");
                out.println("</div>");

                out.println("</div></body></html>");
            }
        } catch (Exception e) {
            e.printStackTrace();
            out.println("<p style='color:red; text-align:center;'>Error loading page. Try again later.</p>");
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user_id") == null) {
            response.sendRedirect("login");
            return;
        }

        int userId = (Integer) session.getAttribute("user_id");
        String productName = request.getParameter("sampleProductName");
        String gradeIdStr = request.getParameter("sampleProductGrade");
        String qtyStr = request.getParameter("sampleQty");

        String errorMsg = null;
        float qty = 0;
        int gradeId = 0;

        if (productName == null || productName.equals("---Select---") ||
            gradeIdStr == null || gradeIdStr.equals("---Select---") ||
            qtyStr == null || qtyStr.trim().isEmpty()) {
            errorMsg = "All fields are required.";
        } else {
            try {
                qty = Float.parseFloat(qtyStr);
                gradeId = Integer.parseInt(gradeIdStr);
                if (qty < 10) errorMsg = "Minimum quantity should be 10 kg.";
            } catch (NumberFormatException e) {
                errorMsg = "Enter valid numeric values.";
            }
        }

        if (errorMsg != null) {
            request.setAttribute("errorMsg", errorMsg);
            doGet(request, response);
            return;
        }

        try {
            Class.forName(driver);
            try (Connection con = DriverManager.getConnection(url, this.user, this.password)) {

                PreparedStatement pstVendor = con.prepareStatement(
                        "SELECT vendor_id FROM vendors WHERE user_id = ?"
                );
                pstVendor.setInt(1, userId);
                ResultSet rsVendor = pstVendor.executeQuery();
                if (!rsVendor.next()) {
                    response.getWriter().println("<p style='color:red;'>Vendor not found for this user.</p>");
                    return;
                }
                int vendorId = rsVendor.getInt("vendor_id");

                PreparedStatement pst = con.prepareStatement(
                        "INSERT INTO sample(sample_name, grade_id, sample_qty, vendor_id, sample_status) VALUES (?, ?, ?, ?, 'Pending')"
                );
                pst.setString(1, productName);
                pst.setInt(2, gradeId);
                pst.setFloat(3, qty);
                pst.setInt(4, vendorId);
                pst.executeUpdate();

                response.setContentType("text/html");
                PrintWriter out = response.getWriter();
                out.println("<html><body>");
                out.println("<script>alert('Sample submitted successfully. Wait for admin approval.');");
                out.println("window.location='addSample';</script>");
                out.println("</body></html>");
            }
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("errorMsg", "Error occurred! Try again.");
            doGet(request, response);
        }
    }
}

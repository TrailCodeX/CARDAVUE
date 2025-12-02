package com.cardavue;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/vendorProfile")
public class VendorProfile extends HttpServlet {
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
        PrintWriter out = response.getWriter();

        try {
            Class.forName(driver);
            try (Connection con = DriverManager.getConnection(url, user, password)) {

                PreparedStatement pst = con.prepareStatement(
                        "SELECT vendor_id, vendor_name, vendor_address, vendor_contact_no, vendor_email FROM vendors WHERE user_id=?"
                );
                pst.setInt(1, userId);
                ResultSet rs = pst.executeQuery();

                if (!rs.next()) {
                    out.println("<p style='color:red; text-align:center;'>Vendor profile not found.</p>");
                    return;
                }

                int vendorId = rs.getInt("vendor_id");
                String vendorName = rs.getString("vendor_name");
                String address = rs.getString("vendor_address") != null ? rs.getString("vendor_address") : "";
                String contact = rs.getString("vendor_contact_no") != null ? rs.getString("vendor_contact_no") : "";
                String email = rs.getString("vendor_email") != null ? rs.getString("vendor_email") : "";

                out.println("<!DOCTYPE html>");
                out.println("<html><head><title>Vendor Profile</title>");
                out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
                out.println("<style>");

                // Reusing VendorHome CSS
                out.println("*{margin:0;padding:0;box-sizing:border-box;}body{font-family:'Segoe UI',Tahoma,Geneva,Verdana,sans-serif;background-color:#f4f6f9;color:#333;}");
                out.println(".dashboard{display:flex;min-height:100vh;}");
                out.println(".sidebar{width:280px;background:black;color:white;padding:25px;box-shadow:2px 0 10px rgba(0,0,0,0.1);position:fixed;height:100vh;overflow-y:auto;}");
                out.println(".sidebar h2{margin-bottom:30px;font-size:24px;text-align:center;padding-bottom:15px;border-bottom:2px solid rgba(255,255,255,0.2);}");
                out.println(".sidebar a{display:block;color:white;text-decoration:none;padding:15px 20px;margin:5px 0;border-radius:8px;transition:all 0.3s ease;font-weight:500;}");
                out.println(".sidebar a:hover{background:rgba(255,255,255,0.2);transform:translateX(5px);box-shadow:0 4px 8px rgba(0,0,0,0.2);} ");
                out.println(".main{flex:1;margin-left:280px;padding:30px;background-color:#f4f6f9;}");

                // Form Styling
                out.println("h1{text-align:center;margin-bottom:20px;}");
                out.println("form{background:white;max-width:600px;margin:auto;padding:25px;border-radius:12px;box-shadow:0 4px 12px rgba(0,0,0,0.1);}");
                out.println("label{display:block;margin:10px 0 5px;font-weight:600;color:#333;}");
                out.println("input[type='text'],input[type='email']{width:100%;padding:12px;border:1px solid #ccc;border-radius:6px;margin-bottom:15px;font-size:14px;}");
                out.println("input[type='submit']{width:100%;background:#111;color:white;padding:12px;border:none;border-radius:6px;cursor:pointer;font-size:16px;font-weight:bold;transition:0.3s;}");
                out.println("input[type='submit']:hover{background:#007bff;}");

                out.println("</style></head><body>");

                out.println("<div class='dashboard'>");

              
                out.println("<div class='sidebar'>");
                out.println("<h2>Welcome " + vendorName + "</h2>");
                out.println("<a href='vendorProfile'>Profile Updation</a>");
                out.println("<a href='addSample'>Add Samples</a>");
                out.println("<a href='viewSamples'>My Samples</a>");
                out.println("<a href='vendorSelledProducts'>Selled Products</a>");
                //out.println("<a href='invoice'>View Invoices</a>");
                out.println("<a href='index.html'>Log out</a>");
                out.println("</div>");

                // Main Content
                out.println("<div class='main'>");
                out.println("<h1>Vendor Profile</h1>");
                out.println("<form method='post' action='vendorProfile'>");

                out.println("<input type='hidden' name='vendorId' value='" + vendorId + "'>");

                out.println("<label>Vendor Name:</label>");
                out.println("<input type='text' name='vendorName' value='" + vendorName + "' readonly>");

                out.println("<label>Phone Number:</label>");
                out.println("<input type='text' name='vendorContact' value='" + contact + "' required>");

                out.println("<label>Email:</label>");
                out.println("<input type='email' name='vendorEmail' value='" + email + "' required>");

                out.println("<label>Address:</label>");
                out.println("<input type='text' name='vendorAddress' value='" + address + "' required>");

                out.println("<input type='submit' value='Save Profile'>");
                out.println("</form>");
                out.println("</div>");

                out.println("</div></body></html>");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user_id") == null) {
            response.sendRedirect("login");
            return;
        }

        int vendorId = Integer.parseInt(request.getParameter("vendorId"));
        String contact = request.getParameter("vendorContact");
        String email = request.getParameter("vendorEmail");
        String address = request.getParameter("vendorAddress");

        try {
            Class.forName(driver);
            try (Connection con = DriverManager.getConnection(url, user, password)) {

                PreparedStatement pst = con.prepareStatement(
                        "UPDATE vendors SET vendor_contact_no=?, vendor_email=?, vendor_address=? WHERE vendor_id=?"
                );
                pst.setString(1, contact);
                pst.setString(2, email);
                pst.setString(3, address);
                pst.setInt(4, vendorId);
                pst.executeUpdate();

                response.setContentType("text/html");
                PrintWriter out = response.getWriter();
                out.println("<html><body>");
                out.println("<script>alert('Profile updated successfully!'); window.location='vendorProfile';</script>");
                out.println("</body></html>");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

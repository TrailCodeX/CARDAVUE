package com.cardavue;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/vendorSelledProducts")
public class VendorSelledProducts extends HttpServlet {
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

        Connection con = null;
        PreparedStatement pst = null;
        ResultSet rs = null;

        try {
            Class.forName(driver);
            con = DriverManager.getConnection(url, user, password);

            HttpSession session = request.getSession(false);
            String vendorName = (session != null) ? (String) session.getAttribute("user") : null;
            if (vendorName == null) {
                response.sendRedirect("login");
                return;
            }

            int vendorId = 0;
            pst = con.prepareStatement("SELECT vendor_id FROM vendors WHERE vendor_name=?");
            pst.setString(1, vendorName);
            rs = pst.executeQuery();
            if (rs.next()) vendorId = rs.getInt("vendor_id");
            else { out.println("<h2>Vendor not found!</h2>"); return; }
            rs.close();
            pst.close();

            pst = con.prepareStatement(
                "SELECT sample_id, sample_name, grade_id, sample_qty, sample_price FROM sample WHERE vendor_id=? AND (sample_status='Buyed' OR sample_status='Processed') ORDER BY sample_id DESC",
                ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY
            );
            pst.setInt(1, vendorId);
            rs = pst.executeQuery();

            double totalMoney = 0;
            while (rs.next()) {
                double price = rs.getDouble("sample_price");
                double qty = rs.getDouble("sample_qty");
                totalMoney += price * qty;
            }
            rs.beforeFirst();

            out.println("<!DOCTYPE html>");
            out.println("<html><head><title>Selled Products</title>");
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
            out.println(".card{background:black;color:white;padding:20px;text-align:center;border-radius:12px;box-shadow:0 4px 12px rgba(0,0,0,0.1);margin:20px auto;width:300px;}");
            out.println(".card-number{font-size:22px;font-weight:bold;margin-bottom:10px;}");
            out.println(".card-label{font-size:16px;}");
            out.println("table{width:100%;border-collapse:collapse;background:white;border-radius:8px;overflow:hidden;}");
            out.println("th,td{padding:12px;text-align:center;border:1px solid #ddd;}");
            out.println("th{background:black;color:white;}");
            out.println("tr:nth-child(even){background:#f9f9f9;}tr:hover{background:#f1f1f1;}");
            out.println("button{padding:10px 20px;background:black;color:white;border:none;border-radius:6px;cursor:pointer;margin-top:15px;}button:hover{background:#007bff;}");
            out.println(".no-data{text-align:center;padding:50px;font-size:18px;color:#111;}");
            out.println("</style>");
            out.println("</head><body>");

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
            out.println("<h1>Selled Products</h1>");
            out.println("<div class='card'><div class='card-number'>Rs " + totalMoney + "</div><div class='card-label'>Total Amount Received</div></div>");

            boolean hasData = false;
            while (rs.next()) { hasData = true; break; }
            if (!hasData) {
                out.println("<div class='no-data'>No selled products found.<br><br>");
                out.println("<button onclick=\"window.location.href='vendor'\">Back to Dashboard</button>");
                out.println("</div>");
            } else {
                rs.beforeFirst();
                out.println("<table>");
                out.println("<tr><th>ID</th><th>Sample Name</th><th>Grade</th><th>Quantity</th><th>Total Price</th></tr>");
                while (rs.next()) {
                    int sampleId = rs.getInt("sample_id");
                    String sampleName = rs.getString("sample_name");
                    int gradeId = rs.getInt("grade_id");
                    String gradeName = getGradeName(con, gradeId);
                    double qty = rs.getDouble("sample_qty");
                    double price = rs.getDouble("sample_price");
                    double totalPrice = qty * price;

                    out.println("<tr>");
                    out.println("<td>" + sampleId + "</td>");
                    out.println("<td>" + sampleName + "</td>");
                    out.println("<td>" + gradeName + "</td>");
                    out.println("<td>" + qty + "</td>");
                    out.println("<td>Rs " + totalPrice + "</td>");
                    out.println("</tr>");
                }
                out.println("</table>");
                out.println("<br><button onclick=\"window.location.href='vendor'\">Back to Dashboard</button>");
            }

            out.println("</div>");
            out.println("</div>");
            out.println("</body></html>");

        } catch (Exception ex) {
            ex.printStackTrace();
        } finally {
            try { if (rs != null) rs.close(); if (pst != null) pst.close(); if (con != null) con.close(); } catch (SQLException e) { e.printStackTrace(); }
        }
    }

    private String getGradeName(Connection con, int gradeId) throws SQLException {
        String gradeName = "N/A";
        try (PreparedStatement pst = con.prepareStatement("SELECT grade_name FROM grade WHERE grade_id=?")) {
            pst.setInt(1, gradeId);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) gradeName = rs.getString("grade_name");
            }
        }
        return gradeName;
    }
}

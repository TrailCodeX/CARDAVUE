package com.cardavue;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/vendorPendingSamples")
public class VendorPendingSamples extends HttpServlet {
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

            pst = con.prepareStatement("SELECT sample_id, sample_name, grade_id, sample_qty, sample_status FROM sample WHERE vendor_id=? AND sample_status='Pending' ORDER BY sample_id DESC");
            pst.setInt(1, vendorId);
            rs = pst.executeQuery();

            out.println("<!DOCTYPE html>");
            out.println("<html><head><title>Pending Samples</title>");
            out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");

            // CSS
            out.println("<style>");
            out.println("body {margin:0;font-family:Arial, sans-serif;background:#f4f4f4;}");
            out.println(".dashboard {display:flex; min-height:100vh;}");
            out.println(".sidebar {background:#111; color:white; width:220px; padding:20px;}"); 
            out.println(".sidebar h2 {color:white; margin-bottom:30px;}");
            out.println(".sidebar a {display:block; color:white; padding:10px; margin:5px 0; text-decoration:none;}");
            out.println(".sidebar a:hover {background:#575757;}");
            out.println(".main {flex:1; padding:20px;}");
            out.println(".main h2 {margin-bottom:20px;}");
            out.println("table {width:100%; border-collapse:collapse; background:white;}");
            out.println("th, td {padding:10px; text-align:center; border:1px solid #ddd;}");
            out.println("th {background:#111; color:white;}");
            out.println("tr:nth-child(even){background:#f2f2f2;}");
            out.println("tr:hover {background:#e0e0e0;}");
            out.println("button {padding:10px 15px; background:#111; color:white; border:none; cursor:pointer;}");
            out.println("button:hover {background:#00f;}");
            out.println(".card-grid {display:grid; grid-template-columns:repeat(auto-fit,minmax(150px,1fr)); gap:20px; margin-top:20px;}");
            out.println(".card {background:#111; color:white; padding:20px; text-align:center; border-radius:10px;}");
            out.println(".card-number {font-size:24px; font-weight:bold; margin-bottom:10px;}");
            out.println(".card-label {font-size:16px;}");
            out.println(".no-data {text-align:center; padding:50px; font-size:18px; color:#111;}");
            out.println("</style>");

            out.println("</head><body>");
            out.println("<div class='dashboard'>");

            out.println("<div class='sidebar'>");
            out.println("<h2>Welcome " + vendorName + "</h2>");
            //out.println("<a href='profile'>Profile Updation</a>");
            out.println("<a href='addSample'>Add Samples</a>");
            out.println("<a href='viewSamples'>My Samples</a>");
            out.println("<a href='vendorSelledProducts'>Selled Products</a>");
            out.println("<a href='invoice'>View Invoices</a>");
            out.println("<a href='logout'>Log out</a>");
            out.println("</div>");


            out.println("<div class='main'>");
            out.println("<h2>Pending Samples</h2>");

            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                break;
            }

            if (!hasData) {
                out.println("<div class='no-data'>No pending samples found.<br><br>");
                out.println("<button onclick=\"window.location.href='vendor'\">Back to Dashboard</button>");
                out.println("</div>");
            } else {
                rs.beforeFirst();
                out.println("<table>");
                out.println("<tr><th>Sample ID</th><th>Sample Name</th><th>Grade</th><th>Quantity</th><th>Status</th></tr>");
                while (rs.next()) {
                    int sampleId = rs.getInt("sample_id");
                    String sampleName = rs.getString("sample_name");
                    int gradeId = rs.getInt("grade_id");
                    String gradeName = getGradeName(con, gradeId);
                    double qty = rs.getDouble("sample_qty");
                    String status = rs.getString("sample_status");

                    out.println("<tr>");
                    out.println("<td>S00" + sampleId + "</td>");
                    out.println("<td>" + sampleName + "</td>");
                    out.println("<td>" + gradeName + "</td>");
                    out.println("<td>" + qty + "</td>");
                    out.println("<td>" + status + "</td>");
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

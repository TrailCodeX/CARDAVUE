package com.cardavue;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/vendor")
public class VendorHome extends HttpServlet {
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
            try (PreparedStatement pst = con.prepareStatement("SELECT vendor_id FROM vendors WHERE vendor_name=?")) {
                pst.setString(1, vendorName);
                try (ResultSet rs = pst.executeQuery()) {
                    if (rs.next()) vendorId = rs.getInt("vendor_id");
                    else { out.println("<h2>Vendor not found!</h2>"); return; }
                }
            }

            int pendingSamples = getCount(con, "Pending", vendorId);
            int approvedSamples = getCount(con, "Approved", vendorId);
            int rejectedSamples = getCount(con, "Rejected", vendorId);
            int buyedSamples = getCount(con, "Buyed", vendorId);
            int processedSamples = getCount(con, "Processed", vendorId);

            int selledProducts = buyedSamples + processedSamples;

            double totalMoney = getTotalMoney(con, vendorId);

            out.println("<!DOCTYPE html>");
            out.println("<html><head><title>Vendor Dashboard</title>");
            out.println("<link rel='stylesheet' href='css/vendor.css'>");
            out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
            out.println("<style>");
            out.println(".total-money-card {background:#111; color:white; font-size:18px; font-weight:bold; padding:15px; text-align:center; border-radius:8px; margin-top:15px;}");
            out.println("</style>");
            out.println("</head><body>");
            out.println("<div class='dashboard'>");

            out.println("<div class='sidebar'>");
            out.println("<h2>Welcome " + vendorName + "</h2>");
            out.println("<a href='vendorProfile'>Profile Updation</a>");
            out.println("<a href='addSample'>Add Samples</a>");
            out.println("<a href='viewSamples'>My Samples</a>");
            out.println("<a href='vendorSelledProducts'>Selled Products</a>");
            //out.println("<a href='invoice'>View Invoices</a>");
            out.println("<a href='logout'>Log out</a>");
            out.println("</div>");

            out.println("<div class='main'>");

            out.println("<div class='action-buttons'>");
            out.println("<a href='vendorPendingSamples' class='action-btn'>Pending Samples</a>");
            out.println("<a href='vendorApprovedSamples' class='action-btn approved'>Approved Samples</a>");
            out.println("<a href='vendorRejectedSamples' class='action-btn rejected'>Rejected Samples</a>");
            out.println("<a href='index.html' class='action-btn logout'>Logout</a>");
            out.println("</div>");

            out.println("<div class='card-grid'>");
            out.println("<div class='card'><div class='card-number'>" + pendingSamples + "</div><div class='card-label'>Pending Samples</div></div>");
            out.println("<div class='card'><div class='card-number'>" + approvedSamples + "</div><div class='card-label'>Approved Samples</div></div>");
            out.println("<div class='card'><div class='card-number'>" + rejectedSamples + "</div><div class='card-label'>Rejected Samples</div></div>");
            out.println("<div class='card'><div class='card-number'>" + selledProducts + "</div><div class='card-label'>Selled Products</div></div>");
            out.println("</div>");

            out.println("<div class='total-money-card'>Total Amount Received: Rs " + totalMoney + "</div>");

            out.println("</div>");
            out.println("</div>");
            out.println("</body></html>");

        } catch (Exception ex) {
            ex.printStackTrace();
        } finally {
            try { if (con != null) con.close(); } catch (SQLException e) { e.printStackTrace(); }
        }
    }

    private int getCount(Connection con, String status, int vendorId) throws SQLException {
        int count = 0;
        String query = "SELECT COUNT(*) AS total FROM sample WHERE sample_status=? AND vendor_id=?";
        try (PreparedStatement pst = con.prepareStatement(query)) {
            pst.setString(1, status);
            pst.setInt(2, vendorId);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) count = rs.getInt("total");
            }
        }
        return count;
    }

    private double getTotalMoney(Connection con, int vendorId) throws SQLException {
        double total = 0;
        String query = "SELECT SUM(sample_qty * sample_price) AS total_money FROM sample WHERE vendor_id=? AND (sample_status='Buyed' OR sample_status='Processed')";
        try (PreparedStatement pst = con.prepareStatement(query)) {
            pst.setInt(1, vendorId);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) total = rs.getDouble("total_money");
            }
        }
        return total;
    }
}

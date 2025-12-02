package com.cardavue;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/admin")
public class AdminHome extends HttpServlet {
    private static final long serialVersionUID = 1L;
    final String driver = "com.mysql.cj.jdbc.Driver";
    final String url = "jdbc:mysql://localhost:3306/farm_flavour";
    final String user = "merin";
    final String password = "merin";

    Connection con = null;

    public void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        doPost(request, response);
    }

    public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        int userCount = 0;
        int vendorCount = 0;
        int customerCount = 0;
        int sampleCount = 0;
        int pendingOrdersCount = 0;
        int pendingSamplesCount = 0;
        int approvedSamplesCount = 0;

        try {
            Class.forName(driver);
            con = DriverManager.getConnection(url, user, password);

            // total users
            PreparedStatement pst = con.prepareStatement("SELECT COUNT(*) AS total_users FROM users");
            ResultSet rst = pst.executeQuery();
            if (rst.next()) {
                userCount = rst.getInt("total_users");
            }

            // vendor / customer counts
            PreparedStatement ps = con.prepareStatement(
                    "SELECT user_role, COUNT(*) as total FROM users WHERE user_role IN ('vendor','customer') GROUP BY user_role");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String role = rs.getString("user_role");
                int total = rs.getInt("total");
                if ("vendor".equalsIgnoreCase(role)) {
                    vendorCount = total;
                } else if ("customer".equalsIgnoreCase(role)) {
                    customerCount = total;
                }
            }

            // sample count
            PreparedStatement pstSample = con.prepareStatement("SELECT COUNT(*) AS total_sample FROM sample");
            ResultSet rstSample = pstSample.executeQuery();
            if (rstSample.next()) {
                sampleCount = rstSample.getInt("total_sample");
            }

            // pending customer orders count
            try {
                PreparedStatement pstPending = con.prepareStatement(
                        "SELECT COUNT(*) AS pending_orders FROM orders WHERE status = 'pending'");
                ResultSet rstPending = pstPending.executeQuery();
                if (rstPending.next()) {
                    pendingOrdersCount = rstPending.getInt("pending_orders");
                }
            } catch (SQLException e) {
                pendingOrdersCount = 0;
            }

            // pending samples count
            try {
                PreparedStatement pstPendingSample = con.prepareStatement(
                        "SELECT COUNT(*) AS pending_samples FROM sample WHERE status='Pending'");
                ResultSet rstPendingSample = pstPendingSample.executeQuery();
                if (rstPendingSample.next()) {
                    pendingSamplesCount = rstPendingSample.getInt("pending_samples");
                }
            } catch (SQLException e) {
                pendingSamplesCount = 0;
            }

            // approved samples count
            try {
                PreparedStatement pstApprovedSample = con.prepareStatement(
                        "SELECT COUNT(*) AS approved_samples FROM sample WHERE status='Approved'");
                ResultSet rstApprovedSample = pstApprovedSample.executeQuery();
                if (rstApprovedSample.next()) {
                    approvedSamplesCount = rstApprovedSample.getInt("approved_samples");
                }
            } catch (SQLException e) {
                approvedSamplesCount = 0;
            }

            response.setContentType("text/html");
            PrintWriter out = response.getWriter();
            HttpSession session = request.getSession(false);
            String name = (session != null) ? (String) session.getAttribute("user") : "Admin";

            out.println("<!DOCTYPE html>");
            out.println("<html><head><title>Admin Dashboard</title>");
            out.println("<link rel='stylesheet' type='text/css' href='css/admin.css'>");
            out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
            out.println("</head><body>");

            out.println("<div class='dashboard'>");

            
            out.println("<div class='sidebar'>");
            out.println("<h2>Welcome " + name + "</h2>");
            out.println("<a href='samples'>Add Samples</a>");
            out.println("<a href='customerOrders'>Customer Orders</a>");
            out.println("<a href='sampleStatus'>Sample Status</a>");
            out.println("<a href='product'>Product Entry</a>");
            out.println("<a href='availableProducts'>Available Products</a>");
            out.println("<a href='checkStock'>Check Stock</a>");
            out.println("<a href='pendingSamples'>Pending Samples</a>");
            out.println("<a href='sampleExpense'>Sample Expense</a>");
           
            out.println("</div>");

            
            out.println("<div class='main'>");

            
            out.println("<div class='action-buttons'>");
            out.println("<a href='pendingCustomerOrders' class='action-btn'>Pending Customer Orders");
            if (pendingOrdersCount > 0) {
                out.println("<span class='pending-badge'>" + pendingOrdersCount + "</span>");
            }
            out.println("</a>");
            out.println("<a href='orderDelivery' class='action-btn delivery'>Order Delivery</a>");
            out.println("<a href='pendingSamples' class='action-btn'>Pending Samples");
            if (pendingSamplesCount > 0) {
                out.println("<span class='pending-badge'>" + pendingSamplesCount + "</span>");
            }
            out.println("</a>");
            out.println("<a href='approvedSamples' class='action-btn approved'>Approved Samples");
            if (approvedSamplesCount > 0) {
                out.println("<span class='pending-badge'>" + approvedSamplesCount + "</span>");
            }
            out.println("</a>");
            out.println("<a href='index.html' class='action-btn logout'>Logout</a>");
            out.println("</div>");

            // Statistics cards
            out.println("<div class='card-grid'>");
            out.println("<div class='card'><div class='card-number'>" + (userCount - 1) + "</div><div class='card-label'>Total User</div></div>");
            out.println("<div class='card'><div class='card-number'>" + vendorCount + "</div><div class='card-label'>Total Vendor</div></div>");
            out.println("<div class='card'><div class='card-number'>" + customerCount + "</div><div class='card-label'>Total Customer</div></div>");
            out.println("<div class='card'><div class='card-number'>" + sampleCount + "</div><div class='card-label'>Samples</div></div>");
            out.println("<div class='card'><div class='card-number'>13</div><div class='card-label'>Total Products</div></div>");
            out.println("<div class='card'><div class='card-label'><a href='sampleExpense' style='text-decoration:none;'>View Sample Expense Report</a></div></div>");
            
            
            out.println("<div class='card'><div class='card-number'>340 kg</div><div class='card-label'>Total Stock</div></div>");
            out.println("</div>");

            out.println("</div>"); 
            out.println("</div>"); 
            out.println("</body></html>");

        } catch (IOException | SQLException | ClassNotFoundException ex) {
            ex.printStackTrace();
        } finally {
            try {
                if (con != null) {
                    con.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}

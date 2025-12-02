package com.cardavue;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/approveSample")
public class SampleApproval extends HttpServlet {
    private static final long serialVersionUID = 1L;

    final String driver = "com.mysql.cj.jdbc.Driver";
    final String url = "jdbc:mysql://localhost:3306/farm_flavour";
    final String user = "merin";
    final String password = "merin";

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();
        String sampleIdStr = request.getParameter("sampleId");

        if (sampleIdStr == null || sampleIdStr.isEmpty()) {
            out.println("<p>Sample ID is missing!</p>");
            out.println("<a href='pendingSamples'>Back to Pending Samples</a>");
            return;
        }

        Connection con = null;
        PreparedStatement pst = null;
        ResultSet rs = null;

        try {
            int sampleId = Integer.parseInt(sampleIdStr);
            Class.forName(driver);
            con = DriverManager.getConnection(url, user, password);

            pst = con.prepareStatement(
                "SELECT s.sample_id, s.sample_name, s.grade_id, s.sample_qty, s.sample_price, s.sample_pickup_date, v.vendor_name " +
                "FROM sample s JOIN vendors v ON s.vendor_id = v.vendor_id WHERE s.sample_id = ?");
            pst.setInt(1, sampleId);
            rs = pst.executeQuery();

            if (rs.next()) {
                out.println("<html><head><title>Sample Approval</title>");
                out.println("<style>");
                out.println("body { font-family: Arial, sans-serif; background: #f8f9fa; padding: 30px; }");
                out.println(".card { background: #fff; max-width: 500px; margin: auto; padding: 25px; border-radius: 10px; box-shadow: 0 4px 10px rgba(0,0,0,0.1); }");
                out.println("h2 { text-align: center; color: #333; margin-bottom: 20px; }");
                out.println("p { font-size: 15px; margin: 10px 0; color: #444; }");
                out.println("label { display: block; font-weight: bold; margin-bottom: 5px; }");
                out.println("input, select { width: 100%; padding: 8px; margin-bottom: 15px; border: 1px solid #ccc; border-radius: 5px; }");
                out.println("button { padding: 10px 20px; margin: 5px; border: none; border-radius: 5px; cursor: pointer; font-size: 14px; }");
                out.println("button[name='action'][value='accept'] { background: #28a745; color: white; }");
                out.println("button[name='action'][value='reject'] { background: #dc3545; color: white; }");
                out.println("button:hover { opacity: 0.9; }");
                out.println(".back-btn { background: #007bff; color: white; width: 100%; margin-top: 15px; }");
                out.println("</style></head><body>");

                out.println("<div class='card'>");
                out.println("<h2>Approve / Reject Sample</h2>");
                out.println("<form method='post' action='approveSample'>");
                out.println("<input type='hidden' name='sample_id' value='" + rs.getInt("sample_id") + "'/>");

                out.println("<p><label>Vendor:</label> " + rs.getString("vendor_name") + "</p>");
                out.println("<p><label>Sample Name:</label> " + rs.getString("sample_name") + "</p>");
                out.println("<p><label>Quantity (kg):</label> " + rs.getFloat("sample_qty") + "</p>");

                int currentGradeId = rs.getInt("grade_id");
                out.println("<label>Grade:</label><select name='grade_id'>");
                Statement st = con.createStatement();
                ResultSet grades = st.executeQuery("SELECT grade_id, grade_name FROM grade");
                while (grades.next()) {
                    int gid = grades.getInt("grade_id");
                    String gname = grades.getString("grade_name");
                    String selected = (gid == currentGradeId) ? "selected" : "";
                    out.println("<option value='" + gid + "' " + selected + ">" + gname + "</option>");
                }
                out.println("</select>");

                float price = rs.getFloat("sample_price");
                out.println("<label>Price (per kg):</label><input type='number' step='0.01' name='sample_price' value='" + (price > 0 ? price : "") + "'/>");

                String existingDate = rs.getString("sample_pickup_date");
                out.println("<label>Pickup Date:</label><input type='date' name='sample_pickup_date' value='" + (existingDate != null ? existingDate : "") + "'/>");

                out.println("<button type='submit' name='action' value='accept'>Accept</button>");
                out.println("<button type='submit' name='action' value='reject'>Reject</button>");
                out.println("</form>");

                out.println("<form method='get' action='pendingSamples'>");
                out.println("<button type='submit' class='back-btn'>Back to Pending Samples</button>");
                out.println("</form>");

                out.println("</div></body></html>");
            } else {
                out.println("<p>No sample found for ID: " + sampleId + "</p>");
                out.println("<a href='pendingSamples'>Back to Pending Samples</a>");
            }

        } catch (Exception e) {
            e.printStackTrace();
            out.println("<p>Error: " + e.getMessage() + "</p>");
        } finally {
            try { if (rs != null) rs.close(); } catch (SQLException e) { e.printStackTrace(); }
            try { if (pst != null) pst.close(); } catch (SQLException e) { e.printStackTrace(); }
            try { if (con != null) con.close(); } catch (SQLException e) { e.printStackTrace(); }
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String sampleIdStr = request.getParameter("sample_id");
        String action = request.getParameter("action");

        if (sampleIdStr == null || sampleIdStr.isEmpty()) {
            response.sendRedirect("pendingSamples");
            return;
        }

        Connection con = null;
        PreparedStatement pst = null;

        try {
            int sampleId = Integer.parseInt(sampleIdStr);
            Class.forName(driver);
            con = DriverManager.getConnection(url, user, password);

            if ("accept".equals(action)) {
                String gradeIdStr = request.getParameter("grade_id");
                String priceStr = request.getParameter("sample_price");
                String pickupDate = request.getParameter("sample_pickup_date");

                if (gradeIdStr == null || gradeIdStr.isEmpty() ||
                    priceStr == null || priceStr.isEmpty() ||
                    pickupDate == null || pickupDate.isEmpty()) {
                    response.sendRedirect("approveSample?sampleId=" + sampleId);
                    return;
                }

                pst = con.prepareStatement("UPDATE sample SET grade_id = ?, sample_price = ?, sample_pickup_date = ?, sample_status = 'Accepted' WHERE sample_id = ?");
                pst.setInt(1, Integer.parseInt(gradeIdStr));
                pst.setFloat(2, Float.parseFloat(priceStr));
                pst.setDate(3, java.sql.Date.valueOf(pickupDate));
                pst.setInt(4, sampleId);
                pst.executeUpdate();
                response.sendRedirect("pendingSamples");

            } else if ("reject".equals(action)) {
                pst = con.prepareStatement("UPDATE sample SET sample_status = 'Rejected' WHERE sample_id = ?");
                pst.setInt(1, sampleId);
                pst.executeUpdate();
                response.sendRedirect("pendingSamples");
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { if (pst != null) pst.close(); } catch (SQLException e) { e.printStackTrace(); }
            try { if (con != null) con.close(); } catch (SQLException e) { e.printStackTrace(); }
        }
    }
}

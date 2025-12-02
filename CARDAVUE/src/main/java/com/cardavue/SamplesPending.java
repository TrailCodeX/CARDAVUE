package com.cardavue;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/pendingSamples")
public class SamplesPending extends HttpServlet {
    private static final long serialVersionUID = 1L;
    final String driver = "com.mysql.cj.jdbc.Driver";
    final String url = "jdbc:mysql://localhost:3306/farm_flavour";
    final String user = "merin";
    final String password = "merin";

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doPost(request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();
        Connection con = null;
        PreparedStatement pst = null;
        ResultSet rs = null;

        try {
            Class.forName(driver);
            con = DriverManager.getConnection(url, user, password);

            String query = "SELECT s.sample_id, s.sample_name, g.grade_name, s.sample_qty, " +
                           "s.sample_status, v.vendor_name " +
                           "FROM sample s " +
                           "JOIN grade g ON s.grade_id = g.grade_id " +
                           "JOIN vendors v ON s.vendor_id = v.vendor_id " +
                           "WHERE s.sample_status = 'Pending' " +
                           "ORDER BY s.sample_id DESC";

            pst = con.prepareStatement(query);
            rs = pst.executeQuery();

            out.println("<html><head>");
            out.println("<link rel='stylesheet' type='text/css' href='css/pendingSamples.css'>");
            out.println("</head><body>");
            out.println("<h2>Pending Samples</h2>");

            if (!rs.isBeforeFirst()) {
                out.println("<p>No pending samples found.</p>");
                out.println("<form action='admin' method='get' style='text-align:center;'>");
                out.println("<input type='submit' class='center-button' value='Back to Admin Home'/>");
                out.println("</form>");
            } else {
                out.println("<table border='1' cellpadding='10' cellspacing='0'>");
                out.println("<tr><th>Sample ID</th><th>Vendor</th><th>Sample Name</th><th>Grade</th><th>Quantity</th><th>Status</th><th>Action</th></tr>");

                while (rs.next()) {
                    int sampleId = rs.getInt("sample_id");
                    out.println("<tr>");
                    out.println("<td>" + sampleId + "</td>");
                    out.println("<td>" + rs.getString("vendor_name") + "</td>");
                    out.println("<td>" + rs.getString("sample_name") + "</td>");
                    out.println("<td>" + rs.getString("grade_name") + "</td>");
                    out.println("<td>" + rs.getFloat("sample_qty") + "</td>");
                    out.println("<td>" + rs.getString("sample_status") + "</td>");
                    out.println("<td>");
                    out.println("<form action='approveSample' method='get' style='display:inline;'>");
                    out.println("<input type='hidden' name='sampleId' value='" + sampleId + "'/>");
                    out.println("<input type='submit' class='center-button' value='Approve'/>");
                    out.println("</form>");
                    out.println("</td>");
                    out.println("</tr>");
                }
                out.println("</table>");
            }

            out.println("</body></html>");

        } catch (Exception e) {
            e.printStackTrace();
            out.println("<p>Error: " + e.getMessage() + "</p>");
        } finally {
            try { if (rs != null) rs.close(); } catch (SQLException e) { e.printStackTrace(); }
            try { if (pst != null) pst.close(); } catch (SQLException e) { e.printStackTrace(); }
            try { if (con != null) con.close(); } catch (SQLException e) { e.printStackTrace(); }
        }
    }
}

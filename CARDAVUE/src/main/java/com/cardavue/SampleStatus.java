package com.cardavue;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/sampleStatus")
public class SampleStatus extends HttpServlet {

    private static final long serialVersionUID = 1L;
    final String driver = "com.mysql.cj.jdbc.Driver";
    final String url = "jdbc:mysql://localhost:3306/farm_flavour";
    final String user = "merin";
    final String password = "merin";

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");

        Connection con = null;
        PreparedStatement pst = null;
        ResultSet rs = null;

        try (PrintWriter out = response.getWriter()) {
            Class.forName(driver);
            con = DriverManager.getConnection(url, user, password);

            String query = "SELECT s.sample_id, s.sample_name, g.grade_name, s.sample_qty, " +
                           "s.sample_status, v.vendor_name " +
                           "FROM sample s " +
                           "JOIN grade g ON s.grade_id = g.grade_id " +
                           "JOIN vendors v ON s.vendor_id = v.vendor_id " +
                           "ORDER BY s.sample_id DESC";

            pst = con.prepareStatement(query);
            rs = pst.executeQuery();

            out.println("<html><head><title>All Samples</title>");
            out.println("<style>");
            out.println("body {font-family: Arial, sans-serif; padding: 20px; background-color:#f2f2f2;}");
            out.println("h2 {text-align:center; color:#333;}");
            out.println("table {border-collapse: collapse; width: 100%; background-color:white;}");
            out.println("th, td {padding: 10px; border: 1px solid #ddd; text-align: center;}");
            out.println("th {background-color: #007BFF; color: white;}");
            out.println("tr:nth-child(even) {background-color: #f9f9f9;}");
            out.println("tr:hover {background-color: #f1f1f1;}");
            out.println(".back-btn {display: inline-block; margin-top: 20px; padding: 10px 20px; background-color:#007BFF; color:white; text-decoration:none; border-radius:5px;}");
            out.println(".back-btn:hover {background-color:#0056b3;}");
            out.println("</style>");
            out.println("</head><body>");
            out.println("<h2>All Samples</h2>");
            out.println("<table>");
            out.println("<tr><th>SAMPLE ID</th><th>Vendor</th><th>Type</th><th>Grade</th><th>Qty</th><th>Status</th></tr>");

            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                int sampleId = rs.getInt("sample_id");

                out.println("<tr>");
                out.println("<td>S00" + sampleId + "</td>");
                out.println("<td>" + rs.getString("vendor_name") + "</td>");
                out.println("<td>" + rs.getString("sample_name") + "</td>");
                out.println("<td>" + rs.getString("grade_name") + "</td>");
                out.println("<td>" + rs.getFloat("sample_qty") + "</td>");
                out.println("<td>" + rs.getString("sample_status") + "</td>");
                out.println("</tr>");
            }

            if (!hasData) {
                out.println("<tr><td colspan='6'>No samples available at the moment.</td></tr>");
            }

            out.println("</table>");
            out.println("<div style='text-align:center;'>");
            out.println("<a href='admin' class='back-btn'>Back to Admin Home</a>");
            out.println("</div>");
            out.println("</body></html>");

        } catch (ClassNotFoundException | SQLException ex) {
            ex.printStackTrace();
        } finally {
            try {
                if (rs != null) rs.close();
                if (pst != null) pst.close();
                if (con != null) con.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}

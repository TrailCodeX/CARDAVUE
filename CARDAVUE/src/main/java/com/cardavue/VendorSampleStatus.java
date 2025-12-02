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


@WebServlet("/vendorSampleStatus")
public class VendorSampleStatus extends HttpServlet {

    private static final long serialVersionUID = 1L;
    final String driver = "com.mysql.cj.jdbc.Driver";
    final String url = "jdbc:mysql://localhost:3306/farm_flavour";
    final String user = "merin";
    final String password = "merin";

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");

        try (PrintWriter out = response.getWriter()) {
            Class.forName(driver);

            try (Connection con = DriverManager.getConnection(url, user, password)) {

                
                HttpSession session = request.getSession(false);
                Integer vendorId = (session != null) ? (Integer) session.getAttribute("vendorId") : null;

                

                if (vendorId == null) {
                    out.println("<html><body>");
                    out.println("<h3>Error: Vendor not logged in!</h3>");
                    out.println("<a href='login.html'>Login</a>");
                    out.println("</body></html>");
                    return;
                }

                String sql = "SELECT s.sample_id, s.sample_name, g.grade_name, s.sample_qty, " +
                             "s.sample_status, s.sample_price, s.sample_pickup_date " +
                             "FROM sample s " +
                             "JOIN vendors v ON s.vendor_id = v.vendor_id " +
                             "JOIN grade g ON s.grade_id = g.grade_id " +
                             "JOIN users u ON v.user_id = u.user_id " +
                             "WHERE v.vendor_id = ?";

                try (PreparedStatement pst = con.prepareStatement(sql)) {
                    pst.setInt(1, vendorId);

                    try (ResultSet rs = pst.executeQuery()) {
                        out.println("<html><body>");
                        out.println("<h2>Vendor Sample Status</h2>");
                        out.println("<table border='1' cellpadding='10' cellspacing='0'>");
                        out.println("<tr><th>SAMPLE ID</th><th>Type</th><th>Grade</th><th>Qty</th>" +
                                    "<th>Price/kg</th><th>Total Price</th><th>Pickup Date</th><th>Status</th></tr>");

                        boolean hasData = false;

                        while (rs.next()) {
                            hasData = true;
                            int sampleId = rs.getInt("sample_id");
                            float qty = rs.getFloat("sample_qty");
                            double price = rs.getDouble("sample_price");
                            double totalPrice = qty * price;

                            out.println("<tr>");
                            out.println("<td>S00" + sampleId + "</td>");
                            out.println("<td>" + rs.getString("sample_name") + "</td>");
                            out.println("<td>" + rs.getString("grade_name") + "</td>");
                            out.println("<td>" + qty + "</td>");
                            out.println("<td>" + price + "</td>");
                            out.println("<td>" + totalPrice + "</td>");
                            out.println("<td>" + (rs.getString("sample_pickup_date") != null ? rs.getString("sample_pickup_date") : "-") + "</td>");
                            out.println("<td>" + rs.getString("sample_status") + "</td>");
                            out.println("</tr>");
                        }

                        if (!hasData) {
                            out.println("<tr><td colspan='8'>No samples available for your account.</td></tr>");
                        }

                        out.println("</table>");
                        out.println("<br><a href='vendor'>Back to Home Page</a>");
                        out.println("</body></html>");
                    }
                }
            }
        } catch (ClassNotFoundException | SQLException ex) {
            ex.printStackTrace();
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}

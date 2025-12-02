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

@WebServlet("/samples")
public class Sample extends HttpServlet {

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
        PreparedStatement productStmt = null;
        ResultSet productRs = null;
        PreparedStatement gradeStmt = null;
        ResultSet gradeRs = null;

        String errorMsg = "";

        try {
            HttpSession session = request.getSession(false);
            String name = (session != null) ? (String) session.getAttribute("user") : "Guest";
            Integer vendorId = (session != null) ? (Integer) session.getAttribute("vendor_id") : null;

            Class.forName(driver);
            con = DriverManager.getConnection(url, user, password);

            // Handle form submission
            String productName = request.getParameter("sampleProductName");
            String gradeIdStr = request.getParameter("sampleProductGrade"); // grade_id
            String qtyStr = request.getParameter("sampleQty");

            if (qtyStr != null) {
                if (productName == null || productName.equals("---Select---") ||
                    gradeIdStr == null || gradeIdStr.equals("---Select---") ||
                    qtyStr.trim().isEmpty()) {
                    errorMsg = "All fields are required!";
                } else if (vendorId == null) {
                    errorMsg = "Vendor not logged in!";
                } else {
                    try {
                        float qty = Float.parseFloat(qtyStr);
                        if (qty < 10) {
                            errorMsg = "Minimum quantity should be 10 kg!";
                        } else {
                            int gradeId = Integer.parseInt(gradeIdStr);
                            String insertSql = "INSERT INTO sample(sample_name, grade_id, sample_qty, vendor_id) VALUES (?, ?, ?, ?)";
                            pst = con.prepareStatement(insertSql);
                            pst.setString(1, productName);
                            pst.setInt(2, gradeId);
                            pst.setFloat(3, qty);
                            pst.setInt(4, vendorId);
                            pst.executeUpdate();
                            pst.close();

                            out.println("<script>"
                                    + "alert('Sample submitted successfully... wait for approval');"
                                    + "window.location.href='samples';"
                                    + "</script>");
                            return;
                        }
                    } catch (NumberFormatException e) {
                        errorMsg = "Please enter a valid numeric quantity!";
                    }
                }
            }

            // Fetch product list
            productStmt = con.prepareStatement("SELECT DISTINCT(product_name) FROM product");
            productRs = productStmt.executeQuery();

           
            gradeStmt = con.prepareStatement("SELECT grade_id, grade_name FROM grade");
            gradeRs = gradeStmt.executeQuery();

            
            String sampleSql = "SELECT s.sample_id, s.sample_name, g.grade_name, s.sample_qty, v.vendor_name " +
                               "FROM sample s " +
                               "JOIN vendors v ON s.vendor_id = v.vendor_id " +
                               "JOIN grade g ON s.grade_id = g.grade_id "
                               + "ORDER BY s.sample_id DESC";
            pst = con.prepareStatement(sampleSql);
            rs = pst.executeQuery();

            out.println("<html><head>");
            out.println("<link rel='stylesheet' type='text/css' href='css/sample.css'>");
            out.println("</head><body>");

           
            out.println("<div class='header-row'>");
            out.println("<div class='spacer'></div>");
            out.println("<h1>Welcome " + name + "</h1>");
            out.println("<a href='admin' class='back-home-btn'>Back</a>");
            out.println("</div>");


            out.println("<h1>Add Sample</h1>");

            if (!errorMsg.isEmpty()) {
                out.println("<p style='color:red; font-weight:bold;'>" + errorMsg + "</p>");
            }

            out.println("<form name='sampleSave' method='post' action='samples'>");

          
            out.println("Select Product Name: <select name='sampleProductName'>");
            out.println("<option>---Select---</option>");
            while (productRs.next()) {
                String pname = productRs.getString("product_name");
                out.println("<option value='" + pname + "'" +
                        (pname.equals(productName) ? " selected" : "") + ">" + pname + "</option>");
            }
            out.println("</select><br><br>");

            
            out.println("Select Grade: <select name='sampleProductGrade'>");
            out.println("<option>---Select---</option>");
            while (gradeRs.next()) {
                int gid = gradeRs.getInt("grade_id");
                String gname = gradeRs.getString("grade_name");
                out.println("<option value='" + gid + "'" +
                        (gradeIdStr != null && gid == Integer.parseInt(gradeIdStr) ? " selected" : "") +
                        ">" + gname + "</option>");
            }
            out.println("</select><br><br>");

            
            out.println("Sample Qty: <input type='text' name='sampleQty' placeholder='Enter Quantity'><br><br>");
            out.println("<input type='submit' value='Save'/>");
            out.println("</form><br>");

            // Table of existing samples
            out.println("<table border='1'><tr><th>SLNO</th><th>Sample Name</th><th>Grade</th><th>Qty</th><th>Vendor</th><th>Edit</th><th>Delete</th></tr>");
         // Move ResultSet cursor to last row to get total count
            rs.last();
            int total = rs.getRow();
            rs.beforeFirst(); // Move back to before first row

            while (rs.next()) {
                out.println("<tr><td>" + total + "</td>"
                        + "<td>" + rs.getString("sample_name") + "</td>"
                        + "<td>" + rs.getString("grade_name") + "</td>"
                        + "<td>" + rs.getFloat("sample_qty") + " kg</td>"
                        + "<td>" + rs.getString("vendor_name") + "</td>"
                        + "<td><a href='editSample?sampleId=" + rs.getInt("sample_id") + "'>Edit</a></td>"
                        + "<td><a href='deleteSample?sampleId=" + rs.getInt("sample_id") + "'>Delete</a></td>"
                        + "</tr>");
                total--; 
            }

            out.println("</table>");
            out.println("</body></html>");

        } catch (ClassNotFoundException | SQLException ex) {
            ex.printStackTrace();
        } finally {
           
            try {
                if (rs != null) rs.close();
                if (pst != null) pst.close();
                if (productRs != null) productRs.close();
                if (productStmt != null) productStmt.close();
                if (gradeRs != null) gradeRs.close();
                if (gradeStmt != null) gradeStmt.close();
                if (con != null) con.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}

package com.cardavue;

import java.io.IOException;
import java.sql.*;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/sampleSave")
public class SampleSave extends HttpServlet {

    private static final long serialVersionUID = 1L;
    final String driver = "com.mysql.cj.jdbc.Driver";
    final String url = "jdbc:mysql://localhost:3306/farm_flavour";
    final String user = "merin";
    final String password = "merin";

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Connection con = null;
        PreparedStatement pst = null;
        PreparedStatement pstGrade = null;
        ResultSet rsGrade = null;

        try {
            Class.forName(driver);
            con = DriverManager.getConnection(url, user, password);

            String productName = request.getParameter("sampleProductName");
            String productGrade = request.getParameter("sampleProductGrade");
            String qtyStr = request.getParameter("sampleQty");
            float qty = Float.parseFloat(qtyStr);

            // Get grade_id from grade table
            pstGrade = con.prepareStatement("SELECT grade_id FROM grade WHERE grade_name = ?");
            pstGrade.setString(1, productGrade);
            rsGrade = pstGrade.executeQuery();

            int gradeId = 0;
            if (rsGrade.next()) {
                gradeId = rsGrade.getInt("grade_id");
            } else {
                throw new SQLException("Grade not found: " + productGrade);
            }

            // Insert sample with grade_id
            String sql = "INSERT INTO sample(sample_name, grade_id, sample_qty, sample_status) VALUES (?, ?, ?, ?)";
            pst = con.prepareStatement(sql);
            pst.setString(1, productName);
            pst.setInt(2, gradeId);
            pst.setFloat(3, qty);
            pst.setString(4, "Pending");

            pst.executeUpdate();

            response.sendRedirect("samples");

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (rsGrade != null) rsGrade.close();
                if (pstGrade != null) pstGrade.close();
                if (pst != null) pst.close();
                if (con != null) con.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}

package com.cardavue;

import java.io.IOException;
import java.sql.*;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/sampleUpdate")
public class SampleUpdate extends HttpServlet {
    private static final long serialVersionUID = 1L;
    final String driver = "com.mysql.cj.jdbc.Driver";
    final String url = "jdbc:mysql://localhost:3306/farm_flavour";
    final String user = "merin";
    final String password = "merin";

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Connection con = null;
        PreparedStatement pst = null;

        try {
            Class.forName(driver);
            con = DriverManager.getConnection(url, user, password);

            int sampleId = Integer.parseInt(request.getParameter("sampleId"));
            String sampleName = request.getParameter("sampleName");
            int gradeId = Integer.parseInt(request.getParameter("gradeId")); // grade selected from dropdown
            float sampleQty = Float.parseFloat(request.getParameter("sampleQty"));

            String sql = "UPDATE sample SET sample_name=?, grade_id=?, sample_qty=? WHERE sample_id=?";
            pst = con.prepareStatement(sql);

            pst.setString(1, sampleName);
            pst.setInt(2, gradeId);
            pst.setFloat(3, sampleQty);
            pst.setInt(4, sampleId);

            pst.executeUpdate();

            RequestDispatcher dis = request.getRequestDispatcher("samples");
            dis.forward(request, response);

        } catch (ClassNotFoundException | SQLException ex) {
            ex.printStackTrace();
        } finally {
            try {
                if (pst != null) pst.close();
                if (con != null) con.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}

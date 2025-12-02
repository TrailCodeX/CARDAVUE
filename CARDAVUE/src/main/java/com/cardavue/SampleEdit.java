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

@WebServlet("/editSample")
public class SampleEdit extends HttpServlet {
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
        Connection con = null;
        PreparedStatement pst = null;
        ResultSet rs = null;
        ResultSet gradeRs = null;
        PrintWriter out = response.getWriter();

        try {
            HttpSession session = request.getSession(false);
            String name = (session != null) ? (String) session.getAttribute("user") : "Guest";

            Class.forName(driver);
            con = DriverManager.getConnection(url, user, password);

            int sid = Integer.parseInt(request.getParameter("sampleId"));

            pst = con.prepareStatement(
                "SELECT s.sample_id, s.sample_name, s.sample_qty, g.grade_name " +
                "FROM sample s " +
                "JOIN grade g ON s.grade_id = g.grade_id " +
                "WHERE s.sample_id=?"
            );
            pst.setInt(1, sid);
            rs = pst.executeQuery();

            PreparedStatement gradeStmt = con.prepareStatement("SELECT grade_id, grade_name FROM grade");
            gradeRs = gradeStmt.executeQuery();

            out.println("<html><head>");
            out.println("<link rel='stylesheet' type='text/css' href='css/sampleEdit.css'>");
            out.println("</head><body>");

            out.println("<div class='header-row'>");
            out.println("<div class='spacer'></div>");
            out.println("<h1>Welcome " + name + "</h1>");
            out.println("<a href='samples' class='back-home-btn'>Back to Samples</a>");
            out.println("</div>");

            out.println("<h2>Update Sample</h2>");

            if (rs.next()) {
                out.println("<form name='sampleUpdate' method='post' action='sampleUpdate' class='form-container'>");
                out.println("<input type='hidden' name='sampleId' value='" + rs.getInt("sample_id") + "'>");
                out.println("<label>Product Name</label>");
                out.println("<input type='text' name='sampleName' value='" + rs.getString("sample_name") + "'>");
                out.println("<label>Sample Grade</label>");
                out.println("<select name='gradeId'>");
                while (gradeRs.next()) {
                    int gradeId = gradeRs.getInt("grade_id");
                    String gradeName = gradeRs.getString("grade_name");
                    boolean selected = gradeName.equals(rs.getString("grade_name"));
                    out.println("<option value='" + gradeId + "'" + (selected ? " selected" : "") + ">" + gradeName + "</option>");
                }
                out.println("</select>");
                out.println("<label>Quantity</label>");
                out.println("<input type='text' name='sampleQty' value='" + rs.getFloat("sample_qty") + "'>");
                out.println("<input type='submit' value='Update' class='submit-btn'>");
                out.println("</form>");
            } else {
                out.println("<p>Sample not found!</p>");
            }

            out.println("</body></html>");

        } catch (Exception ex) {
            ex.printStackTrace();
        } finally {
            try {
                if (rs != null) rs.close();
                if (gradeRs != null) gradeRs.close();
                if (pst != null) pst.close();
                if (con != null) con.close();
                if (out != null) out.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}

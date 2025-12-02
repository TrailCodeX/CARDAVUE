package com.cardavue;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/sampleExpense")
public class SampleExpense extends HttpServlet {
    private static final long serialVersionUID = 1L;
    final String driver = "com.mysql.cj.jdbc.Driver";
    final String url = "jdbc:mysql://localhost:3306/farm_flavour";
    final String user = "merin";
    final String password = "merin";

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        Connection con = null;
        PreparedStatement pstBuyed = null;
        PreparedStatement pstCheck = null;
        PreparedStatement pstInsert = null;
        PreparedStatement pstFetchExpense = null;
        ResultSet rsBuyed = null;
        ResultSet rsCheck = null;
        ResultSet rsExpense = null;

        try {
            Class.forName(driver);
            con = DriverManager.getConnection(url, user, password);

         
            pstBuyed = con.prepareStatement(
                "SELECT s.sample_id, s.sample_name, s.grade_id, s.sample_qty, " +
                "s.sample_price, s.sample_status, v.vendor_name " +
                "FROM sample s JOIN vendors v ON s.vendor_id = v.vendor_id " +
                "WHERE s.sample_status = 'Buyed'"
            );
            rsBuyed = pstBuyed.executeQuery();

            while (rsBuyed.next()) {
                int sampleId = rsBuyed.getInt("sample_id");
                double qty = rsBuyed.getDouble("sample_qty");
                double price = rsBuyed.getDouble("sample_price");
                double totalPrice = qty * price;

              
                pstCheck = con.prepareStatement("SELECT 1 FROM expense WHERE sample_id = ?");
                pstCheck.setInt(1, sampleId);
                rsCheck = pstCheck.executeQuery();

                if (!rsCheck.next()) {
                    pstInsert = con.prepareStatement(
                        "INSERT INTO expense (sample_id, total_price, expense_date) VALUES (?, ?, NOW())"
                    );
                    pstInsert.setInt(1, sampleId);
                    pstInsert.setDouble(2, totalPrice);
                    pstInsert.executeUpdate();
                    pstInsert.close();
                }
                rsCheck.close();
                pstCheck.close();
            }

            
            pstFetchExpense = con.prepareStatement(
                "SELECT e.expense_id, e.sample_id, s.sample_name, g.grade_name, s.sample_qty, " +
                "s.sample_price, e.total_price, e.expense_date, v.vendor_name " +
                "FROM expense e " +
                "JOIN sample s ON e.sample_id = s.sample_id " +
                "JOIN grade g ON s.grade_id = g.grade_id " +
                "JOIN vendors v ON s.vendor_id = v.vendor_id"
            );
            rsExpense = pstFetchExpense.executeQuery();

            out.println("<html><head>");
            out.println("<link rel='stylesheet' type='text/css' href='css/sampleExpense.css'>");
            out.println("</head><body>");

            out.println("<h2>Sample Expense Report</h2>");
            out.println("<table border='1' cellpadding='10' cellspacing='0'>");
            out.println("<tr><th>ID</th><th>Sample ID</th><th>Vendor</th><th>Sample Name</th><th>Grade</th><th>Quantity</th><th>Date</th><th>Price per kg</th><th>Total Price</th></tr>");

            double totalExpense = 0;
            int totalSamples = 0;

            while (rsExpense.next()) {
                out.println("<tr>");
                out.println("<td>" + rsExpense.getInt("expense_id") + "</td>");
                out.println("<td>S00" + rsExpense.getInt("sample_id") + "</td>");
                out.println("<td>" + rsExpense.getString("vendor_name") + "</td>");
                out.println("<td>" + rsExpense.getString("sample_name") + "</td>");
                out.println("<td>" + rsExpense.getString("grade_name") + "</td>");
                out.println("<td>" + rsExpense.getDouble("sample_qty") + "</td>");
                out.println("<td>" + rsExpense.getTimestamp("expense_date") + "</td>");
                out.println("<td>" + rsExpense.getDouble("sample_price") + "</td>");
                out.println("<td>" + rsExpense.getDouble("total_price") + "</td>");
                out.println("</tr>");

                totalExpense += rsExpense.getDouble("total_price");
                totalSamples++;
            }

            out.println("<tr><td colspan='7'><b>Total Samples Buyed</b></td><td colspan='2'><b>" + totalSamples + "</b></td></tr>");
            out.println("<tr><td colspan='7'><b>Total Money Spent</b></td><td colspan='2'><b>" + totalExpense + "</b></td></tr>");

            out.println("</table>");
            out.println("<br><a href='admin' class='back-button'>Back</a>");

            out.println("</body></html>");

        } catch (Exception ex) {
            ex.printStackTrace();
            out.println("<p>Error: " + ex.getMessage() + "</p>");
        } finally {
            try {
                if (rsBuyed != null) rsBuyed.close();
                if (rsCheck != null) rsCheck.close();
                if (rsExpense != null) rsExpense.close();
                if (pstBuyed != null) pstBuyed.close();
                if (pstFetchExpense != null) pstFetchExpense.close();
                if (con != null) con.close();
                if (out != null) out.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}

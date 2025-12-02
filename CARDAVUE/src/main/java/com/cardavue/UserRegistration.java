package com.cardavue;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/registration")
public class UserRegistration extends HttpServlet {
    private static final long serialVersionUID = 1L;

    final String driver = "com.mysql.cj.jdbc.Driver";
    final String url = "jdbc:mysql://localhost:3306/farm_flavour";
    final String dbUser = "merin";
    final String dbPassword = "merin";

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        out.println("<html>");
        out.println("<head>");
        out.println("<title>Registration Form</title>");
        out.println("<link rel='stylesheet' type='text/css' href='css/registration.css'>");
        out.println("</head>");
        out.println("<body>");
        out.println("<div class='registration-container'>");
        out.println("<form name='registration' method='post' action='" + request.getContextPath() + "/registration'>");
        out.println("<h3>Register Here</h3>");
        out.println("<label>Username</label>");
        out.println("<input type='text' id='userName' name='userName' placeholder='Enter your name' required/>");
        out.println("<label>Password</label>");
        out.println("<input type='password' id='pass' name='pass' placeholder='Enter password' required/>");
        out.println("<label>Email</label>");
        out.println("<input type='email' id='email' name='email' placeholder='Enter your email' required/>");
        out.println("<label>Phone Number</label>");
        out.println("<input type='tel' id='phone' name='phone' pattern='[0-9]{10}' required/>");
        out.println("<label>Address</label>");
        out.println("<textarea name='address' rows='4' cols='50' placeholder='Enter your address' required></textarea>");
        out.println("<label>Select Role</label>");
        out.println("<select name='role' required>");
        out.println("<option value='' disabled selected>---select role---</option>");
        out.println("<option value='vendor'>Vendor</option>");
        out.println("<option value='customer'>Customer</option>");
        out.println("</select>");
        out.println("<input type='submit' value='Register'/>");
        out.println("</form>");
        out.println("</div>");
        out.println("</body>");
        out.println("</html>");
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String userName = request.getParameter("userName");
        String password = request.getParameter("pass");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String address = request.getParameter("address");
        String role = request.getParameter("role");

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        Connection con = null;
        PreparedStatement pst = null;

        try {
            Class.forName(driver);
            con = DriverManager.getConnection(url, dbUser, dbPassword);

            // 1️⃣ Insert into users table first
            String sqlUsers = "INSERT INTO users (user_name, user_password, user_role) VALUES (?, ?, ?)";
            pst = con.prepareStatement(sqlUsers, Statement.RETURN_GENERATED_KEYS);
            pst.setString(1, userName);
            pst.setString(2, password);
            pst.setString(3, role);
            int userInserted = pst.executeUpdate();

            if (userInserted > 0) {
                ResultSet rs = pst.getGeneratedKeys();
                int userId = 0;
                if (rs.next()) {
                    userId = rs.getInt(1);
                }
                rs.close();
                pst.close();

                String sqlRoleTable = "";
                if ("vendor".equalsIgnoreCase(role)) {
                    sqlRoleTable = "INSERT INTO vendors (user_id, vendor_name, vendor_email, vendor_contact_no, vendor_address) VALUES (?, ?, ?, ?, ?)";
                } else if ("customer".equalsIgnoreCase(role)) {
                    sqlRoleTable = "INSERT INTO customers (user_id, customer_name, customer_email, customer_contact_no, customer_address) VALUES (?, ?, ?, ?, ?)";
                } else {
                    out.println("<script>alert('Invalid role selected!');window.history.back();</script>");
                    return;
                }

                pst = con.prepareStatement(sqlRoleTable);
                pst.setInt(1, userId);
                pst.setString(2, userName);
                pst.setString(3, email);
                pst.setString(4, phone);
                pst.setString(5, address);
                int roleInserted = pst.executeUpdate();
                pst.close();

                if (roleInserted > 0) {
                    out.println("<script>alert('Registered successfully!');window.location='login.html';</script>");
                } else {
                    out.println("<script>alert('Failed to insert into role table.');window.history.back();</script>");
                }

            } else {
                out.println("<script>alert('Failed to insert into users table.');window.history.back();</script>");
            }

        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
            out.println("<script>alert('Error: " + e.getMessage() + "');window.history.back();</script>");
        } finally {
            try { if (pst != null) pst.close(); } catch (SQLException e) { e.printStackTrace(); }
            try { if (con != null) con.close(); } catch (SQLException e) { e.printStackTrace(); }
        }
    }
}

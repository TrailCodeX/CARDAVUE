package com.cardavue;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	final String driver = "com.mysql.cj.jdbc.Driver";
	final String url = "jdbc:mysql://localhost:3306/farm_flavour";
	final String dbUser = "merin";
	final String dbPassword = "merin";

	Connection con = null;
	PreparedStatement pst = null;
	ResultSet rs = null;
	

	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		try {
			Class.forName(driver);
			con = DriverManager.getConnection(url, dbUser, dbPassword);

			String username = request.getParameter("username");
			String userPassword = request.getParameter("password");

			pst = con.prepareStatement(
					"SELECT user_id, user_name, user_role FROM users WHERE user_name=? AND user_password=?");
			pst.setString(1, username);
			pst.setString(2, userPassword);

			rs = pst.executeQuery();

			if (rs.next()) {
				int userId = rs.getInt("user_id");
				String userName = rs.getString("user_name");
				String userRole = rs.getString("user_role");

				HttpSession session = request.getSession();
				session.setAttribute("user", userName);
				session.setAttribute("user_id", userId);

				if ("admin".equals(userRole)) {
					response.sendRedirect("admin");
				} else if ("vendor".equals(userRole)) {
					pst = con.prepareStatement("SELECT vendor_id FROM vendors WHERE user_id=?");
					pst.setInt(1, userId);
					ResultSet rst = pst.executeQuery();

					if (rst.next()) {
						int vendorId = rst.getInt("vendor_id");
						session.setAttribute("vendor_id", vendorId);
					}
					response.sendRedirect("vendor");
				} else if ("customer".equals(userRole)) {
					PreparedStatement pstCustomer = con
							.prepareStatement("SELECT customer_id FROM customers WHERE user_id=?");
					pstCustomer.setInt(1, userId);
					ResultSet rst = pstCustomer.executeQuery();
					if (rst.next()) {
						session.setAttribute("customer_id", rst.getInt("customer_id"));
					}
					response.sendRedirect("customer");
				} else {
					response.sendRedirect("noUser");
				}
			} else {
				response.sendRedirect("invalidLogin");
			}

			rs.close();
            pst.close();
            con.close();
		} catch (IOException | SQLException | ClassNotFoundException ex) {
			ex.printStackTrace();
		}
	}
}

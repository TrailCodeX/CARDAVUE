package com.cardavue;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/editUser")
public class UserEdit extends HttpServlet {
	private static final long serialVersionUID = 1L;
	final String driver = "com.mysql.cj.jdbc.Driver";
	final String url = "jdbc:mysql://localhost:3306/farm_flavour";
	final String user = "merin";
	final String password = "merin";

	Connection con = null;
	PreparedStatement pst = null;
	ResultSet rs = null;
	RequestDispatcher dis = null;

	public void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// Forward the request to doPost()
		doPost(request, response);
	}

	public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		try {

			response.setContentType("text/html");
			PrintWriter out = response.getWriter();

			HttpSession session = request.getSession(false);
			String name = (String) session.getAttribute("user");

			Class.forName(driver);
			con = DriverManager.getConnection(url, user, password);

			int uid = Integer.parseInt(request.getParameter("userId"));
			pst = con.prepareStatement("SELECT * FROM users WHERE user_id=?");
			pst.setInt(1, uid);

			rs = pst.executeQuery();

			out.println("<html><body>");
			out.println("<h1>Welcome " + name + "</h1><br><br>");
			out.println("Update User Details");

			out.println("<form name='userUpdate' method='post' action='userUpdate'>");

			while (rs.next()) {
				out.print("<input type='hidden' name='userId' value='" + rs.getInt(1) + "'><br>");
				out.print("User Name <input type='text' name='userName' value='" + rs.getString(2) + "'><br>");
				out.println("Password<input type='text' name='userPassword' value='" + rs.getString(3) + "'><br>");
				out.println("User Role<input type='text' name='userRole' value='" + rs.getString(4) + "'><br>");
			}

			out.println("<input type='submit' value='Update'/>");
			out.println("</form>");
			out.println("</body>");
			out.println("</html>");
			out.close();
			con.close();

		} catch (IOException | SQLException | ClassNotFoundException ex) {
			ex.printStackTrace();
		}

	}
}

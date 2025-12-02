package com.cardavue;

import java.io.IOException;
import java.io.PrintWriter;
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

@WebServlet("/user")
public class Users extends HttpServlet{
	
	private static final long serialVersionUID = 1L;
	final String driver = "com.mysql.cj.jdbc.Driver";
	final String url = "jdbc:mysql://localhost:3306/farm_flavour";
	final String user = "merin";
	final String password = "merin";

	Connection con = null;
	PreparedStatement pst = null;
	ResultSet rs = null;
	
	public void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// Forward the request to doPost()
		doPost(request, response);
	}
	
	
	public void doPost(HttpServletRequest request,HttpServletResponse response) throws ServletException, IOException{
		try {
		
			response.setContentType("text/html");	
			PrintWriter out=response.getWriter();
			HttpSession session=request.getSession(false);
			String name=(String) session.getAttribute("user");
			
			Class.forName(driver);
			con = DriverManager.getConnection(url, user, password);
			pst=con.prepareStatement("SELECT * FROM users");
			rs=pst.executeQuery();
			
			out.println("<html><body>");
			out.println("<h1>Welcome "+name+"</h1><br><br>");
			out.println("<h1>Add User</h1><br>");
			
			out.println("<form name='userSave' method='post' action='userSave'>"
					+ "User Name<input type='text' name='userName' placeholder='Enter name'><br>"
					+ "Password<input type='text' name='userPassword'><br>"
					+ "Role<input type='text' name='userRole'><br>"
					+"<input type='submit' value='Save'/>"
					+"</form>");
			out.println("<table border='1'><tr><th>SLNO</th><th>Name</th><th>Password</th><th>Role</th><th>Action</th><th>Action</th></tr>");
			int i=1;
//			
			while(rs.next()) {
				out.println("<tr><td>"+i+"</td>"
						+ "<td>"+rs.getString(2)+"</td>"
						+ "<td>"+rs.getString(3)+"</td>"
						+ "<td>"+rs.getString(4)+"</td>"
						+ "<td><a href='editUser?userId="+rs.getInt("user_id")+"'>Edit</a></td>"
						+ "<td><a href='deleteUser?userId="+rs.getInt("user_id")+"'>Delete</a></td>"
						+ "</tr>");

				i++;
			}
			out.println("</table>");
			out.println("</body>");
			out.println("</html>");
		}catch (IOException | SQLException | ClassNotFoundException ex) {
				ex.printStackTrace();
			}
	}

}

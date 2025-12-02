package com.cardavue;

import java.io.IOException;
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

@WebServlet("/userSave")
public class UserSave extends HttpServlet{
	private static final long serialVersionUID = 1L;
	final String driver = "com.mysql.cj.jdbc.Driver";
	final String url = "jdbc:mysql://localhost:3306/farm_flavour";
	final String user = "merin";
	final String password = "merin";

	
	Connection con = null;
	PreparedStatement pst = null;
	ResultSet rs = null;
	RequestDispatcher dis = null;

   
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		try {
			Class.forName(driver);
			con = DriverManager.getConnection(url, user, password);
			
			String userName = request.getParameter("userName");
			String userPassword=request.getParameter("userPassword");
			String userRole=request.getParameter("userRole");
			
			
			pst = con.prepareStatement("INSERT INTO users(user_name,user_password,user_role)VALUES(?,?,?)");
			
			pst.setString(1,userName);
			pst.setString(2,userPassword);
			pst.setString(3,userRole);
						
			pst.executeUpdate();
			
			dis = request.getRequestDispatcher("user");
			dis.forward(request, response);
				
		}catch (IOException | SQLException | ClassNotFoundException ex) {
			ex.printStackTrace();
		}
	}

}

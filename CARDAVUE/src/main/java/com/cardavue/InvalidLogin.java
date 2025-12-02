package com.cardavue;

import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/invalidLogin")
public class InvalidLogin extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        out.println("<!DOCTYPE html>");
        out.println("<html>");
        out.println("<head>");
        out.println("<meta charset='UTF-8'>");
        out.println("<title>Invalid Login</title>");
        out.println("<style>");
        out.println("body { font-family: Arial, sans-serif; background:#f8f8f8; text-align:center; padding-top:100px; }");
        out.println(".error-box { background:#fff; padding:20px 40px; border:1px solid #ddd; border-radius:8px; display:inline-block; box-shadow:0 4px 10px rgba(0,0,0,0.1); }");
        out.println(".error-msg { color:red; font-size:18px; margin-bottom:15px; }");
        out.println(".back-btn { background:#007bff; color:white; padding:10px 18px; border:none; border-radius:5px; cursor:pointer; text-decoration:none; }");
        out.println(".back-btn:hover { background:#0056b3; }");
        out.println("</style>");
        out.println("</head>");
        out.println("<body>");
        out.println("<div class='error-box'>");
        out.println("<div class='error-msg'> Invalid Username or Password</div>");
        out.println("<a href='login.html' class='back-btn'>Try Again</a>");
        out.println("</div>");
        out.println("</body>");
        out.println("</html>");

        out.close();
    }
}

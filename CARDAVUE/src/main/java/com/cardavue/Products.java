package com.cardavue;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/product")
@MultipartConfig(maxFileSize = 16177215) 
public class Products extends HttpServlet {

    private static final long serialVersionUID = 1L;
    final String driver = "com.mysql.cj.jdbc.Driver";
    final String url = "jdbc:mysql://localhost:3306/farm_flavour?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    final String user = "merin";
    final String password = "merin";

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        displayProducts(request, response, null);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String productName = request.getParameter("productName");
        String gradeName = request.getParameter("gradeName");
        String priceStr = request.getParameter("productPrice");
        Part filePart = request.getPart("productImage");

        String alertMsg = null;

        if (productName != null && gradeName != null && priceStr != null &&
                !productName.trim().isEmpty() && !gradeName.trim().isEmpty() && !priceStr.trim().isEmpty()) {

            try {
                Class.forName(driver);
                Connection con = DriverManager.getConnection(url, user, password);

                double price = Double.parseDouble(priceStr);

                // Check or insert grade
                int gradeId = -1;
                PreparedStatement pstCheckGrade = con.prepareStatement("SELECT grade_id FROM grade WHERE grade_name=?");
                pstCheckGrade.setString(1, gradeName);
                ResultSet rsGrade = pstCheckGrade.executeQuery();
                if (rsGrade.next()) gradeId = rsGrade.getInt("grade_id");
                rsGrade.close();
                pstCheckGrade.close();

                if (gradeId == -1) {
                    PreparedStatement pstInsertGrade = con.prepareStatement(
                            "INSERT INTO grade(grade_name) VALUES (?)", Statement.RETURN_GENERATED_KEYS);
                    pstInsertGrade.setString(1, gradeName);
                    pstInsertGrade.executeUpdate();
                    ResultSet rsKeys = pstInsertGrade.getGeneratedKeys();
                    if (rsKeys.next()) gradeId = rsKeys.getInt(1);
                    rsKeys.close();
                    pstInsertGrade.close();
                }

                // Check if product exists
                boolean productExists = false;
                PreparedStatement pstCheckProduct = con.prepareStatement(
                        "SELECT product_id FROM product WHERE product_name=? AND grade_id=?");
                pstCheckProduct.setString(1, productName);
                pstCheckProduct.setInt(2, gradeId);
                ResultSet rsCheck = pstCheckProduct.executeQuery();
                if (rsCheck.next()) productExists = true;
                rsCheck.close();
                pstCheckProduct.close();

                if (productExists) alertMsg = "Product already exists!";
                else {
                    // Insert product
                    PreparedStatement pstInsertProduct = con.prepareStatement(
                            "INSERT INTO product(product_name, grade_id, product_price, product_quantity, product_image) VALUES (?,?,?,?,?)");

                    pstInsertProduct.setString(1, productName);
                    pstInsertProduct.setInt(2, gradeId);
                    pstInsertProduct.setDouble(3, price);
                    pstInsertProduct.setDouble(4, 0);

                    if (filePart != null && filePart.getSize() > 0) {
                        InputStream inputStream = filePart.getInputStream();
                        pstInsertProduct.setBlob(5, inputStream);
                    } else pstInsertProduct.setNull(5, java.sql.Types.BLOB);

                    pstInsertProduct.executeUpdate();
                    pstInsertProduct.close();
                    alertMsg = "Product added successfully!";
                }

                con.close();

            } catch (ClassNotFoundException | SQLException e) {
                e.printStackTrace();
                alertMsg = "Database error occurred!";
            } catch (NumberFormatException e) {
                alertMsg = "Invalid price!";
            }
        }

        displayProducts(request, response, alertMsg);
    }

    private void displayProducts(HttpServletRequest request, HttpServletResponse response, String alertMsg) throws IOException {
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        if (alertMsg != null) out.println("<script>alert('" + alertMsg + "');</script>");

        try {
            Class.forName(driver);
            Connection con = DriverManager.getConnection(url, user, password);

            Statement stmt = con.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
            ResultSet rs = stmt.executeQuery(
                    "SELECT p.product_id, p.product_name, p.product_price, g.grade_name " +
                    "FROM product p LEFT JOIN grade g ON p.grade_id = g.grade_id ORDER BY p.product_id DESC");

            HttpSession session = request.getSession(false);
            String name = (session != null) ? (String) session.getAttribute("user") : "Admin";

            out.println("<html><head><title>Products</title>");
            out.println("<style>");
            out.println("body {font-family: Arial, sans-serif; background-color:#f9f9f9; padding:20px;}");
            out.println("h1 {text-align:center; color:#333;}");
            out.println("form {background-color:white; padding:20px; border-radius:8px; width:400px; margin:0 auto; box-shadow:0 0 10px rgba(0,0,0,0.1);}");
            out.println("input[type=text], input[type=file] {width:100%; padding:8px; margin:5px 0 15px 0; border:1px solid #ccc; border-radius:4px;}");
            out.println("input[type=submit] {background-color:#007BFF; color:white; padding:10px 20px; border:none; border-radius:5px; cursor:pointer;}");
            out.println("input[type=submit]:hover {background-color:#0056b3;}");
            out.println("table {border-collapse: collapse; width: 100%; margin-top:30px; background-color:white;}");
            out.println("th, td {border:1px solid #ddd; padding:10px; text-align:center;}");
            out.println("th {background-color:#007BFF; color:white;}");
            out.println("tr:nth-child(even) {background-color:#f2f2f2;}");
            out.println("tr:hover {background-color:#f1f1f1;}");
            out.println("img {border-radius:4px;}");
            out.println("a {text-decoration:none; color:#007BFF;}");
            out.println("a:hover {color:#0056b3;}");
            out.println("</style>");
            out.println("</head><body>");

            out.println("<h1>Welcome " + name + "</h1>");
            out.println("<h1>Products</h1>");

            // Add Product Form
            out.println("<form method='post' action='product' enctype='multipart/form-data'>"
                    + "Product Name:<input type='text' name='productName' required>"
                    + "Grade Name:<input type='text' name='gradeName' required>"
                    + "Price:<input type='text' name='productPrice' required>"
                    + "Upload Image:<input type='file' name='productImage' accept='image/*'>"
                    + "<input type='submit' value='Add Product'>"
                    + "</form>");

            // Product Table
            out.println("<table>");
            out.println("<tr><th>SLNO</th><th>Image</th><th>Product Name</th><th>Grade</th><th>Price</th><th>Edit</th><th>Delete</th></tr>");
            rs.last();
            int total = rs.getRow();
            rs.beforeFirst();

            if (!rs.isBeforeFirst()) out.println("<tr><td colspan='7'>No products found</td></tr>");
            else {
                while (rs.next()) {
                    int productId = rs.getInt("product_id");
                    out.println("<tr>"
                            + "<td>" + total + "</td>"
                            + "<td><img src='imageServlet?productId=" + productId + "' alt='Image' style='width:80px;height:80px;object-fit:cover;'></td>"
                            + "<td>" + rs.getString("product_name") + "</td>"
                            + "<td>" + (rs.getString("grade_name") != null ? rs.getString("grade_name") : "N/A") + "</td>"
                            + "<td>" + rs.getDouble("product_price") + "</td>"
                            + "<td><a href='editProduct?productId=" + productId + "'>Edit</a></td>"
                            + "<td><a href='deleteProduct?productId=" + productId + "'>Delete</a></td>"
                            + "</tr>");
                    total--;
                }
            }

            out.println("</table>");
            out.println("</body></html>");

            rs.close();
            stmt.close();
            con.close();

        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
        }
    }
}

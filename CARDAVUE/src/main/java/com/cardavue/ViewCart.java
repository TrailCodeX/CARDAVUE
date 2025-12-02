package com.cardavue;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/viewCart")
public class ViewCart extends HttpServlet {
    private static final long serialVersionUID = 1L;

    final String driver = "com.mysql.cj.jdbc.Driver";
    final String url = "jdbc:mysql://localhost:3306/farm_flavour";
    final String user = "merin";
    final String password = "merin";

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if(session == null || session.getAttribute("customer_id") == null) {
            response.sendRedirect("login");
            return;
        }

        int customerId = (int) session.getAttribute("customer_id");
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        try {
            Class.forName(driver);
            Connection conn = DriverManager.getConnection(url, user, password);

            String query = "SELECT c.product_id, p.product_name, g.grade_name, p.product_price, c.quantity, p.product_quantity " +
                           "FROM cart c " +
                           "JOIN product p ON c.product_id = p.product_id " +
                           "JOIN grade g ON p.grade_id = g.grade_id " +
                           "WHERE c.customer_id=?";
            PreparedStatement pst = conn.prepareStatement(query);
            pst.setInt(1, customerId);
            ResultSet rs = pst.executeQuery();

            if(!rs.isBeforeFirst()) { 
                out.println("<!DOCTYPE html><html lang='en'><head><meta charset='UTF-8'><title>Cart Empty</title>");
                out.println("<style>");
                out.println("body { font-family: Arial, sans-serif; text-align: center; padding: 100px; }");
                out.println("h2 { color: red; }");
                out.println("a { text-decoration: none; color: #2196F3; font-weight: bold; }");
                out.println("</style></head><body>");
                out.println("<h2>Your cart is empty!</h2>");
                out.println("<p>Please <a href='customer'>add some products</a> to your cart before checking out.</p>");
                out.println("</body></html>");
            } else {
                
                out.println("<!DOCTYPE html><html lang='en'><head><meta charset='UTF-8'><title>View Cart</title>");
                out.println("<style>");
                out.println("table { width: 80%; margin: 20px auto; border-collapse: collapse; }");
                out.println("th, td { padding: 10px; text-align: center; border: 1px solid #ddd; }");
                out.println("th { background-color: #2196F3; color: white; }");
                out.println(".total-row { font-weight: bold; }");
                out.println(".place-order-btn { display: block; margin: 20px auto; padding: 10px 20px; font-size: 16px; background-color: #FF5722; color: white; border: none; border-radius: 5px; cursor: pointer; }");
                out.println(".place-order-btn:hover { background-color: #E64A19; }");
                out.println("input[type=number] { width: 60px; text-align: center; }");
                out.println("button.remove-btn { background-color:red; color:white; border:none; padding:5px 10px; cursor:pointer; border-radius:3px; }");
                out.println("</style></head><body>");
                out.println("<h2 style='text-align:center;'>Your Cart</h2>");

               // boolean hasItems = false;
                double deliveryFee = 60;

                out.println("<table id='cartTable'>");
                out.println("<tr><th>SL No</th><th>Product Name</th><th>Grade</th><th>Price (per kg)</th><th>Quantity (kg)</th><th>Total Price</th><th>Action</th></tr>");

                int slNo = 1;
                while(rs.next()) {
                    //hasItems = true;
                    int productId = rs.getInt("product_id");
                    String productName = rs.getString("product_name");
                    String grade = rs.getString("grade_name");
                    double price = rs.getDouble("product_price");
                    double quantity = rs.getDouble("quantity");
                    double total = price * quantity;
                    double maxQty = rs.getDouble("product_quantity");

                    out.println("<tr>");
                    out.println("<td>" + slNo + "</td>");
                    out.println("<td>" + productName + "</td>");
                    out.println("<td>" + grade + "</td>");
                    out.println("<td class='price'>" + (price % 1 == 0 ? (int)price : String.format("%.2f", price)) + "</td>");
                    out.println("<td><input type='number' min='10' max='" + (int)maxQty + "' step='1' value='" + (int)quantity + "' class='quantity' data-productid='" + productId + "' data-price='" + price + "' data-maxqty='" + (int)maxQty + "'></td>");
                    out.println("<td class='row-total'>" + (total % 1 == 0 ? (int)total : String.format("%.2f", total)) + "</td>");
                    out.println("<td><button class='remove-btn' onclick='removeItem(" + productId + ")'>Remove</button></td>");
                    out.println("</tr>");

                    slNo++;
                }

                out.println("<tr class='total-row'><td colspan='4'>Subtotal</td><td id='subtotal'>0</td><td></td><td></td></tr>");
                out.println("<tr class='total-row'><td colspan='4'>Delivery Fee</td><td id='deliveryFee'>" + (deliveryFee % 1 == 0 ? (int)deliveryFee : String.format("%.2f", deliveryFee)) + "</td><td></td><td></td></tr>");
                out.println("<tr class='total-row'><td colspan='4'>Total Amount</td><td id='totalAmount'>0</td><td></td><td></td></tr>");
                out.println("</table>");
                out.println("<button class='place-order-btn' onclick=\"window.location.href='placeOrder'\">Place Order & Pay</button>");

                
                out.println("<script>");
                out.println("function removeItem(productId){");
                out.println("if(confirm('Are you sure to remove this item?')){");
                out.println("fetch('removeCartItem',{method:'POST', headers:{'Content-Type':'application/x-www-form-urlencoded'}, body:'productId='+productId})");
                out.println(".then(res=>{if(res.ok) location.reload(); else alert('Failed to remove item');});");
                out.println("}}");

                out.println("function updateRowQuantity(input){");
                out.println("let row=input.closest('tr');");
                out.println("let price=parseFloat(input.dataset.price);");
                out.println("let qty=parseInt(input.value);");
                out.println("let maxQty=parseInt(input.dataset.maxqty);");
                out.println("if(qty>maxQty){alert('Maximum quantity is '+maxQty); input.value=maxQty; qty=maxQty;}");
                out.println("row.querySelector('.row-total').innerText=(price*qty % 1 == 0 ? (price*qty).toFixed(0) : (price*qty).toFixed(2));");
                out.println("let subtotal=0; document.querySelectorAll('.row-total').forEach(rt=>subtotal+=parseFloat(rt.innerText));");
                out.println("document.getElementById('subtotal').innerText=(subtotal%1==0?subtotal.toFixed(0):subtotal.toFixed(2));");
                out.println("let delivery=parseFloat(document.getElementById('deliveryFee').innerText);");
                out.println("document.getElementById('totalAmount').innerText=((subtotal+delivery)%1==0?(subtotal+delivery).toFixed(0):(subtotal+delivery).toFixed(2));");
                out.println("fetch('updateCartQuantity',{method:'POST', headers:{'Content-Type':'application/x-www-form-urlencoded'}, body:'productId='+input.dataset.productid+'&quantity='+qty});");
                out.println("}");

                out.println("document.querySelectorAll('.quantity').forEach(input=>input.addEventListener('input',()=>updateRowQuantity(input)));");
                out.println("document.querySelectorAll('.quantity').forEach(input=>updateRowQuantity(input));"); 
                out.println("</script>");
                out.println("</body></html>");
            }

            rs.close();
            pst.close();
            conn.close();
        } catch(Exception e) {
            e.printStackTrace();
            out.println("<p style='color:red;text-align:center;'>Database error: " + e.getMessage() + "</p>");
        }
    }
}

package Ems;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.InputMismatchException;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class Ems extends HttpServlet {
      @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
    		Connection con=null;
    		PreparedStatement ps=null;
    		ResultSet rs=null;
        String eid=req.getParameter("rid");
    	String username=req.getParameter("rnm");
    	String email=req.getParameter("rem");
    	String password=req.getParameter("rpw");
    	String role=req.getParameter("rrole");
    			PrintWriter	pw=resp.getWriter();
    			
    			if(email==null || email.equals("") || password==null ||password.equals("") || username==null || username.equals("") || eid==null || eid.equals("") || role==null || role.equals("")) {
    				 pw.println("<p style='color:red; font-weight:bold; text-align:center; margin-top:10px;'>Credentials cannot be empty</p>");
    			    RequestDispatcher rd=req.getRequestDispatcher("Register.html");
    			    rd.include(req, resp);
    			    return;
    			}


    	try {
    		 Class.forName("com.mysql.cj.jdbc.Driver");
			 con=DriverManager.getConnection("jdbc:mysql://localhost:3306/j2eetest?user=root&&password=root");
			 ps=con.prepareStatement(  "INSERT INTO emscred (eid, ename, email, password, role) VALUES (?,?,?,?,?)");
			 ps.setString(1, eid);
			 ps.setString(2, username );
			 ps.setString(3, email);
			 ps.setString(4, password);
			 ps.setString(5, role);
			 int res=ps.executeUpdate();
			 if(res>0) {
			 
			
				 RequestDispatcher rd=req.getRequestDispatcher("login.html");
			    rd.forward(req, resp);
			 }
			 else {
				    pw.println("<p style='color:red; font-weight:bold; text-align:center; margin-top:10px;'>Some Error has occured with your database </p>"); 
			 }
			 
					
		} catch (ClassNotFoundException | SQLException  e) {
			 if (e.getMessage().contains("Duplicate entry")) {
//			         pw = resp.getWriter();
			        pw.println("<p style='color:red; font-weight:bold; text-align:center; margin-top:10px;'>Email already exists</p>");
			        RequestDispatcher rd=req.getRequestDispatcher("Register.html");
			        rd.include(req, resp);
			    } else {
			        e.printStackTrace(); 
			    }
		}
    	finally {
    		
    		if(rs!=null) {
    			try {
    				rs.close();
    			} catch (SQLException e) {
    				// TODO Auto-generated catch block
    				e.printStackTrace();
    			}
    			if(ps!=null) {
    				try {
    					ps.close();
    				} catch (SQLException e) {
    					// TODO Auto-generated catch block
    					e.printStackTrace();
    				}
    				if(con!=null) {
    					try {
    						con.close();
    					} catch (SQLException e) {
    						// TODO Auto-generated catch block
    						e.printStackTrace();
    					}
    					
    				}
    				
    			}
    		}
    	}
    	
    }
}

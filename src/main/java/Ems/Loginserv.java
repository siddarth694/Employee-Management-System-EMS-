package Ems;

import java.io.*;
import java.sql.*;
import javax.servlet.*;
import javax.servlet.http.*;

public class Loginserv extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String email = req.getParameter("lem");
        String password = req.getParameter("lpw");
        String role = req.getParameter("lrole");

        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        PrintWriter pw = resp.getWriter();

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/j2eetest?user=root&password=root");

            ps = con.prepareStatement(
                    "SELECT * FROM emscred WHERE email=? AND password=? AND role=?");
            ps.setString(1, email);
            ps.setString(2, password);
            ps.setString(3, role);

            rs = ps.executeQuery();

            if (!rs.next()) {
                pw.println("<p style='color:red;text-align:center;margin-top:20px;'>Invalid Credentials</p>");
                RequestDispatcher rd = req.getRequestDispatcher("login.html");
                rd.include(req, resp);
                return;
            }

            String eid = rs.getString(1);
            String ename = rs.getString(2);
            String esal = rs.getString(3);
            String email1 = rs.getString(4);
            String pass1 = rs.getString(5);
            String role1 = rs.getString(6);

            HttpSession session = req.getSession();
            session.setAttribute("eid", eid);
            session.setAttribute("ename", ename);
            session.setAttribute("esal", esal);
            session.setAttribute("email", email1);
            session.setAttribute("password", pass1);
            session.setAttribute("role", role1);

            /* ================= ADMIN UI ================= */
            if (role.equals("admin")) {

                PreparedStatement ps2 = con.prepareStatement("SELECT * FROM emscred");
                ResultSet all = ps2.executeQuery();

                pw.println("<!DOCTYPE html>");
                pw.println("<html><head><meta charset='UTF-8'>");
                pw.println("<title>Admin Dashboard</title>");
                pw.println("<script src='https://cdn.tailwindcss.com'></script>");
                pw.println("</head>");

                pw.println("<body class='min-h-screen text-white' style=\""
                        + "background:radial-gradient(circle at 15% 20%, rgba(124,58,237,0.18), transparent 45%),"
                        + "radial-gradient(circle at 85% 80%, rgba(34,211,238,0.15), transparent 45%),"
                        + "linear-gradient(180deg,#020617,#000000);\">");

                // NAVBAR
             // fetch from session (already exists)
                String displayName = (String) session.getAttribute("ename");
                String displayRole = (String) session.getAttribute("role");

                pw.println("<nav class='m-4 p-4 rounded-2xl bg-white/10 backdrop-blur-xl "
                        + "border border-white/20 shadow-2xl flex items-center'>");

                // LEFT: BRAND
                pw.println("<div class='flex-1 text-xl font-bold tracking-wide'>EMS Dashboard</div>");

                // CENTER: USER NAME (ENHANCED)
                pw.println("<div class='flex-1 text-center'>");
                pw.println("<div class='text-lg font-semibold tracking-wide text-white'>"
                        + displayName
                        + "</div>");
                pw.println("<div class='mt-1 inline-block px-3 py-0.5 text-xs rounded-full "
                        + "bg-white/10 border border-white/20 text-slate-300 tracking-wider'>"
                        + displayRole.toUpperCase()
                        + "</div>");
                pw.println("</div>");

                // RIGHT: LOGOUT
                pw.println("<div class='flex-1 text-right'>");
                pw.println("<a href='main.html' class='text-sm px-4 py-1 rounded-full "
                        + "bg-white/10 border border-white/20 hover:bg-white/20 transition'>"
                        + "Logout</a>");
                pw.println("</div>");

                pw.println("</nav>");


                pw.println("<h2 class='text-center text-3xl font-bold mt-8 mb-6'>All Employees</h2>");

                pw.println("<div class='flex justify-center mb-12'>");
                pw.println("<table class='w-[92%] bg-white/10 backdrop-blur-xl "
                        + "border border-white/20 rounded-2xl overflow-hidden shadow-2xl'>");

                pw.println("<tr class='bg-white/20 text-lg'>"
                        + "<th class='py-3'>ID</th>"
                        + "<th>Name</th>"
                        + "<th>Salary</th>"
                        + "<th>Email</th>"
                        + "<th>Password</th>"
                        + "<th>Role</th>"
                        + "<th>Action</th></tr>");

                while (all.next()) {
                    pw.println("<tr class='border-t border-white/10 hover:bg-white/10 text-center'>");
                    pw.println("<td class='py-3'>" + all.getString(1) + "</td>");
                    pw.println("<td>" + all.getString(2) + "</td>");
                    pw.println("<td>" + all.getString(3) + "</td>");
                    pw.println("<td>" + all.getString(4) + "</td>");
                    pw.println("<td>" + all.getString(5) + "</td>");
                    pw.println("<td>" + all.getString(6) + "</td>");

                    pw.println("<td class='space-x-2'>");

                    pw.println("<form action='admin' method='post' class='inline'>");
                    pw.println("<input type='hidden' name='uid' value='" + all.getString(1) + "'>");
                    pw.println("<button class='bg-green-600 px-4 py-1 rounded-lg'>Update</button>");
                    pw.println("</form>");

                    pw.println("<form action='delete' method='post' class='inline'>");
                    pw.println("<input type='hidden' name='uid' value='" + all.getString(1) + "'>");
                    pw.println("<button class='bg-red-600 px-4 py-1 rounded-lg'>Delete</button>");
                    pw.println("</form>");

                    pw.println("</td></tr>");
                }

                pw.println("</table></div>");
                pw.println("<footer class='text-center text-xs text-slate-400 pb-6'>© EMS Enterprise</footer>");
                pw.println("</body></html>");
                return;
            }

            /* ================= USER UI ================= */
            else {

                pw.println("<!DOCTYPE html>");
                pw.println("<html><head><meta charset='UTF-8'>");
                pw.println("<title>User Dashboard</title>");
                pw.println("<script src='https://cdn.tailwindcss.com'></script>");
                pw.println("</head>");

                pw.println("<body class='min-h-screen text-white' style=\""
                        + "background:radial-gradient(circle at 15% 20%, rgba(124,58,237,0.18), transparent 45%),"
                        + "radial-gradient(circle at 85% 80%, rgba(34,211,238,0.15), transparent 45%),"
                        + "linear-gradient(180deg,#020617,#000000);\">");

             // get logged-in user name from session (already exists)
                String displayName = (String) session.getAttribute("ename");

                pw.println("<nav class='m-4 p-4 rounded-2xl bg-white/10 backdrop-blur-xl "
                        + "border border-white/20 shadow-2xl flex items-center'>");

                // LEFT
                pw.println("<div class='flex-1 text-xl font-bold'>Employee Dashboard</div>");

                // CENTER (ENHANCED WELCOME)
                pw.println("<div class='flex-1 text-center'>");
                pw.println("<div class='text-lg font-semibold tracking-wide text-white'>"
                        + "Welcome, " + displayName
                        + "</div>");
              
                pw.println("</div>");

                // RIGHT
                pw.println("<div class='flex-1 text-right'>");
                pw.println("<a href='main.html' class='text-sm px-4 py-1 rounded-full "
                        + "bg-white/10 border border-white/20 hover:bg-white/20 transition'>"
                        + "Logout</a>");
                pw.println("</div>");

                pw.println("</nav>");


                pw.println("<div class='flex justify-center mt-12'>");
                pw.println("<div class='bg-white/10 backdrop-blur-xl border border-white/20 "
                        + "rounded-2xl p-8 w-[520px] shadow-2xl'>");

                pw.println("<h2 class='text-center text-2xl font-bold mb-6'>My Details</h2>");
                pw.println("<table class='w-full text-left border border-white/20 rounded-xl overflow-hidden'>");

                pw.println("<tr class='bg-white/20'><td class='p-3'>ID</td><td>" + eid + "</td></tr>");
                pw.println("<tr><td class='p-3'>Name</td><td>" + ename + "</td></tr>");
                pw.println("<tr><td class='p-3'>Salary</td><td>" + esal + "</td></tr>");
                pw.println("<tr><td class='p-3'>Email</td><td>" + email1 + "</td></tr>");
                pw.println("<tr><td class='p-3'>Password</td><td>" + pass1 + "</td></tr>");
                pw.println("<tr><td class='p-3'>Role</td><td>" + role1 + "</td></tr>");

                pw.println("</table>");

                pw.println("<form action='user' method='post'>");
                pw.println("<button class='mt-6 w-full bg-indigo-600 py-2 rounded-xl'>Update Details</button>");
                pw.println("</form>");

                pw.println("<form action='delete' method='post'>");
                pw.println("<input type='hidden' name='uid' value='" + eid + "'>");
                pw.println("<button class='mt-4 w-full bg-red-600 py-2 rounded-xl'>Delete Account</button>");
                pw.println("</form>");

                pw.println("</div></div>");
                pw.println("<footer class='text-center text-xs text-slate-400 mt-10'>© EMS Enterprise</footer>");
                pw.println("</body></html>");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

package Ems;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class updategservelet extends HttpServlet {

    Connection con = null;
    PreparedStatement ps = null;
    ResultSet rs = null;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession();

        String role = (String) session.getAttribute("role");
        String editid = req.getParameter("uid");

        String id = null, name = null, sal = null, email = null, pass = null, role1 = null;

        try {
            if (role.equals("admin") && editid != null) {

                con = DriverManager.getConnection(
                        "jdbc:mysql://localhost:3306/j2eetest?user=root&password=root");
                ps = con.prepareStatement("select * from emscred where eid=?");
                ps.setString(1, editid);
                rs = ps.executeQuery();

                if (rs.next()) {
                    id = rs.getString(1);
                    name = rs.getString(2);
                    sal = rs.getString(3);
                    email = rs.getString(4);
                    pass = rs.getString(5);
                    role1 = rs.getString(6);
                } else {
                    RequestDispatcher rd = req.getRequestDispatcher("login.html");
                    rd.forward(req, resp);
                    return;
                }

            } else {
                id = (String) session.getAttribute("eid");
                name = (String) session.getAttribute("ename");
                sal = (String) session.getAttribute("esal");
                email = (String) session.getAttribute("email");
                pass = (String) session.getAttribute("password");
                role1 = (String) session.getAttribute("role");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        PrintWriter pw = resp.getWriter();

        /* ====================== UI START ====================== */

        pw.println("<!DOCTYPE html>");
        pw.println("<html><head>");
        pw.println("<meta charset='UTF-8'>");
        pw.println("<title>Update Employee</title>");
        pw.println("<script src='https://cdn.tailwindcss.com'></script>");
        pw.println("</head>");

        pw.println("<body class='min-h-screen text-white' style=\""
                + "background:radial-gradient(circle at 15% 20%, rgba(124,58,237,0.18), transparent 45%),"
                + "radial-gradient(circle at 85% 80%, rgba(34,211,238,0.15), transparent 45%),"
                + "linear-gradient(180deg,#020617,#000000);\">");

        // NAVBAR
        pw.println("<nav class='m-4 p-4 rounded-2xl bg-white/10 backdrop-blur-xl "
                + "border border-white/20 shadow-2xl flex justify-between items-center'>");
        pw.println("<div class='text-xl font-bold tracking-wide'>EMS • Update Employee</div>");
        pw.println("<button  onclick='history.back()' class='px-4 py-1 text-sm rounded-full "
                + "bg-white/10 border border-white/20'>Back</button>");
        pw.println("</nav>");

        // FORM
        pw.println("<div class='flex justify-center mt-10 mb-16'>");
        pw.println("<form action='updategservelet' method='post' "
                + "class='w-[520px] p-8 rounded-2xl bg-white/10 backdrop-blur-xl "
                + "border border-white/20 shadow-2xl space-y-5'>");

        pw.println("<h2 class='text-center text-2xl font-bold mb-4'>Update Employee Details</h2>");

        pw.println("<input type='hidden' name='loginRole' value='" + role + "'>");

        // ID
        pw.println("<div><label class='text-sm text-slate-300'>Employee ID</label>");
        pw.println("<input type='text' name='uid' value='" + id + "' readonly "
                + "class='w-full mt-1 px-3 py-2 rounded-lg bg-black/40 border border-white/20 text-white'></div>");

        // NAME
        pw.println("<div><label class='text-sm text-slate-300'>Name</label>");
        pw.println("<input type='text' name='uname' value='" + name + "' "
                + "class='w-full mt-1 px-3 py-2 rounded-lg bg-black/40 border border-white/20 text-white'></div>");

        // EMAIL
        pw.println("<div><label class='text-sm text-slate-300'>Email</label>");
        pw.println("<input type='email' name='uemail' value='" + email + "' "
                + "class='w-full mt-1 px-3 py-2 rounded-lg bg-black/40 border border-white/20 text-white'></div>");

        // PASSWORD
        pw.println("<div><label class='text-sm text-slate-300'>Password</label>");
        pw.println("<input type='password' name='upassword' value='" + pass + "' "
                + "class='w-full mt-1 px-3 py-2 rounded-lg bg-black/40 border border-white/20 text-white'></div>");

        if (role.equals("admin")) {

            pw.println("<div><label class='text-sm text-slate-300'>Salary</label>");
            pw.println("<input type='text' name='usal' value='" + sal + "' "
                    + "class='w-full mt-1 px-3 py-2 rounded-lg bg-black/40 border border-white/20 text-white'></div>");

            pw.println("<div><label class='text-sm text-slate-300'>Role</label>");
            pw.println("<input type='text' name='urole' value='" + role1 + "' "
                    + "class='w-full mt-1 px-3 py-2 rounded-lg bg-black/40 border border-white/20 text-white'></div>");

        } else {

            pw.println("<div><label class='text-sm text-slate-300'>Salary</label>");
            pw.println("<input type='text' value='" + sal + "' readonly "
                    + "class='w-full mt-1 px-3 py-2 rounded-lg bg-black/30 border border-white/10 text-slate-300'></div>");

            pw.println("<div><label class='text-sm text-slate-300'>Role</label>");
            pw.println("<input type='text' value='" + role1 + "' readonly "
                    + "class='w-full mt-1 px-3 py-2 rounded-lg bg-black/30 border border-white/10 text-slate-300'></div>");
        }

        pw.println("<button class='w-full mt-4 py-2 rounded-xl font-semibold "
                + "bg-gradient-to-r from-indigo-600 to-violet-600 shadow-lg'>Update</button>");

        pw.println("</form></div>");
        pw.println("</body></html>");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        if (req.getParameter("uname") == null) {
            doGet(req, resp);
            return;
        }

        String role1 = req.getParameter("loginRole");

        String uid = req.getParameter("uid");
        String name = req.getParameter("uname");
        String sal = req.getParameter("usal");
        String email = req.getParameter("uemail");
        String password = req.getParameter("upassword");
        String role = req.getParameter("urole");

        try {
            con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/j2eetest?user=root&password=root");

            PrintWriter pw1 = resp.getWriter();

            if (role1.equals("admin")) {

                ps = con.prepareStatement(
                        "UPDATE emscred SET ename=?, esal=?, email=?, password=?, role=? WHERE eid=?");
                ps.setString(1, name);
                ps.setString(2, sal);
                ps.setString(3, email);
                ps.setString(4, password);
                ps.setString(5, role);
                ps.setString(6, uid);

                ps.executeUpdate();

            } else {

                ps = con.prepareStatement(
                        "UPDATE emscred SET ename=?, email=?, password=? WHERE eid=?");
                ps.setString(1, name);
                ps.setString(2, email);
                ps.setString(3, password);
                ps.setString(4, uid);

                ps.executeUpdate();
            }

            /* ===== SUCCESS UI ===== */

            pw1.println("<!DOCTYPE html>");
            pw1.println("<html><head>");
            pw1.println("<meta charset='UTF-8'>");
            pw1.println("<script src='https://cdn.tailwindcss.com'></script>");
            pw1.println("<title>Update Success</title>");
            pw1.println("</head>");

            pw1.println("<body class='min-h-screen flex items-center justify-center text-white' style=\""
                    + "background:radial-gradient(circle at 15% 20%, rgba(124,58,237,0.18), transparent 45%),"
                    + "radial-gradient(circle at 85% 80%, rgba(34,211,238,0.15), transparent 45%),"
                    + "linear-gradient(180deg,#020617,#000000);\">");

            pw1.println("<div class='bg-white/10 backdrop-blur-xl border border-white/20 "
                    + "rounded-2xl p-10 w-[460px] text-center shadow-2xl'>");

            pw1.println("<h1 class='text-3xl font-bold text-green-400 mb-4'>Updated Successfully</h1>");
            pw1.println("<p class='text-slate-300 mb-6'>Employee information has been updated.</p>");

            pw1.println("<button onclick='history.back()' "
                    + "class='px-6 py-2 rounded-xl bg-indigo-600 shadow-lg'>"
                    + "Go Back</button>");


            pw1.println("</div></body></html>");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

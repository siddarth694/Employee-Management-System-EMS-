package Ems;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class Deleteservlet extends HttpServlet {

    Connection con = null;
    PreparedStatement ps = null;
    ResultSet rs = null;

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession();
        PrintWriter pw = resp.getWriter();

        String role = (String) session.getAttribute("role");
        String uid = req.getParameter("uid");

        try {

            if (role.equals("admin") && uid != null) {

                con = DriverManager.getConnection(
                        "jdbc:mysql://localhost:3306/j2eetest?user=root&password=root");
                ps = con.prepareStatement("DELETE FROM emscred WHERE eid=?");
                ps.setString(1, uid);
                int res = ps.executeUpdate();

                if (res > 0) {
                    renderSuccessUI(pw);
                } else {
                    pw.println("<html><body><h1>No such record found</h1></body></html>");
                }

            } else {

                con = DriverManager.getConnection(
                        "jdbc:mysql://localhost:3306/j2eetest?user=root&password=root");
                ps = con.prepareStatement("DELETE FROM emscred WHERE eid=?");
                ps.setString(1, uid);
                int res = ps.executeUpdate();

                if (res > 0) {
                    renderSuccessUI(pw);
                } else {
                    pw.println("<html><body><h1>No such record found</h1></body></html>");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /* ===================== UI ONLY ===================== */
    private void renderSuccessUI(PrintWriter pw) {

        pw.println("<!DOCTYPE html>");
        pw.println("<html><head>");
        pw.println("<meta charset='UTF-8'>");
        pw.println("<title>Delete Success</title>");
        pw.println("<script src='https://cdn.tailwindcss.com'></script>");
        pw.println("</head>");

        pw.println("<body class='min-h-screen flex items-center justify-center text-white' style=\""
                + "background:radial-gradient(circle at 15% 20%, rgba(124,58,237,0.18), transparent 45%),"
                + "radial-gradient(circle at 85% 80%, rgba(34,211,238,0.15), transparent 45%),"
                + "linear-gradient(180deg,#020617,#000000);\">");

        pw.println("<div class='bg-white/10 backdrop-blur-xl border border-white/20 "
                + "rounded-2xl p-10 w-[460px] text-center shadow-2xl'>");

        pw.println("<h1 class='text-3xl font-bold text-red-400 mb-4'>Record Deleted</h1>");
        pw.println("<p class='text-slate-300 text-lg mb-6'>"
                + "The employee record has been permanently removed from the system."
                + "</p>");

        /* ✅ BACK TO DASHBOARD (UI CHANGE ONLY) */
        pw.println("<button onclick='history.back()' "
                + "class='px-6 py-2 rounded-xl font-semibold "
                + "bg-gradient-to-r from-indigo-600 to-violet-600 shadow-lg'>"
                + "Go Back</button>");

        pw.println("</div>");
        pw.println("</body></html>");
    }
}

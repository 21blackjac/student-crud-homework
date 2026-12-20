package ma.school;

import ma.school.dao.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;
import java.sql.Date;

@WebServlet("/students")
public class StudentServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
	private final StudentDao dao = new StudentDao();

    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("text/html;charset=UTF-8");
        String action = req.getParameter("action");
        try {
            if ("delete".equals(action)) {
                dao.delete(Integer.parseInt(req.getParameter("id")));
                res.sendRedirect(req.getContextPath() + "/students");
                return;
            }
            if ("edit".equals(action)) {
                form(res, dao.find(Integer.parseInt(req.getParameter("id"))));
                return;
            }
            if ("new".equals(action)) {
                form(res, null);
                return;
            }
            PrintWriter o = res.getWriter();
            o.print("<!doctype html><html><head><meta charset='utf-8'><title>Students</title><style>body{font:16px Arial;background:#f4f6fb;margin:40px}main{max-width:900px;margin:auto;background:white;padding:28px;border-radius:14px}table{width:100%;border-collapse:collapse}td,th{padding:12px;border-bottom:1px solid #ddd;text-align:left}a,button{color:#2458c5}</style></head><body><main><h1>Student CRUD — Servlet</h1><p><a href='?action=new'>+ Add student</a></p><table><tr><th>ID</th><th>First name</th><th>Last name</th><th>Birth date</th><th>Actions</th></tr>");
            for (Student s : dao.all())
                o.printf(
                        "<tr><td>%d</td><td>%s</td><td>%s</td><td>%s</td><td><a href='?action=edit&id=%d'>Edit</a> · <a href='?action=delete&id=%d' onclick=\"return confirm('Delete this student?')\">Delete</a></td></tr>",
                        s.getId(), esc(s.getFirstName()), esc(s.getLastName()), s.getBirthDate(), s.getId(), s.getId());
            o.print("</table></main></body></html>");
        } catch (Exception e) {
            res.sendError(500, "Database error: " + e.getMessage());
        }
    }

    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        req.setCharacterEncoding("UTF-8");
        try {
            Student s = new Student(req.getParameter("firstName").trim(), req.getParameter("lastName").trim(),
                    Date.valueOf(req.getParameter("birthDate")));
            String id = req.getParameter("id");
            if (id != null && !id.isEmpty())
                s.setId(Integer.parseInt(id));
            dao.save(s);
            res.sendRedirect(req.getContextPath() + "/students");
        } catch (Exception e) {
            res.sendError(400, "Check the form values and database connection.");
        }
    }

    private void form(HttpServletResponse r, Student s) throws IOException {
        PrintWriter o = r.getWriter();
        int id = s == null ? 0 : s.getId();
        String f = s == null ? "" : esc(s.getFirstName()), l = s == null ? "" : esc(s.getLastName()),
                d = s == null ? "" : s.getBirthDate().toString();
        o.printf(
                "<!doctype html><html><head><meta charset='utf-8'><title>Student form</title></head><body><h1>%s student</h1><form method='post'><input type='hidden' name='id' value='%d'>First name <input required name='firstName' value='%s'><br>Last name <input required name='lastName' value='%s'><br>Birth date <input required type='date' name='birthDate' value='%s'><br><button>Save</button> <a href='%s/students'>Cancel</a></form></body></html>",
                id == 0 ? "Add" : "Edit", id, f, l, d, r.encodeURL("."));
    }

    private String esc(String s) {
        return s == null ? ""
                : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'",
                        "&#39;");
    }
}

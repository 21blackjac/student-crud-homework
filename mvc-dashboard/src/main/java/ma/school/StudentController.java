package ma.school;

import ma.school.dao.*;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.Date;

@WebServlet("/students")
public class StudentController extends HttpServlet {
    private static final long serialVersionUID = 1L;
	private final StudentDao dao = new StudentDao();

    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            String action = req.getParameter("action");
            if ("delete".equals(action)) {
                dao.delete(Integer.parseInt(req.getParameter("id")));
                res.sendRedirect(req.getContextPath() + "/students");
                return;
            }
            if ("edit".equals(action)) {
                req.setAttribute("student", dao.find(Integer.parseInt(req.getParameter("id"))));
                req.getRequestDispatcher("/WEB-INF/views/student-form.jsp").forward(req, res);
                return;
            }
            if ("new".equals(action)) {
                req.getRequestDispatcher("/WEB-INF/views/student-form.jsp").forward(req, res);
                return;
            }
            req.setAttribute("students", dao.all());
            req.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(req, res);
        } catch (Exception e) {
            throw new ServletException("Unable to load student data", e);
        }
    }

    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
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
            throw new ServletException("Unable to save student. Check the submitted values and database.", e);
        }
    }
}

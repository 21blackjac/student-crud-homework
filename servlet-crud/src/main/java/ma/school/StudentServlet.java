package ma.school;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Date;
import java.util.List;

import ma.school.dao.Student;
import ma.school.dao.StudentDao;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Handles student requests and writes the HTML response itself. */
@WebServlet("/students")
public class StudentServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final StudentDao studentDao = new StudentDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        String action = request.getParameter("action");

        try {
            if ("delete".equals(action)) {
                int id = readId(request.getParameter("id"));
                if (id > 0) {
                    studentDao.delete(id);
                }
                response.sendRedirect(request.getContextPath() + "/students");
                return;
            }

            if ("new".equals(action)) {
                showForm(response, null);
                return;
            }

            if ("edit".equals(action)) {
                int id = readId(request.getParameter("id"));
                Student student = studentDao.findById(id);
                showForm(response, student);
                return;
            }

            showStudentList(request, response);
        } catch (Exception error) {
            throw new ServletException("Could not load student information.", error);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        try {
            String firstName = request.getParameter("firstName");
            String lastName = request.getParameter("lastName");
            String birthDate = request.getParameter("birthDate");

            if (isBlank(firstName) || isBlank(lastName) || isBlank(birthDate)) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Please fill in all fields.");
                return;
            }

            Student student = new Student(firstName.trim(), lastName.trim(), Date.valueOf(birthDate));
            int id = readId(request.getParameter("id"));
            if (id > 0) {
                student.setId(id);
            }

            studentDao.save(student);
            response.sendRedirect(request.getContextPath() + "/students");
        } catch (IllegalArgumentException error) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Please enter a valid date.");
        } catch (Exception error) {
            throw new ServletException("Could not save the student.", error);
        }
    }

    private void showStudentList(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        List<Student> students = studentDao.findAll();
        PrintWriter out = response.getWriter();
        String studentsUrl = request.getContextPath() + "/students";

        out.println("<!doctype html>");
        out.println("<html><head><meta charset='UTF-8'><title>Students</title>");
        out.println("<style>body{font:16px Arial;background:#f4f6fb;margin:40px;color:#20283b}"
                + "main{max-width:900px;margin:auto;background:white;padding:28px;border-radius:14px}"
                + "table{width:100%;border-collapse:collapse}td,th{padding:12px;"
                + "border-bottom:1px solid #ddd;text-align:left}</style></head><body>");
        out.println("<main><h1>Student CRUD - Servlet</h1>");
        out.println("<p><a href='" + studentsUrl + "?action=new'>Add student</a></p>");
        out.println("<table><tr><th>ID</th><th>First name</th><th>Last name</th>"
                + "<th>Birth date</th><th>Actions</th></tr>");

        for (Student student : students) {
            out.println("<tr><td>" + student.getId() + "</td><td>"
                    + escapeHtml(student.getFirstName()) + "</td><td>"
                    + escapeHtml(student.getLastName()) + "</td><td>"
                    + student.getBirthDate() + "</td><td>");
            out.println("<a href='" + studentsUrl + "?action=edit&id=" + student.getId()
                    + "'>Edit</a> | <a href='" + studentsUrl + "?action=delete&id="
                    + student.getId() + "' onclick=\"return confirm('Delete this student?')\">Delete</a>");
            out.println("</td></tr>");
        }

        out.println("</table></main></body></html>");
    }

    private void showForm(HttpServletResponse response, Student student) throws IOException {
        boolean editing = student != null;
        String id = editing ? String.valueOf(student.getId()) : "";
        String firstName = editing ? escapeHtml(student.getFirstName()) : "";
        String lastName = editing ? escapeHtml(student.getLastName()) : "";
        String birthDate = editing ? student.getBirthDate().toString() : "";
        PrintWriter out = response.getWriter();

        out.println("<!doctype html><html><head><meta charset='UTF-8'>"
                + "<title>Student form</title></head><body>");
        out.println("<h1>" + (editing ? "Edit" : "Add") + " student</h1>");
        out.println("<form method='post' action='students'>");
        out.println("<input type='hidden' name='id' value='" + id + "'>");
        out.println("<label>First name <input required name='firstName' value='" + firstName
                + "'></label><br>");
        out.println("<label>Last name <input required name='lastName' value='" + lastName
                + "'></label><br>");
        out.println("<label>Birth date <input required type='date' name='birthDate' value='"
                + birthDate + "'></label><br>");
        out.println("<button type='submit'>Save</button> ");
        out.println("<a href='students'>Cancel</a></form></body></html>");
    }

    private int readId(String value) {
        try {
            return Integer.parseInt(value);
        } catch (Exception error) {
            return 0;
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String escapeHtml(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}

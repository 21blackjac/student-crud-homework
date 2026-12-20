package ma.school;

import ma.school.dao.Student;
import ma.school.dao.StudentDao;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Date;

@WebServlet("/students")
public class StudentController extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final StudentDao studentDao = new StudentDao();

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String action = request.getParameter("action");
            if ("delete".equals(action)) {
                int id = readId(request.getParameter("id"));
                if (id > 0) {
                    studentDao.delete(id);
                }
                response.sendRedirect(request.getContextPath() + "/students");
                return;
            }
            if ("edit".equals(action)) {
                int id = readId(request.getParameter("id"));
                request.setAttribute("student", studentDao.findById(id));
                request.getRequestDispatcher("/WEB-INF/views/student-form.jsp").forward(request, response);
                return;
            }
            if ("new".equals(action)) {
                request.getRequestDispatcher("/WEB-INF/views/student-form.jsp").forward(request, response);
                return;
            }
            request.setAttribute("students", studentDao.findAll());
            request.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(request, response);
        } catch (Exception e) {
            throw new ServletException("Unable to load student data", e);
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        try {
            String firstName = request.getParameter("firstName");
            String lastName = request.getParameter("lastName");
            String birthDate = request.getParameter("birthDate");
            if (isBlank(firstName) || isBlank(lastName) || isBlank(birthDate)) {
                throw new IllegalArgumentException("All fields are required.");
            }
            Student student = new Student(firstName.trim(), lastName.trim(), Date.valueOf(birthDate));
            int id = readId(request.getParameter("id"));
            if (id > 0) {
                student.setId(id);
            }
            studentDao.save(student);
            response.sendRedirect(request.getContextPath() + "/students");
        } catch (IllegalArgumentException error) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Please enter valid student details.");
        } catch (Exception error) {
            throw new ServletException("Unable to save student. Check the database connection.", error);
        }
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
}

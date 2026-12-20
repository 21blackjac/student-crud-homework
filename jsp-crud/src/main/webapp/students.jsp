<%@ page import="ma.school.dao.Student,ma.school.dao.StudentDao,java.util.List,java.sql.Date" %>
<%!
  private String esc(String s) {
    if (s == null) return "";
    return s
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&#39;");
  }

  private int number(String s) {
    try {
      return Integer.parseInt(s);
    } catch (Exception e) {
      return -1;
    }
  }
%>
<%
  request.setCharacterEncoding("UTF-8");
  StudentDao dao = new StudentDao();
  String message = "";

  try {
    if ("POST".equalsIgnoreCase(request.getMethod())) {
      String firstName = request.getParameter("firstName");
      String lastName = request.getParameter("lastName");
      String birthDate = request.getParameter("birthDate");
      if (firstName == null || firstName.trim().isEmpty()
          || lastName == null || lastName.trim().isEmpty()
          || birthDate == null || birthDate.isEmpty()) {
        throw new IllegalArgumentException("All fields are required.");
      }
      Student s = new Student(
          firstName.trim(), lastName.trim(), Date.valueOf(birthDate)
      );
      int id = number(request.getParameter("id"));
      if (id > 0) s.setId(id);
      dao.save(s);
      response.sendRedirect("students.jsp");
      return;
    }

    if ("delete".equals(request.getParameter("action"))) {
      int id = number(request.getParameter("id"));
      if (id > 0) dao.delete(id);
      response.sendRedirect("students.jsp");
      return;
    }
  } catch (Exception e) {
    message = "Could not save the student. Check the fields and database connection.";
  }

  Student editing = null;
  if ("edit".equals(request.getParameter("action"))) {
    int id = number(request.getParameter("id"));
      if (id > 0) editing = dao.findById(id);
  }

  List<Student> students = dao.findAll();
%>
<!doctype html>
<html>
  <head>
    <meta charset="utf-8">
    <title>Student CRUD — JSP</title>
    <style>
      body {
        font: 16px Arial;
        background: #f4f6fb;
        margin: 40px;
        color: #20283b;
      }

      main {
        max-width: 980px;
        margin: auto;
        background: white;
        padding: 28px;
        border-radius: 14px;
      }

      table {
        width: 100%;
        border-collapse: collapse;
        margin-top: 22px;
      }

      td,
      th {
        padding: 12px;
        border-bottom: 1px solid #e4e7ef;
        text-align: left;
      }

      input,
      button {
        padding: 9px;
        margin: 5px;
        border: 1px solid #ccd3e0;
        border-radius: 6px;
      }

      button {
        background: #315ad6;
        color: white;
      }
    </style>
  </head>
  <body>
    <main>
      <h1>Student CRUD at JSP</h1>

      <% if (!message.isEmpty()) { %>
        <p><%=esc(message)%></p>
      <% } %>

      <h2><%=editing == null ? "Add student" : "Edit student"%></h2>
      <form method="post">
        <input type="hidden" name="id" value="<%=editing == null ? 0 : editing.getId()%>">
        <input
          required
          name="firstName"
          placeholder="First name"
          value="<%=editing == null ? "" : esc(editing.getFirstName())%>"
        >
        <input
          required
          name="lastName"
          placeholder="Last name"
          value="<%=editing == null ? "" : esc(editing.getLastName())%>"
        >
        <input
          required
          type="date"
          name="birthDate"
          value="<%=editing == null ? "" : editing.getBirthDate()%>"
        >
        <button>Save student</button>
      </form>

      <h2>Students (<%=students.size()%>)</h2>
      <table>
        <thead>
          <tr>
            <th>ID</th>
            <th>First name</th>
            <th>Last name</th>
            <th>Birth date</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          <% for (Student s : students) { %>
            <tr>
              <td><%=s.getId()%></td>
              <td><%=esc(s.getFirstName())%></td>
              <td><%=esc(s.getLastName())%></td>
              <td><%=s.getBirthDate()%></td>
              <td>
                <a href="?action=edit&id=<%=s.getId()%>">Edit</a>
                <a
                  href="?action=delete&id=<%=s.getId()%>"
                  onclick="return confirm('Delete this student?')"
                >Delete</a>
              </td>
            </tr>
          <% } %>
        </tbody>
      </table>
    </main>
  </body>
</html>

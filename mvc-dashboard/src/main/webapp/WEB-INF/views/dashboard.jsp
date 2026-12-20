<%@ page import="java.util.*,ma.school.dao.Student" %>
<%
  List<Student> students = (List<Student>) request.getAttribute("students");
  String ctx = request.getContextPath();
%>
<!doctype html>
<html>
  <head>
    <meta charset="utf-8">
    <title>Admin dashboard · Students</title>
    <link rel="stylesheet" href="<%=ctx%>/assets/style.css">
  </head>
  <body>
    <aside class="sidebar">
      <div class="brand">Campus<span>Admin</span></div>
      <a class="active" href="<%=ctx%>/students"> &nbsp; Students</a>
      <div class="side-note">STUDENT MANAGEMENT</div>
    </aside>

    <main class="main">
      <header>
        <div>
          <p class="eyebrow">ADMINISTRATION / STUDENTS</p>
          <h1>Student dashboard</h1>
        </div>
        <a class="button" href="<%=ctx%>/students?action=new">+� Add student</a>
      </header>

      <section class="cards">
        <article class="card">
          <span class="label">TOTAL STUDENTS</span>
          <strong><%=students.size()%></strong>
          <small>Registered in the system</small>
        </article>
        <article class="card">
          <span class="label">MANAGEMENT</span>
          <strong>CRUD</strong>
          <small>Create, view, edit, and delete records</small>
        </article>
      </section>

      <section class="panel">
        <div class="panel-head">
          <div>
            <h2>All students</h2>
            <p>Manage student records and birth dates.</p>
          </div>
          <span class="count"><%=students.size()%> records</span>
        </div>

        <div class="table-wrap">
          <table>
            <thead>
              <tr>
                <th>STUDENT</th>
                <th>ID</th>
                <th>DATE OF BIRTH</th>
                <th>ACTIONS</th>
              </tr>
            </thead>
            <tbody>
              <% if (students == null || students.isEmpty()) { %>
                <tr>
                  <td colspan="4" class="empty">No students yet. Add the first student to get started.</td>
                </tr>
              <% } else { %>
                <% for (Student s : students) { %>
                  <tr>
                    <td>
                      <span class="avatar"><%=s.getFirstName().substring(0, 1).toUpperCase()%></span>
                      <b><%=s.getFirstName()%> <%=s.getLastName()%></b>
                    </td>
                    <td>#<%=s.getId()%></td>
                    <td><%=s.getBirthDate()%></td>
                    <td>
                      <a class="action" href="<%=ctx%>/students?action=edit&id=<%=s.getId()%>">Edit</a>
                      <a
                        class="action danger"
                        href="<%=ctx%>/students?action=delete&id=<%=s.getId()%>"
                        onclick="return confirm('Delete this student?')"
                      >Delete</a>
                    </td>
                  </tr>
                <% } %>
              <% } %>
            </tbody>
          </table>
        </div>
      </section>

      <footer>Student Management · MVC CRUD exercise</footer>
    </main>
  </body>
</html>
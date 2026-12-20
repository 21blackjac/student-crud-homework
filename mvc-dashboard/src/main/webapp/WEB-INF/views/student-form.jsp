<%@ page import="ma.school.dao.Student" %>
<%
  Student student = (Student) request.getAttribute("student");
  boolean edit = student != null;
  String ctx = request.getContextPath();
%>
<!doctype html>
<html>
  <head>
    <meta charset="utf-8">
    <title><%=edit ? "Edit" : "Add"%> student</title>
    <link rel="stylesheet" href="<%=ctx%>/assets/style.css">
  </head>
  <body>
    <aside class="sidebar">
      <div class="brand">Campus<span>Admin</span></div>
      <a href="<%=ctx%>/students">♧ &nbsp; Students</a>
      <div class="side-note">STUDENT MANAGEMENT</div>
    </aside>

    <main class="main">
      <header>
        <div>
          <p class="eyebrow">
            <a href="<%=ctx%>/students">STUDENTS</a> / <%=edit ? "EDIT" : "NEW"%>
          </p>
          <h1><%=edit ? "Edit student" : "Add a student"%></h1>
        </div>
      </header>

      <section class="panel form-panel">
        <p class="muted">Enter the student's details below.</p>
        <form method="post" action="<%=ctx%>/students">
          <input type="hidden" name="id" value="<%=edit ? student.getId() : ""%>">

          <label>
            First name
            <input
              required
              maxlength="100"
              name="firstName"
              value="<%=edit ? student.getFirstName() : ""%>"
            >
          </label>

          <label>
            Last name
            <input
              required
              maxlength="100"
              name="lastName"
              value="<%=edit ? student.getLastName() : ""%>"
            >
          </label>

          <label>
            Date of birth
            <input
              required
              type="date"
              name="birthDate"
              value="<%=edit ? student.getBirthDate() : ""%>"
            >
          </label>

          <div class="form-actions">
            <a class="button secondary" href="<%=ctx%>/students">Cancel</a>
            <button class="button" type="submit">Save student</button>
          </div>
        </form>
      </section>
    </main>
  </body>
</html>
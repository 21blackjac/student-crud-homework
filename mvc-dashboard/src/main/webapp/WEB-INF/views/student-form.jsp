<%@ page import="ma.school.dao.Student" %>
<%
    Student student = (Student) request.getAttribute("student");
    boolean editing = student != null;
    String contextPath = request.getContextPath();
%>
<%!
    private String escapeHtml(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
%>
<!doctype html>
<html>
<head>
    <meta charset="UTF-8">
    <title><%= editing ? "Edit" : "Add" %> student</title>
    <link rel="stylesheet" href="<%= contextPath %>/assets/style.css">
</head>
<body>
    <aside class="sidebar">
        <div class="brand">Campus<span>Admin</span></div>
        <a href="<%= contextPath %>/students">Students</a>
        <div class="side-note">STUDENT MANAGEMENT</div>
    </aside>

    <main class="main">
        <header>
            <div>
                <p class="eyebrow"><a href="<%= contextPath %>/students">STUDENTS</a> / <%= editing ? "EDIT" : "NEW" %></p>
                <h1><%= editing ? "Edit student" : "Add a student" %></h1>
            </div>
        </header>

        <section class="panel form-panel">
            <p class="muted">Enter the student's details below.</p>
            <form method="post" action="<%= contextPath %>/students">
                <input type="hidden" name="id" value="<%= editing ? student.getId() : "" %>">
                <label>First name
                    <input required maxlength="100" name="firstName" value="<%= editing ? escapeHtml(student.getFirstName()) : "" %>">
                </label>
                <label>Last name
                    <input required maxlength="100" name="lastName" value="<%= editing ? escapeHtml(student.getLastName()) : "" %>">
                </label>
                <label>Date of birth
                    <input required type="date" name="birthDate" value="<%= editing ? student.getBirthDate() : "" %>">
                </label>
                <div class="form-actions">
                    <a class="button secondary" href="<%= contextPath %>/students">Cancel</a>
                    <button class="button" type="submit">Save student</button>
                </div>
            </form>
        </section>
    </main>
</body>
</html>

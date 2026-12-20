<%@ page import="java.util.List,ma.school.dao.Student" %>
<%
    List<Student> students = (List<Student>) request.getAttribute("students");
    String contextPath = request.getContextPath();
    if (students == null) {
        students = java.util.Collections.emptyList();
    }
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
    <title>Student Dashboard</title>
    <link rel="stylesheet" href="<%= contextPath %>/assets/style.css">
</head>
<body>
    <aside class="sidebar">
        <div class="brand">Campus<span>Admin</span></div>
        <a class="active" href="<%= contextPath %>/students">Students</a>
        <div class="side-note">STUDENT MANAGEMENT</div>
    </aside>

    <main class="main">
        <header>
            <div>
                <p class="eyebrow">ADMINISTRATION / STUDENTS</p>
                <h1>Student dashboard</h1>
            </div>
            <a class="button" href="<%= contextPath %>/students?action=new">Add student</a>
        </header>

        <section class="cards">
            <article class="card">
                <span class="label">TOTAL STUDENTS</span>
                <strong><%= students.size() %></strong>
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
                <span class="count"><%= students.size() %> records</span>
            </div>

            <div class="table-wrap">
                <table>
                    <thead>
                        <tr><th>STUDENT</th><th>ID</th><th>DATE OF BIRTH</th><th>ACTIONS</th></tr>
                    </thead>
                    <tbody>
                        <% if (students.isEmpty()) { %>
                            <tr><td colspan="4" class="empty">No students yet. Add the first student.</td></tr>
                        <% } else { %>
                            <% for (Student student : students) { %>
                                <tr>
                                    <td>
                                        <span class="avatar"><%= student.getFirstName().isEmpty() ? "?" : escapeHtml(student.getFirstName().substring(0, 1).toUpperCase()) %></span>
                                        <b><%= escapeHtml(student.getFirstName()) %> <%= escapeHtml(student.getLastName()) %></b>
                                    </td>
                                    <td>#<%= student.getId() %></td>
                                    <td><%= student.getBirthDate() %></td>
                                    <td>
                                        <a class="action" href="<%= contextPath %>/students?action=edit&id=<%= student.getId() %>">Edit</a>
                                        <a class="action danger" href="<%= contextPath %>/students?action=delete&id=<%= student.getId() %>" onclick="return confirm('Delete this student?')">Delete</a>
                                    </td>
                                </tr>
                            <% } %>
                        <% } %>
                    </tbody>
                </table>
            </div>
        </section>
        <footer>Student Management - MVC CRUD exercise</footer>
    </main>
</body>
</html>

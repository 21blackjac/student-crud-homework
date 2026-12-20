# Student CRUD homework (Eclipse + Tomcat 11)

This workspace contains **three independent implementations** of the assignment. Each module builds its own WAR and uses the same MySQL database schema. The Servlet API uses `jakarta.*` for Tomcat 11. Use JDK 17 or later.

## Import and run

1. Install JDK 17 or later, Eclipse IDE for Enterprise Java and Web Developers, Maven, MySQL, and Tomcat 11.
2. In MySQL Workbench or the MySQL command line, run `database/schema.sql`.
3. If needed, edit the connection settings in each module's `src/main/java/ma/school/dao/DB.java` (default user `root`, blank password, database `DB_SOC_ISI_FTA`).
4. In Eclipse choose **File → Import → Maven → Existing Maven Projects**, select this folder, and import all four projects.
5. Add Tomcat 11 in Eclipse, then run one WAR module at a time on the server. URLs:
   - `/servlet-crud/students`
   - `/jsp-crud/students.jsp`
   - `/mvc-dashboard/students`

The JDBC driver is included as a Maven dependency. No login is configured: the dashboard is an admin-style CRUD interface for this classroom exercise, not an authenticated production system.

## What each version demonstrates

- `servlet-crud`: servlet generates HTML and handles CRUD requests.
- `jsp-crud`: JSP page handles requests and renders the CRUD interface (kept in one JSP to demonstrate this approach).
- `mvc-dashboard`: DAO/model, servlet controller, JSP views, and a styled admin dashboard.

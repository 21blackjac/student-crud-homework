package ma.school.dao;

import java.sql.*;
import java.util.*;

public class StudentDao {
    public List<Student> all() throws SQLException {
        List<Student> out = new ArrayList<>();
        try (Connection c = DB.getConnection();
                PreparedStatement p = c.prepareStatement("SELECT * FROM STUDENTS ORDER BY ID_STUDENT DESC");
                ResultSet r = p.executeQuery()) {
            while (r.next())
                out.add(read(r));
        }
        return out;
    }

    public Student find(int id) throws SQLException {
        try (Connection c = DB.getConnection();
                PreparedStatement p = c.prepareStatement("SELECT * FROM STUDENTS WHERE ID_STUDENT=?")) {
            p.setInt(1, id);
            try (ResultSet r = p.executeQuery()) {
                return r.next() ? read(r) : null;
            }
        }
    }

    public void save(Student s) throws SQLException {
        String q = s.getId() == 0
                ? "INSERT INTO STUDENTS(FIRST_NAME_STUDENT,LAST_NAME_STUDENT,DATE_BIRTH_STUDENT) VALUES(?,?,?)"
                : "UPDATE STUDENTS SET FIRST_NAME_STUDENT=?,LAST_NAME_STUDENT=?,DATE_BIRTH_STUDENT=? WHERE ID_STUDENT=?";
        try (Connection c = DB.getConnection(); PreparedStatement p = c.prepareStatement(q)) {
            p.setString(1, s.getFirstName());
            p.setString(2, s.getLastName());
            p.setDate(3, s.getBirthDate());
            if (s.getId() != 0)
                p.setInt(4, s.getId());
            p.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection c = DB.getConnection();
                PreparedStatement p = c.prepareStatement("DELETE FROM STUDENTS WHERE ID_STUDENT=?")) {
            p.setInt(1, id);
            p.executeUpdate();
        }
    }

    private Student read(ResultSet r) throws SQLException {
        Student s = new Student();
        s.setId(r.getInt("ID_STUDENT"));
        s.setFirstName(r.getString("FIRST_NAME_STUDENT"));
        s.setLastName(r.getString("LAST_NAME_STUDENT"));
        s.setBirthDate(r.getDate("DATE_BIRTH_STUDENT"));
        return s;
    }
}

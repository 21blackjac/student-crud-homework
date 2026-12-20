package ma.school.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Runs the SQL commands for students. */
public class StudentDao {

    public List<Student> findAll() throws SQLException {
        List<Student> students = new ArrayList<Student>();
        String sql = "SELECT * FROM STUDENTS ORDER BY ID_STUDENT DESC";

        try (Connection connection = DB.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {

            while (results.next()) {
                Student student = readStudent(results);
                students.add(student);
            }
        }
        return students;
    }

    public Student findById(int id) throws SQLException {
        String sql = "SELECT * FROM STUDENTS WHERE ID_STUDENT = ?";

        try (Connection connection = DB.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);

            try (ResultSet results = statement.executeQuery()) {
                if (results.next()) {
                    return readStudent(results);
                }
            }
        }
        return null;
    }

    public void save(Student student) throws SQLException {
        if (student.getId() == 0) {
            String sql = "INSERT INTO STUDENTS "
                    + "(FIRST_NAME_STUDENT, LAST_NAME_STUDENT, DATE_BIRTH_STUDENT) "
                    + "VALUES (?, ?, ?)";

            try (Connection connection = DB.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, student.getFirstName());
                statement.setString(2, student.getLastName());
                statement.setDate(3, student.getBirthDate());
                statement.executeUpdate();
            }
        } else {
            String sql = "UPDATE STUDENTS SET FIRST_NAME_STUDENT = ?, "
                    + "LAST_NAME_STUDENT = ?, DATE_BIRTH_STUDENT = ? WHERE ID_STUDENT = ?";

            try (Connection connection = DB.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, student.getFirstName());
                statement.setString(2, student.getLastName());
                statement.setDate(3, student.getBirthDate());
                statement.setInt(4, student.getId());
                statement.executeUpdate();
            }
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM STUDENTS WHERE ID_STUDENT = ?";

        try (Connection connection = DB.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        }
    }

    private Student readStudent(ResultSet results) throws SQLException {
        Student student = new Student();
        student.setId(results.getInt("ID_STUDENT"));
        student.setFirstName(results.getString("FIRST_NAME_STUDENT"));
        student.setLastName(results.getString("LAST_NAME_STUDENT"));
        student.setBirthDate(results.getDate("DATE_BIRTH_STUDENT"));
        return student;
    }
}

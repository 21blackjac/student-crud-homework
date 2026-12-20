package ma.school.dao;

import java.sql.Date;

public class Student {
    private int id;
    private String firstName, lastName;
    private Date birthDate;

    public Student() {
    }

    public Student(String f, String l, Date d) {
        firstName = f;
        lastName = l;
        birthDate = d;
    }

    public int getId() {
        return id;
    }

    public void setId(int v) {
        id = v;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String v) {
        firstName = v;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String v) {
        lastName = v;
    }

    public Date getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(Date v) {
        birthDate = v;
    }
}

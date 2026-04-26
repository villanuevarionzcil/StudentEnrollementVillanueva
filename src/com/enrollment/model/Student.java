package com.enrollment.model;

/**
 * Model class representing a row in the Student table.
 */
public class Student {

    private int    studentId;
    private String firstName;
    private String lastName;
    private int    age;
    private String email;

    // ── Constructors ───────────────────────────────────────────────────────────

    public Student() {}

    public Student(int studentId, String firstName, String lastName, int age, String email) {
        this.studentId = studentId;
        this.firstName = firstName;
        this.lastName  = lastName;
        this.age       = age;
        this.email     = email;
    }

    /** Constructor without ID (used when inserting a new record). */
    public Student(String firstName, String lastName, int age, String email) {
        this(0, firstName, lastName, age, email);
    }

    // ── Getters & Setters ──────────────────────────────────────────────────────

    public int    getStudentId()              { return studentId; }
    public void   setStudentId(int studentId) { this.studentId = studentId; }

    public String getFirstName()               { return firstName; }
    public void   setFirstName(String firstName){ this.firstName = firstName; }

    public String getLastName()                { return lastName; }
    public void   setLastName(String lastName) { this.lastName = lastName; }

    public int    getAge()                     { return age; }
    public void   setAge(int age)              { this.age = age; }

    public String getEmail()                   { return email; }
    public void   setEmail(String email)       { this.email = email; }

    /** Convenience: full name for display in combo boxes. */
    public String getFullName() { return firstName + " " + lastName; }

    @Override
    public String toString() { return getFullName(); }
}

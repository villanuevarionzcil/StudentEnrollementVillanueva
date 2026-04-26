package com.enrollment.model;

import java.time.LocalDate;

/**
 * Model class representing a row in the Enrolled_Subject table,
 * enriched with denormalized student/course names for display.
 */
public class Enrollment {

    private int       enrollmentId;
    private int       studentId;
    private int       courseId;
    private LocalDate enrollmentDate;

    // Denormalized display fields (populated by JOIN queries)
    private String studentName;
    private String courseName;

    // ── Constructors ───────────────────────────────────────────────────────────

    public Enrollment() {}

    public Enrollment(int enrollmentId, int studentId, int courseId,
                      LocalDate enrollmentDate, String studentName, String courseName) {
        this.enrollmentId   = enrollmentId;
        this.studentId      = studentId;
        this.courseId       = courseId;
        this.enrollmentDate = enrollmentDate;
        this.studentName    = studentName;
        this.courseName     = courseName;
    }

    // ── Getters & Setters ──────────────────────────────────────────────────────

    public int       getEnrollmentId()                     { return enrollmentId; }
    public void      setEnrollmentId(int enrollmentId)     { this.enrollmentId = enrollmentId; }

    public int       getStudentId()                        { return studentId; }
    public void      setStudentId(int studentId)           { this.studentId = studentId; }

    public int       getCourseId()                         { return courseId; }
    public void      setCourseId(int courseId)             { this.courseId = courseId; }

    public LocalDate getEnrollmentDate()                   { return enrollmentDate; }
    public void      setEnrollmentDate(LocalDate date)     { this.enrollmentDate = date; }

    public String    getStudentName()                      { return studentName; }
    public void      setStudentName(String studentName)    { this.studentName = studentName; }

    public String    getCourseName()                       { return courseName; }
    public void      setCourseName(String courseName)      { this.courseName = courseName; }
}

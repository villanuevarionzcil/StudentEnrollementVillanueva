package com.enrollment.model;

/**
 * Model class representing a row in the Course table.
 */
public class Course {

    private int    courseId;
    private String courseName;
    private String courseDescription;
    private int    credits;

    // ── Constructors ───────────────────────────────────────────────────────────

    public Course() {}

    public Course(int courseId, String courseName, String courseDescription, int credits) {
        this.courseId          = courseId;
        this.courseName        = courseName;
        this.courseDescription = courseDescription;
        this.credits           = credits;
    }

    /** Constructor without ID (used when inserting). */
    public Course(String courseName, String courseDescription, int credits) {
        this(0, courseName, courseDescription, credits);
    }

    // ── Getters & Setters ──────────────────────────────────────────────────────

    public int    getCourseId()                           { return courseId; }
    public void   setCourseId(int courseId)               { this.courseId = courseId; }

    public String getCourseName()                         { return courseName; }
    public void   setCourseName(String courseName)        { this.courseName = courseName; }

    public String getCourseDescription()                  { return courseDescription; }
    public void   setCourseDescription(String desc)       { this.courseDescription = desc; }

    public int    getCredits()                            { return credits; }
    public void   setCredits(int credits)                 { this.credits = credits; }

    @Override
    public String toString() { return courseName; }
}

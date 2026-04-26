package com.enrollment.dao;

import com.enrollment.model.Enrollment;
import com.enrollment.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for the Enrolled_Subject table.
 * Provides Create, Read, and Delete operations.
 * (Update is not required per the activity spec.)
 */
public class EnrollmentDAO {

    // ── CREATE ─────────────────────────────────────────────────────────────────

    /**
     * Enrols a student in a course with today's date.
     *
     * @param studentId the student to enrol
     * @param courseId  the course to enrol in
     * @return true if the insert was successful
     * @throws SQLException on database error or duplicate enrolment
     */
    public boolean enrollStudent(int studentId, int courseId) throws SQLException {
        String sql = "INSERT INTO Enrolled_Subject (student_id, course_id, enrollment_date) "
                   + "VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt (1, studentId);
            pstmt.setInt (2, courseId);
            pstmt.setDate(3, Date.valueOf(LocalDate.now()));

            return pstmt.executeUpdate() > 0;
        }
    }

    // ── READ ───────────────────────────────────────────────────────────────────

    /**
     * Returns all enrolments, joined with student and course names,
     * ordered by enrolment date descending.
     *
     * @return List of Enrollment objects
     * @throws SQLException on database error
     */
    public List<Enrollment> getAllEnrollments() throws SQLException {
        List<Enrollment> enrollments = new ArrayList<>();

        String sql = "SELECT e.enrollment_id, e.student_id, e.course_id, e.enrollment_date, "
                   + "       CONCAT(s.first_name, ' ', s.last_name) AS student_name, "
                   + "       c.course_name "
                   + "FROM   Enrolled_Subject e "
                   + "JOIN   Student s ON e.student_id = s.student_id "
                   + "JOIN   Course  c ON e.course_id  = c.course_id "
                   + "ORDER  BY e.enrollment_date DESC, student_name";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs   = stmt.executeQuery(sql)) {

            while (rs.next()) {
                enrollments.add(mapRow(rs));
            }
        }
        return enrollments;
    }

    /**
     * Checks if a student is already enrolled in a course.
     *
     * @param studentId student PK
     * @param courseId  course PK
     * @return true if the combination exists in Enrolled_Subject
     * @throws SQLException on database error
     */
    public boolean isAlreadyEnrolled(int studentId, int courseId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Enrolled_Subject "
                   + "WHERE student_id = ? AND course_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, studentId);
            pstmt.setInt(2, courseId);

            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    // ── DELETE ─────────────────────────────────────────────────────────────────

    /**
     * Deletes an enrolment record by primary key.
     *
     * @param enrollmentId the enrollment's PK
     * @return true if the deletion affected at least one row
     * @throws SQLException on database error
     */
    public boolean deleteEnrollment(int enrollmentId) throws SQLException {
        String sql = "DELETE FROM Enrolled_Subject WHERE enrollment_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, enrollmentId);
            return pstmt.executeUpdate() > 0;
        }
    }

    // ── Helper ─────────────────────────────────────────────────────────────────

    private Enrollment mapRow(ResultSet rs) throws SQLException {
        return new Enrollment(
            rs.getInt   ("enrollment_id"),
            rs.getInt   ("student_id"),
            rs.getInt   ("course_id"),
            rs.getDate  ("enrollment_date").toLocalDate(),
            rs.getString("student_name"),
            rs.getString("course_name")
        );
    }
}

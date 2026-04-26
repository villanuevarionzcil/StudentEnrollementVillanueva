package com.enrollment.gui;

import com.enrollment.dao.CourseDAO;
import com.enrollment.dao.EnrollmentDAO;
import com.enrollment.dao.StudentDAO;
import com.enrollment.model.Course;
import com.enrollment.model.Enrollment;
import com.enrollment.model.Student;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Java Swing window for Enrollment operations with Navigation.
 */
public class EnrollmentManagementWindow extends JFrame {

    // ── DAOs ──
    private final EnrollmentDAO enrollmentDAO = new EnrollmentDAO();
    private final StudentDAO    studentDAO    = new StudentDAO();
    private final CourseDAO      courseDAO     = new CourseDAO();

    // ── Form components ──
    private JComboBox<Student> cbStudents;
    private JComboBox<Course>  cbCourses;

    // ── Table ──
    private JTable            table;
    private DefaultTableModel tableModel;

    // ── Buttons ──
    private JButton btnEnroll, btnDelete, btnRefresh;
    
    // ── Navigation Buttons ──
    private JButton btnGoToStudents, btnGoToCourses;

    public EnrollmentManagementWindow() {
        setTitle("Enrollment Management System");
        setSize(900, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponents();
        loadDropdowns();
        loadEnrollments();
    }

    private void initComponents() {
        setLayout(new BorderLayout(15, 15));
        ((JPanel) getContentPane()).setBorder(new EmptyBorder(15, 15, 15, 15));

        // ── Title ──
        JLabel title = new JLabel("ENROLLMENT MANAGEMENT", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(new Color(30, 132, 73)); // Green Theme
        add(title, BorderLayout.NORTH);

        // ── Top: Form panel ──
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(30, 132, 73), 2),
            " Create New Enrollment ", TitledBorder.LEFT, TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 14), new Color(30, 132, 73)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Student Selection
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        formPanel.add(new JLabel("Select Student:"), gbc);
        cbStudents = new JComboBox<>();
        gbc.gridx = 1; gbc.weightx = 1;
        formPanel.add(cbStudents, gbc);

        // Course Selection
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        formPanel.add(new JLabel("Select Course:"), gbc);
        cbCourses = new JComboBox<>();
        gbc.gridx = 1; gbc.weightx = 1;
        formPanel.add(cbCourses, gbc);

        // Action Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        btnEnroll  = createButton("ENROLL STUDENT", new Color(39, 174, 96));
        btnDelete  = createButton("REMOVE SELECTED", new Color(192, 57, 43));
        btnRefresh = createButton("REFRESH LISTS", new Color(41, 128, 185));
        btnPanel.add(btnEnroll); 
        btnPanel.add(btnDelete); 
        btnPanel.add(btnRefresh);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        formPanel.add(btnPanel, gbc);

        add(formPanel, BorderLayout.NORTH);

        // ── Center: Table ──
        String[] cols = {"Enrollment ID", "Student Name", "Course Name", "Date Enrolled"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(25);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createTitledBorder(" Active Enrollment Records "));
        add(scrollPane, BorderLayout.CENTER);

        // ── South: Navigation Panel ──
        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        navPanel.setBackground(new Color(244, 244, 244));
        navPanel.setBorder(new MatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY));
        
        btnGoToStudents = createButton("MANAGE STUDENTS", new Color(33, 97, 140));
        btnGoToCourses  = createButton("MANAGE COURSES", new Color(142, 68, 173));
        
        navPanel.add(new JLabel("Quick Switch:"));
        navPanel.add(btnGoToStudents);
        navPanel.add(btnGoToCourses);
        add(navPanel, BorderLayout.SOUTH);

        // ── Events ──
        btnEnroll.addActionListener(e -> enrollStudent());
        btnDelete.addActionListener(e -> deleteEnrollment());
        btnRefresh.addActionListener(e -> { loadDropdowns(); loadEnrollments(); });

        btnGoToStudents.addActionListener(e -> {
            new StudentManagementWindow().setVisible(true);
            this.dispose();
        });

        btnGoToCourses.addActionListener(e -> {
            new CourseManagementWindow().setVisible(true);
            this.dispose();
        });
    }

    // ── Logic Methods ──

    private void enrollStudent() {
        Student student = (Student) cbStudents.getSelectedItem();
        Course course = (Course) cbCourses.getSelectedItem();

        if (student == null || course == null) {
            showError("Please select both a student and a course.");
            return;
        }

        try {
            if (enrollmentDAO.isAlreadyEnrolled(student.getStudentId(), course.getCourseId())) {
                showError(student.getFullName() + " is already in " + course.getCourseName());
                return;
            }
            if (enrollmentDAO.enrollStudent(student.getStudentId(), course.getCourseId())) {
                showSuccess("Successfully enrolled!");
                loadEnrollments();
            }
        } catch (SQLException ex) { showError(ex.getMessage()); }
    }

    private void deleteEnrollment() {
        int row = table.getSelectedRow();
        if (row == -1) { showError("Select an enrollment to remove."); return; }

        int enrollmentId = (int) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Remove this enrollment record?", "Confirm", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                if (enrollmentDAO.deleteEnrollment(enrollmentId)) {
                    showSuccess("Enrollment removed.");
                    loadEnrollments();
                }
            } catch (SQLException ex) { showError(ex.getMessage()); }
        }
    }

    private void loadDropdowns() {
        try {
            cbStudents.removeAllItems();
            for (Student s : studentDAO.getAllStudents()) cbStudents.addItem(s);
            cbCourses.removeAllItems();
            for (Course c : courseDAO.getAllCourses()) cbCourses.addItem(c);
        } catch (SQLException ex) { showError("Dropdown Load Error: " + ex.getMessage()); }
    }

    private void loadEnrollments() {
        tableModel.setRowCount(0);
        try {
            List<Enrollment> list = enrollmentDAO.getAllEnrollments();
            for (Enrollment e : list) {
                tableModel.addRow(new Object[]{
                    e.getEnrollmentId(), e.getStudentName(), e.getCourseName(), e.getEnrollmentDate()
                });
            }
        } catch (SQLException ex) { showError("Table Load Error: " + ex.getMessage()); }
    }

    private JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void showSuccess(String msg) { JOptionPane.showMessageDialog(this, msg); }
    private void showError(String msg) { JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE); }
}
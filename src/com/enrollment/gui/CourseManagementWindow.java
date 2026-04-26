package com.enrollment.gui;

import com.enrollment.dao.CourseDAO;
import com.enrollment.model.Course;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Java Swing window for Course CRUD operations with full navigation.
 */
public class CourseManagementWindow extends JFrame {

    // ── DAO ──
    private final CourseDAO courseDAO = new CourseDAO();

    // ── Form fields ──
    private JTextField tfCourseName;
    private JTextArea  taDescription;
    private JTextField tfCredits;

    // ── Table ──
    private JTable            table;
    private DefaultTableModel tableModel;

    // ── Buttons ──
    private JButton btnAdd, btnUpdate, btnDelete, btnClear;
    
    // ── Navigation Buttons ──
    private JButton btnGoToStudents;
    private JButton btnGoToEnrollment;

    private int selectedCourseId = -1;

    public CourseManagementWindow() {
        setTitle("Course Management System");
        setSize(900, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponents();
        loadCourses();
    }

    private void initComponents() {
        setLayout(new BorderLayout(15, 15));
        ((JPanel) getContentPane()).setBorder(new EmptyBorder(15, 15, 15, 15));

        // ── Title ──
        JLabel title = new JLabel("COURSE MANAGEMENT", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(new Color(108, 52, 131)); // Purple Theme
        add(title, BorderLayout.NORTH);

        // ── Left: Form panel ──
        JPanel leftPanel = new JPanel(new BorderLayout(10, 10));
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(108, 52, 131), 2),
            " Course Details ", TitledBorder.LEFT, TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 14), new Color(108, 52, 131)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Course Name
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        formPanel.add(new JLabel("Course Name:"), gbc);
        tfCourseName = new JTextField(15);
        gbc.gridx = 1; gbc.weightx = 1;
        formPanel.add(tfCourseName, gbc);

        // Description
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0; gbc.anchor = GridBagConstraints.NORTHWEST;
        formPanel.add(new JLabel("Description:"), gbc);
        taDescription = new JTextArea(4, 15);
        taDescription.setLineWrap(true);
        taDescription.setWrapStyleWord(true);
        JScrollPane descScroll = new JScrollPane(taDescription);
        gbc.gridx = 1; gbc.weightx = 1; gbc.fill = GridBagConstraints.BOTH;
        formPanel.add(descScroll, gbc);

        // Credits
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0; gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(new JLabel("Credits:"), gbc);
        tfCredits = new JTextField(15);
        gbc.gridx = 1; gbc.weightx = 1;
        formPanel.add(tfCredits, gbc);

        // CRUD Buttons
        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        btnAdd    = createButton("ADD",    new Color(39, 174, 96));
        btnUpdate = createButton("UPDATE", new Color(41, 128, 185));
        btnDelete = createButton("DELETE", new Color(192, 57, 43));
        btnClear  = createButton("CLEAR",  new Color(127, 140, 141));
        btnPanel.add(btnAdd); btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete); btnPanel.add(btnClear);

        leftPanel.add(formPanel, BorderLayout.CENTER);
        leftPanel.add(btnPanel, BorderLayout.SOUTH);
        add(leftPanel, BorderLayout.WEST);

        // ── Center: Table ──
        String[] cols = {"ID", "Course Name", "Description", "Credits"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(25);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createTitledBorder(" Available Courses "));
        add(scrollPane, BorderLayout.CENTER);

        // ── South: Navigation Panel ──
        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        navPanel.setBackground(new Color(244, 244, 244));
        navPanel.setBorder(new MatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY));
        
        btnGoToStudents = createButton("MANAGE STUDENTS", new Color(33, 97, 140));
        btnGoToEnrollment = createButton("MANAGE ENROLLMENTS", new Color(211, 84, 0));
        
        navPanel.add(new JLabel("Navigate to:"));
        navPanel.add(btnGoToStudents);
        navPanel.add(btnGoToEnrollment);
        add(navPanel, BorderLayout.SOUTH);

        // ── Wire events ──
        btnAdd.addActionListener(e -> addCourse());
        btnUpdate.addActionListener(e -> updateCourse());
        btnDelete.addActionListener(e -> deleteCourse());
        btnClear.addActionListener(e -> clearForm());

        // Navigation actions
        btnGoToStudents.addActionListener(e -> {
            new StudentManagementWindow().setVisible(true);
            this.dispose();
        });

        btnGoToEnrollment.addActionListener(e -> {
            new EnrollmentManagementWindow().setVisible(true);
            this.dispose();
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) populateFormFromTable();
        });
    }

    // ── CRUD Logic ──

    private void addCourse() {
        if (!validateForm()) return;
        try {
            Course c = new Course(tfCourseName.getText().trim(), taDescription.getText().trim(),
                                Integer.parseInt(tfCredits.getText().trim()));
            if (courseDAO.addCourse(c)) {
                showSuccess("Course added!");
                clearForm(); loadCourses();
            }
        } catch (Exception ex) { showError(ex.getMessage()); }
    }

    private void updateCourse() {
        if (selectedCourseId == -1) { showError("Select a course first!"); return; }
        if (!validateForm()) return;
        try {
            Course c = new Course(selectedCourseId, tfCourseName.getText().trim(), 
                                taDescription.getText().trim(), Integer.parseInt(tfCredits.getText().trim()));
            if (courseDAO.updateCourse(c)) {
                showSuccess("Course updated!");
                clearForm(); loadCourses();
            }
        } catch (Exception ex) { showError(ex.getMessage()); }
    }

    private void deleteCourse() {
        if (selectedCourseId == -1) { showError("Select a course first!"); return; }
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this course and all its enrollments?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                if (courseDAO.deleteCourse(selectedCourseId)) {
                    loadCourses(); clearForm();
                }
            } catch (Exception ex) { showError(ex.getMessage()); }
        }
    }

    private void loadCourses() {
        tableModel.setRowCount(0);
        try {
            List<Course> courses = courseDAO.getAllCourses();
            for (Course c : courses) {
                tableModel.addRow(new Object[]{c.getCourseId(), c.getCourseName(), c.getCourseDescription(), c.getCredits()});
            }
        } catch (SQLException ex) { showError(ex.getMessage()); }
    }

    private void populateFormFromTable() {
        int row = table.getSelectedRow();
        if (row != -1) {
            selectedCourseId = (int) tableModel.getValueAt(row, 0);
            tfCourseName.setText((String) tableModel.getValueAt(row, 1));
            taDescription.setText((String) tableModel.getValueAt(row, 2));
            tfCredits.setText(tableModel.getValueAt(row, 3).toString());
        }
    }

    private void clearForm() {
        tfCourseName.setText(""); taDescription.setText(""); tfCredits.setText("");
        selectedCourseId = -1; table.clearSelection();
    }

    private boolean validateForm() {
        if (tfCourseName.getText().isEmpty() || tfCredits.getText().isEmpty()) return false;
        try { return Integer.parseInt(tfCredits.getText().trim()) > 0; }
        catch (Exception e) { return false; }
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
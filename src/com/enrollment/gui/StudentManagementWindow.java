package com.enrollment.gui;

import com.enrollment.dao.StudentDAO;
import com.enrollment.model.Student;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Full Student Management Window with CRUD and Navigation.
 */
public class StudentManagementWindow extends JFrame {

    private final StudentDAO studentDAO = new StudentDAO();

    // Form fields
    private JTextField tfFirstName, tfLastName, tfAge, tfEmail;

    // Table elements
    private JTable table;
    private DefaultTableModel tableModel;

    // Action Buttons
    private JButton btnAdd, btnUpdate, btnDelete, btnClear;
    
    // Navigation Buttons
    private JButton btnOpenCourses, btnOpenEnrollment;

    private int selectedStudentId = -1;

    public StudentManagementWindow() {
        setTitle("Student Information System - Management");
        setSize(900, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponents();
        loadStudents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(15, 15));
        ((JPanel) getContentPane()).setBorder(new EmptyBorder(15, 15, 15, 15));

        // --- TITLE ---
        JLabel title = new JLabel("STUDENT MANAGEMENT SYSTEM", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(new Color(44, 62, 80));
        add(title, BorderLayout.NORTH);

        
        JButton btnToCourses = new JButton("Manage Courses");
        JButton btnToEnrollment = new JButton("Manage Enrollments");

        btnToCourses.addActionListener(e -> {
            new CourseManagementWindow().setVisible(true);
            this.dispose(); // This is the key to closing the current window
        });

        btnToEnrollment.addActionListener(e -> {
            new EnrollmentManagementWindow().setVisible(true);
            this.dispose();
        });

        // --- LEFT: FORM PANEL ---
        JPanel leftPanel = new JPanel(new BorderLayout(10, 10));
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(52, 152, 219), 2),
            " Student Details ", TitledBorder.LEFT, TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 14), new Color(52, 152, 219)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        tfFirstName = addFormRow(formPanel, gbc, "First Name:", 0);
        tfLastName  = addFormRow(formPanel, gbc, "Last Name:",  1);
        tfAge       = addFormRow(formPanel, gbc, "Age:",       2);
        tfEmail     = addFormRow(formPanel, gbc, "Email:",     3);

        // CRUD Button Panel
        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        btnAdd    = createButton("ADD",    new Color(39, 174, 96));
        btnUpdate = createButton("UPDATE", new Color(41, 128, 185));
        btnDelete = createButton("DELETE", new Color(192, 57, 43));
        btnClear  = createButton("CLEAR",  new Color(127, 140, 141));

        btnPanel.add(btnAdd);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);
        btnPanel.add(btnClear);

        leftPanel.add(formPanel, BorderLayout.CENTER);
        leftPanel.add(btnPanel, BorderLayout.SOUTH);
        add(leftPanel, BorderLayout.WEST);

        // --- CENTER: TABLE PANEL ---
        String[] cols = {"ID", "First Name", "Last Name", "Age", "Email"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.getTableHeader().setBackground(new Color(52, 73, 94));
        table.getTableHeader().setForeground(Color.WHITE);
        table.setRowHeight(25);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createTitledBorder(" Registered Students "));
        add(scrollPane, BorderLayout.CENTER);

        // --- SOUTH: NAVIGATION PANEL ---
        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 10));
        navPanel.setBackground(new Color(236, 240, 241));
        
        btnOpenCourses = createButton("MANAGE COURSES", new Color(142, 68, 173));
        btnOpenEnrollment = createButton("MANAGE ENROLLMENTS", new Color(211, 84, 0));

        navPanel.add(new JLabel("Quick Navigation:"));
        navPanel.add(btnOpenCourses);
        navPanel.add(btnOpenEnrollment);
        add(navPanel, BorderLayout.SOUTH);

        // --- EVENTS ---
        btnAdd.addActionListener(e -> addStudent());
        btnUpdate.addActionListener(e -> updateStudent());
        btnDelete.addActionListener(e -> deleteStudent());
        btnClear.addActionListener(e -> clearForm());

        btnOpenCourses.addActionListener(e -> {
            new CourseManagementWindow().setVisible(true);
            this.dispose();
        });

        btnOpenEnrollment.addActionListener(e -> {
            new EnrollmentManagementWindow().setVisible(true);
            this.dispose();
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) populateFormFromTable();
        });
    }

    // --- LOGIC METHODS ---

    private void addStudent() {
        if (!validateForm()) return;
        try {
            Student s = new Student(tfFirstName.getText().trim(), tfLastName.getText().trim(),
                                   Integer.parseInt(tfAge.getText().trim()), tfEmail.getText().trim());
            if (studentDAO.addStudent(s)) {
                JOptionPane.showMessageDialog(this, "Student Added!");
                clearForm();
                loadStudents();
            }
        } catch (Exception ex) { showError(ex.getMessage()); }
    }

    private void updateStudent() {
        if (selectedStudentId == -1) { showError("Select a student first!"); return; }
        if (!validateForm()) return;
        try {
            Student s = new Student(selectedStudentId, tfFirstName.getText().trim(), tfLastName.getText().trim(),
                                   Integer.parseInt(tfAge.getText().trim()), tfEmail.getText().trim());
            if (studentDAO.updateStudent(s)) {
                JOptionPane.showMessageDialog(this, "Student Updated!");
                clearForm();
                loadStudents();
            }
        } catch (Exception ex) { showError(ex.getMessage()); }
    }

    private void deleteStudent() {
        if (selectedStudentId == -1) { showError("Select a student first!"); return; }
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this student?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                if (studentDAO.deleteStudent(selectedStudentId)) {
                    loadStudents();
                    clearForm();
                }
            } catch (Exception ex) { showError(ex.getMessage()); }
        }
    }

    private void loadStudents() {
        tableModel.setRowCount(0);
        try {
            List<Student> students = studentDAO.getAllStudents();
            for (Student s : students) {
                tableModel.addRow(new Object[]{s.getStudentId(), s.getFirstName(), s.getLastName(), s.getAge(), s.getEmail()});
            }
        } catch (SQLException ex) { showError("Loading Error: " + ex.getMessage()); }
    }

    private void populateFormFromTable() {
        int row = table.getSelectedRow();
        if (row != -1) {
            selectedStudentId = (int) tableModel.getValueAt(row, 0);
            tfFirstName.setText((String) tableModel.getValueAt(row, 1));
            tfLastName.setText((String) tableModel.getValueAt(row, 2));
            tfAge.setText(tableModel.getValueAt(row, 3).toString());
            tfEmail.setText((String) tableModel.getValueAt(row, 4));
        }
    }

    private void clearForm() {
        tfFirstName.setText(""); tfLastName.setText(""); tfAge.setText(""); tfEmail.setText("");
        selectedStudentId = -1;
        table.clearSelection();
    }

    private boolean validateForm() {
        return !tfFirstName.getText().isEmpty() && !tfLastName.getText().isEmpty() && tfEmail.getText().contains("@");
    }

    private JTextField addFormRow(JPanel panel, GridBagConstraints gbc, String label, int row) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);
        JTextField tf = new JTextField(15);
        gbc.gridx = 1; gbc.weightx = 1;
        panel.add(tf, gbc);
        return tf;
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

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
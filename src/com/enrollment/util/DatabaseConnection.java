package com.enrollment.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    // Check your image_df7363.jpg: your schema is student_information_system
    private static final String URL = "jdbc:mysql://localhost:3306/student_enrollment_db";
    private static final String USER = "root";
    private static final String PASSWORD = "989596"; 

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package com.enrollment.gui;

public class StudentEnrollment {
    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> {
            // This starts the chain. The buttons will handle the rest!
            new com.enrollment.gui.StudentManagementWindow().setVisible(true);
        });
    }
}
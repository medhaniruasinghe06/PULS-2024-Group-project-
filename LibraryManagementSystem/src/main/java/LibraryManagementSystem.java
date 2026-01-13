package com.mycompany.librarymanagementsystem;

import database.DatabaseConnection;
import views.LoginFrame;

public class LibraryManagementSystem {
    public static void main(String[] args) {
        // Initialize database
        DatabaseConnection db = DatabaseConnection.getInstance();
        System.out.println("Library Management System started!");
        
        // Launch Login GUI
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new LoginFrame().setVisible(true);
            }
        });
    }
}
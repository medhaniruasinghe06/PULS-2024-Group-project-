package controllers;

import database.DatabaseConnection;
import models.User;
import models.Admin;
import models.Librarian;
import java.sql.*;

public class UserController {
    private Connection connection;
    
    public UserController() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }
    
    // Login method - returns User object (demonstrates Polymorphism)
    public User login(String username, String password) {
        String sql = "SELECT * FROM users WHERE username=?";
        
        try {
            PreparedStatement pstmt = connection.prepareStatement(sql);
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                String dbPassword = rs.getString("password");
                String role = rs.getString("role");
                int userId = rs.getInt("user_id");
                
                // Create appropriate User object based on role (Polymorphism)
                User user = null;
                
                if (role.equals("Admin")) {
                    user = new Admin(username, dbPassword);
                } else if (role.equals("Librarian")) {
                    user = new Librarian(username, dbPassword);
                }
                
                if (user != null && user.authenticate(password)) {
                    user.setUserId(userId);
                    rs.close();
                    pstmt.close();
                    return user;  // Return User (can be Admin or Librarian - Polymorphism)
                }
            }
            
            rs.close();
            pstmt.close();
        } catch (SQLException e) {
            System.err.println("Error during login: " + e.getMessage());
        }
        
        return null;  // Login failed
    }
    
    // Add new user (Admin only)
    public boolean addUser(User user) {
        String sql = "INSERT INTO users (username, password, role) VALUES (?, ?, ?)";
        
        try {
            PreparedStatement pstmt = connection.prepareStatement(sql);
            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getPassword());
            pstmt.setString(3, user.getRole());
            
            int rowsAffected = pstmt.executeUpdate();
            pstmt.close();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error adding user: " + e.getMessage());
            return false;
        }
    }
}
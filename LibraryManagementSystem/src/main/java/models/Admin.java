package models;

// Demonstrates Inheritance (extends User) and Polymorphism (overrides methods differently than Librarian)
public class Admin extends User {
    
    public Admin() {
        super();
    }
    
    public Admin(String username, String password) {
        super(username, password, "Admin");
    }
    
    // Polymorphism - Override abstract method (different implementation than Librarian)
    @Override
    public boolean hasPermission(String action) {
        // Admins have full access to everything
        return true;  // All permissions granted
    }
    
    // Polymorphism - Override abstract method
    @Override
    public String getDisplayInfo() {
        return "Administrator: " + username + " (Full Access)";
    }
}
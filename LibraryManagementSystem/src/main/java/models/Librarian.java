package models;

// Demonstrates Inheritance (extends User) and Polymorphism (overrides methods)
public class Librarian extends User {
    
    public Librarian() {
        super();
    }
    
    public Librarian(String username, String password) {
        super(username, password, "Librarian");
    }
    
    // Polymorphism - Override abstract method
    @Override
    public boolean hasPermission(String action) {
        // Librarians can do most things except delete members or modify system settings
        switch (action) {
            case "ADD_BOOK":
            case "EDIT_BOOK":
            case "DELETE_BOOK":
            case "ADD_MEMBER":
            case "EDIT_MEMBER":
            case "ISSUE_BOOK":
            case "RETURN_BOOK":
            case "VIEW_REPORTS":
                return true;
            case "DELETE_MEMBER":
            case "MANAGE_USERS":
            case "SYSTEM_SETTINGS":
                return false;
            default:
                return false;
        }
    }
    
    // Polymorphism - Override abstract method
    @Override
    public String getDisplayInfo() {
        return "Librarian: " + username + " (Limited Access)";
    }
}
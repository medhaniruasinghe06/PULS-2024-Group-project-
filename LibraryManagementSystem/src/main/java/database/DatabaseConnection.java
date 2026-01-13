package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {
    private static DatabaseConnection instance;
    private Connection connection;
    private static final String DB_URL = "jdbc:sqlite:library.db";
    
    // Private constructor (Singleton pattern)
    private DatabaseConnection() {
        try {
            Class.forName("org.sqlite.JDBC");
            this.connection = DriverManager.getConnection(DB_URL);
            createTables();
            System.out.println("Database connected successfully!");
        } catch (ClassNotFoundException | SQLException e) {
            System.err.println("Database connection error: " + e.getMessage());
        }
    }
    
    // Get singleton instance
    public static DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }
    
    // Get connection
    public Connection getConnection() {
        return connection;
    }
    
    // Create tables if they don't exist
    private void createTables() {
        try {
            Statement stmt = connection.createStatement();
            
            // Books table
            String booksTable = "CREATE TABLE IF NOT EXISTS books (" +
                    "book_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "isbn VARCHAR(20) UNIQUE NOT NULL," +
                    "title VARCHAR(200) NOT NULL," +
                    "author VARCHAR(100) NOT NULL," +
                    "publisher VARCHAR(100)," +
                    "year_published INTEGER," +
                    "category VARCHAR(50)," +
                    "quantity INTEGER DEFAULT 1," +
                    "available_quantity INTEGER DEFAULT 1" +
                    ")";
            
            // Members table
            String membersTable = "CREATE TABLE IF NOT EXISTS members (" +
                    "member_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "name VARCHAR(100) NOT NULL," +
                    "email VARCHAR(100) UNIQUE NOT NULL," +
                    "phone VARCHAR(15)," +
                    "address TEXT," +
                    "membership_date DATE DEFAULT CURRENT_DATE," +
                    "status VARCHAR(20) DEFAULT 'Active'" +
                    ")";
            
            // Transactions table
            String transactionsTable = "CREATE TABLE IF NOT EXISTS transactions (" +
                    "transaction_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "book_id INTEGER NOT NULL," +
                    "member_id INTEGER NOT NULL," +
                    "issue_date DATE DEFAULT CURRENT_DATE," +
                    "due_date DATE NOT NULL," +
                    "return_date DATE," +
                    "fine_amount DECIMAL(10,2) DEFAULT 0," +
                    "status VARCHAR(20) DEFAULT 'Issued'," +
                    "FOREIGN KEY (book_id) REFERENCES books(book_id)," +
                    "FOREIGN KEY (member_id) REFERENCES members(member_id)" +
                    ")";
            
            // Librarian/Admin table (for login)
            String usersTable = "CREATE TABLE IF NOT EXISTS users (" +
                    "user_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "username VARCHAR(50) UNIQUE NOT NULL," +
                    "password VARCHAR(100) NOT NULL," +
                    "role VARCHAR(20) DEFAULT 'Librarian'" +
                    ")";
            
            stmt.execute(booksTable);
            stmt.execute(membersTable);
            stmt.execute(transactionsTable);
            stmt.execute(usersTable);
            
            // Insert default admin user if not exists
            String insertAdmin = "INSERT OR IGNORE INTO users (username, password, role) " +
                    "VALUES ('admin', 'admin123', 'Admin')";
            stmt.execute(insertAdmin);
            
            
            // Insert librarian user if not exists
            String insertLibrarian = "INSERT OR IGNORE INTO users (username, password, role) " +
                    "VALUES ('librarian', 'lib123', 'Librarian')";
            stmt.execute(insertLibrarian);
            
            System.out.println("Tables created successfully!");
            stmt.close();
            
        } catch (SQLException e) {
            System.err.println("Error creating tables: " + e.getMessage());
        }
    }
    
    // Close connection
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
    }
}
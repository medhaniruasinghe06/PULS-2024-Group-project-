package controllers;

import database.DatabaseConnection;
import models.Transaction;
import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class TransactionController {
    private Connection connection;
    private BookController bookController;
    private static final double FINE_PER_DAY = 10.0; // Rs. 10 per day
    
    public TransactionController() {
        this.connection = DatabaseConnection.getInstance().getConnection();
        this.bookController = new BookController();
    }
    
    // Issue a book to a member
    public boolean issueBook(int bookId, int memberId, int daysToReturn) {
        // Check if book is available
        var book = bookController.getBookById(bookId);
        if (book == null || book.getAvailableQuantity() <= 0) {
            System.err.println("Book not available!");
            return false;
        }
        
        LocalDate issueDate = LocalDate.now();
        LocalDate dueDate = issueDate.plusDays(daysToReturn);
        
        String sql = "INSERT INTO transactions (book_id, member_id, issue_date, due_date, status) " +
                     "VALUES (?, ?, ?, ?, 'Issued')";
        try {
            PreparedStatement pstmt = connection.prepareStatement(sql);
            pstmt.setInt(1, bookId);
            pstmt.setInt(2, memberId);
            pstmt.setDate(3, Date.valueOf(issueDate));
            pstmt.setDate(4, Date.valueOf(dueDate));
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                // Update available quantity
                bookController.updateAvailableQuantity(bookId, book.getAvailableQuantity() - 1);
            }
            
            pstmt.close();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error issuing book: " + e.getMessage());
            return false;
        }
    }
    
    // Return a book
    public boolean returnBook(int transactionId) {
        Transaction transaction = getTransactionById(transactionId);
        if (transaction == null || !transaction.getStatus().equals("Issued")) {
            return false;
        }
        
        LocalDate returnDate = LocalDate.now();
        double fine = calculateFine(transaction.getDueDate(), returnDate);
        
        String sql = "UPDATE transactions SET return_date=?, fine_amount=?, status='Returned' WHERE transaction_id=?";
        try {
            PreparedStatement pstmt = connection.prepareStatement(sql);
            pstmt.setDate(1, Date.valueOf(returnDate));
            pstmt.setDouble(2, fine);
            pstmt.setInt(3, transactionId);
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                // Update available quantity
                var book = bookController.getBookById(transaction.getBookId());
                bookController.updateAvailableQuantity(transaction.getBookId(), book.getAvailableQuantity() + 1);
            }
            
            pstmt.close();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error returning book: " + e.getMessage());
            return false;
        }
    }
    
    // Calculate fine for late return
    private double calculateFine(LocalDate dueDate, LocalDate returnDate) {
        if (returnDate.isAfter(dueDate)) {
            long daysLate = ChronoUnit.DAYS.between(dueDate, returnDate);
            return daysLate * FINE_PER_DAY;
        }
        return 0.0;
    }
    
    // Get all transactions
    public List<Transaction> getAllTransactions() {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT t.*, b.title as book_title, m.name as member_name " +
                     "FROM transactions t " +
                     "JOIN books b ON t.book_id = b.book_id " +
                     "JOIN members m ON t.member_id = m.member_id";
        
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                Transaction transaction = createTransactionFromResultSet(rs);
                transactions.add(transaction);
            }
            
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("Error getting transactions: " + e.getMessage());
        }
        
        return transactions;
    }
    
    // Get issued (active) transactions
    public List<Transaction> getIssuedTransactions() {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT t.*, b.title as book_title, m.name as member_name " +
                     "FROM transactions t " +
                     "JOIN books b ON t.book_id = b.book_id " +
                     "JOIN members m ON t.member_id = m.member_id " +
                     "WHERE t.status = 'Issued'";
        
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                Transaction transaction = createTransactionFromResultSet(rs);
                transactions.add(transaction);
            }
            
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("Error getting issued transactions: " + e.getMessage());
        }
        
        return transactions;
    }
    
    // Get overdue transactions
    public List<Transaction> getOverdueTransactions() {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT t.*, b.title as book_title, m.name as member_name " +
                     "FROM transactions t " +
                     "JOIN books b ON t.book_id = b.book_id " +
                     "JOIN members m ON t.member_id = m.member_id " +
                     "WHERE t.status = 'Issued' AND t.due_date < ?";
        
        try {
            PreparedStatement pstmt = connection.prepareStatement(sql);
            pstmt.setDate(1, Date.valueOf(LocalDate.now()));
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Transaction transaction = createTransactionFromResultSet(rs);
                transactions.add(transaction);
            }
            
            rs.close();
            pstmt.close();
        } catch (SQLException e) {
            System.err.println("Error getting overdue transactions: " + e.getMessage());
        }
        
        return transactions;
    }
    
    // Get transaction by ID
    public Transaction getTransactionById(int transactionId) {
        String sql = "SELECT t.*, b.title as book_title, m.name as member_name " +
                     "FROM transactions t " +
                     "JOIN books b ON t.book_id = b.book_id " +
                     "JOIN members m ON t.member_id = m.member_id " +
                     "WHERE t.transaction_id = ?";
        
        try {
            PreparedStatement pstmt = connection.prepareStatement(sql);
            pstmt.setInt(1, transactionId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                Transaction transaction = createTransactionFromResultSet(rs);
                rs.close();
                pstmt.close();
                return transaction;
            }
        } catch (SQLException e) {
            System.err.println("Error getting transaction: " + e.getMessage());
        }
        
        return null;
    }
    
    // Helper method to create Transaction from ResultSet
    private Transaction createTransactionFromResultSet(ResultSet rs) throws SQLException {
        Transaction transaction = new Transaction();
        transaction.setTransactionId(rs.getInt("transaction_id"));
        transaction.setBookId(rs.getInt("book_id"));
        transaction.setMemberId(rs.getInt("member_id"));
        transaction.setIssueDate(rs.getDate("issue_date").toLocalDate());
        transaction.setDueDate(rs.getDate("due_date").toLocalDate());
        
        Date returnDate = rs.getDate("return_date");
        if (returnDate != null) {
            transaction.setReturnDate(returnDate.toLocalDate());
        }
        
        transaction.setFineAmount(rs.getDouble("fine_amount"));
        transaction.setStatus(rs.getString("status"));
        transaction.setBookTitle(rs.getString("book_title"));
        transaction.setMemberName(rs.getString("member_name"));
        
        return transaction;
    }
}
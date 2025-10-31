import java.sql.*;
import java.util.*;

public class LibraryManagementSystem {
    static final String DB_URL = "jdbc:mysql://localhost:3306/librarydb";
    static final String USER = "root"; // your MySQL username
    static final String PASS = "password"; // your MySQL password

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        try {
            // Load Driver (optional for modern Java)
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Establish Connection
            Connection con = DriverManager.getConnection(DB_URL, USER, PASS);
            System.out.println("✅ Connected to Database Successfully!");

            while (true) {
                System.out.println("\n========= Library Management System =========");
                System.out.println("1. Add Book");
                System.out.println("2. View All Books");
                System.out.println("3. Issue Book");
                System.out.println("4. Return Book");
                System.out.println("5. Delete Book");
                System.out.println("6. Exit");
                System.out.print("Enter your choice: ");
                int choice = sc.nextInt();

                switch (choice) {
                    case 1:
                        addBook(con, sc);
                        break;
                    case 2:
                        viewBooks(con);
                        break;
                    case 3:
                        issueBook(con, sc);
                        break;
                    case 4:
                        returnBook(con, sc);
                        break;
                    case 5:
                        deleteBook(con, sc);
                        break;
                    case 6:
                        System.out.println("Exiting... Goodbye!");
                        con.close();
                        System.exit(0);
                    default:
                        System.out.println("❌ Invalid choice! Try again.");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Add Book
    public static void addBook(Connection con, Scanner sc) throws SQLException {
        sc.nextLine();
        System.out.print("Enter book title: ");
        String title = sc.nextLine();
        System.out.print("Enter author name: ");
        String author = sc.nextLine();
        System.out.print("Enter quantity: ");
        int qty = sc.nextInt();

        String query = "INSERT INTO books (title, author, quantity) VALUES (?, ?, ?)";
        PreparedStatement pst = con.prepareStatement(query);
        pst.setString(1, title);
        pst.setString(2, author);
        pst.setInt(3, qty);
        pst.executeUpdate();

        System.out.println("✅ Book added successfully!");
    }

    // View Books
    public static void viewBooks(Connection con) throws SQLException {
        Statement stmt = con.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT * FROM books");

        System.out.println("\n--- Book List ---");
        while (rs.next()) {
            System.out.println("ID: " + rs.getInt("id") +
                               ", Title: " + rs.getString("title") +
                               ", Author: " + rs.getString("author") +
                               ", Quantity: " + rs.getInt("quantity"));
        }
    }

    // Issue Book
    public static void issueBook(Connection con, Scanner sc) throws SQLException {
        System.out.print("Enter book ID to issue: ");
        int bookId = sc.nextInt();
        sc.nextLine();
        System.out.print("Enter student name: ");
        String student = sc.nextLine();

        String check = "SELECT quantity FROM books WHERE id=?";
        PreparedStatement pst1 = con.prepareStatement(check);
        pst1.setInt(1, bookId);
        ResultSet rs = pst1.executeQuery();

        if (rs.next()) {
            int qty = rs.getInt("quantity");
            if (qty > 0) {
                String issueQuery = "INSERT INTO issued_books (book_id, student_name, issue_date) VALUES (?, ?, CURDATE())";
                PreparedStatement pst2 = con.prepareStatement(issueQuery);
                pst2.setInt(1, bookId);
                pst2.setString(2, student);
                pst2.executeUpdate();

                String updateQty = "UPDATE books SET quantity = quantity - 1 WHERE id=?";
                PreparedStatement pst3 = con.prepareStatement(updateQty);
                pst3.setInt(1, bookId);
                pst3.executeUpdate();

                System.out.println("📗 Book issued successfully to " + student);
            } else {
                System.out.println("❌ Book out of stock!");
            }
        } else {
            System.out.println("❌ Book ID not found!");
        }
    }

    // Return Book
    public static void returnBook(Connection con, Scanner sc) throws SQLException {
        System.out.print("Enter issue ID to return: ");
        int issueId = sc.nextInt();

        String findBook = "SELECT book_id FROM issued_books WHERE issue_id=?";
        PreparedStatement pst1 = con.prepareStatement(findBook);
        pst1.setInt(1, issueId);
        ResultSet rs = pst1.executeQuery();

        if (rs.next()) {
            int bookId = rs.getInt("book_id");

            String updateReturn = "UPDATE issued_books SET return_date=CURDATE() WHERE issue_id=?";
            PreparedStatement pst2 = con.prepareStatement(updateReturn);
            pst2.setInt(1, issueId);
            pst2.executeUpdate();

            String updateQty = "UPDATE books SET quantity = quantity + 1 WHERE id=?";
            PreparedStatement pst3 = con.prepareStatement(updateQty);
            pst3.setInt(1, bookId);
            pst3.executeUpdate();

            System.out.println("✅ Book returned successfully!");
        } else {
            System.out.println("❌ Issue record not found!");
        }
    }

    // Delete Book
    public static void deleteBook(Connection con, Scanner sc) throws SQLException {
        System.out.print("Enter book ID to delete: ");
        int id = sc.nextInt();

        String query = "DELETE FROM books WHERE id=?";
        PreparedStatement pst = con.prepareStatement(query);
        pst.setInt(1, id);
        int rows = pst.executeUpdate();

        if (rows > 0)
            System.out.println("🗑️ Book deleted successfully!");
        else
            System.out.println("❌ Book ID not found!");
    }
}

import java.sql.*;
import java.util.*;

class Book {
    int id;
    String title;
    String author;
    int quantity;

    public Book(int id, String title, String author, int quantity) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.quantity = quantity;
    }
}

public class LibraryManagement {
    static final String URL = "jdbc:mysql://localhost:3306/library_db";
    static final String USER = "root"; // your MySQL username
    static final String PASS = "your_password"; // your MySQL password
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        int choice;
        do {
            System.out.println("\n--- Library Management System ---");
            System.out.println("1. Add Book");
            System.out.println("2. View Books");
            System.out.println("3. Search Book by Title");
            System.out.println("4. Borrow Book");
            System.out.println("5. Return Book");
            System.out.println("6. Exit");
            System.out.print("Enter choice: ");
            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1: addBook(); break;
                case 2: viewBooks(); break;
                case 3: searchBook(); break;
                case 4: borrowBook(); break;
                case 5: returnBook(); break;
                case 6: System.out.println("Exiting..."); break;
                default: System.out.println("Invalid choice!");
            }
        } while (choice != 6);
    }

    static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    static void addBook() {
        System.out.print("Enter Book ID: ");
        int id = sc.nextInt();
        sc.nextLine();
        System.out.print("Enter Title: ");
        String title = sc.nextLine();
        System.out.print("Enter Author: ");
        String author = sc.nextLine();
        System.out.print("Enter Quantity: ");
        int quantity = sc.nextInt();

        String sql = "INSERT INTO books (id, title, author, quantity) VALUES (?, ?, ?, ?)";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setString(2, title);
            ps.setString(3, author);
            ps.setInt(4, quantity);
            ps.executeUpdate();
            System.out.println("Book added successfully!");
        } catch (SQLException e) {
            System.out.println("Error adding book: " + e.getMessage());
        }
    }

    static void viewBooks() {
        String sql = "SELECT * FROM books";
        try (Connection con = getConnection(); Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            System.out.println("\nAvailable Books:");
            while (rs.next()) {
                System.out.println("ID: " + rs.getInt("id") +
                        " | Title: " + rs.getString("title") +
                        " | Author: " + rs.getString("author") +
                        " | Quantity: " + rs.getInt("quantity"));
            }
        } catch (SQLException e) {
            System.out.println("Error fetching books: " + e.getMessage());
        }
    }

    static void searchBook() {
        System.out.print("Enter Title to Search: ");
        String title = sc.nextLine();
        String sql = "SELECT * FROM books WHERE title = ?";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, title);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                System.out.println("Found -> ID: " + rs.getInt("id") +
                        " | Title: " + rs.getString("title") +
                        " | Author: " + rs.getString("author") +
                        " | Quantity: " + rs.getInt("quantity"));
            } else {
                System.out.println("Book not found!");
            }
        } catch (SQLException e) {
            System.out.println("Error searching book: " + e.getMessage());
        }
    }

    static void borrowBook() {
        System.out.print("Enter Book ID to Borrow: ");
        int id = sc.nextInt();
        String check = "SELECT quantity FROM books WHERE id = ?";
        String update = "UPDATE books SET quantity = quantity - 1 WHERE id = ?";
        try (Connection con = getConnection(); PreparedStatement psCheck = con.prepareStatement(check)) {
            psCheck.setInt(1, id);
            ResultSet rs = psCheck.executeQuery();
            if (rs.next()) {
                int qty = rs.getInt("quantity");
                if (qty > 0) {
                    try (PreparedStatement psUpdate = con.prepareStatement(update)) {
                        psUpdate.setInt(1, id);
                        psUpdate.executeUpdate();
                        System.out.println("Book borrowed successfully!");
                    }
                } else {
                    System.out.println("Book out of stock!");
                }
            } else {
                System.out.println("Book not found!");
            }
        } catch (SQLException e) {
            System.out.println("Error borrowing book: " + e.getMessage());
        }
    }

    static void returnBook() {
        System.out.print("Enter Book ID to Return: ");
        int id = sc.nextInt();
        String update = "UPDATE books SET quantity = quantity + 1 WHERE id = ?";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(update)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("Book returned successfully!");
            } else {
                System.out.println("Book not found!");
            }
        } catch (SQLException e) {
            System.out.println("Error returning book: " + e.getMessage());
        }
    }
}

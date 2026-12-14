// DatabaseConnection.java
// Demonstrates JDBC (Java Database Connectivity) Concepts:
// 1. DriverManager
// 2. Connection
// 3. PreparedStatement
// 4. ResultSet
// 5. executeQuery() and executeUpdate()
// 6. CRUD Operations (Create, Read, Update, Delete)
// 7. try-catch-finally and resource management

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class DatabaseConnection {
    // Database credentials - customize according to your local MySQL setup
    private static final String URL = "jdbc:mysql://localhost:3306/seat_booking?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "root"; // Default root password for XAMPP/MySQL

    private static boolean isDatabaseAvailable = false;

    // Static block to check JDBC driver availability
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            // Driver not present in classpath; console mode will run in in-memory mode
        }
    }

    /**
     * Establishes and returns a database connection.
     * Uses DriverManager.getConnection()
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /**
     * Tests if MySQL database is reachable.
     */
    public static boolean checkConnection() {
        Connection conn = null;
        try {
            conn = getConnection();
            isDatabaseAvailable = (conn != null && !conn.isClosed());
            return isDatabaseAvailable;
        } catch (Exception e) {
            isDatabaseAvailable = false;
            return false;
        } finally {
            // Demonstrates finally block to properly close resources
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    // Ignore close exception
                }
            }
        }
    }

    public static boolean isAvailable() {
        return isDatabaseAvailable;
    }

    /**
     * Initializes database tables if they do not already exist.
     * Demonstrates Statement and DDL execution.
     */
    public static void initializeDatabase() {
        if (!checkConnection()) {
            System.out.println("[DB Notice] MySQL not connected. SeatSync running in In-Memory Mode.");
            return;
        }

        Connection conn = null;
        Statement stmt = null;
        try {
            conn = getConnection();
            stmt = conn.createStatement();

            // Table 1: shows
            String createShows = "CREATE TABLE IF NOT EXISTS shows ("
                    + "show_id INT PRIMARY KEY,"
                    + "title VARCHAR(150) NOT NULL,"
                    + "show_type VARCHAR(50) NOT NULL,"
                    + "date VARCHAR(20) NOT NULL,"
                    + "time VARCHAR(20) NOT NULL,"
                    + "venue VARCHAR(100) NOT NULL,"
                    + "ticket_price DOUBLE NOT NULL,"
                    + "rows_count INT NOT NULL,"
                    + "cols_count INT NOT NULL,"
                    + "extra_info VARCHAR(150)"
                    + ");";
            stmt.executeUpdate(createShows);

            // Table 2: customers
            String createCustomers = "CREATE TABLE IF NOT EXISTS customers ("
                    + "customer_id INT PRIMARY KEY AUTO_INCREMENT,"
                    + "name VARCHAR(100) NOT NULL,"
                    + "phone VARCHAR(20) NOT NULL,"
                    + "email VARCHAR(100)"
                    + ");";
            stmt.executeUpdate(createCustomers);

            // Table 3: bookings
            String createBookings = "CREATE TABLE IF NOT EXISTS bookings ("
                    + "booking_id VARCHAR(50) PRIMARY KEY,"
                    + "show_id INT NOT NULL,"
                    + "customer_name VARCHAR(100) NOT NULL,"
                    + "customer_phone VARCHAR(20) NOT NULL,"
                    + "total_amount DOUBLE NOT NULL,"
                    + "booking_date VARCHAR(30) NOT NULL,"
                    + "status VARCHAR(20) NOT NULL,"
                    + "FOREIGN KEY (show_id) REFERENCES shows(show_id) ON DELETE CASCADE"
                    + ");";
            stmt.executeUpdate(createBookings);

            // Table 4: booking_seats
            String createBookingSeats = "CREATE TABLE IF NOT EXISTS booking_seats ("
                    + "id INT PRIMARY KEY AUTO_INCREMENT,"
                    + "booking_id VARCHAR(50) NOT NULL,"
                    + "seat_number VARCHAR(10) NOT NULL,"
                    + "FOREIGN KEY (booking_id) REFERENCES bookings(booking_id) ON DELETE CASCADE"
                    + ");";
            stmt.executeUpdate(createBookingSeats);

            System.out.println("[DB Success] MySQL connected! Tables verified successfully.");
        } catch (SQLException e) {
            System.err.println("[DB Warning] Error initializing MySQL tables: " + e.getMessage());
        } finally {
            try {
                if (stmt != null) stmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                // Ignore
            }
        }
    }

    /**
     * Inserts a show into MySQL using PreparedStatement (C in CRUD).
     */
    public static boolean insertShow(Show show) {
        if (!checkConnection()) return false;

        String sql = "INSERT INTO shows (show_id, title, show_type, date, time, venue, ticket_price, rows_count, cols_count, extra_info) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?) "
                   + "ON DUPLICATE KEY UPDATE title=?, ticket_price=?;";

        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, show.getShowId());
            pstmt.setString(2, show.getTitle());
            pstmt.setString(3, show.getShowType());
            pstmt.setString(4, show.getDate());
            pstmt.setString(5, show.getTime());
            pstmt.setString(6, show.getVenue());
            pstmt.setDouble(7, show.getTicketPrice());
            pstmt.setInt(8, show.getSeatManager().getRows());
            pstmt.setInt(9, show.getSeatManager().getCols());

            String extra = (show instanceof MovieShow) ? ((MovieShow) show).getLanguage() : "Live";
            pstmt.setString(10, extra);

            // For update clause
            pstmt.setString(11, show.getTitle());
            pstmt.setDouble(12, show.getTicketPrice());

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("[DB Error] Failed to insert show: " + e.getMessage());
            return false;
        } finally {
            try {
                if (pstmt != null) pstmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                // Ignore
            }
        }
    }

    /**
     * Inserts a booking record and its seat mapping using PreparedStatement and Transaction.
     */
    public static boolean insertBooking(Booking booking) {
        if (!checkConnection()) return false;

        String bookingSql = "INSERT INTO bookings (booking_id, show_id, customer_name, customer_phone, total_amount, booking_date, status) "
                          + "VALUES (?, ?, ?, ?, ?, ?, ?);";
        String seatSql = "INSERT INTO booking_seats (booking_id, seat_number) VALUES (?, ?);";

        Connection conn = null;
        PreparedStatement bookingStmt = null;
        PreparedStatement seatStmt = null;

        try {
            conn = getConnection();
            // Start transaction
            conn.setAutoCommit(false);

            bookingStmt = conn.prepareStatement(bookingSql);
            bookingStmt.setString(1, booking.getBookingId());
            bookingStmt.setInt(2, booking.getShowId());
            bookingStmt.setString(3, booking.getCustomer().getName());
            bookingStmt.setString(4, booking.getCustomer().getPhone());
            bookingStmt.setDouble(5, booking.getTotalAmount());
            bookingStmt.setString(6, booking.getBookingDate());
            bookingStmt.setString(7, booking.getStatus());
            bookingStmt.executeUpdate();

            // Insert all seats
            seatStmt = conn.prepareStatement(seatSql);
            for (String seat : booking.getBookedSeats()) {
                seatStmt.setString(1, booking.getBookingId());
                seatStmt.setString(2, seat);
                seatStmt.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            System.err.println("[DB Error] Failed to insert booking: " + e.getMessage());
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    // Ignore
                }
            }
            return false;
        } finally {
            try {
                if (bookingStmt != null) bookingStmt.close();
                if (seatStmt != null) seatStmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                // Ignore
            }
        }
    }

    /**
     * Updates booking status in MySQL (U in CRUD).
     */
    public static boolean updateBookingStatus(String bookingId, String newStatus) {
        if (!checkConnection()) return false;

        String sql = "UPDATE bookings SET status = ? WHERE booking_id = ?;";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, newStatus);
            pstmt.setString(2, bookingId);
            int rows = pstmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            System.err.println("[DB Error] Failed to update booking: " + e.getMessage());
            return false;
        } finally {
            try {
                if (pstmt != null) pstmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                // Ignore
            }
        }
    }

    /**
     * Reads all bookings from MySQL using executeQuery and ResultSet (R in CRUD).
     */
    public static void displayBookingsFromDatabase() {
        if (!checkConnection()) {
            System.out.println("[DB Notice] MySQL is currently offline.");
            return;
        }

        String sql = "SELECT b.booking_id, b.show_id, s.title, b.customer_name, b.customer_phone, b.total_amount, b.status "
                   + "FROM bookings b JOIN shows s ON b.show_id = s.show_id;";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            // Demonstrates executeQuery() returning ResultSet
            rs = pstmt.executeQuery();

            System.out.println("\n============= DATABASE RECORDS (bookings) =============");
            System.out.printf("%-12s | %-20s | %-15s | %-10s | %-10s\n", 
                              "Booking ID", "Show Title", "Customer", "Amount", "Status");
            System.out.println("------------------------------------------------------------------");

            boolean hasData = false;
            // Demonstrates ResultSet iteration
            while (rs.next()) {
                hasData = true;
                String bid = rs.getString("booking_id");
                String title = rs.getString("title");
                String cname = rs.getString("customer_name");
                double amount = rs.getDouble("total_amount");
                String status = rs.getString("status");

                System.out.printf("%-12s | %-20s | %-15s | $%-9.2f | %-10s\n",
                                  bid, title, cname, amount, status);
            }
            if (!hasData) {
                System.out.println("  (No database records found)");
            }
            System.out.println("========================================================\n");
        } catch (SQLException e) {
            System.err.println("[DB Error] Query failed: " + e.getMessage());
        } finally {
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                // Ignore
            }
        }
    }
}

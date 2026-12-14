// SeatManager.java
// Demonstrates:
// 1. 2D Arrays (char[][] for seat grid)
// 2. Interfaces (implements Reservable)
// 3. Multithreading synchronization (synchronized methods)
// 4. Exception Handling (throw custom exception)
// 5. String manipulation & Wrapper classes (Integer.parseInt, Character.toUpperCase)

import java.util.ArrayList;
import java.util.List;

public class SeatManager implements Reservable {
    private int rows;
    private int cols;
    // 2D Array: 'A' stands for Available, 'B' stands for Booked
    private char[][] seatGrid;

    // Parameterized constructor
    public SeatManager(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
        this.seatGrid = new char[rows][cols];
        initializeSeats();
    }

    // Default constructor (5 rows x 6 columns = 30 seats)
    public SeatManager() {
        this(5, 6);
    }

    // Initialize all seats to 'A' (Available)
    private void initializeSeats() {
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                seatGrid[i][j] = 'A';
            }
        }
    }

    // Displays the 2D seat arrangement in console
    @Override
    public void displaySeats() {
        System.out.println("\n============= SEAT ARRANGEMENT =============");
        System.out.println("   [A] = Available     [B] = Booked");
        System.out.println("--------------------------------------------");

        // Print column headers
        System.out.print("      ");
        for (int j = 1; j <= cols; j++) {
            System.out.printf(" Col %-2d ", j);
        }
        System.out.println("\n      " + "---------".repeat(cols));

        // Print each row
        for (int i = 0; i < rows; i++) {
            char rowChar = (char) ('A' + i);
            System.out.printf("Row %c |", rowChar);
            for (int j = 0; j < cols; j++) {
                String seatLabel = rowChar + "" + (j + 1);
                char status = seatGrid[i][j];
                // Display e.g. [A1:A] or [A1:B]
                System.out.printf(" [%s:%c] ", seatLabel, status);
            }
            System.out.println();
        }
        System.out.println("--------------------------------------------");
        System.out.println("                 [ SCREEN ]                 ");
        System.out.println("============================================\n");
    }

    /**
     * Synchronized method for multithreading safety.
     * Prevents race conditions when two customers attempt to book the same seat at the same time.
     */
    @Override
    public synchronized boolean bookSeats(List<String> seatNumbers) throws SeatNotAvailableException {
        // Step 1: Pre-validation - check if ALL requested seats are valid and available
        for (String seat : seatNumbers) {
            int[] indices = parseSeat(seat);
            int r = indices[0];
            int c = indices[1];

            if (r < 0 || r >= rows || c < 0 || c >= cols) {
                // throw keyword with custom exception
                throw new SeatNotAvailableException("Seat " + seat + " does not exist in this auditorium!");
            }

            if (seatGrid[r][c] == 'B') {
                // throw keyword with custom exception
                throw new SeatNotAvailableException("Seat " + seat + " is ALREADY BOOKED! Please choose another seat.");
            }
        }

        // Step 2: Book all requested seats
        for (String seat : seatNumbers) {
            int[] indices = parseSeat(seat);
            int r = indices[0];
            int c = indices[1];
            seatGrid[r][c] = 'B';
        }

        return true;
    }

    /**
     * Synchronized method to release seats when a booking is cancelled.
     */
    @Override
    public synchronized boolean cancelSeats(List<String> seatNumbers) {
        boolean anyUpdated = false;
        for (String seat : seatNumbers) {
            try {
                int[] indices = parseSeat(seat);
                int r = indices[0];
                int c = indices[1];
                if (r >= 0 && r < rows && c >= 0 && c < cols) {
                    if (seatGrid[r][c] == 'B') {
                        seatGrid[r][c] = 'A';
                        anyUpdated = true;
                    }
                }
            } catch (Exception e) {
                // Ignore parse errors on cancellation release
            }
        }
        return anyUpdated;
    }

    // Helper method to parse seat string (e.g. "B3") into row and column indices
    // Demonstrates Wrapper classes (Integer.parseInt, Character.toUpperCase) and String methods
    public int[] parseSeat(String seatCode) throws SeatNotAvailableException {
        if (seatCode == null || seatCode.trim().length() < 2) {
            throw new SeatNotAvailableException("Invalid seat format: " + seatCode + ". Example format: A1, B3");
        }

        seatCode = seatCode.trim().toUpperCase();
        char rowLetter = seatCode.charAt(0);
        int rowIndex = rowLetter - 'A';

        int colIndex;
        try {
            // Wrapper class: Integer.parseInt
            colIndex = Integer.parseInt(seatCode.substring(1)) - 1;
        } catch (NumberFormatException e) {
            throw new SeatNotAvailableException("Invalid column number in seat: " + seatCode);
        }

        return new int[]{rowIndex, colIndex};
    }

    // Check if a single seat is available
    public synchronized boolean isSeatAvailable(String seatCode) {
        try {
            int[] indices = parseSeat(seatCode);
            int r = indices[0];
            int c = indices[1];
            return (r >= 0 && r < rows && c >= 0 && c < cols && seatGrid[r][c] == 'A');
        } catch (Exception e) {
            return false;
        }
    }

    // Count available seats using nested loops
    @Override
    public int getAvailableSeatCount() {
        int count = 0;
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                if (seatGrid[i][j] == 'A') {
                    count++;
                }
            }
        }
        return count;
    }

    // Count booked seats
    public int getBookedSeatCount() {
        int count = 0;
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                if (seatGrid[i][j] == 'B') {
                    count++;
                }
            }
        }
        return count;
    }

    @Override
    public int getTotalSeatCount() {
        return rows * cols;
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    // Returns grid layout string representation for storage/export
    public String getSeatStatusString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                sb.append(seatGrid[i][j]);
            }
            if (i < rows - 1) sb.append(";");
        }
        return sb.toString();
    }
}

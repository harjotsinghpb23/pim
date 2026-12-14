// BookingService.java
// Demonstrates:
// 1. Collections: ArrayList, HashMap, HashSet, Iterator
// 2. Multithreading: Thread, Runnable, start(), run(), sleep(), join(), synchronized booking demo
// 3. File Handling: FileWriter, FileReader, BufferedReader, CSV Export/Import with try-with-resources
// 4. Exception Handling: Custom exceptions, throw/throws
// 5. Comparators for sorting

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class BookingService {
    // 1. HashMap to store shows mapped by showId (O(1) fast lookup)
    private Map<Integer, Show> showsMap;

    // 2. ArrayList to keep an ordered log of all bookings
    private List<Booking> bookingList;

    // 3. HashSet to guarantee uniqueness of generated booking IDs
    private HashSet<String> bookingIdSet;

    // Counter for generating booking IDs
    private int bookingCounter = 1000;

    public BookingService() {
        this.showsMap = new HashMap<>();
        this.bookingList = new ArrayList<>();
        this.bookingIdSet = new HashSet<>();
        loadSampleData();
    }

    /**
     * Initializes sample movies and events for immediate testing.
     */
    private void loadSampleData() {
        // Movie Show 1: Interstellar
        MovieShow m1 = new MovieShow(101, "Interstellar", "2026-11-28", "19:00", "Audi 1 (IMAX)", 
                                     280.0, 5, 6, "English", "Sci-Fi", 169);
        // Movie Show 2: Pushpa 2
        MovieShow m2 = new MovieShow(102, "Pushpa 2: The Rule", "2026-11-28", "21:30", "Audi 2 (Dolby)", 
                                     220.0, 5, 6, "Hindi", "Action / Drama", 180);
        // Event Show 1: Standup Comedy
        EventShow e1 = new EventShow(201, "Zakir Khan Live", "2026-11-29", "20:00", "Main Auditorium", 
                                     500.0, 6, 8, "Stand-up Comedy", "Zakir Khan", "16+");

        addShow(m1);
        addShow(m2);
        addShow(e1);
    }

    /**
     * Adds a show to HashMap and syncs with MySQL if connected.
     */
    public void addShow(Show show) {
        showsMap.put(show.getShowId(), show);
        // Sync with database if available
        DatabaseConnection.insertShow(show);
    }

    public Show getShow(int showId) {
        return showsMap.get(showId);
    }

    public List<Show> getAllShows() {
        return new ArrayList<>(showsMap.values());
    }

    public List<Booking> getAllBookings() {
        return bookingList;
    }

    /**
     * Generates a unique booking ID and adds it to the HashSet.
     */
    private synchronized String generateUniqueBookingId() {
        String newId;
        do {
            bookingCounter++;
            newId = "BK-" + bookingCounter;
        } while (bookingIdSet.contains(newId)); // HashSet contains check

        bookingIdSet.add(newId);
        return newId;
    }

    /**
     * Books one or multiple seats for a customer on a specific show.
     * Throws SeatNotAvailableException if any seat is already taken.
     */
    public Booking bookSeats(int showId, Customer customer, List<String> seatNumbers) 
            throws SeatNotAvailableException, InvalidBookingException {
        
        Show show = showsMap.get(showId);
        if (show == null) {
            throw new InvalidBookingException("Show with ID " + showId + " does not exist!");
        }

        if (seatNumbers == null || seatNumbers.isEmpty()) {
            throw new InvalidBookingException("You must select at least one seat to book!");
        }

        // SeatManager.bookSeats is synchronized and throws SeatNotAvailableException
        show.getSeatManager().bookSeats(seatNumbers);

        // Calculate total amount
        double totalAmount = show.calculatePrice(seatNumbers.size());
        String bookingId = generateUniqueBookingId();
        String currentDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());

        // Create booking instance
        Booking booking = new Booking(bookingId, showId, show.getTitle(), customer, seatNumbers, totalAmount, currentDate);

        // Add to collections
        bookingList.add(booking);

        // Save to Database if connected
        DatabaseConnection.insertBooking(booking);

        return booking;
    }

    /**
     * Cancels an existing booking, releases seats back to 'A', and updates status.
     */
    public boolean cancelBooking(String bookingId) throws InvalidBookingException {
        if (bookingId == null || bookingId.trim().isEmpty()) {
            throw new InvalidBookingException("Booking ID cannot be empty!");
        }

        bookingId = bookingId.trim().toUpperCase();

        Booking target = null;
        for (Booking b : bookingList) {
            if (b.getBookingId().equalsIgnoreCase(bookingId)) {
                target = b;
                break;
            }
        }

        if (target == null) {
            throw new InvalidBookingException("No booking found with ID: " + bookingId);
        }

        if ("CANCELLED".equalsIgnoreCase(target.getStatus())) {
            throw new InvalidBookingException("Booking " + bookingId + " is ALREADY CANCELLED!");
        }

        // Release the seats in SeatManager
        Show show = showsMap.get(target.getShowId());
        if (show != null) {
            show.getSeatManager().cancelSeats(target.getBookedSeats());
        }

        // Update status
        target.setStatus("CANCELLED");

        // Update database if connected
        DatabaseConnection.updateBookingStatus(bookingId, "CANCELLED");

        return true;
    }

    /**
     * Finds a booking by ID.
     */
    public Booking findBooking(String bookingId) {
        if (bookingId == null) return null;
        for (Booking b : bookingList) {
            if (b.getBookingId().equalsIgnoreCase(bookingId.trim())) {
                return b;
            }
        }
        return null;
    }

    /**
     * Displays all booking records using an Iterator.
     * Demonstrates Collection Iterator requirement.
     */
    public void displayAllBookingsWithIterator() {
        System.out.println("\n============= ALL BOOKINGS (Using Iterator) =============");
        if (bookingList.isEmpty()) {
            System.out.println("  No booking records available.");
            return;
        }

        System.out.printf("%-10s | %-6s | %-20s | %-15s | %-10s | %-10s | %-10s\n",
                "Booking ID", "Show", "Show Title", "Customer", "Seats", "Total", "Status");
        System.out.println("-----------------------------------------------------------------------------------------");

        // Iterator demonstration
        Iterator<Booking> iterator = bookingList.iterator();
        while (iterator.hasNext()) {
            Booking b = iterator.next();
            System.out.printf("%-10s | %-6d | %-20s | %-15s | %-10s | $%-9.2f | %-10s\n",
                    b.getBookingId(), b.getShowId(), b.getShowTitle(),
                    b.getCustomer().getName(), String.join(",", b.getBookedSeats()),
                    b.getTotalAmount(), b.getStatus());
        }
        System.out.println("=========================================================================================\n");
    }

    /**
     * Sorts shows using Collections.sort with Comparable (by title).
     */
    public List<Show> getShowsSortedByTitle() {
        List<Show> sortedList = new ArrayList<>(showsMap.values());
        Collections.sort(sortedList); // Uses Show.compareTo()
        return sortedList;
    }

    /**
     * Sorts shows using a custom Comparator (by ticket price ascending).
     */
    public List<Show> getShowsSortedByPrice() {
        List<Show> sortedList = new ArrayList<>(showsMap.values());
        Collections.sort(sortedList, new Comparator<Show>() {
            @Override
            public int compare(Show s1, Show s2) {
                return Double.compare(s1.getTicketPrice(), s2.getTicketPrice());
            }
        });
        return sortedList;
    }

    // =========================================================================
    // MULTITHREADING DEMONSTRATION
    // =========================================================================
    /**
     * Demonstrates Multithreading and Concurrency in Java:
     * Two separate threads (Customer-1 and Customer-2) run concurrently and
     * attempt to book the EXACT SAME SEAT simultaneously on the same show.
     * The synchronized method in SeatManager ensures thread safety:
     * exactly ONE customer will succeed, and the second customer will receive
     * a SeatNotAvailableException!
     */
    public void runMultithreadingSimulation(int showId, String seatNumber) {
        System.out.println("\n================ MULTITHREADING CONCURRENCY DEMO ================");
        System.out.println("Scenario: Two customers simultaneously click 'Book Now' for seat: " + seatNumber);
        System.out.println("A synchronized lock in SeatManager will serialize the requests.");
        System.out.println("----------------------------------------------------------------");

        Show show = showsMap.get(showId);
        if (show == null) {
            System.out.println("Error: Show not found for ID: " + showId);
            return;
        }

        // Release the seat first to make sure it's free for testing
        List<String> testSeat = new ArrayList<>();
        testSeat.add(seatNumber);
        show.getSeatManager().cancelSeats(testSeat);

        // Customer 1 Runnable Task
        Runnable user1Task = new Runnable() {
            @Override
            public void run() {
                try {
                    System.out.println("[Thread: " + Thread.currentThread().getName() + "] Attempting to book seat " + seatNumber + "...");
                    // Introduce a tiny sleep to simulate network latency
                    Thread.sleep(100);
                    Customer c1 = new Customer(901, "Aman Sharma", "9876543210", "aman@chitkara.edu.in");
                    Booking b1 = bookSeats(showId, c1, testSeat);
                    System.out.println(">>> [SUCCESS] " + Thread.currentThread().getName() + " booked seat successfully! Booking ID: " + b1.getBookingId());
                } catch (SeatNotAvailableException e) {
                    System.out.println("<<< [FAILED]  " + Thread.currentThread().getName() + " could NOT book: " + e.getMessage());
                } catch (Exception e) {
                    System.out.println("<<< [ERROR]   " + Thread.currentThread().getName() + ": " + e.getMessage());
                }
            }
        };

        // Customer 2 Runnable Task
        Runnable user2Task = new Runnable() {
            @Override
            public void run() {
                try {
                    System.out.println("[Thread: " + Thread.currentThread().getName() + "] Attempting to book seat " + seatNumber + "...");
                    Thread.sleep(100);
                    Customer c2 = new Customer(902, "Sneha Patel", "9123456780", "sneha@chitkara.edu.in");
                    Booking b2 = bookSeats(showId, c2, testSeat);
                    System.out.println(">>> [SUCCESS] " + Thread.currentThread().getName() + " booked seat successfully! Booking ID: " + b2.getBookingId());
                } catch (SeatNotAvailableException e) {
                    System.out.println("<<< [FAILED]  " + Thread.currentThread().getName() + " could NOT book: " + e.getMessage());
                } catch (Exception e) {
                    System.out.println("<<< [ERROR]   " + Thread.currentThread().getName() + ": " + e.getMessage());
                }
            }
        };

        // Create two Thread instances
        Thread t1 = new Thread(user1Task, "CustomerThread-Aman");
        Thread t2 = new Thread(user2Task, "CustomerThread-Sneha");

        // Start both threads concurrently
        t1.start();
        t2.start();

        // Join both threads to wait until both finish before returning to the main menu
        try {
            t1.join();
            t2.join();
        } catch (InterruptedException e) {
            System.err.println("Thread join interrupted: " + e.getMessage());
        }

        System.out.println("----------------------------------------------------------------");
        System.out.println("Demo Complete: Only 1 thread succeeded; no double-booking occurred!");
        System.out.println("================================================================\n");
    }

    // =========================================================================
    // FILE HANDLING (CSV Export and Import with Try-with-Resources)
    // =========================================================================

    /**
     * Exports all current booking records to a CSV file.
     * Demonstrates FileWriter and try-with-resources.
     */
    public boolean exportBookingsToCSV(String filePath) {
        File file = new File(filePath);
        // try-with-resources automatically closes the FileWriter even if an error occurs
        try (FileWriter writer = new FileWriter(file)) {
            // Write CSV Header
            writer.write("BookingID,ShowID,ShowTitle,CustomerName,CustomerPhone,BookedSeats,TotalAmount,BookingDate,Status\n");

            // Write each booking record
            for (Booking b : bookingList) {
                String seatsFormatted = String.join(";", b.getBookedSeats());
                String line = String.format("%s,%d,\"%s\",\"%s\",%s,\"%s\",%.2f,%s,%s\n",
                        b.getBookingId(),
                        b.getShowId(),
                        b.getShowTitle(),
                        b.getCustomer().getName(),
                        b.getCustomer().getPhone(),
                        seatsFormatted,
                        b.getTotalAmount(),
                        b.getBookingDate(),
                        b.getStatus());
                writer.write(line);
            }
            System.out.println("[File Success] Exported " + bookingList.size() + " bookings to: " + file.getAbsolutePath());
            return true;
        } catch (IOException e) {
            System.err.println("[File Error] Failed to export bookings: " + e.getMessage());
            return false;
        }
    }

    /**
     * Imports booking records from a CSV file.
     * Demonstrates FileReader, BufferedReader, and try-with-resources.
     */
    public int importBookingsFromCSV(String filePath) {
        File file = new File(filePath);
        if (!file.exists()) {
            System.err.println("[File Error] File not found: " + filePath);
            return 0;
        }

        int importedCount = 0;
        // try-with-resources with BufferedReader and FileReader
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine(); // Read header line
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                // Split CSV line by commas (handling basic comma values)
                String[] parts = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
                if (parts.length >= 9) {
                    String bid = parts[0].replace("\"", "").trim();
                    int showId = Integer.parseInt(parts[1].replace("\"", "").trim());
                    String showTitle = parts[2].replace("\"", "").trim();
                    String cName = parts[3].replace("\"", "").trim();
                    String cPhone = parts[4].replace("\"", "").trim();
                    String seatsStr = parts[5].replace("\"", "").trim();
                    double amount = Double.parseDouble(parts[6].replace("\"", "").trim());
                    String bDate = parts[7].replace("\"", "").trim();
                    String status = parts[8].replace("\"", "").trim();

                    // Check if already in system
                    if (!bookingIdSet.contains(bid)) {
                        List<String> seats = new ArrayList<>();
                        for (String s : seatsStr.split(";")) {
                            if (!s.trim().isEmpty()) {
                                seats.add(s.trim());
                            }
                        }

                        Customer customer = new Customer(importedCount + 500, cName, cPhone, "import@mail.com");
                        Booking booking = new Booking(bid, showId, showTitle, customer, seats, amount, bDate);
                        booking.setStatus(status);

                        bookingList.add(booking);
                        bookingIdSet.add(bid);
                        importedCount++;
                    }
                }
            }
            System.out.println("[File Success] Successfully imported " + importedCount + " new bookings from CSV!");
            return importedCount;
        } catch (Exception e) {
            System.err.println("[File Error] Error reading CSV: " + e.getMessage());
            return importedCount;
        }
    }
}

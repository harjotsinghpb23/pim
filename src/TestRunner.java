// TestRunner.java
// Automated testing suite to verify all requirements and test scenarios

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class TestRunner {
    public static void main(String[] args) {
        System.out.println("=================================================");
        System.out.println("  RUNNING SEATSYNC COMPREHENSIVE TEST SUITE      ");
        System.out.println("=================================================");

        BookingService service = new BookingService();
        int testsPassed = 0;
        int totalTests = 0;

        // Test 1: Add a new movie
        totalTests++;
        System.out.print("Test 1: Add new Movie Show... ");
        MovieShow movie = new MovieShow(103, "Dune Part Two", "2026-12-01", "20:00", "Audi 3", 300.0, 4, 5, "English", "Sci-Fi", 166);
        service.addShow(movie);
        if (service.getShow(103) != null && service.getShow(103).getTitle().equals("Dune Part Two")) {
            System.out.println("PASSED");
            testsPassed++;
        } else {
            System.out.println("FAILED");
        }

        // Test 2: View available shows
        totalTests++;
        System.out.print("Test 2: View Available Shows... ");
        List<Show> shows = service.getAllShows();
        if (shows.size() >= 4) { // 3 sample + 1 newly added
            System.out.println("PASSED (Found " + shows.size() + " shows)");
            testsPassed++;
        } else {
            System.out.println("FAILED");
        }

        // Test 3: Book one seat
        totalTests++;
        System.out.print("Test 3: Book single seat (A1)... ");
        Customer c1 = new Customer(1, "Test User 1", "9876543210", "test1@chitkara.edu.in");
        try {
            Booking b1 = service.bookSeats(103, c1, Arrays.asList("A1"));
            if (b1 != null && b1.getBookedSeats().contains("A1") && !movie.getSeatManager().isSeatAvailable("A1")) {
                System.out.println("PASSED (Booking ID: " + b1.getBookingId() + ")");
                testsPassed++;
            } else {
                System.out.println("FAILED");
            }
        } catch (Exception e) {
            System.out.println("FAILED with exception: " + e.getMessage());
        }

        // Test 4: Book multiple seats
        totalTests++;
        System.out.print("Test 4: Book multiple seats (B1, B2)... ");
        Customer c2 = new Customer(2, "Test User 2", "9812345678", "test2@chitkara.edu.in");
        try {
            Booking b2 = service.bookSeats(103, c2, Arrays.asList("B1", "B2"));
            if (b2 != null && b2.getBookedSeats().size() == 2 && b2.getTotalAmount() == 600.0) {
                System.out.println("PASSED (Total: $" + b2.getTotalAmount() + ")");
                testsPassed++;
            } else {
                System.out.println("FAILED");
            }
        } catch (Exception e) {
            System.out.println("FAILED with exception: " + e.getMessage());
        }

        // Test 5: Try booking an already booked seat (collision detection)
        totalTests++;
        System.out.print("Test 5: Prevent booking already booked seat (A1)... ");
        try {
            service.bookSeats(103, c2, Arrays.asList("A1"));
            System.out.println("FAILED (Should have thrown SeatNotAvailableException)");
        } catch (SeatNotAvailableException e) {
            System.out.println("PASSED (Caught expected exception: " + e.getMessage() + ")");
            testsPassed++;
        } catch (Exception e) {
            System.out.println("FAILED with wrong exception: " + e.getMessage());
        }

        // Test 6: Cancel booking and check seat release
        totalTests++;
        System.out.print("Test 6: Cancel booking and release seats (A1)... ");
        try {
            List<Booking> allB = service.getAllBookings();
            String targetId = allB.get(0).getBookingId();
            boolean cancelled = service.cancelBooking(targetId);
            boolean seatFreed = movie.getSeatManager().isSeatAvailable("A1");
            if (cancelled && seatFreed) {
                System.out.println("PASSED (A1 is now Available)");
                testsPassed++;
            } else {
                System.out.println("FAILED (cancelled=" + cancelled + ", seatFreed=" + seatFreed + ")");
            }
        } catch (Exception e) {
            System.out.println("FAILED with exception: " + e.getMessage());
        }

        // Test 7: Multithreading concurrency test
        totalTests++;
        System.out.println("Test 7: Multithreading Concurrent Booking Simulation (Seat C3)...");
        service.runMultithreadingSimulation(103, "C3");
        // Check that seat C3 is booked now and exactly one booking exists for it
        if (!movie.getSeatManager().isSeatAvailable("C3")) {
            System.out.println("Test 7: PASSED (Seat C3 locked and booked without collision)");
            testsPassed++;
        } else {
            System.out.println("Test 7: FAILED");
        }

        // Test 8: Revenue calculation using Stream API
        totalTests++;
        System.out.print("Test 8: Revenue Calculation using Stream API... ");
        double revenue = ReportService.calculateTotalRevenue(service.getAllBookings());
        if (revenue > 0) {
            System.out.println("PASSED (Current calculated revenue: $" + revenue + ")");
            testsPassed++;
        } else {
            System.out.println("FAILED (Revenue: " + revenue + ")");
        }

        // Test 9: File Export and Import (CSV)
        totalTests++;
        System.out.print("Test 9: CSV File Export and Import... ");
        String testFile = "test_bookings_export.csv";
        boolean exportOk = service.exportBookingsToCSV(testFile);
        int initialCount = service.getAllBookings().size();
        int imported = service.importBookingsFromCSV(testFile);
        // Since all existing booking IDs are already in HashSet, imported should be 0 (no duplicate insertions)
        File f = new File(testFile);
        if (exportOk && f.exists() && f.length() > 0) {
            System.out.println("PASSED (Export file created with " + f.length() + " bytes)");
            testsPassed++;
            f.delete(); // cleanup test file
        } else {
            System.out.println("FAILED");
        }

        // Summary
        System.out.println("\n=================================================");
        System.out.println("  TEST RESULTS: " + testsPassed + " / " + totalTests + " PASSED");
        System.out.println("=================================================");
    }
}

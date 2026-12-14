// ReportService.java
// Demonstrates:
// 1. Java 8 Lambda Expressions & Stream API (filter, map, sorted, count, reduce/sum)
// 2. Collections (HashMap, List)
// 3. Iterator for iterating map entries and collections
// 4. Clean summary generation for university viva

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ReportService {

    /**
     * Calculates total revenue collected from CONFIRMED bookings using Java 8 Streams.
     * Demonstrates filter(), mapToDouble(), and sum().
     */
    public static double calculateTotalRevenue(List<Booking> bookings) {
        // Stream pipeline:
        // 1. filter() keeps only "CONFIRMED" bookings
        // 2. mapToDouble() extracts the totalAmount of each booking
        // 3. sum() aggregates all amounts into one total
        return bookings.stream()
                .filter(b -> "CONFIRMED".equalsIgnoreCase(b.getStatus()))
                .mapToDouble(Booking::getTotalAmount)
                .sum();
    }

    /**
     * Counts active (confirmed) bookings using Java 8 Stream filter() and count().
     */
    public static long countConfirmedBookings(List<Booking> bookings) {
        return bookings.stream()
                .filter(b -> "CONFIRMED".equalsIgnoreCase(b.getStatus()))
                .count();
    }

    /**
     * Counts cancelled bookings using Java 8 Stream.
     */
    public static long countCancelledBookings(List<Booking> bookings) {
        return bookings.stream()
                .filter(b -> "CANCELLED".equalsIgnoreCase(b.getStatus()))
                .count();
    }

    /**
     * Returns top bookings sorted by amount in descending order using Stream sorted() and limit().
     */
    public static List<Booking> getBookingsSortedByAmount(List<Booking> bookings) {
        return bookings.stream()
                .sorted((b1, b2) -> Double.compare(b2.getTotalAmount(), b1.getTotalAmount()))
                .collect(Collectors.toList());
    }

    /**
     * Displays a complete executive report:
     * - Total shows
     * - Total available seats across all shows
     * - Total booked seats across all shows
     * - Total revenue
     * - Active vs Cancelled counts
     */
    public static void displaySummaryReport(List<Show> shows, List<Booking> bookings) {
        System.out.println("\n==========================================================");
        System.out.println("                 SEATSYNC EXECUTIVE REPORT                ");
        System.out.println("==========================================================");

        int totalShows = shows.size();
        
        // Summing seats using Stream mapToInt and sum
        int totalCapacity = shows.stream()
                .mapToInt(s -> s.getSeatManager().getTotalSeatCount())
                .sum();

        int totalAvailableSeats = shows.stream()
                .mapToInt(s -> s.getSeatManager().getAvailableSeatCount())
                .sum();

        int totalBookedSeats = shows.stream()
                .mapToInt(s -> s.getSeatManager().getBookedSeatCount())
                .sum();

        long confirmedCount = countConfirmedBookings(bookings);
        long cancelledCount = countCancelledBookings(bookings);
        double totalRevenue = calculateTotalRevenue(bookings);

        System.out.printf("Total Shows Registered      : %d\n", totalShows);
        System.out.printf("Total Seat Capacity         : %d\n", totalCapacity);
        System.out.printf("Total Available Seats       : %d\n", totalAvailableSeats);
        System.out.printf("Total Occupied/Booked Seats : %d\n", totalBookedSeats);
        System.out.println("----------------------------------------------------------");
        System.out.printf("Total Booking Transactions  : %d\n", bookings.size());
        System.out.printf("  - Confirmed Bookings      : %d\n", confirmedCount);
        System.out.printf("  - Cancelled Bookings      : %d\n", cancelledCount);
        System.out.printf("Total Revenue Collected     : $%.2f\n", totalRevenue);
        System.out.println("==========================================================\n");
    }

    /**
     * Displays show-wise booking details using HashMap and Iterator.
     * Demonstrates Iterator pattern on Map.entrySet().
     */
    public static void displayShowWiseReport(List<Show> shows, List<Booking> bookings) {
        System.out.println("\n================== SHOW-WISE BOOKING REPORT ==================");

        // Step 1: Map Show ID to Revenue and Ticket Count using HashMap
        HashMap<Integer, Double> showRevenueMap = new HashMap<>();
        HashMap<Integer, Integer> showTicketCountMap = new HashMap<>();

        for (Booking b : bookings) {
            if ("CONFIRMED".equalsIgnoreCase(b.getStatus())) {
                int sId = b.getShowId();
                showRevenueMap.put(sId, showRevenueMap.getOrDefault(sId, 0.0) + b.getTotalAmount());
                showTicketCountMap.put(sId, showTicketCountMap.getOrDefault(sId, 0) + b.getBookedSeats().size());
            }
        }

        // Step 2: Display using Iterator over shows
        System.out.printf("%-6s | %-20s | %-10s | %-10s | %-12s\n",
                "ID", "Show Title", "Seats Sold", "Occupancy", "Revenue");
        System.out.println("------------------------------------------------------------------");

        Iterator<Show> showIterator = shows.iterator();
        while (showIterator.hasNext()) {
            Show s = showIterator.next();
            int sId = s.getShowId();
            int sold = showTicketCountMap.getOrDefault(sId, 0);
            int total = s.getSeatManager().getTotalSeatCount();
            double revenue = showRevenueMap.getOrDefault(sId, 0.0);
            double occupancyPct = total > 0 ? ((double) sold / total) * 100.0 : 0.0;

            System.out.printf("%-6d | %-20s | %-10d | %6.1f%%    | $%-10.2f\n",
                    sId, s.getTitle(), sold, occupancyPct, revenue);
        }
        System.out.println("==================================================================\n");
    }
}

// Booking.java
// Demonstrates:
// 1. Encapsulation & Class composition (Customer inside Booking)
// 2. StringBuilder for receipt formatting
// 3. String formatting and date manipulation
// 4. Collections (List of booked seat labels)

import java.util.ArrayList;
import java.util.List;

public class Booking implements Comparable<Booking> {
    private String bookingId;
    private int showId;
    private String showTitle;
    private Customer customer;
    private List<String> bookedSeats;
    private double totalAmount;
    private String bookingDate;
    private String status; // "CONFIRMED" or "CANCELLED"

    // Parameterized Constructor
    public Booking(String bookingId, int showId, String showTitle, Customer customer, 
                   List<String> bookedSeats, double totalAmount, String bookingDate) {
        this.bookingId = bookingId;
        this.showId = showId;
        this.showTitle = showTitle;
        this.customer = customer;
        this.bookedSeats = new ArrayList<>(bookedSeats);
        this.totalAmount = totalAmount;
        this.bookingDate = bookingDate;
        this.status = "CONFIRMED";
    }

    // Demonstrates StringBuilder for efficient string concatenation when generating receipts
    public String generateReceipt() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n======================================================\n");
        sb.append("                  SEATSYNC BOOKING RECEIPT            \n");
        sb.append("======================================================\n");
        sb.append(String.format("Booking ID     : %s\n", bookingId));
        sb.append(String.format("Status         : %s\n", status));
        sb.append(String.format("Booking Date   : %s\n", bookingDate));
        sb.append("------------------------------------------------------\n");
        sb.append(String.format("Show ID        : %d\n", showId));
        sb.append(String.format("Show Title     : %s\n", showTitle));
        sb.append("------------------------------------------------------\n");
        sb.append(String.format("Customer Name  : %s\n", customer.getName()));
        sb.append(String.format("Contact Number : %s\n", customer.getPhone()));
        sb.append(String.format("Email Address  : %s\n", customer.getEmail()));
        sb.append("------------------------------------------------------\n");
        sb.append("Booked Seats   : ").append(String.join(", ", bookedSeats)).append("\n");
        sb.append(String.format("Total Seats    : %d\n", bookedSeats.size()));
        sb.append(String.format("Total Paid     : $%.2f\n", totalAmount));
        sb.append("======================================================\n");
        sb.append("      Thank you for choosing SeatSync Booking!        \n");
        sb.append("======================================================\n");
        return sb.toString();
    }

    // Comparable implementation to sort bookings by total amount in descending order
    @Override
    public int compareTo(Booking other) {
        return Double.compare(other.totalAmount, this.totalAmount);
    }

    // Getters and Setters
    public String getBookingId() {
        return bookingId;
    }

    public int getShowId() {
        return showId;
    }

    public String getShowTitle() {
        return showTitle;
    }

    public Customer getCustomer() {
        return customer;
    }

    public List<String> getBookedSeats() {
        return bookedSeats;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public String getBookingDate() {
        return bookingDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return String.format("Booking [ID=%s, Show='%s', Customer='%s', Seats=%s, Amount=$%.2f, Status=%s]",
                bookingId, showTitle, customer.getName(), bookedSeats, totalAmount, status);
    }
}

// Reservable.java
// Demonstrates Interface concept, abstract methods, and Java 8 Default method.

import java.util.List;

public interface Reservable {
    
    // Abstract method to book a list of seats
    // Throws custom checked exception if any seat is already booked
    boolean bookSeats(List<String> seatNumbers) throws SeatNotAvailableException;

    // Abstract method to cancel and release booked seats
    boolean cancelSeats(List<String> seatNumbers);

    // Abstract method to display the 2D seat grid
    void displaySeats();

    // Abstract method to get remaining available seats count
    int getAvailableSeatCount();

    // Abstract method to get total seats count
    int getTotalSeatCount();

    // Java 8 Default method: provides a default implementation in interface
    default void printBookingPolicy() {
        System.out.println("--- Booking Policy ---");
        System.out.println("1. Seats are reserved instantly upon confirmation.");
        System.out.println("2. Cancelled seats are immediately released for other customers.");
        System.out.println("3. Please arrive 15 minutes before the show starts.");
    }
}

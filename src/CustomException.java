// CustomException.java
// Demonstrates Exception Handling, Custom Exceptions, and Inheritance from Exception class.

/**
 * Custom checked exception thrown when a user attempts to book a seat
 * that is already occupied or does not exist.
 */
class SeatNotAvailableException extends Exception {
    public SeatNotAvailableException(String message) {
        // Calls the constructor of the parent Exception class
        super(message);
    }
}

/**
 * Custom checked exception thrown when an invalid booking operation is attempted
 * (e.g., booking ID not found or booking already cancelled).
 */
class InvalidBookingException extends Exception {
    public InvalidBookingException(String message) {
        super(message);
    }
}

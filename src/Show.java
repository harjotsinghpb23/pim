// Show.java
// Demonstrates:
// 1. Abstract Class & Abstract Methods
// 2. Inheritance (MovieShow and EventShow extend Show)
// 3. Polymorphism & Method Overriding
// 4. Method Overloading (calculatePrice)
// 5. "this" and "static" variables & methods
// 6. Comparable interface for sorting

public abstract class Show implements Comparable<Show> {
    // Protected member variables accessible by subclasses
    protected int showId;
    protected String title;
    protected String date;
    protected String time;
    protected String venue;
    protected double ticketPrice;
    protected SeatManager seatManager;

    // Static variable shared across all instances
    protected static int totalShowsCreated = 0;

    // Default constructor
    public Show() {
        this.showId = 0;
        this.title = "Untitled Show";
        this.date = "2026-01-01";
        this.time = "18:00";
        this.venue = "Auditorium 1";
        this.ticketPrice = 150.0;
        this.seatManager = new SeatManager(5, 6);
        totalShowsCreated++;
    }

    // Parameterized constructor using "this"
    public Show(int showId, String title, String date, String time, String venue, double ticketPrice, int rows, int cols) {
        this.showId = showId;
        this.title = title;
        this.date = date;
        this.time = time;
        this.venue = venue;
        this.ticketPrice = ticketPrice;
        this.seatManager = new SeatManager(rows, cols);
        totalShowsCreated++;
    }

    // Static method to get total shows count
    public static int getTotalShowsCreated() {
        return totalShowsCreated;
    }

    // Abstract methods: Must be implemented by subclasses
    public abstract String getShowType();
    public abstract void displayDetails();

    // METHOD OVERLOADING - Version 1: Standard price calculation
    public double calculatePrice(int numberOfSeats) {
        return this.ticketPrice * numberOfSeats;
    }

    // METHOD OVERLOADING - Version 2: Price calculation with student/group discount
    public double calculatePrice(int numberOfSeats, double discountPercent) {
        double subtotal = this.ticketPrice * numberOfSeats;
        double discountAmount = (subtotal * discountPercent) / 100.0;
        return subtotal - discountAmount;
    }

    // Implementing Comparable interface to sort shows alphabetically by title
    @Override
    public int compareTo(Show other) {
        return this.title.compareToIgnoreCase(other.title);
    }

    // Getters and Setters
    public int getShowId() {
        return showId;
    }

    public void setShowId(int showId) {
        this.showId = showId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getVenue() {
        return venue;
    }

    public void setVenue(String venue) {
        this.venue = venue;
    }

    public double getTicketPrice() {
        return ticketPrice;
    }

    public void setTicketPrice(double ticketPrice) {
        this.ticketPrice = ticketPrice;
    }

    public SeatManager getSeatManager() {
        return seatManager;
    }

    @Override
    public String toString() {
        return String.format("[%s] ID: %d | Title: %-20s | Date: %s %s | Venue: %s | Price: $%.2f | Avail Seats: %d/%d",
                getShowType(), showId, title, date, time, venue, ticketPrice, 
                seatManager.getAvailableSeatCount(), seatManager.getTotalSeatCount());
    }
}

/**
 * MovieShow subclass demonstrating Inheritance and Method Overriding.
 */
class MovieShow extends Show {
    private String language;
    private String genre;
    private int durationMinutes;

    public MovieShow(int showId, String title, String date, String time, String venue,
                     double ticketPrice, int rows, int cols, String language, String genre, int durationMinutes) {
        // Calling parent class constructor using super
        super(showId, title, date, time, venue, ticketPrice, rows, cols);
        this.language = language;
        this.genre = genre;
        this.durationMinutes = durationMinutes;
    }

    @Override
    public String getShowType() {
        return "Movie";
    }

    @Override
    public void displayDetails() {
        System.out.println("========== MOVIE DETAILS ==========");
        System.out.println("Show ID        : " + showId);
        System.out.println("Movie Name     : " + title);
        System.out.println("Language       : " + language);
        System.out.println("Genre          : " + genre);
        System.out.println("Duration       : " + durationMinutes + " mins");
        System.out.println("Date & Time    : " + date + " at " + time);
        System.out.println("Venue / Screen : " + venue);
        System.out.printf("Ticket Price   : $%.2f\n", ticketPrice);
        System.out.println("Available Seats: " + seatManager.getAvailableSeatCount() + " / " + seatManager.getTotalSeatCount());
        System.out.println("===================================");
    }

    public String getLanguage() {
        return language;
    }

    public String getGenre() {
        return genre;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }
}

/**
 * EventShow subclass demonstrating Inheritance for concerts, standup comedy, seminars, etc.
 */
class EventShow extends Show {
    private String eventCategory; // e.g. Standup Comedy, Music Concert, Tech Workshop
    private String performerName;
    private String ageRestriction;

    public EventShow(int showId, String title, String date, String time, String venue,
                     double ticketPrice, int rows, int cols, String eventCategory, String performerName, String ageRestriction) {
        // Calling parent class constructor using super
        super(showId, title, date, time, venue, ticketPrice, rows, cols);
        this.eventCategory = eventCategory;
        this.performerName = performerName;
        this.ageRestriction = ageRestriction;
    }

    @Override
    public String getShowType() {
        return "Live Event";
    }

    @Override
    public void displayDetails() {
        System.out.println("========== LIVE EVENT DETAILS ==========");
        System.out.println("Show ID        : " + showId);
        System.out.println("Event Title    : " + title);
        System.out.println("Category       : " + eventCategory);
        System.out.println("Performer/Host : " + performerName);
        System.out.println("Age Limit      : " + ageRestriction);
        System.out.println("Date & Time    : " + date + " at " + time);
        System.out.println("Venue / Stage  : " + venue);
        System.out.printf("Ticket Price   : $%.2f\n", ticketPrice);
        System.out.println("Available Seats: " + seatManager.getAvailableSeatCount() + " / " + seatManager.getTotalSeatCount());
        System.out.println("========================================");
    }

    public String getEventCategory() {
        return eventCategory;
    }

    public String getPerformerName() {
        return performerName;
    }

    public String getAgeRestriction() {
        return ageRestriction;
    }
}

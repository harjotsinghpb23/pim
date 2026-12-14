// Main.java
// Main entry point for SeatSync – Smart Movie & Event Booking System
// Demonstrates:
// 1. Console-based user interface with Scanner
// 2. Exception Handling (try-catch-finally, multiple catch blocks)
// 3. Admin Module, Customer Module, Seat Management, Cancellation, Reports
// 4. Multithreading concurrency simulation trigger
// 5. File handling trigger (CSV export/import)
// 6. Generic utility demonstration

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static BookingService bookingService = new BookingService();
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        // Step 1: Initialize Database (if MySQL is running)
        DatabaseConnection.initializeDatabase();

        System.out.println("================================================================");
        System.out.println("  WELCOME TO SEATSYNC: SMART MOVIE & EVENT BOOKING SYSTEM       ");
        System.out.println("  Chitkara University - 3rd Sem B.E. Computer Science Project   ");
        System.out.println("================================================================");

        boolean running = true;
        while (running) {
            printMainMenu();
            System.out.print("Please enter your choice (1-4): ");
            String choiceStr = scanner.nextLine().trim();

            // Demonstrates Exception Handling with Multiple Catch Blocks
            try {
                int choice = Integer.parseInt(choiceStr);

                switch (choice) {
                    case 1:
                        customerPortal();
                        break;
                    case 2:
                        adminPortal();
                        break;
                    case 3:
                        concurrencyAndToolsModule();
                        break;
                    case 4:
                        System.out.println("\nThank you for using SeatSync! Have a wonderful day.");
                        running = false;
                        break;
                    default:
                        System.out.println("[Warning] Invalid choice! Please enter a number between 1 and 4.\n");
                }
            } catch (NumberFormatException e) {
                // First catch block: handles non-numeric menu input
                System.out.println("[Input Error] Please enter a valid numeric option!\n");
            } catch (Exception e) {
                // Second catch block: catches any generic unforeseen runtime error
                System.out.println("[System Error] An unexpected error occurred: " + e.getMessage() + "\n");
            } finally {
                // Finally block: executes on every iteration
                // Demonstrates finally block usage
            }
        }

        scanner.close();
    }

    private static void printMainMenu() {
        System.out.println("\n----------------- MAIN MENU -----------------");
        System.out.println("1. Customer Portal (Book Seats, View Layout, Cancel)");
        System.out.println("2. Admin Portal & Reports (Add Shows, Inventory & Revenue)");
        System.out.println("3. Concurrency & Data Tools (Multithreading & DB/CSV)");
        System.out.println("4. Exit");
        System.out.println("---------------------------------------------");
    }

    // =========================================================================
    // 1. CUSTOMER PORTAL
    // =========================================================================
    private static void customerPortal() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- CUSTOMER PORTAL ---");
            System.out.println("1. View All Available Shows");
            System.out.println("2. View Live Seat Layout");
            System.out.println("3. Book Seats for a Show");
            System.out.println("4. Cancel Booking by ID");
            System.out.println("5. Search / View My Booking Receipt");
            System.out.println("6. Back to Main Menu");
            System.out.print("Select option: ");

            String input = scanner.nextLine().trim();
            switch (input) {
                case "1":
                    displayAllShowsList();
                    break;
                case "2":
                    viewSeatGridModule();
                    break;
                case "3":
                    performSeatBooking();
                    break;
                case "4":
                    cancellationModule();
                    break;
                case "5":
                    searchBookingReceipt();
                    break;
                case "6":
                    back = true;
                    break;
                default:
                    System.out.println("[Warning] Invalid option!");
            }
        }
    }

    private static void displayAllShowsList() {
        List<Show> shows = bookingService.getAllShows();
        // Demonstrating Generic utility to print any list
        GenericUtility.printList(shows, "AVAILABLE MOVIES & LIVE EVENTS");
    }

    private static void performSeatBooking() {
        displayAllShowsList();
        System.out.print("\nEnter Show ID to book: ");
        int showId;
        try {
            showId = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("[Error] Invalid Show ID format!");
            return;
        }

        Show show = bookingService.getShow(showId);
        if (show == null) {
            System.out.println("[Error] Show ID " + showId + " not found!");
            return;
        }

        // Display Show and Seat layout
        show.displayDetails();
        show.getSeatManager().displaySeats();

        // Customer details input
        System.out.print("Enter Customer Name: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("[Error] Name cannot be empty!");
            return;
        }

        System.out.print("Enter Contact Phone Number (10 digits): ");
        String phone = scanner.nextLine().trim();
        if (phone.length() < 10) {
            System.out.println("[Error] Phone number must have at least 10 digits!");
            return;
        }

        System.out.print("Enter Email Address: ");
        String email = scanner.nextLine().trim();
        if (email.isEmpty()) email = "customer@chitkara.edu.in";

        Customer customer = new Customer((int) (Math.random() * 9000 + 1000), name, phone, email);

        // Seat selection
        System.out.print("\nEnter seat numbers separated by commas (e.g. A1, A2, B3): ");
        String seatLine = scanner.nextLine().trim();
        if (seatLine.isEmpty()) {
            System.out.println("[Error] You must specify at least one seat!");
            return;
        }

        String[] seatTokens = seatLine.split(",");
        List<String> requestedSeats = new ArrayList<>();
        for (String token : seatTokens) {
            String seat = token.trim().toUpperCase();
            if (!seat.isEmpty()) {
                requestedSeats.add(seat);
            }
        }

        // Show price calculation with Method Overloading demonstration
        double totalPrice = show.calculatePrice(requestedSeats.size());
        System.out.printf("\nSelected Seats: %s | Total Amount: $%.2f\n", requestedSeats, totalPrice);
        System.out.print("Confirm booking? (Y/N): ");
        String confirm = scanner.nextLine().trim();

        if (confirm.equalsIgnoreCase("Y")) {
            // Demonstrates Custom Exception catching
            try {
                Booking booking = bookingService.bookSeats(showId, customer, requestedSeats);
                System.out.println("\n[SUCCESS] Seats Booked Successfully!");
                // Receipt generation using StringBuilder
                System.out.println(booking.generateReceipt());
            } catch (SeatNotAvailableException e) {
                // Catching custom exception for seat collisions
                System.out.println("\n[BOOKING FAILED] " + e.getMessage());
            } catch (InvalidBookingException e) {
                System.out.println("\n[BOOKING FAILED] " + e.getMessage());
            } catch (Exception e) {
                System.out.println("\n[BOOKING ERROR] " + e.getMessage());
            }
        } else {
            System.out.println("[Cancelled] Booking was cancelled by user.");
        }
    }

    private static void searchBookingReceipt() {
        System.out.print("\nEnter Booking ID (e.g. BK-1001): ");
        String bid = scanner.nextLine().trim();
        Booking booking = bookingService.findBooking(bid);
        if (booking == null) {
            System.out.println("[Notice] No booking found with ID: " + bid);
        } else {
            System.out.println(booking.generateReceipt());
        }
    }

    // =========================================================================
    // 2. ADMIN PORTAL & REPORTS
    // =========================================================================
    private static void adminPortal() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- ADMIN PORTAL & REPORTS ---");
            System.out.println("1. Add New Movie Show");
            System.out.println("2. Add New Live Event Show");
            System.out.println("3. View All Registered Shows");
            System.out.println("4. Sort Shows by Title (Comparable)");
            System.out.println("5. Sort Shows by Ticket Price (Comparator)");
            System.out.println("6. Reports & Analytics (Java 8 Streams & Lambdas)");
            System.out.println("7. Back to Main Menu");
            System.out.print("Select option: ");

            String input = scanner.nextLine().trim();
            switch (input) {
                case "1":
                    addNewMovieShow();
                    break;
                case "2":
                    addNewEventShow();
                    break;
                case "3":
                    displayAllShowsList();
                    break;
                case "4":
                    List<Show> sortedByTitle = bookingService.getShowsSortedByTitle();
                    GenericUtility.printList(sortedByTitle, "SHOWS SORTED BY TITLE (Comparable)");
                    break;
                case "5":
                    List<Show> sortedByPrice = bookingService.getShowsSortedByPrice();
                    GenericUtility.printList(sortedByPrice, "SHOWS SORTED BY PRICE (Comparator)");
                    break;
                case "6":
                    reportsModule();
                    break;
                case "7":
                    back = true;
                    break;
                default:
                    System.out.println("[Warning] Invalid option!");
            }
        }
    }

    private static void addNewMovieShow() {
        try {
            System.out.println("\n=== Add New Movie Show ===");
            System.out.print("Enter Show ID (integer, e.g. 103): ");
            int id = Integer.parseInt(scanner.nextLine().trim());

            if (bookingService.getShow(id) != null) {
                System.out.println("[Error] Show ID " + id + " already exists!");
                return;
            }

            System.out.print("Enter Movie Title: ");
            String title = scanner.nextLine().trim();

            System.out.print("Enter Language (e.g. Hindi, English): ");
            String lang = scanner.nextLine().trim();

            System.out.print("Enter Genre (e.g. Action, Sci-Fi): ");
            String genre = scanner.nextLine().trim();

            System.out.print("Enter Duration in minutes (e.g. 150): ");
            int duration = Integer.parseInt(scanner.nextLine().trim());

            System.out.print("Enter Date (YYYY-MM-DD): ");
            String date = scanner.nextLine().trim();

            System.out.print("Enter Time (HH:MM, e.g. 18:30): ");
            String time = scanner.nextLine().trim();

            System.out.print("Enter Venue / Screen (e.g. Audi 1): ");
            String venue = scanner.nextLine().trim();

            System.out.print("Enter Ticket Price (e.g. 250.00): ");
            double price = Double.parseDouble(scanner.nextLine().trim());

            System.out.print("Enter Number of Seat Rows (e.g. 5): ");
            int rows = Integer.parseInt(scanner.nextLine().trim());

            System.out.print("Enter Number of Seat Columns (e.g. 6): ");
            int cols = Integer.parseInt(scanner.nextLine().trim());

            // Create MovieShow subclass instance (Demonstrating Polymorphism)
            Show movie = new MovieShow(id, title, date, time, venue, price, rows, cols, lang, genre, duration);
            bookingService.addShow(movie);

            System.out.println("[Success] Movie Show '" + title + "' added successfully with " + (rows * cols) + " seats!");
        } catch (NumberFormatException e) {
            System.out.println("[Input Error] Numeric field had an invalid number format!");
        } catch (Exception e) {
            System.out.println("[Error] Failed to add movie: " + e.getMessage());
        }
    }

    private static void addNewEventShow() {
        try {
            System.out.println("\n=== Add New Live Event Show ===");
            System.out.print("Enter Show ID (integer, e.g. 202): ");
            int id = Integer.parseInt(scanner.nextLine().trim());

            if (bookingService.getShow(id) != null) {
                System.out.println("[Error] Show ID " + id + " already exists!");
                return;
            }

            System.out.print("Enter Event Title: ");
            String title = scanner.nextLine().trim();

            System.out.print("Enter Event Category (e.g. Music Concert, Standup Comedy): ");
            String cat = scanner.nextLine().trim();

            System.out.print("Enter Performer or Host Name: ");
            String performer = scanner.nextLine().trim();

            System.out.print("Enter Age Limit (e.g. All Ages, 18+): ");
            String ageLimit = scanner.nextLine().trim();

            System.out.print("Enter Date (YYYY-MM-DD): ");
            String date = scanner.nextLine().trim();

            System.out.print("Enter Time (HH:MM): ");
            String time = scanner.nextLine().trim();

            System.out.print("Enter Venue / Stage: ");
            String venue = scanner.nextLine().trim();

            System.out.print("Enter Ticket Price: ");
            double price = Double.parseDouble(scanner.nextLine().trim());

            System.out.print("Enter Number of Seat Rows: ");
            int rows = Integer.parseInt(scanner.nextLine().trim());

            System.out.print("Enter Number of Seat Columns: ");
            int cols = Integer.parseInt(scanner.nextLine().trim());

            // Create EventShow subclass instance
            Show event = new EventShow(id, title, date, time, venue, price, rows, cols, cat, performer, ageLimit);
            bookingService.addShow(event);

            System.out.println("[Success] Live Event '" + title + "' added successfully with " + (rows * cols) + " seats!");
        } catch (NumberFormatException e) {
            System.out.println("[Input Error] Numeric field had an invalid format!");
        } catch (Exception e) {
            System.out.println("[Error] Failed to add event: " + e.getMessage());
        }
    }

    // =========================================================================
    // 3. SEAT MANAGEMENT MODULE
    // =========================================================================
    private static void viewSeatGridModule() {
        displayAllShowsList();
        System.out.print("Enter Show ID to inspect seat grid: ");
        try {
            int showId = Integer.parseInt(scanner.nextLine().trim());
            Show show = bookingService.getShow(showId);
            if (show != null) {
                show.getSeatManager().displaySeats();
                // Call default method from Reservable interface
                show.getSeatManager().printBookingPolicy();
            } else {
                System.out.println("[Error] Show not found!");
            }
        } catch (Exception e) {
            System.out.println("[Input Error] Invalid Show ID!");
        }
    }

    // =========================================================================
    // 4. CANCELLATION MODULE
    // =========================================================================
    private static void cancellationModule() {
        System.out.println("\n--- TICKET CANCELLATION MODULE ---");
        System.out.print("Enter Booking ID to cancel (e.g. BK-1001): ");
        String bid = scanner.nextLine().trim();

        try {
            boolean cancelled = bookingService.cancelBooking(bid);
            if (cancelled) {
                System.out.println("[SUCCESS] Booking " + bid + " was CANCELLED!");
                System.out.println("The reserved seats have been immediately released back to 'A' (Available).");
            }
        } catch (InvalidBookingException e) {
            System.out.println("[CANCELLATION FAILED] " + e.getMessage());
        } catch (Exception e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }

    // =========================================================================
    // 5. REPORT MODULE (Streams & Lambdas)
    // =========================================================================
    private static void reportsModule() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- SYSTEM REPORT MODULE (Java 8 Streams & Lambdas) ---");
            System.out.println("1. Executive Summary Report (Revenue & Capacity)");
            System.out.println("2. Show-wise Detailed Occupancy & Revenue");
            System.out.println("3. View All Bookings (Using Collection Iterator)");
            System.out.println("4. Top Bookings Sorted by Amount (Stream sorted & limit)");
            System.out.println("5. Back to Main Menu");
            System.out.print("Select option: ");

            String input = scanner.nextLine().trim();
            switch (input) {
                case "1":
                    ReportService.displaySummaryReport(bookingService.getAllShows(), bookingService.getAllBookings());
                    break;
                case "2":
                    ReportService.displayShowWiseReport(bookingService.getAllShows(), bookingService.getAllBookings());
                    break;
                case "3":
                    bookingService.displayAllBookingsWithIterator();
                    break;
                case "4":
                    List<Booking> top = ReportService.getBookingsSortedByAmount(bookingService.getAllBookings());
                    GenericUtility.printList(top, "BOOKINGS SORTED BY VALUE (Highest to Lowest)");
                    break;
                case "5":
                    back = true;
                    break;
                default:
                    System.out.println("[Warning] Invalid option!");
            }
        }
    }

    // =========================================================================
    // 6. MULTITHREADING DEMO MODULE
    // =========================================================================
    private static void multithreadingDemoModule() {
        System.out.println("\n--- MULTITHREADING & SYNCHRONIZATION DEMO ---");
        System.out.println("In this test, two customer threads will simultaneously attempt");
        System.out.println("to book the same seat on a show to demonstrate synchronized locks.");
        
        displayAllShowsList();
        System.out.print("Select Show ID for simulation (e.g. 101): ");
        try {
            int showId = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Enter Seat to target (e.g. A1): ");
            String seat = scanner.nextLine().trim().toUpperCase();

            bookingService.runMultithreadingSimulation(showId, seat);
        } catch (Exception e) {
            System.out.println("[Input Error] " + e.getMessage());
        }
    }

    // =========================================================================
    // 3. CONCURRENCY & DATA TOOLS
    // =========================================================================
    private static void concurrencyAndToolsModule() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- CONCURRENCY & DATA TOOLS ---");
            System.out.println("1. Multithreading Demo (Simulate 2 Users Booking Same Seat)");
            System.out.println("2. Export All Bookings to CSV File");
            System.out.println("3. Import Bookings from CSV File");
            System.out.println("4. Check MySQL Database Connection");
            System.out.println("5. View Records from MySQL Database (JDBC ResultSet)");
            System.out.println("6. Back to Main Menu");
            System.out.print("Select option: ");

            String input = scanner.nextLine().trim();
            switch (input) {
                case "1":
                    multithreadingDemoModule();
                    break;
                case "2":
                    String exportPath = "bookings_export.csv";
                    bookingService.exportBookingsToCSV(exportPath);
                    break;
                case "3":
                    System.out.print("Enter CSV file path (or press Enter for 'bookings_export.csv'): ");
                    String path = scanner.nextLine().trim();
                    if (path.isEmpty()) path = "bookings_export.csv";
                    bookingService.importBookingsFromCSV(path);
                    break;
                case "4":
                    boolean ok = DatabaseConnection.checkConnection();
                    if (ok) {
                        System.out.println("[Status] MySQL database 'seat_booking' is CONNECTED and active!");
                    } else {
                        System.out.println("[Status] MySQL database is currently OFFLINE / UNREACHABLE.");
                        System.out.println("Note: SeatSync continues to work smoothly in in-memory mode.");
                    }
                    break;
                case "5":
                    DatabaseConnection.displayBookingsFromDatabase();
                    break;
                case "6":
                    back = true;
                    break;
                default:
                    System.out.println("[Warning] Invalid option!");
            }
        }
    }
}

# SeatSync – Java Concepts Implementation Guide

This document maps every Java topic from the 3rd-semester university syllabus to the exact class, method, and line implementation within **SeatSync**. Use this document during your practical lab viva.

---

## 📚 Summary Table of Java Syllabus Concepts

| Syllabus Concept | Implemented Class | Method / Location | Explanation |
| :--- | :--- | :--- | :--- |
| **Classes & Objects** | `Customer.java`, `Booking.java` | Entire classes | Blueprint for real-world entities (customer, booking transaction). |
| **Constructors** | `Customer.java`, `Show.java` | Parameterized & default constructors | Initializing object state during instantiation. |
| **`this` Keyword** | `Customer.java`, `Show.java` | `this.name = name;` | Distinguishes instance variables from local constructor parameters. |
| **`static` Keyword** | `Show.java`, `DatabaseConnection.java` | `totalShowsCreated`, `getConnection()` | Class-level variables and utility methods shared across all instances. |
| **Inheritance** | `Show.java` | `MovieShow extends Show`, `EventShow extends Show` | Subclasses inherit properties and methods from parent `Show` class. |
| **Method Overloading** | `Show.java` | `calculatePrice(int seats)` vs `calculatePrice(int seats, double discount)` | Same method name with different parameter signatures. |
| **Method Overriding** | `Show.java`, `MovieShow.java` | `displayDetails()`, `getShowType()`, `toString()` | Subclass provides its own specific implementation of parent method. |
| **Polymorphism** | `Main.java`, `BookingService.java` | `Show show = new MovieShow(...)` | Parent class reference holding a subclass object (dynamic binding). |
| **Abstract Classes** | `Show.java` | `public abstract class Show` | Cannot be instantiated directly; defines abstract contracts for subclasses. |
| **Interfaces** | `Reservable.java` | `public interface Reservable` | Contract defining booking operations implemented by `SeatManager`. |
| **Java 8 Default Method** | `Reservable.java` | `default void printBookingPolicy()` | Provides a concrete default implementation inside an interface. |
| **2D Arrays** | `SeatManager.java` | `char[][] seatGrid` | Models rows and columns of seats in an auditorium (`[A]` / `[B]`). |
| **String Manipulation** | `SeatManager.java`, `Customer.java` | `seatCode.substring(1)`, `trim()`, `toUpperCase()` | Parsing seat labels like `"B3"` into row/col indices. |
| **`StringBuilder`** | `Booking.java` | `generateReceipt()` | Efficient and mutable string concatenation for receipts. |
| **Wrapper Classes** | `SeatManager.java`, `Main.java` | `Integer.parseInt()`, `Double.parseDouble()` | Converting string input to primitive types (`int`, `double`). |
| **`try-catch-finally`** | `Main.java`, `DatabaseConnection.java` | Menu loop & connection handling | Graceful error handling and guaranteed cleanup in `finally`. |
| **Multiple Catch Blocks** | `Main.java` | Menu loop `catch(NumberFormatException)` then `catch(Exception)` | Specialized catch blocks before generic catch blocks. |
| **`throw` and `throws`** | `SeatManager.java`, `BookingService.java` | `throw new SeatNotAvailableException(...)`, `throws ...` | Explicitly throwing and propagating exceptions up the call stack. |
| **Custom Exceptions** | `CustomException.java` | `SeatNotAvailableException`, `InvalidBookingException` | Custom checked exceptions extending `java.lang.Exception`. |
| **`ArrayList`** | `BookingService.java` | `List<Booking> bookingList` | Dynamic resizable list storing all booking transactions. |
| **`HashMap`** | `BookingService.java`, `ReportService.java` | `Map<Integer, Show> showsMap` | Key-value data structure for $O(1)$ fast show lookup by ID. |
| **`HashSet`** | `BookingService.java` | `HashSet<String> bookingIdSet` | Collection ensuring absolute uniqueness of generated Booking IDs. |
| **`Iterator`** | `BookingService.java`, `ReportService.java` | `Iterator<Booking>`, `Iterator<Show>` | Fail-safe traversal of collections without indexed loop dependencies. |
| **`Comparable`** | `Show.java`, `Booking.java` | `compareTo(Show other)` | Natural sorting of shows alphabetically by title. |
| **`Comparator`** | `BookingService.java` | `Collections.sort(..., new Comparator<Show>() ...)` | Custom external sorting of shows by ticket price. |
| **Multithreading (`Thread`, `Runnable`)** | `BookingService.java` | `runMultithreadingSimulation()` | Simulating two customers booking the same seat at the same time. |
| **`start()` and `run()`** | `BookingService.java` | `t1.start()`, `t2.start()` | Spawning independent execution paths in separate threads. |
| **`sleep()` and `join()`** | `BookingService.java` | `Thread.sleep(100)`, `t1.join()`, `t2.join()` | Simulating network latency and waiting for thread completion. |
| **`synchronized` Method** | `SeatManager.java` | `public synchronized boolean bookSeats(...)` | Mutual exclusion lock preventing double-booking race conditions. |
| **JDBC `DriverManager` & `Connection`** | `DatabaseConnection.java` | `DriverManager.getConnection(...)` | Establishing connection session to MySQL `seat_booking` database. |
| **`PreparedStatement`** | `DatabaseConnection.java` | `insertShow()`, `insertBooking()` | Parameterized queries preventing SQL injection and improving speed. |
| **`ResultSet` & `executeQuery`** | `DatabaseConnection.java` | `displayBookingsFromDatabase()` | Executing SQL SELECT and reading rows into Java objects. |
| **`executeUpdate` (CRUD)** | `DatabaseConnection.java` | `insertShow()`, `updateBookingStatus()` | Executing SQL INSERT and UPDATE commands. |
| **Lambda & Streams (`filter`)** | `ReportService.java` | `.filter(b -> "CONFIRMED".equalsIgnoreCase(b.getStatus()))` | Declarative filtering of active bookings. |
| **Streams (`mapToDouble` / `sum`)** | `ReportService.java` | `calculateTotalRevenue()` | Extracting amounts and calculating total revenue in one pipeline. |
| **Streams (`count`)** | `ReportService.java` | `countConfirmedBookings()` | Counting matching items using Stream terminal operation. |
| **Streams (`sorted`)** | `ReportService.java` | `getBookingsSortedByAmount()` | Sorting stream elements by revenue value descending. |
| **Generics** | `GenericUtility.java` | `public static <T> void printList(...)`, `DataHolder<T>` | Type-safe generic method and class working with any object type. |
| **File Writing** | `BookingService.java` | `exportBookingsToCSV()` | Writing booking data to CSV using `FileWriter`. |
| **File Reading** | `BookingService.java` | `importBookingsFromCSV()` | Reading CSV rows using `FileReader` and `BufferedReader`. |
| **Try-with-Resources** | `BookingService.java` | `try (FileWriter writer = new FileWriter(...))` | Automatic closing of I/O streams without explicit `finally`. |

---

## 🔍 Detailed Code Walkthrough for Viva

### 1. Object-Oriented Programming (OOP)
- **Abstract Class & Subclasses**:
  - `Show.java` is declared `abstract` because a generic "show" does not exist in isolation.
  - `MovieShow` and `EventShow` inherit all common attributes (`title`, `date`, `venue`, `ticketPrice`, `seatManager`) using the `extends` keyword.
  - Subclasses call `super(...)` to initialize parent variables.
- **Polymorphism**:
  - In `Main.java`, shows are stored as `Show movie = new MovieShow(...)`.
  - When `show.displayDetails()` is called, Java dynamically invokes the overridden method of `MovieShow` or `EventShow` at runtime (**Dynamic Method Dispatch**).
- **Method Overloading**:
  - In `Show.java`:
    ```java
    public double calculatePrice(int numberOfSeats) {
        return this.ticketPrice * numberOfSeats;
    }
    public double calculatePrice(int numberOfSeats, double discountPercent) {
        double subtotal = this.ticketPrice * numberOfSeats;
        return subtotal - (subtotal * discountPercent / 100.0);
    }
    ```

### 2. 2D Arrays & Seat Representation
- In `SeatManager.java`:
  ```java
  private char[][] seatGrid; // 5 rows x 6 columns
  ```
  - Initialized with `'A'` (Available).
  - When booked, changed to `'B'` (Booked).
  - Printed using nested loops: outer loop for rows (`char row = (char)('A' + i)`), inner loop for columns (`j + 1`).

### 3. Multithreading & Race Condition Prevention
- In `SeatManager.java`:
  ```java
  public synchronized boolean bookSeats(List<String> seatNumbers) throws SeatNotAvailableException
  ```
  - The `synchronized` keyword locks the `SeatManager` object instance monitor.
  - When Thread 1 enters `bookSeats()`, Thread 2 is forced to wait in the `BLOCKED` state until Thread 1 finishes.
  - Thread 1 checks availability, marks the seat `'B'`, and exits.
  - Thread 2 now enters, checks availability, finds the seat is `'B'`, and throws `SeatNotAvailableException`.
  - **Outcome**: Double-booking is mathematically impossible.

### 4. Custom Checked Exceptions
- In `CustomException.java`:
  ```java
  class SeatNotAvailableException extends Exception {
      public SeatNotAvailableException(String message) {
          super(message);
      }
  }
  ```
  - Extends checked `Exception` (must be either caught in `catch` or declared in `throws`).
  - Thrown in `SeatManager.java` when `seatGrid[r][c] == 'B'`.

### 5. Collections Framework
- **`ArrayList<Booking>`**: Preserves the chronological order of transactions.
- **`HashMap<Integer, Show>`**: Provides instant $O(1)$ lookups by `showId`.
- **`HashSet<String>`**: Guarantees uniqueness for booking codes (e.g., `BK-1001`). If a duplicate code is tested, `contains()` returns `true`.
- **`Iterator<Booking>`**: Demonstrates fail-safe traversal:
  ```java
  Iterator<Booking> it = bookingList.iterator();
  while (it.hasNext()) {
      Booking b = it.next();
      ...
  }
  ```

### 6. Java 8 Streams & Lambdas
- In `ReportService.java`:
  ```java
  return bookings.stream()
          .filter(b -> "CONFIRMED".equalsIgnoreCase(b.getStatus()))
          .mapToDouble(Booking::getTotalAmount)
          .sum();
  ```
  - **`filter`**: Intermediary operation keeping only confirmed tickets.
  - **`mapToDouble`**: Transforms `Booking` objects into double values.
  - **`sum`**: Terminal aggregation operation.

### 7. File Handling & Try-with-Resources
- In `BookingService.java`:
  ```java
  try (FileWriter writer = new FileWriter(file)) {
      writer.write(...);
  }
  ```
  - Java 7+ **Try-with-resources** automatically invokes `writer.close()` even if an `IOException` is thrown inside the block, preventing resource leaks.

### 8. JDBC Architecture
- `DriverManager.getConnection(...)` creates a physical socket connection to MySQL.
- `PreparedStatement` compiles SQL with placeholder parameters (`?`) to prevent SQL Injection.
- `executeUpdate()` returns the number of modified database rows (used for INSERT and UPDATE).
- `executeQuery()` returns a `ResultSet` cursor for reading table data.

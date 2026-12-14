# SeatSync – Smart Movie & Event Booking System

**Academic Project**: 3rd Semester B.E. Computer Science & Engineering  
**Institution**: Chitkara University  
**Language**: Java (JDK 8 or above, tested on OpenJDK 21)  
**Database**: MySQL (via JDBC)  
**Interface**: Interactive Console Application (Scanner-based)  

---

## 📌 Project Overview

**SeatSync** is a console-based smart ticket reservation system designed for cinema halls, auditoriums, and live entertainment events. It allows administrators to schedule movie and event shows, and enables customers to inspect real-time 2D seat layouts, reserve multiple seats, calculate dynamic pricing, and cancel tickets with automatic seat release.

The project is structured to meet 3rd-semester university Java syllabus requirements while maintaining clean, readable, and beginner-friendly code that any student can confidently explain in an academic viva.

---

## 🚀 Key Modules & Features

1. **Admin Module**:
   - Add new Movies (with language, genre, and duration).
   - Add new Live Events (with performer, category, and age limit).
   - Configure venue, date, time, ticket pricing, and custom seat capacity (rows & columns).
   - Sort registered shows by Title (`Comparable`) or Ticket Price (`Comparator`).

2. **Customer Portal**:
   - Browse all scheduled movies and live events.
   - Interactive live 2D seat arrangement display (`[A]` = Available, `[B]` = Booked).
   - Reserve single or multiple seats in a single transaction (e.g. `A1, A2, B3`).
   - Dynamic total price calculation with Method Overloading.
   - Unique Booking ID generation (e.g., `BK-1001`) stored in a `HashSet`.
   - Formatted booking receipt generation using `StringBuilder`.

3. **Seat Management Engine**:
   - 2D character array representation (`char[][] seatGrid`).
   - Prevents double-booking and invalid seat inputs.
   - Custom checked exception `SeatNotAvailableException` thrown when a seat is occupied.
   - Instant real-time seat status updates.

4. **Ticket Cancellation Module**:
   - Lookup and cancel reservations using Booking ID.
   - Automatically releases reserved seats back to `[A]` (Available).
   - Prevents cancelling already cancelled tickets using `InvalidBookingException`.

5. **Report & Analytics Module (Java 8 Streams & Lambdas)**:
   - Executive dashboard showing total shows, seat capacity, occupancy percentage, and total revenue.
   - Stream filtering (`filter()`), mapping (`mapToDouble()`), and summation (`sum()`).
   - Show-wise revenue breakdown using `HashMap` and `Iterator`.
   - Top bookings sorted by booking value.

6. **Multithreading Concurrency Demonstration**:
   - Dedicated interactive simulation of two concurrent customer threads (`Thread`, `Runnable`, `start()`, `run()`, `sleep()`, `join()`).
   - Both threads target the exact same seat at the same millisecond.
   - Demonstrates how `synchronized` keyword prevents race conditions and guarantees that only one booking succeeds while the other is rejected cleanly!

7. **File Handling (CSV Import & Export)**:
   - Export all booking transactions to `bookings_export.csv` using `FileWriter` and `try-with-resources`.
   - Import previous booking logs using `FileReader` and `BufferedReader`.

8. **MySQL & JDBC Integration**:
   - Full CRUD operations using `DriverManager`, `Connection`, `PreparedStatement`, and `ResultSet`.
   - Automatic fallback: If MySQL is offline, the project automatically continues in In-Memory mode without crashing, ensuring smooth viva demonstrations under any environment!

---

## 📂 Project Structure

```text
SeatSync/
│
├── src/
│   ├── Main.java                # Application entry point & interactive console menus
│   ├── Show.java                # Abstract Show class, MovieShow & EventShow subclasses
│   ├── Customer.java            # Customer entity with encapsulation
│   ├── Booking.java             # Booking entity & StringBuilder receipt generator
│   ├── SeatManager.java         # 2D array seat grid, synchronized seat locking
│   ├── BookingService.java      # Business logic, Collections, File I/O, Multithreading
│   ├── DatabaseConnection.java  # JDBC connection, PreparedStatement CRUD operations
│   ├── ReportService.java       # Java 8 Streams, Lambdas, and show-wise reporting
│   ├── Reservable.java          # Interface with abstract & default methods
│   ├── CustomException.java     # SeatNotAvailableException & InvalidBookingException
│   ├── GenericUtility.java      # Generic class DataHolder<T> & generic printList()
│   └── TestRunner.java          # Automated test suite verifying 9 test scenarios
│
├── database.sql                 # MySQL schema, table creation, & sample records
├── JAVA_CONCEPTS.md             # Syllabus-to-code mapping for viva preparation
├── VIVA_QUESTIONS.md            # 45 comprehensive viva questions & simple answers
└── README.md                    # Project documentation & execution guide
```

---

## 🛠️ Requirements & Setup

### Prerequisites
- **Java Development Kit (JDK 8 or above)** (Tested on OpenJDK 21)
- **Visual Studio Code** (or IntelliJ IDEA / Eclipse)
- Optional: **MySQL Server** (via XAMPP, MySQL Workbench, or standalone MySQL service)
- Optional: **MySQL Connector/J JAR** (e.g., `mysql-connector-j-8.x.jar` placed in `lib/` folder if running with MySQL database)

---

## 💻 How to Compile and Run

### Option 1: Using Command Line (Terminal / PowerShell)

1. Open a terminal in the project directory:
   ```powershell
   cd "d:\project java\SeatSync"
   ```

2. Compile all source files into the `bin` directory:
   ```powershell
   javac -d bin src\*.java
   ```

3. Run the main application:
   ```powershell
   java -cp bin Main
   ```

4. Run the automated test suite (verifies all 9 test scenarios):
   ```powershell
   java -cp bin TestRunner
   ```

---

### Option 2: Running in Visual Studio Code

1. Open VS Code: `File -> Open Folder...` and select `d:\project java\SeatSync`.
2. Install the **Extension Pack for Java** in VS Code (if not already installed).
3. Open `src/Main.java`.
4. Click the **Run** button (or press `F5` / `Ctrl + F5`) above the `main` method.
5. Use the integrated terminal to enter options when prompted.

---

## 🗄️ Database Setup (MySQL)

1. Start your MySQL service (e.g., via XAMPP Control Panel or MySQL Command Line).
2. Open MySQL client or phpMyAdmin:
   ```sql
   mysql -u root -p
   ```
3. Run the commands in `database.sql`:
   ```sql
   SOURCE d:/project java/SeatSync/database.sql;
   ```
4. Verify database creation:
   ```sql
   USE seat_booking;
   SHOW TABLES;
   ```
5. Tables created:
   - `shows`: Show schedule, venue, pricing, and grid dimensions.
   - `customers`: Customer profile records.
   - `bookings`: Booking transactions linked to shows via foreign key.
   - `booking_seats`: Specific seat labels booked for each booking ID.

*Note: Database credentials can be customized in `DatabaseConnection.java` (`URL`, `USER`, `PASSWORD`). Default is `root` with password `root`.*

---

## 🧪 Verified Test Scenarios

The included `TestRunner.java` verifies all required situations automatically:
1. **Add a new movie show** (Dune Part Two - ID 103).
2. **View available shows** (Shows list loaded from memory & DB).
3. **Book single seat** (`A1` successfully reserved, status changes to `[B]`).
4. **Book multiple seats** (`B1, B2` reserved in single order, total price calculated).
5. **Prevent booking already occupied seat** (`SeatNotAvailableException` thrown).
6. **Cancel booking** (`A1` released back to `[A]` immediately).
7. **Multithreading Concurrency** (Two customer threads book `C3` simultaneously; lock guarantees only 1 succeeds).
8. **Revenue Calculation** (Stream API filters confirmed orders and sums revenue).
9. **File CSV Export & Import** (`FileWriter` / `FileReader` with try-with-resources).

---

## 👥 Authors & Academic Credits
- **Project**: SeatSync – Smart Movie & Event Booking System
- **Semester**: 3rd Semester B.E. Computer Science
- **Course**: Object-Oriented Programming with Java
- **University**: Chitkara University
#   p i m  
 
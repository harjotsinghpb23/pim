# SeatSync – Viva Voce Questions & Answers Guide

This guide contains **45 comprehensive university viva questions and answers** covering every module of **SeatSync** and all concepts from your 3rd-semester Java syllabus. The answers are written in clear, simple language so you can speak confidently during your viva.

---

## 📌 Category 1: Project Architecture & Functionality

### Q1: What is the main objective of the SeatSync project?
**Answer**: SeatSync is a smart movie and live event booking application. Its objective is to allow administrators to schedule shows, and enable customers to view live 2D seat layouts, reserve multiple seats, receive formatted receipts, and cancel bookings with instant seat release.

### Q2: How did you represent the seating arrangement in your project?
**Answer**: We used a 2D character array (`char[][] seatGrid`) in `SeatManager.java`. Each cell holds `'A'` for an Available seat or `'B'` for a Booked seat. Row indices are mapped to letters (`A, B, C...`) and column indices to numbers (`1, 2, 3...`).

### Q3: What happens when a user attempts to book an already occupied seat?
**Answer**: The system checks the seat status in `SeatManager.java`. If the seat contains `'B'`, it immediately stops the booking and throws our custom checked exception `SeatNotAvailableException`, preventing double-booking.

### Q4: How does the cancellation module work?
**Answer**: The user provides their Booking ID. The system validates the ID, checks that the booking is not already cancelled, updates its status to `"CANCELLED"`, and releases all booked seats in `SeatManager` by setting them back to `'A'`.

### Q5: How does your system handle scenarios where MySQL is not running on the examiner's computer?
**Answer**: In `DatabaseConnection.java`, we implemented a connection test method. If MySQL is unreachable, the system displays an informational note and continues executing in in-memory mode using Java Collections (`HashMap` and `ArrayList`), ensuring the application never crashes during a demonstration.

---

## 📌 Category 2: Object-Oriented Programming (OOP)

### Q6: What is the difference between a Class and an Object?
**Answer**: A Class is a blueprint or template (e.g., `Customer` or `Show`), whereas an Object is a physical instance of that class created in heap memory using the `new` keyword (e.g., `new Customer(...)`).

### Q7: What is Encapsulation, and where have you implemented it?
**Answer**: Encapsulation is wrapping data (fields) and methods into a single unit while restricting direct outside access using the `private` access modifier. We implemented this in `Customer.java` and `Booking.java` with private variables accessed via public getter and setter methods.

### Q8: What is the role of the `this` keyword?
**Answer**: The `this` keyword refers to the current class instance. In constructors (e.g., `this.name = name;`), it distinguishes instance variables from constructor parameters sharing the same name.

### Q9: What is the purpose of the `static` keyword in your project?
**Answer**: A `static` variable or method belongs to the class itself rather than any individual instance. In `Show.java`, `protected static int totalShowsCreated` tracks the total count of shows instantiated across the entire application lifecycle.

### Q10: What is Inheritance and why did you use it?
**Answer**: Inheritance allows a child class to inherit fields and methods from a parent class using the `extends` keyword, promoting code reuse. In our project, `MovieShow` and `EventShow` extend the parent `Show` class.

### Q11: What is the `super` keyword used for?
**Answer**: The `super` keyword refers to the direct parent class. In `MovieShow`, `super(...)` is called inside the constructor to pass basic show attributes (like title, date, venue, price) to the `Show` parent constructor.

### Q12: What is Method Overloading? Give an example from your project.
**Answer**: Method Overloading is defining multiple methods in the same class with the same name but different parameter lists (compile-time polymorphism). In `Show.java`:
- `calculatePrice(int numberOfSeats)`
- `calculatePrice(int numberOfSeats, double discountPercent)`

### Q13: What is Method Overriding? Give an example from your project.
**Answer**: Method Overriding occurs when a child class provides its own specific implementation of a method defined in its parent class (runtime polymorphism). Both `MovieShow` and `EventShow` override `displayDetails()` and `getShowType()`.

### Q14: What is an Abstract Class? Why is `Show` an abstract class?
**Answer**: An abstract class cannot be instantiated directly and may contain abstract methods without a body. `Show` is abstract because every real-world show must specifically be a `MovieShow` or `EventShow`.

### Q15: What is an Interface? How does it differ from an abstract class?
**Answer**: An interface is a contract containing abstract method declarations. A class implements an interface using `implements`. In Java, a class can implement multiple interfaces, but can extend only one class. `SeatManager` implements `Reservable`.

### Q16: What is a Java 8 Default Method in an interface?
**Answer**: A default method is an interface method with a default concrete implementation, declared using the `default` keyword. In `Reservable.java`, `printBookingPolicy()` provides default guidelines without forcing implementing classes to write boilerplate code.

---

## 📌 Category 3: Strings & Arrays

### Q17: Why did you use `StringBuilder` instead of `String` for receipt generation?
**Answer**: Strings in Java are immutable; every concatenation creates a new object in the String pool, consuming memory. `StringBuilder` is mutable and modifies the same memory buffer, making it faster and memory-efficient for generating multi-line receipts.

### Q18: What is a Wrapper class? Where is it used in your code?
**Answer**: Wrapper classes convert primitive data types into object equivalents (e.g., `int` to `Integer`, `double` to `Double`). We used `Integer.parseInt()` and `Double.parseDouble()` to parse user console inputs and CSV tokens.

### Q19: How do you access elements in a 2D array?
**Answer**: Using two indices: `array[rowIndex][columnIndex]`. For example, row index 0 and column index 2 targets seat `A3` as `seatGrid[0][2]`.

---

## 📌 Category 4: Exception Handling

### Q20: What is the difference between `throw` and `throws`?
**Answer**: 
- `throw` is used inside a method body to explicitly trigger an exception instance (e.g., `throw new SeatNotAvailableException(...)`).
- `throws` is part of the method signature declaring that the method might propagate that exception to its caller.

### Q21: What is a Custom Exception, and how did you create one?
**Answer**: A custom exception is a user-defined class extending `Exception` (for checked) or `RuntimeException` (for unchecked). We created `SeatNotAvailableException extends Exception` with a constructor calling `super(message)`.

### Q22: What is the purpose of the `finally` block?
**Answer**: The `finally` block always executes whether an exception was thrown or not. It is typically used for cleanup, such as closing database connections or scanners.

### Q23: Why do we place specific catch blocks before general catch blocks?
**Answer**: In Java, catch blocks are evaluated from top to bottom. If the general `Exception` block were placed first, it would catch everything, making subsequent specific catch blocks unreachable (causing a compile-time error).

---

## 📌 Category 5: Java Collections Framework

### Q24: What is the difference between `ArrayList` and `HashMap`?
**Answer**: 
- `ArrayList` is an ordered, index-based dynamic list (we use it for `bookingList`).
- `HashMap` is a key-value data structure offering fast $O(1)$ lookup time (we use it to find a show instantly by `showId`).

### Q25: Why did you use `HashSet` in `BookingService`?
**Answer**: A `HashSet` only permits unique elements and rejects duplicates. We used `HashSet<String> bookingIdSet` to verify that newly generated booking IDs (e.g., `BK-1001`) are globally unique.

### Q26: What is an `Iterator` and what is its advantage?
**Answer**: An `Iterator` is an interface used to traverse collections sequentially. It provides methods like `hasNext()` and `next()`, allowing safe traversal without depending on index counts.

### Q27: What is the difference between `Comparable` and `Comparator`?
**Answer**: 
- `Comparable` defines the natural sorting order within the class itself via `compareTo(T other)` (e.g., `Show` implements `Comparable` to sort by title).
- `Comparator` defines external customized sorting logic via `compare(T o1, T o2)` (e.g., sorting shows by ticket price).

---

## 📌 Category 6: Multithreading & Synchronization

### Q28: What is a Thread in Java?
**Answer**: A Thread is a lightweight sub-process representing an independent execution path within a program.

### Q29: How did you implement Multithreading in SeatSync?
**Answer**: In `BookingService.java`, we created two customer tasks using `Runnable` anonymous classes, wrapped them inside `Thread` objects (`t1` and `t2`), and invoked `start()` to run them concurrently.

### Q30: What is the difference between `start()` and `run()` methods?
**Answer**: Calling `start()` registers a new operating system thread and then executes `run()` inside that separate thread. Calling `run()` directly merely executes the method synchronously inside the current main thread without multithreading.

### Q31: What is a Race Condition?
**Answer**: A race condition occurs when two or more threads attempt to read and modify shared data simultaneously, leading to corrupt or inconsistent results (e.g., two people booking the same seat).

### Q32: How did you prevent race conditions during seat booking?
**Answer**: We marked the `bookSeats()` method in `SeatManager.java` as `synchronized`. In Java, a synchronized method locks the object monitor. Only one thread can enter the method at a time; the second thread must wait until the first finishes.

### Q33: What is the purpose of `Thread.sleep()` and `join()` in your demo?
**Answer**: 
- `Thread.sleep(100)` pauses thread execution for 100 milliseconds to simulate real-world network latency.
- `t1.join()` pauses the calling thread (main) until `t1` completes its execution, ensuring orderly console output.

---

## 📌 Category 7: JDBC (Database Connectivity)

### Q34: What are the main steps required to connect Java to MySQL using JDBC?
**Answer**:
1. Load JDBC driver: `Class.forName("com.mysql.cj.jdbc.Driver")`.
2. Establish connection: `Connection conn = DriverManager.getConnection(url, user, pass)`.
3. Create statement: `PreparedStatement pstmt = conn.prepareStatement(sql)`.
4. Execute query: `pstmt.executeUpdate()` or `pstmt.executeQuery()`.
5. Process `ResultSet` and close resources.

### Q35: What is the difference between `Statement` and `PreparedStatement`?
**Answer**: `PreparedStatement` pre-compiles the SQL query on the database server and accepts parameterized placeholders (`?`). It is faster for repeated executions and protects against SQL Injection attacks, unlike regular `Statement`.

### Q36: What is the difference between `executeQuery()` and `executeUpdate()`?
**Answer**: 
- `executeQuery()` is used for `SELECT` queries and returns a `ResultSet` containing tabular records.
- `executeUpdate()` is used for `INSERT`, `UPDATE`, or `DELETE` queries (DML/DDL) and returns an integer indicating how many rows were affected.

### Q37: What is a `ResultSet`?
**Answer**: A `ResultSet` is a table cursor representing the data retrieved from a database query. We navigate through rows using `rs.next()` and read column values using `rs.getString()` or `rs.getDouble()`.

---

## 📌 Category 8: Java 8 Lambdas & Stream API

### Q38: What is a Lambda Expression in Java?
**Answer**: A Lambda expression is an anonymous function (a method without a name or class declaration) that provides a concise way to implement functional interfaces using the `->` syntax.

### Q39: What is the Stream API?
**Answer**: Introduced in Java 8, the Stream API allows processing sequences of elements in a declarative, functional programming style (such as filtering, transforming, and aggregating data).

### Q40: What Stream operations did you use in `ReportService`?
**Answer**:
- `filter()`: Selects only bookings with status `"CONFIRMED"`.
- `mapToDouble()`: Extracts total amount from each booking object.
- `sum()`: Adds all amounts together to compute total revenue.
- `count()`: Counts the number of active bookings.
- `sorted()`: Sorts bookings in descending order of value.

### Q41: What is the difference between Intermediate and Terminal operations in Streams?
**Answer**: 
- Intermediate operations (like `filter()` and `map()`) are lazy and return another stream for chaining.
- Terminal operations (like `sum()`, `count()`, or `collect()`) trigger processing and return a final result or close the stream.

---

## 📌 Category 9: Generics & File Handling

### Q42: What is the advantage of Generics in Java?
**Answer**: Generics allow classes and methods to operate on parameterized types (e.g., `<T>`). They provide compile-time type checking, eliminate explicit type casting, and catch `ClassCastException` errors during compilation.

### Q43: How is Generics implemented in your project?
**Answer**: In `GenericUtility.java`, we implemented a generic method `public static <T> void printList(List<T> items, String header)` that can display a list of `Show`, `Booking`, or `String` objects cleanly.

### Q44: What is Try-with-resources?
**Answer**: Introduced in Java 7, Try-with-resources automatically closes any resource implementing `AutoCloseable` (like `FileWriter` or `BufferedReader`) at the end of the `try` block, preventing memory and file descriptor leaks without requiring explicit `finally` blocks.

### Q45: How does your project export and import CSV files?
**Answer**: In `BookingService.java`:
- `exportBookingsToCSV()` writes formatted comma-separated lines of booking attributes using `FileWriter`.
- `importBookingsFromCSV()` reads the file row-by-row using `BufferedReader.readLine()`, splits tokens by comma, and reconstructs `Booking` objects into the in-memory collections.

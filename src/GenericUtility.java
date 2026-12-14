// GenericUtility.java
// Demonstrates Generics in Java:
// 1. A generic class DataHolder<T>
// 2. A generic static method printList(List<T> list, String title)
// Generics provide compile-time type safety and avoid explicit type casting.

import java.util.List;

public class GenericUtility {

    /**
     * Generic static method that prints any type of List with a formatted header.
     * <T> denotes that the method can accept any object type (e.g. List<Show>, List<Booking>, List<String>).
     */
    public static <T> void printList(List<T> items, String header) {
        System.out.println("\n----------------- " + header + " -----------------");
        if (items == null || items.isEmpty()) {
            System.out.println("  (No items found)");
        } else {
            int index = 1;
            for (T item : items) {
                System.out.println(" " + index + ". " + item);
                index++;
            }
        }
        System.out.println("---------------------------------------------------------");
    }

    /**
     * Simple generic class to wrap any data value safely.
     */
    public static class DataHolder<T> {
        private T value;

        public DataHolder(T value) {
            this.value = value;
        }

        public T getValue() {
            return value;
        }

        public void setValue(T value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return "DataHolder containing: " + (value != null ? value.toString() : "null");
        }
    }
}

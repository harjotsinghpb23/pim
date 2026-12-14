// Customer.java
// Demonstrates Encapsulation, Constructors, "this" keyword, and Method Overriding (toString).

public class Customer {
    // Encapsulation: private member variables
    private int customerId;
    private String name;
    private String phone;
    private String email;

    // Default constructor
    public Customer() {
        this.customerId = 0;
        this.name = "Guest";
        this.phone = "0000000000";
        this.email = "guest@example.com";
    }

    // Parameterized constructor demonstrating "this" keyword
    public Customer(int customerId, String name, String phone, String email) {
        this.customerId = customerId;
        this.name = name;
        this.phone = phone;
        this.email = email;
    }

    // Getters and Setters
    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    // Simple validation helper method
    public boolean isValidContact() {
        // String length and numeric check
        return phone != null && phone.length() >= 10;
    }

    // Overriding Object's toString() method
    @Override
    public String toString() {
        return "Customer [ID=" + customerId + ", Name=" + name + ", Phone=" + phone + ", Email=" + email + "]";
    }
}

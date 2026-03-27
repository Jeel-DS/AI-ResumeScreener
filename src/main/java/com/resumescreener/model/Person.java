package com.resumescreener.model;

/**
 * Abstract base class for all human entities in the system.
 * Demonstrates: Abstraction, Encapsulation
 */
public abstract class Person {
    protected String firstName;
    protected String lastName;
    protected String email;
    protected String phone;

    public Person(String firstName, String lastName, String email, String phone) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
    }

    public Person() {}

    // Abstract method — must be implemented by subclasses (Abstraction)
    public abstract void displayProfile();

    // Concrete method available to all subclasses
    public String getFullName() {
        return firstName + " " + lastName;
    }

    public String getContactInfo() {
        return "Email: " + email + " | Phone: " + phone;
    }

    // Getters & Setters (Encapsulation)
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    @Override
    public String toString() {
        return getFullName() + " (" + email + ")";
    }
}

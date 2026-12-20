
package model;

import java.time.LocalDate;

public class Employee {

    // Employee attributes (Encapsulation)
    private int employeeId;
    private String firstName;
    private String lastName;
    private String gender;
    private String contactNumber;
    private String address;
    private String position;
    private LocalDate dateHired;
    private String status;

    // Default Constructor
    public Employee() {
    }

    // Parameterized Constructor
    public Employee(int employeeId, String firstName,
                    String lastName, String gender,
                    String contactNumber, String address,
                    String position, LocalDate dateHired,
                    String status) {

        this.employeeId = employeeId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.gender = gender;
        this.contactNumber = contactNumber;
        this.address = address;
        this.position = position;
        this.dateHired = dateHired;
        this.status = status;
    }

    // Getters and Setters

    public int getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(int employeeId) {
        this.employeeId = employeeId;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public LocalDate getDateHired() {
        return dateHired;
    }

    public void setDateHired(LocalDate dateHired) {
        this.dateHired = dateHired;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    // Get Full Name
    public String getFullName() {
        return firstName + " " + lastName;
    }

    // Display Employee Information
    @Override
    public String toString() {
        return "Employee ID: " + employeeId +
               "\nName: " + getFullName() +
               "\nGender: " + gender +
               "\nContact: " + contactNumber +
               "\nAddress: " + address +
               "\nPosition: " + position +
               "\nDate Hired: " + dateHired +
               "\nStatus: " + status;
    }
}


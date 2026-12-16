package com.parabank.models.response;

import com.parabank.models.request.Address;

public class CustomerDetailsResponse {
    private int id;
    private String firstName;
    private String lastName;
    private Address address;
    private String phoneNumber;
    private String ssn;

    public CustomerDetailsResponse() {
    }

    public CustomerDetailsResponse(int id, String firstName, String lastName, Address address, String phoneNumber, String ssn) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.address = address;
        this.phoneNumber = phoneNumber;
        this.ssn = ssn;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public Address getAddress() { return address; }
    public void setAddress(Address address) { this.address = address; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getSsn() { return ssn; }
    public void setSsn(String ssn) { this.ssn = ssn; }

    @Override
    public String toString() {
        // SSN is left out so it doesn't appear in test logs
        return "Customer{id=" + id + ", firstName='" + firstName + "', lastName='" + lastName + "'}";
    }
}

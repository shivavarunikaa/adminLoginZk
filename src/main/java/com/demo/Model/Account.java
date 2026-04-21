package com.demo.Model;

import java.time.LocalDateTime;

public class Account {

    private String accountHolderName;
    private String accountNumber;
    private double balance;
    private String createdAt;
    private String gender;
    private String phoneNumber;
    private String email;
    private String address;
    private String dob;
    private String status;
    // PENDING  = created, not yet verified
    // ACTIVE   = approved by admin
    // INACTIVE = declined by admin

    public Account(String accountHolderName, String accountNumber,
                   double balance, String gender, String phoneNumber,
                   String email, String address, String dob) {
        this.accountHolderName = accountHolderName;
        this.accountNumber     = accountNumber;
        this.balance           = balance;
        this.createdAt         = LocalDateTime.now().toString();
        this.gender            = gender;
        this.phoneNumber       = phoneNumber;
        this.email             = email;
        this.address           = address;
        this.dob               = dob;
        this.status            = "PENDING"; // default on creation
    }

    // ── Getters ──────────────────────────────────────────
    public String getAccountHolderName() { return accountHolderName; }
    public String getAccountNumber()     { return accountNumber; }
    public double getBalance()           { return balance; }
    public String getCreatedAt()         { return createdAt; }
    public String getGender()            { return gender; }
    public String getPhoneNumber()       { return phoneNumber; }
    public String getEmail()             { return email; }
    public String getAddress()           { return address; }
    public String getDob()               { return dob; }
    public String getStatus()            { return status; }

    // ── Status label for display ──────────────────────────
    // Returns human-readable label shown in the table
    public String getStatusLabel() {
        switch (status) {
            case "ACTIVE":   return "Active";
            case "INACTIVE": return "Inactive";
            default:         return "Pending";
        }
    }

    // ── Setter ────────────────────────────────────────────
    public void setStatus(String status) { this.status = status; }
}
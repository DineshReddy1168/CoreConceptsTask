package com.project.transaction;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Transaction {
    private LocalDateTime dateTime;
    private String type;
    private double amount;
    private String details;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public Transaction(String type, double amount, String details) {
        this.dateTime = LocalDateTime.now();
        this.type = type;
        this.amount = amount;
        this.details = details;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public String toFileString(String cardNumber) {
        return cardNumber + "," + dateTime.format(FORMATTER) + "," + type + "," + amount + "," + details;
    }

    public static Transaction fromFileString(String line) {
        String[] parts = line.split(",", 5);
        Transaction transaction = new Transaction(parts[2], Double.parseDouble(parts[3]), parts[4]);
        transaction.dateTime = LocalDateTime.parse(parts[1], FORMATTER);
        return transaction;
    }

    @Override
    public String toString() {
        return dateTime.format(FORMATTER) + " | " + type + " | " + amount + " | " + details;
    }
}

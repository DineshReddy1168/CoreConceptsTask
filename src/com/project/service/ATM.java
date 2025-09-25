package com.project.service;

import java.util.*;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import com.project.core.Account;
import com.project.exceptions.AccountLockedException;
import com.project.exceptions.InsufficientFundsException;
import com.project.exceptions.InvalidPinException;
import com.project.operations.ATMOperations;
import com.project.transaction.Transaction;
import com.project.util.Constants;

public class ATM implements ATMOperations {

    private Map<String, Account> accounts = new HashMap<>();
    private Map<String, Integer> loginAttemptsMap = new HashMap<>();
    private Account currentAccount;

    public ATM() {
        loadAccountsFromFile();
    }

    private void loadAccountsFromFile() {
        File file = new File(Constants.ACCOUNTS_FILE_PATH);
        if (!file.exists())
            return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                Account account = Account.fromFileString(line);
                accounts.put(account.getCardNumber(), account);
            }
        } catch (IOException e) {
            System.out.println("Error loading accounts.");
        }
    }

    private void saveAccountsToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(Constants.ACCOUNTS_FILE_PATH))) {
            for (Account account : accounts.values()) {
                writer.write(account.toFileString());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Failed to save account data.");
        }
    }

    private void logTransaction(String type, double amount, String details) {
        Transaction transaction = new Transaction(type, amount, details);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(Constants.TRANSACTIONS_FILE_PATH, true))) {
            writer.write(transaction.toFileString(currentAccount.getCardNumber()));
            writer.newLine();
        } catch (IOException e) {
            System.out.println("Failed to log transaction.");
        }
    }

    @Override
    public boolean login(String cardNumber, String pin) throws InvalidPinException, AccountLockedException {
        Account account = accounts.get(cardNumber);

        if (account == null)
            throw new InvalidPinException("Invalid Card/PIN. Try Again.");

        int attempts = loginAttemptsMap.getOrDefault(cardNumber, 0);

        if (!account.getUser().validatePin(pin)) {
            loginAttemptsMap.put(cardNumber, ++attempts);
            if (attempts >= 3)
                throw new AccountLockedException("Account locked due to multiple failed attempts.");
            throw new InvalidPinException("Invalid Card/PIN. Try Again.");
        }

        loginAttemptsMap.put(cardNumber, 0);
        currentAccount = account;
        return true;
    }

    @Override
    public void logout() {
        currentAccount = null;
    }

    @Override
    public double checkBalance() {
        return currentAccount.getBalance();
    }

    @Override
    public void deposit(double amount) {
        if (amount <= 0) {
            System.out.println("Invalid deposit amount.");
            return;
        }
        currentAccount.deposit(amount);
        saveAccountsToFile();
        logTransaction("DEPOSIT", amount, "Cash Deposit");
        System.out.println("Deposited " + amount + " successfully. New Balance: " + currentAccount.getBalance());
    }

    @Override
    public void withdraw(double amount) throws InsufficientFundsException {
        if (amount <= 0 || amount % 100 != 0 || amount > currentAccount.getBalance()) {
            throw new InsufficientFundsException("Transaction Failed: Insufficient Funds or Invalid Amount");
        }
        currentAccount.withdraw(amount);
        saveAccountsToFile();
        logTransaction("WITHDRAW", amount, "Cash Withdrawal");
        System.out.println("Please collect your cash. New Balance: " + currentAccount.getBalance());
    }

    @Override
    public void transfer(String toCardNumber, double amount) throws InsufficientFundsException {
        Account receiver = accounts.get(toCardNumber);
        if (receiver == null) {
            System.out.println("Target account does not exist.");
            return;
        }

        if (amount <= 0 || amount > currentAccount.getBalance()) {
            throw new InsufficientFundsException("Transaction Failed: Insufficient Funds or Invalid Amount");
        }

        currentAccount.withdraw(amount);
        receiver.deposit(amount);
        saveAccountsToFile();
        logTransaction("TRANSFER", amount, "To: " + toCardNumber);
        System.out.println("Transferred " + amount + " to Account " + toCardNumber +
                ". New Balance: " + currentAccount.getBalance());
    }

    @Override
    public void changePin(String oldPin, String newPin) {
        if (!currentAccount.getUser().validatePin(oldPin)) {
            System.out.println("Incorrect old PIN.");
            return;
        }

        if (newPin.length() != 4 || newPin.equals(oldPin)) {
            System.out.println("New PIN must be 4 digits and different from old PIN.");
            return;
        }

        currentAccount.getUser().updatePin(newPin);
        saveAccountsToFile();
        System.out.println("PIN updated successfully.");
    }

    @Override
    public void viewTransactionHistory(String fromDateStr, String toDateStr) {
        DateTimeFormatter fullFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDateTime from = null, to = null;

        try {
            if (fromDateStr != null && !fromDateStr.trim().isEmpty()) {
                from = LocalDateTime.parse(fromDateStr.trim() + " 00:00:00", fullFormatter);
            }
            if (toDateStr != null && !toDateStr.trim().isEmpty()) {
                to = LocalDateTime.parse(toDateStr.trim() + " 23:59:59", fullFormatter);
            }
        } catch (Exception e) {
            System.out.println("Invalid date format. Please use yyyy-MM-dd.");
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(Constants.TRANSACTIONS_FILE_PATH))) {
            String line;
            boolean found = false;
            while ((line = reader.readLine()) != null) {
                if (!line.startsWith(currentAccount.getCardNumber() + ",")) continue;

                Transaction transaction = Transaction.fromFileString(line);
                if ((from == null || !transaction.getDateTime().isBefore(from)) &&
                    (to == null || !transaction.getDateTime().isAfter(to))) {
                    System.out.println(transaction);
                    found = true;
                }
            }
            if (!found) {
                System.out.println("No transactions found in this range.");
            }
        } catch (IOException e) {
            System.out.println("Error reading transaction history.");
        }
    }

}

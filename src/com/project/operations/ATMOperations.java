package com.project.operations;

import com.project.exceptions.AccountLockedException;
import com.project.exceptions.InsufficientFundsException;
import com.project.exceptions.InvalidPinException;


public interface ATMOperations {

    boolean login(String cardNumber, String pin) throws InvalidPinException, AccountLockedException;
    void logout();
    double checkBalance();
    void deposit(double amount);
    void withdraw(double amount) throws InsufficientFundsException;
    void transfer(String toCardNumber, double amount) throws InsufficientFundsException;
    void changePin(String oldPin, String newPin);
    void viewTransactionHistory(String fromDateStr, String toDateStr);

}

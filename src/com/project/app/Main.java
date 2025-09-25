package com.project.app;

import java.util.Scanner;

import com.project.exceptions.AccountLockedException;
import com.project.exceptions.InsufficientFundsException;
import com.project.exceptions.InvalidPinException;
import com.project.factory.ATMFactory;
import com.project.operations.ATMOperations;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        ATMOperations atm = ATMFactory.createATM();

        try {
            System.out.println("Welcome to the ATM");
            boolean authenticated = false;

            while (!authenticated) {
                System.out.print("Enter Card Number: ");
                String card = scanner.nextLine();
                System.out.print("Enter PIN: ");
                String pin = scanner.nextLine();

                try {
                    authenticated = atm.login(card, pin);
                } catch (AccountLockedException e) {
                    System.out.println(e.getMessage());
                    return;
                } catch (InvalidPinException e) {
                    System.out.println(e.getMessage());
                }
            }

            while (true) {
                System.out.println("\n--- Main Menu ---");
                System.out.println("1. Check Balance");
                System.out.println("2. Deposit Money");
                System.out.println("3. Withdraw Money");
                System.out.println("4. Transfer Money");
                System.out.println("5. Change PIN");
                System.out.println("6. View Transaction History");
                System.out.println("7. Exit");
                System.out.print("Choose an option: ");

                String choice = scanner.nextLine();

                try {
                    switch (choice) {
                        case "1":
                            System.out.println("Your Balance: " + atm.checkBalance());
                            break;
                        case "2":
                            System.out.print("Enter amount to deposit: ");
                            double depositAmount = Double.parseDouble(scanner.nextLine());
                            atm.deposit(depositAmount);
                            break;
                        case "3":
                            System.out.print("Enter amount to withdraw: ");
                            double withdrawAmount = Double.parseDouble(scanner.nextLine());
                            atm.withdraw(withdrawAmount);
                            break;
                        case "4":
                            System.out.print("Enter recipient Card Number: ");
                            String toCard = scanner.nextLine();
                            System.out.print("Enter amount to transfer: ");
                            double transferAmt = Double.parseDouble(scanner.nextLine());
                            atm.transfer(toCard, transferAmt);
                            break;
                        case "5":
                            System.out.print("Enter Old PIN: ");
                            String oldPin = scanner.nextLine();
                            System.out.print("Enter New PIN: ");
                            String newPin = scanner.nextLine();
                            atm.changePin(oldPin, newPin);
                            break;
                        case "6":
                            System.out.print("Enter start date (yyyy-MM-dd): ");
                            String fromDateStr = scanner.nextLine();
                            System.out.print("Enter end date (yyyy-MM-dd): ");
                            String toDateStr = scanner.nextLine();
                            atm.viewTransactionHistory(fromDateStr, toDateStr);
                            break;

                        case "7":
                            System.out.println("Thank you for using the ATM");
                            atm.logout();
                            return;
                        default:
                            System.out.println("Invalid Option. Please Try Again.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Invalid number format.");
                } catch (InsufficientFundsException e) {
                    System.out.println(e.getMessage());
                }
            }
        } finally {
            scanner.close();
        }

    }
}

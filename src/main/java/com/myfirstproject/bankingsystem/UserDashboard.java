package com.myfirstproject.bankingsystem;

import com.myfirstproject.bankingsystem.Services.AccountAccess;
import com.myfirstproject.bankingsystem.model.Account;

import java.util.Scanner;
import java.sql.SQLException;

public class UserDashboard {

    public static void start(Account account) {
        Scanner scanner = new Scanner(System.in);
        AccountAccess accountService = new AccountAccess();

        while (true) {
            System.out.println("\n===== CYBER BANK =====");
            System.out.println("1. Check Balance");
            System.out.println("2. Deposit");
            System.out.println("3. Withdraw");
            System.out.println("4. Transfer");
            System.out.println("5. Transaction History");
            System.out.println("6. Account Details");
            System.out.println("7. Change Pin");
            System.out.println("0. Log out");
            System.out.print("Choose: ");

            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                System.out.println("Please enter a valid choice!");
                continue;
            }

            int choice;
            try {
                choice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a number.");
                continue;
            }

            switch (choice) {
                case 1 -> {
                    try {
                        double balance = accountService.getBalance(account);
                        System.out.printf("Your current balance: $%.2f%n", balance);
                    } catch (SQLException e) {
                        System.err.println("Error retrieving balance: " + e.getMessage());
                        System.out.println("Unable to retrieve balance at this time.");
                    }
                }
                case 2 ->
                    accountService.deposit(account);
                case 3 ->
                    accountService.withdraw(account);
                case 4 ->
                    accountService.transfer(account);
                case 5 -> {
                    System.out.println("\n===== TRANSACTION HISTORY =====");
                    System.out.println("1. View All");
                    System.out.println("2. Filter by Type");
                    System.out.println("3. Filter by Date");
                    System.out.print("Choose: ");

                    String optInput = scanner.nextLine().trim();
                    int option;
                    try {
                        option = Integer.parseInt(optInput);
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid option!");
                        break;
                    }

                    try {
                        if (option == 1) {
                            accountService.viewTransactions(account, 1, null, null);
                        } else if (option == 2) {
                            System.out.print("Enter type (DEPOSIT / WITHDRAWAL / TRANSFER IN / TRANSFER OUT): ");
                            String type = scanner.nextLine().trim().toUpperCase();
                            if (type.isEmpty()) {
                                System.out.println("Type cannot be empty!");
                            } else {
                                accountService.viewTransactions(account, 2, type, null);
                            }
                        } else if (option == 3) {
                            System.out.print("From date (YYYY-MM-DD): ");
                            String from = scanner.nextLine().trim();
                            System.out.print("To date (YYYY-MM-DD): ");
                            String to = scanner.nextLine().trim();

                            if (from.isEmpty() || to.isEmpty()) {
                                System.out.println("Dates cannot be empty!");
                            } else {
                                accountService.viewTransactions(account, 3, null, from + "," + to);
                            }
                        } else {
                            System.out.println("Invalid option!");
                        }
                    } catch (Exception e) {
                        System.err.println("Error viewing transactions: " + e.getMessage());
                        return;
                    }
                }
                case 6 -> {

                    System.out.println("\n===== ACCOUNT DETAILS =====");
                    System.out.println("Account Number: " + account.getAccountNumber());
                    System.out.println("Holder Name   : " + account.getAccountHolderName());
                    System.out.println("PIN           : ****");

                }
                
                case 7 -> accountService.changePin(account);

                case 0 -> {
                    System.out.println("Thank you for using Cyber Bank. Goodbye!");
                    return;
                }
                default ->
                    System.out.println("Invalid choice! Please select a valid option.");
            }
        }
    }
}

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.myfirstproject.bankingsystem.Services;

import com.myfirstproject.bankingsystem.model.Account;
import com.myfirstproject.bankingsystem.UserDashboard;
import java.util.Scanner;
import java.sql.SQLException;
import java.util.List;
import java.util.ArrayList;
import com.myfirstproject.bankingsystem.model.Transaction;

/**
 *
 * @author HP
 */
public class AccountAccess {

    private final AccountService accountService = new AccountService();
    private final Scanner scanner = new Scanner(System.in);

    public void createAccount() {
        System.out.println("\n===== CREATE ACCOUNT =====");

        System.out.print("Enter Account name: ");
        String accountHolderName = scanner.nextLine();

        System.out.print("Enter desired pin : ");
        int pin = Integer.parseInt(scanner.nextLine());

        double balance = 2000.00;

        Account account = new Account(accountHolderName, balance, pin);
        accountService.createAccount(account);

        System.out.println(" Account created sucessfully");
        System.out.println("Your Account Number is: " + account.getAccountNumber());
        System.out.println("Please keep it safe.");
    }

    public void login() {
        System.out.println("\n===== LOGIN YOUR ACCOUNT =====");

        System.out.print("Enter Account Number: ");
        String accountnumber = scanner.nextLine();

        System.out.print("Enter PIN: ");
        String pin = scanner.nextLine();

        Account loggedInAccount = accountService.login(accountnumber, pin);

        if (loggedInAccount != null) {
            System.out.print("Login SucessFul! ");
            System.out.println("Redirecting to dashboard!.......");
            System.out.println("Welcome " + loggedInAccount.getAccountHolderName());
            System.out.println("Account number : " + loggedInAccount.getAccountNumber());
            UserDashboard.start(loggedInAccount);
        } else {
            System.err.println("TRY AGAIN!");
        }
    }

    public double getBalance(Account loggedInAccount) throws SQLException {
        String accountNumber = loggedInAccount.getAccountNumber();
        return accountService.getBalanceByAccountNumber(accountNumber);
    }

    public void deposit(Account account) {
        System.out.println("\n===== DEPOSIT =====");
        System.out.println("Account Name: " + account.getAccountHolderName());
        System.out.println("Account Number: " + account.getAccountNumber());

        System.out.print("Enter amount to deposit: ");
        double amount = Double.parseDouble(scanner.nextLine());

        if (amount <= 0) {
            System.out.println("Invalid amount!");
            return;
        }

        System.out.println("You are about to deposit $" + amount);
        System.out.print("1. Confirm | 0. Cancel: ");
        int choice = Integer.parseInt(scanner.nextLine());

        if (choice == 1) {
            accountService.deposit(account.getAccountNumber(), amount);
            System.out.println("Deposit successful!");
        } else {
            System.out.println("Deposit cancelled.");
        }
    }

    public void withdraw(Account account) {
        System.out.println("\n===== WITHDRAW =====");

        System.out.println("Account Name: " + account.getAccountHolderName());
        System.out.println("Account Number: " + account.getAccountNumber());
        System.out.println(" Current Balance: $ " + account.getBalance());

        System.out.print("Enter amount to withdraw: ");
        double withdrawAmount = Double.parseDouble(scanner.nextLine());

        if (withdrawAmount <= 0) {
            System.err.println("Invalid amount!");

        } else if (withdrawAmount > account.getBalance()) {
            System.err.println("Insufficient balance! . Try depositing more money!");
            return;
        }

        System.out.println("You are about to withdraw $" + withdrawAmount + " From " + account.getAccountHolderName());
        System.out.print("1. Confirm | 0. Cancel: ");
        int choice = Integer.parseInt(scanner.nextLine());

        if (choice != 1) {
            System.err.println("Withdrawal cancel!");
            return;
        }

        boolean success = accountService.withdraw(account.getAccountNumber(), withdrawAmount);

        if (success) {
            System.out.println("Withdrawal sucessful!");
            account.setBalance(account.getBalance() - withdrawAmount);
        } else {
            System.err.println("Insuffienct balance , transaction failed!");
        }

    }

    public void transfer(Account loggedInAccount) {
        System.out.println("\n===== TRANSFER MONEY =====");

        System.out.print("Enter Recipient Account Number: ");
        String receiverAcc = scanner.nextLine();
        
        

        Account receiver = accountService.getAccountByNumber(receiverAcc);
       
        String receiverName = accountService.getAccountHolderName(receiverAcc);
        
      

        if (receiver == null) {
            System.out.println("Recipient account not found!");
            return;
        }
        
        System.out.println(receiver.getAccountHolderName());

        System.out.print("Enter amount to transfer: ");
        double amount = Double.parseDouble(scanner.nextLine());

        if (amount <= 0) {
            System.out.println("Invalid amount");
        }

        System.out.println("\n=====  CONFIRM TRANSFER  =====");

        System.out.println("You are about to transfer $" + amount + " to " + receiver.getAccountHolderName());
        System.out.print("1. Confirm | 0. Cancel: ");
        int choice = Integer.parseInt(scanner.nextLine());

        if (choice != 1) {
            System.out.println("Transfer cancelled!");
            return;
        }

        boolean success = accountService.transfer(
                loggedInAccount.getAccountNumber(),
                receiverAcc,
                receiverName,
                amount
        );

        if (success) {
            System.out.println("Transfer successful!");
        } else {
            System.out.println("Transfer failed!");
        }

    }
    
    public void viewTransactionHistory(Account account) {

    System.out.println("\n===== TRANSACTION HISTORY =====");

        List<Transaction> transactions =
            accountService.getTransactions(account.getAccountNumber());

    if (transactions.isEmpty()) {
        System.out.println("No transactions found.");
        return;
    }

    for (Transaction t : transactions) {
        System.out.println(
                t.getDate() + " | " +
                t.getType() + " | $" +
                t.getAmount() + " | " +
                t.getDescription()
        );
    }
}
    
    public void viewTransactions(Account account, int option, String value1, String value2) 
    
    {

    List<Transaction> transactions = new ArrayList<>();

    switch (option) {
        case 1 -> transactions = accountService.getTransactions(account.getAccountNumber());
        case 2 -> transactions = accountService.getByType(account.getAccountNumber(), value1);
        case 3 -> transactions = accountService.getByDateRange(
                account.getAccountNumber(), value1, value2);
    }

    if (transactions.isEmpty()) {
        System.out.println("No transactions found.");
        return;
    }

    System.out.println("\n===== TRANSACTION HISTORY =====");
    for (Transaction t : transactions) {
        System.out.println(
            t.getDate() + " | " +
            t.getType() + " | $" +
            t.getAmount() + " | " +
            t.getDescription()
        );
    }
}

    public void changePin(Account account){
        System.out.println("======== Change pin ======= ");
        
        System.out.print("Enter current pin: ");
        String oldPin = scanner.nextLine();
        
        System.out.print("Enter new pin: ");
        String newPin = scanner.nextLine();
        
        System.out.print("Confirm new pin:");
        String confirmPin = scanner.nextLine();
        
        if (!newPin.equals(confirmPin)) {
            System.out.println("Pin mismatched!");
            return;
        }
        
        if (newPin.length()!= 4) {
            System.out.println("Pin must be 4 digits!");
        }
        
        boolean success = accountService.changePin(account.getAccountNumber(), oldPin, newPin);
        
        if (success) {
            System.out.println(" change Pin sucessful");
        } else {
            System.out.println("failed changing pin!");
        }
    }
}

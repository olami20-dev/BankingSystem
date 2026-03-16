package com.myfirstproject.bankingsystem;

import com.myfirstproject.bankingsystem.Services.AccountAccess;
import java.util.Scanner;

public class BankingSystem {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        AccountAccess accountAccess = new AccountAccess();

        while (true) {
            System.out.println("\n===== BANKING SYSTEM =====");
            System.out.println("1. Create Account");
            System.out.println("2. Login");
            System.out.println("0. Exit");
            System.out.print("Choose: ");

            int choice = Integer.parseInt(scanner.nextLine());

            switch (choice) {
                case 1 -> accountAccess.createAccount();
                case 2 -> accountAccess.login();   
                case 0 -> {
                    System.out.println("Goodbye!");
                    return;
                }
                default -> System.out.println("Invalid choice!");
            }
        }
    }
}

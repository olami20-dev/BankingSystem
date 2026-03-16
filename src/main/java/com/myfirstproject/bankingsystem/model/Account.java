/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.myfirstproject.bankingsystem.model;

/**
 *
 * @author HP
 */
public class Account {
    private String accountNumber;
    private String accountHolderName;
    private double balance;
    private int pin;
    
    public Account(){}
    
    public Account(String accountHolderName, double balance , int pin){
        this.accountNumber = generateAccountNumber();
        this.accountHolderName = accountHolderName; 
        this.balance = 2000.00;
        this.pin = pin;
    }
    
    private String generateAccountNumber() {
        return "CY" + System.currentTimeMillis();
    }
    
    public String getAccountNumber(){return  accountNumber;}
    public void  setAccountNumber(String accountNumber) {this.accountNumber = accountNumber ; }
    
    public String getAccountHolderName(){return  accountHolderName;}
    public void setAccountHolderName(String accountHolderName) {this.accountHolderName = accountHolderName;}
    
    public double getBalance(){return balance;}
    public void setBalance(double balance){this.balance = balance;}
    
    public int getPin(){return pin;}
    public void setPin(int pin){this.pin = pin;}
}

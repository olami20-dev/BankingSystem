/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.myfirstproject.bankingsystem.model;

import jdk.jfr.Description;

/**
 *
 * @author HP
 */
public class Transaction {
    private String transactionId;
    private String accountNumber;
    private String type;
    private double amount;
    private String description;
    private String date;
    
    public Transaction(){}
    
    
    public Transaction(String transactionId,String accountNumber , String type ,double amount , String description, String date){
        this.transactionId = transactionId;
        this.accountNumber = accountNumber;
        this.type = type;
        this.amount = amount;
        this.description = description;
        this.date = date;
    }
    
    public String getTransactionId(){return transactionId;}
    public void setTransactionId(String transactionId){this.transactionId = transactionId;}
    
    public String getAccountNumber(){return accountNumber;}
    public void setAccountNumber(String accountNumber){this.accountNumber = accountNumber;}
    
    public String getType(){return type;}
    public void setType(String type) {this.type = type;}
    
    public double getAmount(){return amount;}
    public void setAmount(double amount){this.amount = amount;}
    
    public String getDescription(){return description;}
    public void setDescription(String description){this.description = description;}
    
    public String getDate(){return date;}
    public void setDate(String date){this.date = date;}
}

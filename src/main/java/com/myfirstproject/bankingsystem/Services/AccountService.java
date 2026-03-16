/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.myfirstproject.bankingsystem.Services;

/**
 *
 * @author HP
 */
import com.myfirstproject.bankingsystem.model.Account;
import com.myfirstproject.bankingsystem.Util.DBConnection;
import com.myfirstproject.bankingsystem.model.Transaction;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import org.mindrot.jbcrypt.BCrypt;

public class AccountService {

    private Connection conn;

    public AccountService() {
        conn = DBConnection.getConnection();
    }

    public void createAccount(Account account) {
        String sql = "INSERT INTO accounts(account_number, holder_name, balance, pin_hash) VALUES (?, ?, ?, ?)";

        String hashedPin = BCrypt.hashpw(
                String.valueOf(account.getPin()),
                BCrypt.gensalt()
        );

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, account.getAccountNumber());
            ps.setString(2, account.getAccountHolderName());
            ps.setDouble(3, account.getBalance());
            ps.setString(4, hashedPin);
            ps.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Error while creating account" + e.getMessage());
        }

    }

    public Account login(String accountNumber, String enteredPin) {
        String sql = "SELECT * FROM accounts WHERE account_number = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                String storedHash = rs.getString("pin_hash");

                if (BCrypt.checkpw(enteredPin, storedHash)) {
                    Account acc = new Account();
                    acc.setAccountNumber(rs.getString("account_Number"));
                    acc.setAccountHolderName(rs.getString("holder_name"));
                    acc.setBalance(rs.getDouble("balance"));
                    return acc;

                } else {
                    System.out.println("Invalid PIN");
                    return null;
                }

            } else {
                System.out.println("Account not found!");
                return null;
            }
        } catch (SQLException e) {
            System.err.println("Error while logging in!" + e.getMessage());
            return null;
        }
    }

    public double getBalanceByAccountNumber(String accountNumber) throws SQLException {
        String sql = "SELECT balance FROM accounts WHERE account_number = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountNumber);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("balance");
                } else {
                    throw new SQLException("Account not found: " + accountNumber);
                }
            }
        }

    }

    public void deposit(String accountNumber, double amount) {

        String getBalanceSql = "SELECT balance FROM accounts WHERE account_number = ?";
        String updateSql = "UPDATE accounts SET balance = ? WHERE account_number = ?";

        try (
                PreparedStatement ps1 = conn.prepareStatement(getBalanceSql); PreparedStatement ps2 = conn.prepareStatement(updateSql)) {

            ps1.setString(1, accountNumber);
            ResultSet rs = ps1.executeQuery();

            if (rs.next()) {
                double currentBalance = rs.getDouble("balance");
                double newBalance = currentBalance + amount;

                ps2.setDouble(1, newBalance);
                ps2.setString(2, accountNumber);
                ps2.executeUpdate();

                saveTransaction(accountNumber, "Deposit", amount, "Deposited to:" + accountNumber);
            }
        } catch (Exception e) {
            System.err.println("Deposit failed: " + e.getMessage());
        }
    }

    public boolean withdraw(String accountNumber, double amount) {
        String sql = "UPDATE accounts "
                + "SET balance = balance - ? "
                + "WHERE account_number = ? AND balance >= ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, amount);
            ps.setString(2, accountNumber);
            ps.setDouble(3, amount);

            int rowsUpdated = ps.executeUpdate();
            if (rowsUpdated > 0) {
                saveTransaction(accountNumber, "Withdrawal", amount, "Cash withdrawal of " + amount);
                return true;
            } else {
                return false;
            }

        } catch (SQLException e) {
            System.err.println("Error while withdrawing " + e.getMessage());
            return false;
        }
    }

    public boolean transfer(String senderAcc, String receiverAcc, String receiverName, double amount) {
        String checkSender = "SELECT balance FROM accounts WHERE account_number = ?";
        String checkReceiver = "SELECT holder_name FROM accounts WHERE account_number = ?";
        String debitSender = "UPDATE accounts SET balance = balance - ? WHERE account_number = ?";
        String creditReceiver = "UPDATE accounts SET balance = balance + ? WHERE account_number = ?";
        String getSenderName = "SELECT holder_name FROM accounts WHERE account_number = ?";

        try {
            conn.setAutoCommit(false);

            PreparedStatement psSender = conn.prepareStatement(checkSender);
            psSender.setString(1, senderAcc);
            ResultSet rsSender = psSender.executeQuery();

            if (!rsSender.next()) {
                conn.rollback();
                System.out.println("Sender Account not found!");
                return false;
            }

            double senderBalance = rsSender.getDouble("balance");

            if (senderBalance < amount) {
                conn.rollback();
                System.out.println("Insufficient balance!!");
                return false;
            }

            PreparedStatement psReciever = conn.prepareStatement(checkReceiver);
            psReciever.setString(1, receiverAcc);
            ResultSet rsReciever = psReciever.executeQuery();

            if (!rsReciever.next()) {
                conn.rollback();
                System.out.println("Recipeint account not found!");
                return false;
            }

            PreparedStatement psDebit = conn.prepareStatement(debitSender);
            psDebit.setDouble(1, amount);
            psDebit.setString(2, senderAcc);
            psDebit.executeUpdate();

            PreparedStatement psCredit = conn.prepareStatement(creditReceiver);
            psCredit.setDouble(1, amount);
            psCredit.setString(2, receiverAcc);
            psCredit.executeUpdate();

            PreparedStatement psSenderName = conn.prepareStatement(getSenderName);
            psSenderName.setString(1, senderAcc);
            ResultSet rsSenderName = psSenderName.executeQuery();

            String senderName = " ";
            if (rsSenderName.next()) {
                senderName = rsSenderName.getString("holder_name");
            }

            saveTransaction(senderAcc, "Transfer Out", amount, "Transfered to " + receiverName);
            saveTransaction(receiverAcc, "Transfer In", amount, "Transfer From " + senderName);

            conn.commit();
            return true;

        } catch (SQLException e) {

            try {
                conn.rollback();
            } catch (SQLException ex) {
            }
            {
                System.err.println("Transfer failed!" + e.getMessage());
                return false;
            }
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (Exception e) {
            }
        }
    }

    public Account getAccountByNumber(String accountNumber) {

        String sql = "SELECT account_number, holder_name, balance FROM accounts WHERE account_number = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, accountNumber);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Account account = new Account();
                account.setAccountNumber(rs.getString("account_number"));
                account.setAccountHolderName(rs.getString("holder_name"));
                account.setBalance(rs.getDouble("balance"));
                return account;
            }

        } catch (SQLException e) {
            System.err.println("Error fetching account: " + e.getMessage());
        }

        return null;
    }

    public void saveTransaction(String accountNumber, String type, double amount, String description) {
        String sql = "INSERT INTO transactions (account_number, type, amount, description) VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            ps.setString(2, type);
            ps.setDouble(3, amount);
            ps.setString(4, description);
            ps.executeUpdate();
        } catch (Exception e) {
            System.err.println("Error while saving transaction " + e.getMessage());
        }
    }

    public List<Transaction> getTransactions(String accountNumber) {
        List<Transaction> list = new ArrayList<>();

        String sql = "SELECT * FROM transactions WHERE account_number = ? ORDER BY transaction_date DESC";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Transaction t = new Transaction(
                        rs.getString("transaction_id"),
                        rs.getString("account_number"),
                        rs.getString("type"),
                        rs.getDouble("amount"),
                        rs.getString("description"),
                        rs.getString("transaction_date")
                );
                list.add(t);
            }

        } catch (SQLException e) {
            System.err.println("Transaction fetch error: " + e.getMessage());
        }

        return list;
    }

    public String getAccountHolderName(String accountNumber) {
        String query = "SELECT holder_name FROM accounts WHERE account_number = ?";
        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("holder_name");
                } else {
                    return null;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching account holder name: " + e.getMessage());
            return null;
        }
    }

    public List<Transaction> getByType(String accountNumber, String type) {

        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT * FROM transactions WHERE account_number = ? AND type = ? ORDER BY transaction_date DESC";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            ps.setString(2, type);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Transaction t = new Transaction();
                t.setType(rs.getString("type"));
                t.setAmount(rs.getDouble("amount"));
                t.setDescription(rs.getString("description"));
                t.setDate(rs.getString("transaction_date"));
                list.add(t);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Transaction> getByDateRange(String accountNumber, String from, String to) {

        List<Transaction> list = new ArrayList<>();
        String sql = """
        SELECT * FROM transactions
        WHERE account_number = ?
        AND transaction_date BETWEEN ? AND ?
        ORDER BY transaction_date DESC
    """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            ps.setString(2, from);
            ps.setString(3, to);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Transaction t = new Transaction();
                t.setType(rs.getString("type"));
                t.setAmount(rs.getDouble("amount"));
                t.setDescription(rs.getString("description"));
                t.setDate(rs.getString("transaction_date"));
                list.add(t);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean changePin(String accountNumber, String oldPin, String newPin) {
        String getPinSql = " SELECT pin_hash FROM accounts WHERE account_number = ?";
        String updatePinSql = "UPDATE accounts SET pin_hash = ? WHERE account_number = ?";

        try (PreparedStatement ps = conn.prepareStatement(getPinSql)) {
            ps.setString(1, accountNumber);
            ResultSet rs = ps.executeQuery();

            if (!rs.next()) {
                System.err.println("Account not found!");
            }

            String storedHashedpin = rs.getString("pin_hash");

            if (!BCrypt.checkpw(oldPin, storedHashedpin)) {
                System.out.println("Incorrect pin!");
                return false;
            }

            String newHashedPin = BCrypt.hashpw(newPin, BCrypt.gensalt());

            try (PreparedStatement uPs = conn.prepareStatement(updatePinSql)) {
                uPs.setString(1, newHashedPin);
                uPs.setString(2, accountNumber);
                uPs.executeUpdate();
            }

            return true;
        } catch (Exception e) {
            System.err.println("Error while changing  pin" + e.getMessage());
            return false;
        }
    }

}


package com.pack1;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Savepoint;
import java.util.Scanner;

public class JdbcTransaction {

    static Scanner sc = new Scanner(System.in);

    static String driver = "oracle.jdbc.OracleDriver";
    static String DBurl = "jdbc:oracle:thin:@localhost:1521:FREE";
    static String uName = "kotti";
    static String pwd = "YOUR_PASSWORD";

    static Connection getCon() throws Exception {

        Class.forName(driver);

        return DriverManager.getConnection(DBurl, uName, pwd);
    }

    static Double getBalance(Connection con, int accNo) throws Exception {

        String query = "SELECT balance FROM bank_account WHERE acc_no = ?";

        PreparedStatement ps = con.prepareStatement(query);

        ps.setInt(1, accNo);

        ResultSet rs = ps.executeQuery();

        Double balance = null;

        if (rs.next()) {
            balance = rs.getDouble("balance");
        }

        rs.close();
        ps.close();

        return balance;
    }

    static void displayAccounts() {

        try {

            Connection con = getCon();

            String query = "SELECT * FROM bank_account ORDER BY acc_no";

            PreparedStatement ps = con.prepareStatement(query);

            ResultSet rs = ps.executeQuery();

            System.out.println("\n----- BANK ACCOUNT DETAILS -----");

            while (rs.next()) {

                System.out.println(
                    rs.getInt("acc_no") + "  " +
                    rs.getString("acc_holder_name") + "  " +
                    rs.getDouble("balance")
                );
            }

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {

            System.out.println(e.getMessage());
        }
    }

    static void transferMoney(int from, int to, double amount) {

        Connection con = null;
        Savepoint sp = null;

        try {

            con = getCon();

            con.setAutoCommit(false);

            Double senderBalance = getBalance(con, from);

            if (senderBalance == null) {

                System.out.println("Sender Account Not Found");

                con.rollback();
                return;
            }

            Double receiverBalance = getBalance(con, to);

            if (receiverBalance == null) {

                System.out.println("Receiver Account Not Found");

                con.rollback();
                return;
            }

            if (amount > senderBalance) {

                System.out.println("Insufficient Balance");

                con.rollback();
                return;
            }

            String debit = "UPDATE bank_account SET balance = balance - ? WHERE acc_no = ?";

            PreparedStatement ps1 = con.prepareStatement(debit);

            ps1.setDouble(1, amount);
            ps1.setInt(2, from);

            ps1.executeUpdate();

            ps1.close();

            System.out.println("\nAmount Debited Successfully");

            System.out.println("Balance After Deduction: " + (senderBalance - amount));

            sp = con.setSavepoint();

            String credit = "UPDATE bank_account SET balance = balance + ? WHERE acc_no = ?";

            PreparedStatement ps2 = con.prepareStatement(credit);

            ps2.setDouble(1, amount);
            ps2.setInt(2, to);

            int b = ps2.executeUpdate();

            ps2.close();

            if (b == 0) {

                throw new Exception("Credit Failed");
            }

            boolean simulateFailure = false;

            if (simulateFailure) {

                throw new Exception("Intentional Credit Failure");
            }

            con.commit();

            System.out.println("Amount Credited Successfully");
            System.out.println("Transaction Completed Successfully");

            System.out.println("Current Sender Balance: " + getBalance(con, from));

        } catch (Exception e) {

            try {

                if (con != null) {

                    if (sp != null) {

                        con.rollback(sp);

                        System.out.println("Rolled Back to Savepoint");
                    }

                    con.rollback();

                    System.out.println("Transaction Rolled Back");
                }

            } catch (Exception ex) {

                System.out.println(ex.getMessage());
            }

            System.out.println("Error: " + e.getMessage());

        } finally {

            try {

                if (con != null) {

                    con.setAutoCommit(true);
                    con.close();
                }

            } catch (Exception e) {

                System.out.println(e.getMessage());
            }
        }
    }

    public static void main(String[] args) {

        displayAccounts();

        System.out.println("\n----- MONEY TRANSFER -----");

        System.out.print("Enter Sender Account Number: ");
        int from = sc.nextInt();

        System.out.print("Enter Receiver Account Number: ");
        int to = sc.nextInt();

        System.out.print("Enter Transfer Amount: ");
        double amount = sc.nextDouble();

        if (from == to || amount <= 0) {

            System.out.println("Invalid Transfer Details");

            return;
        }

        transferMoney(from, to, amount);

        displayAccounts();
    }
}

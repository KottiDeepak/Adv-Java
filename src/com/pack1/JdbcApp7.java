
package com.pack1;

import java.sql.*;
import java.util.Scanner;

public class JdbcApp7 { //BankAccountNavigation 

    static Scanner sc = new Scanner(System.in);

    static String driver = "oracle.jdbc.OracleDriver";
    static String DBurl = "jdbc:oracle:thin:@localhost:1521:FREE";
    static String DBname = "kotti";
    static String DBpwd = "YOUR_PASSWORD";

    static Connection con;
    static Statement stmt;
    static ResultSet rs;

    static void getConnection() {
        try {
            Class.forName(driver);
            con = DriverManager.getConnection(DBurl, DBname, DBpwd);
            stmt = con.createStatement(
                ResultSet.TYPE_SCROLL_INSENSITIVE,
                ResultSet.CONCUR_READ_ONLY
            );

            rs = stmt.executeQuery("SELECT * FROM BANK_ACCOUNTS ORDER BY ACCOUNT_NO");

            System.out.println("Connection Created Successfully!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static void display() throws SQLException {
        System.out.println(
            rs.getInt("ACCOUNT_NO") + " | " +
            rs.getString("CUSTOMER_NAME") + " | " +
            rs.getString("ACCOUNT_TYPE") + " | " +
            rs.getDouble("BALANCE_")
        );
    }

    static void displayAll() throws SQLException {
        System.out.println("\n--- All Bank Accounts ---");

        rs.beforeFirst();

        while (rs.next()) {
            display();
        }
    }

    static void displayReverse() throws SQLException {
        System.out.println("\n--- Records in Reverse Order ---");

        rs.afterLast();

        while (rs.previous()) {
            display();
        }
    }

    static void navigateRecords() throws SQLException {

        System.out.println("\n--- First Record ---");
        if (rs.first()) {
            display();
        }

        System.out.println("\n--- Last Record ---");
        if (rs.last()) {
            display();
        }

        System.out.println("\n--- Fourth Record ---");
        if (rs.absolute(4)) {
            display();
        }

        System.out.println("\n--- Second Record From End ---");
        if (rs.absolute(-2)) {
            display();
        }

        System.out.println("\n--- Move Forward By 2 Records ---");
        rs.beforeFirst();
        if (rs.absolute(1) && rs.relative(2)) {
            display();
        }

        System.out.println("\n--- Move Backward By 1 Record ---");
        if (rs.relative(-1)) {
            display();
        }
    }

    static void cursorStatus() throws SQLException {

        System.out.println("\n--- Cursor Status ---");

        rs.first();
        System.out.println("Is First: " + rs.isFirst());
        System.out.println("Is Last: " + rs.isLast());
        System.out.println("Is Before First: " + rs.isBeforeFirst());
        System.out.println("Is After Last: " + rs.isAfterLast());

        rs.beforeFirst();
        System.out.println("\nAfter beforeFirst():");
        System.out.println("Is Before First: " + rs.isBeforeFirst());
        System.out.println("Current Row: " + rs.getRow());

        rs.afterLast();
        System.out.println("\nAfter afterLast():");
        System.out.println("Is After Last: " + rs.isAfterLast());
        System.out.println("Current Row: " + rs.getRow());
    }

    static void additionalChallenge() throws SQLException {

        System.out.println("\n--- Additional Challenge ---");

        double highest = Double.NEGATIVE_INFINITY;
        double lowest = Double.POSITIVE_INFINITY;

        int highestRow = 0;
        int lowestRow = 0;

        rs.beforeFirst();

        while (rs.next()) {
            double balance = rs.getDouble("BALANCE_");

            if (balance > highest) {
                highest = balance;
                highestRow = rs.getRow();
            }

            if (balance < lowest) {
                lowest = balance;
                lowestRow = rs.getRow();
            }
        }

        System.out.println("\nAccount With Highest Balance:");
        if (rs.absolute(highestRow)) {
            display();
        }

        System.out.println("\nAccount With Lowest Balance:");
        if (rs.absolute(lowestRow)) {
            display();
        }

        System.out.println("\nAccount At Middle Position:");

        int count = rs.last() ? rs.getRow() : 0;

        if (count > 0) {
            int middle = (count + 1) / 2;
            if (rs.absolute(middle)) {
                display();
            }
        }
    }

    static void closeConnection() {
        try {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (con != null) con.close();

            System.out.println("\nConnection Closed Successfully!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {

        getConnection();

        if (con != null && rs != null) {
            try {
                displayAll();
                displayReverse();
                navigateRecords();
                cursorStatus();
                additionalChallenge();
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                closeConnection();
            }
        }
    }
}

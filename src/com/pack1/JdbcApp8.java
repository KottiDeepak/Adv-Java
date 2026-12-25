
package com.pack1;

import java.sql.*;

public class JdbcApp8 { //ProductInventoryNavigation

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

            rs = stmt.executeQuery(
                "SELECT * FROM PRODUCTS ORDER BY PRODUCT_ID"
            );

            System.out.println("Connection Created Successfully!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static void display() throws SQLException {
        System.out.println(
            rs.getInt("PRODUCT_ID") + " | " +
            rs.getString("PRODUCT_NAME") + " | " +
            rs.getString("CATEGORY") + " | " +
            rs.getDouble("PRICE") + " | " +
            rs.getInt("QUANTITY")
        );
    }

    static void displayAll() throws SQLException {
        System.out.println("\n--- All Product Records ---");

        rs.beforeFirst();

        while (rs.next()) {
            display();
        }
    }

    static void displayReverse() throws SQLException {
        System.out.println("\n--- Reverse Order ---");

        rs.afterLast();

        while (rs.previous()) {
            display();
        }
    }

    static void navigateRecords() throws SQLException {

        System.out.println("\n--- First Product ---");
        if (rs.first()) {
            display();
        }

        System.out.println("\n--- Last Product ---");
        if (rs.last()) {
            display();
        }

        System.out.println("\n--- Fourth Product ---");
        if (rs.absolute(4)) {
            display();
        }

        System.out.println("\n--- Second Product From End ---");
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

            double price = rs.getDouble("PRICE");

            if (price > highest) {
                highest = price;
                highestRow = rs.getRow();
            }

            if (price < lowest) {
                lowest = price;
                lowestRow = rs.getRow();
            }
        }

        System.out.println("\nMost Expensive Product:");
        if (highestRow > 0 && rs.absolute(highestRow)) {
            display();
        }

        System.out.println("\nLeast Expensive Product:");
        if (lowestRow > 0 && rs.absolute(lowestRow)) {
            display();
        }

        System.out.println("\nMiddle Position Product:");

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

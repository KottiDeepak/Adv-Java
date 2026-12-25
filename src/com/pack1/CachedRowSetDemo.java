
package com.pack1;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.sql.rowset.CachedRowSet;
import javax.sql.rowset.RowSetProvider;

public class CachedRowSetDemo {

    static String driver = "oracle.jdbc.OracleDriver";
    static String DBurl = "jdbc:oracle:thin:@localhost:1521:FREE";
    static String DBname = "kotti";
    static String DBpwd = "YOUR_PASSWORD";

    // SQL Query
    static String SQLQUERY = "SELECT * FROM EMPLOYEE";

    static Connection con = null;
    static Statement st = null;
    static ResultSet rs = null;
    static CachedRowSet crs = null;

    // Method to establish database connection
    static void getConnection() {

        try {

            Class.forName(driver);

            con = DriverManager.getConnection(DBurl, DBname, DBpwd);

            System.out.println("Connection Created Successfully");

        } catch (Exception e) {

            e.printStackTrace();

        }
    }

    // Method to retrieve records and store them in CachedRowSet
    static void retrieveEmployees() {

        try {

            crs = RowSetProvider.newFactory().createCachedRowSet();

            st = con.createStatement();

            rs = st.executeQuery(SQLQUERY);

            crs.populate(rs);

            System.out.println("Employee Records Stored in CachedRowSet");

        } catch (Exception e) {

            e.printStackTrace();

        }
    }

    // Method to close original database resources
    static void closeConnection() {

        try {

            if (rs != null) {
                rs.close();
            }

            if (st != null) {
                st.close();
            }

            if (con != null) {
                con.close();
            }

            System.out.println("Database Connection Closed Successfully");

        } catch (SQLException e) {

            e.printStackTrace();

        }
    }

    // Method to display records from CachedRowSet
    static void displayEmployees() {

        try {

            System.out.println("\nEmployee Details");

            while (crs.next()) {

                System.out.println("Employee ID: " +
                        crs.getInt("eid"));

                System.out.println("Employee Name: " +
                        crs.getString("efname"));

                System.out.println("Salary: " +
                        crs.getDouble("esal"));

                System.out.println("----------------------");
            }

        } catch (SQLException e) {

            e.printStackTrace();

        }
    }

    // Method to close CachedRowSet
    static void closeCachedRowSet() {

        try {

            if (crs != null) {

                crs.close();

                System.out.println("CachedRowSet Closed Successfully");
            }

        } catch (SQLException e) {

            e.printStackTrace();

        }
    }

    public static void main(String[] args) {

        getConnection();

        if (con != null) {

            retrieveEmployees();

            closeConnection();

            if (crs != null) {

                displayEmployees();

                closeCachedRowSet();
            }
        }

    }
}

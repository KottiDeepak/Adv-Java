
package com.pack1;

import java.sql.SQLException;
import javax.sql.rowset.JdbcRowSet;
import javax.sql.rowset.RowSetProvider;

public class JdbcRowSetDemo {

    static String driver = "oracle.jdbc.OracleDriver";
    static String DBurl = "jdbc:oracle:thin:@localhost:1521:FREE";
    static String DBname = "kotti";
    static String DBpwd = "YOUR_PASSWORD";

    static String SQLQUERY = "SELECT * FROM EMPLOYEE";

    static JdbcRowSet jrs = null;

    static void getConnection() {

        try {

            Class.forName(driver);

            jrs = RowSetProvider.newFactory().createJdbcRowSet();

            jrs.setUrl(DBurl);
            jrs.setUsername(DBname);
            jrs.setPassword(DBpwd);

            System.out.println("Connection Created Successfully");

        } catch (Exception e) {

            e.printStackTrace();

        }
    }

    static void displayEmployees() {

        try {

            jrs.setCommand(SQLQUERY);

            jrs.execute();

            System.out.println("\nEmployee Details");

            while (jrs.next()) {

                System.out.println("Employee ID: " +
                        jrs.getInt("EID"));

                System.out.println("Employee Name: " +
                        jrs.getString("efname"));

                System.out.println("Salary: " +
                        jrs.getDouble("esal"));

                System.out.println("----------------------");
            }

        } catch (SQLException e) {

            e.printStackTrace();

        }
    }

    static void closeConnection() {

        try {

            if (jrs != null) {

                jrs.close();

                System.out.println("JdbcRowSet Closed Successfully");
            }

        } catch (SQLException e) {

            e.printStackTrace();

        }
    }

    public static void main(String[] args) {

        getConnection();

        if (jrs != null) {

            displayEmployees();

            closeConnection();
        }

    }
}

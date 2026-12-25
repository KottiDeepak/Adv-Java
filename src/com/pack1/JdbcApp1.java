
package com.pack1;

import java.sql.Connection;
import java.sql.DriverManager;

public class JdbcApp1 {

    String driver = "oracle.jdbc.OracleDriver";
    String DBurl = "jdbc:oracle:thin:@//localhost:1521/FREEPDB1";
    String uName = "system";
    String pwd = "YOUR_PASSWORD";

    void connect() {

        System.out.println("Connecting to the Database");

        try {
            Class.forName(driver);

            Connection con = DriverManager.getConnection(DBurl, uName, pwd);

            System.out.println("Connection Created!!!");

            con.close();
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String args[]) {

        JdbcApp1 obj = new JdbcApp1();
        obj.connect();
    }
}

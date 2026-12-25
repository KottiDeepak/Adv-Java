
package com.pack1;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Scanner;

public class JdbcApp5 {

    static Scanner sc = new Scanner(System.in);

    static String driver = "oracle.jdbc.OracleDriver";
    static String DBurl = "jdbc:oracle:thin:@localhost:1521:FREE";
    static String uname = "kotti";
    static String pwd = "YOUR_PASSWORD";

    static Connection getCon() {
        Connection con = null;

        try {
            Class.forName(driver);
            con = DriverManager.getConnection(DBurl, uname, pwd);
        } catch (Exception e) {
            e.printStackTrace();
        }

        return con;
    }

    void connect() {
        try {
            Connection con = getCon();

            Statement stm = con.createStatement();

            ResultSet rs = stm.executeQuery("SELECT * FROM LIBRARY");

            while (rs.next()) {
                System.out.println(
                    rs.getString(1) + " " +
                    rs.getString(2) + " " +
                    rs.getString(3) + " " +
                    rs.getString(4) + " " +
                    rs.getString(5)
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void meth2() {
        try {
            System.out.println("Enter Book ID:");
            String id = sc.nextLine();

            System.out.println("Enter Book Name:");
            String name = sc.nextLine();

            System.out.println("Enter Author Name:");
            String author = sc.nextLine();

            System.out.println("Enter Genre:");
            String genre = sc.nextLine();

            System.out.println("Enter Book Cost:");
            String cost = sc.nextLine();

            Connection con = getCon();

            Statement stm = con.createStatement();

            String query = "INSERT INTO LIBRARY VALUES('" +
                    id + "','" + name + "','" + author + "','" +
                    genre + "','" + cost + "')";

            int count = stm.executeUpdate(query);

            if (count > 0) {
                System.out.println("Book inserted successfully");
            } else {
                System.out.println("Book not inserted");
            }


        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void meth3() {
        try {
            System.out.println("Enter Book ID:");
            String id = sc.nextLine();

            Connection con = getCon();

            Statement stm = con.createStatement();

            String query = "SELECT * FROM LIBRARY WHERE BOOKID='" + id + "'";

            ResultSet rs = stm.executeQuery(query);

            if (rs.next()) {
                System.out.println(
                    rs.getString(1) + " " +
                    rs.getString(2) + " " +
                    rs.getString(3) + " " +
                    rs.getString(4) + " " +
                    rs.getString(5)
                );
            } else {
                System.out.println("Book record not found");
            }


        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void meth4() {
        try {
            System.out.println("Enter Book ID to delete:");
            String id = sc.nextLine();

            Connection con = getCon();

            Statement stm = con.createStatement();

            String query = "DELETE FROM LIBRARY WHERE BOOKID='" + id + "'";

            int count = stm.executeUpdate(query);

            if (count > 0) {
                System.out.println("Book deleted successfully");
            } else {
                System.out.println("Book record not found");
            }
 
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {

        JdbcApp5 obj = new JdbcApp5();

        System.out.println("1. Display all books");
        System.out.println("2. Insert book details");
        System.out.println("3. Retrieve specific book");
        System.out.println("4. Delete book");

        System.out.println("Enter your choice:");
        int choice = sc.nextInt();
        sc.nextLine();

        switch (choice) {
            case 1 -> obj.connect();
            case 2 -> obj.meth2();
            case 3 -> obj.meth3();
            case 4 -> obj.meth4();
            default -> System.out.println("Invalid choice");
        }
    }
}

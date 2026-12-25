package com.pack1;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class JdbcApp10 {

	static String driver= "oracle.jdbc.OracleDriver";
    static String url = "jdbc:oracle:thin:@localhost:1521:FREE";
    static String user = "kotti";
    static String password = "YOUR_PASSWORD";

    static Connection con;
    static Statement st;
    static ResultSet rs;

    static void createTable() throws SQLException {
        Statement setup = con.createStatement();

        setup.executeUpdate("CREATE TABLE IF NOT EXISTS students (student_id INT PRIMARY KEY, student_name VARCHAR(50), course VARCHAR(40), marks INT)");

        setup.executeUpdate("DELETE FROM students");

        setup.executeUpdate("""
            INSERT INTO students (student_id, student_name, course, marks) VALUES
            (101, 'Asha', 'BCA', 88),
            (102, 'Rahul', 'BSc', 76),
            (103, 'Neha', 'BCA', 92),
            (104, 'Arjun', 'BCom', 65),
            (105, 'Priya', 'BCA', 81),
            (106, 'Kiran', 'BSc', 59),
            (107, 'Sneha', 'BCA', 95),
            (108, 'Vijay', 'BCom', 72)
            """);

        setup.close();
    }

    static void display() throws SQLException {
        System.out.println(rs.getInt("student_id") + " | "
                + rs.getString("student_name") + " | "
                + rs.getString("course") + " | "
                + rs.getInt("marks"));
    }

    static void forward() throws SQLException {
        System.out.println("\nALL RECORDS (FORWARD)");

        while (rs.next()) {
            display();
        }
    }

    static void reverse() throws SQLException {
        System.out.println("\nALL RECORDS (REVERSE)");

        rs.afterLast();

        while (rs.previous()) {
            display();
        }
    }

    static void firstRecord() throws SQLException {
        System.out.println("\nFIRST RECORD");

        if (rs.first()) {
            display();
        }
    }

    static void lastRecord() throws SQLException {
        System.out.println("\nLAST RECORD");

        if (rs.last()) {
            display();
        }
    }

    static void absoluteRecord() throws SQLException {
        System.out.println("\n4TH RECORD");

        if (rs.absolute(4)) {
            display();
        }
    }

    static void secondFromEnd() throws SQLException {
        System.out.println("\n2ND RECORD FROM END");

        if (rs.absolute(-2)) {
            display();
        }
    }

    static void relativeNavigation() throws SQLException {
        System.out.println("\nMOVE FORWARD BY 2 FROM 4TH ROW");

        rs.absolute(4);

        if (rs.relative(2)) {
            display();
        }

        System.out.println("\nMOVE BACKWARD BY 1");

        if (rs.relative(-1)) {
            display();
        }
    }

    static void cursorStatus() throws SQLException {
        System.out.println("\nCURSOR STATUS AT CURRENT POSITION");

        System.out.println("isFirst: " + rs.isFirst());
        System.out.println("isLast: " + rs.isLast());
        System.out.println("isBeforeFirst: " + rs.isBeforeFirst());
        System.out.println("isAfterLast: " + rs.isAfterLast());
        System.out.println("Current row: " + rs.getRow());

        rs.beforeFirst();

        System.out.println("\nAfter beforeFirst(): isBeforeFirst = "
                + rs.isBeforeFirst());

        rs.afterLast();

        System.out.println("After afterLast(): isAfterLast = "
                + rs.isAfterLast());
    }

    static void highestLowestMiddle() throws SQLException {
        rs.beforeFirst();

        int highest = Integer.MIN_VALUE;
        int lowest = Integer.MAX_VALUE;

        String highestName = "";
        String lowestName = "";

        int count = 0;

        while (rs.next()) {
            int value = rs.getInt("marks");

            if (value > highest) {
                highest = value;
                highestName = rs.getString("student_name");
            }

            if (value < lowest) {
                lowest = value;
                lowestName = rs.getString("student_name");
            }

            count++;
        }

        System.out.println("\nHIGHEST MARKS: " + highestName + " = " + highest);
        System.out.println("LOWEST MARKS: " + lowestName + " = " + lowest);

        rs.absolute((count + 1) / 2);

        System.out.println("MIDDLE RECORD (row " + rs.getRow() + "):");

        display();
    }

 public static void main(String[] args) {

        try {
            con = DriverManager.getConnection(url, user, password);

            createTable();

            st = con.createStatement(
                    ResultSet.TYPE_SCROLL_INSENSITIVE,
                    ResultSet.CONCUR_READ_ONLY);

            rs = st.executeQuery(
                    "SELECT * FROM students ORDER BY student_id");

            forward();
            reverse();
            firstRecord();
            lastRecord();
            absoluteRecord();
            secondFromEnd();
            relativeNavigation();
            cursorStatus();
            highestLowestMiddle();

            rs.close();
            st.close();
            con.close();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

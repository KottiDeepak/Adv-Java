package com.labPack;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Scanner;

public class ProdutInventoryNavigationSystem {
	
	static Scanner sc = new Scanner(System.in);
	static String driver = "oracle.jdbc.OracleDriver";
	static String DBurl = "jdbc:oracle:thin:@localhost:1521:FREE";
	static String uname = "kotti";
	static String pwd = "YOUR_PASSWORD";
	
	Connection getConn() {
		Connection con = null;
		try {
			Class.forName(driver);
			con = DriverManager.getConnection(DBurl,uname,pwd);
			System.out.println("Database Connect Successfully.\n");
		}
		catch(Exception e) {
			e.printStackTrace();
		}
		
		return con;
	}
	public void display() {
		Connection con = getConn();
		
		try {
			Statement stm = con.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE,ResultSet.CONCUR_READ_ONLY); 
			ResultSet rs = stm.executeQuery("select * from product_db"); 
			
			System.out.println("Display all records using next().\n");
			while(rs.next()) {
				System.out.println(rs.getString(1)+" "+rs.getString(2)+" "+rs.getString(3)+" "+rs.getInt(4)+" "+rs.getInt(5));
			}
			System.out.println("--------------------------------------\n");
			
			rs.last();
			System.out.println("Display all records in reverse order using last() and previous().\n");
			while(rs.previous()) {				
				System.out.println(rs.getString(1)+" "+rs.getString(2)+" "+rs.getString(3)+" "+rs.getInt(4)+" "+rs.getInt(5));
			}
			System.out.println("--------------------------------------\n");
			
			System.out.println("Display the first record using first().\n");
			if(rs.first()) {
				System.out.println(rs.getString(1)+" "+rs.getString(2)+" "+rs.getString(3)+" "+rs.getInt(4)+" "+rs.getInt(5));				
			}
			System.out.println("--------------------------------------\n");
			
			System.out.println("Display the last record using last().\n");
			if(rs.last()) {
				System.out.println(rs.getString(1)+" "+rs.getString(2)+" "+rs.getString(3)+" "+rs.getInt(4)+" "+rs.getInt(5));								
			}
			System.out.println("--------------------------------------\n");
			
			System.out.println("Display the 4th record using absolute(4).\n");
			if(rs.absolute(4)){
				System.out.println(rs.getString(1)+" "+rs.getString(2)+" "+rs.getString(3)+" "+rs.getInt(4)+" "+rs.getInt(5));								
			}
			System.out.println("--------------------------------------\n");
			
			System.out.println("Display the 2nd record from the end using absolute(-2).\n");
			if(rs.absolute(-2)){
				System.out.println(rs.getString(1)+" "+rs.getString(2)+" "+rs.getString(3)+" "+rs.getInt(4)+" "+rs.getInt(5));								
			}
			System.out.println("--------------------------------------\n");
			
			System.out.println("Move forward by 2 records using relative(2).\n");
			if(rs.relative(2)) {
				System.out.println(rs.getString(1)+" "+rs.getString(2)+" "+rs.getString(3)+" "+rs.getInt(4)+" "+rs.getInt(5));								
			}
			else {
				System.out.println("Moved past the last row (current row: " + rs.getRow() + ")");
			}
			System.out.println("--------------------------------------\n");
			
			System.out.println("Move backward by 1 record using relative(-1).\n");
			if(rs.relative(-1)) {
				System.out.println(rs.getString(1)+" "+rs.getString(2)+" "+rs.getString(3)+" "+rs.getInt(4)+" "+rs.getInt(5));												
			}
			else {
				System.out.println("Moved before the first row (current row: " + rs.getRow() + ")");
			}
			System.out.println("--------------------------------------\n");
			
			System.out.println("Check cursor status using isFirst(), isLast(), isBeforeFirst(), and isAfterLast().\n");
			System.out.println("isFirst() :- "+rs.isFirst());
			System.out.println("isLast() :- "+rs.isLast());
			System.out.println("isBeforeFirst() :- "+rs.isBeforeFirst());
			System.out.println("isAfterLast() :- "+rs.isAfterLast());
			System.out.println("--------------------------------------\n");
			
			System.out.println("Use beforeFirst() and afterLast() and observe cursor behavior.");
			rs.beforeFirst();
			System.out.println("beforFirst() :- "+rs.isBeforeFirst());
			System.out.println("afterLast() :- "+rs.isAfterLast());
			System.out.println("--------------------------------------\n");
			
			System.out.println("Display the current row number using getRow().\n");
			rs.getRow();
			System.out.println("getRow() :- "+rs.getRow());
			System.out.println("--------------------------------------\n");		
			
		}
		catch(Exception e) {
			e.printStackTrace();
		}
	}
	public static void main(String[] args) {
		ProdutInventoryNavigationSystem obj = new ProdutInventoryNavigationSystem();
		obj.display();
	}
}

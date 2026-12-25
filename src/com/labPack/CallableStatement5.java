package com.labPack;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Types;
import java.util.Scanner;

public class CallableStatement5 {
	
	static Scanner sc = new Scanner(System.in);
	static String driver = "oracle.jdbc.OracleDriver";
	static String DBurl = "jdbc:oracle:thin:@localhost:1521:FREE";
	static String DBuname = "kotti";
	static String DBpwd = "YOUR_PASSWORD";

	
	public void display() {
		
		System.out.println("Retrieve Data From Order and Product By Creating Procedure.");
		try {
			Class.forName(driver);
			Connection con = DriverManager.getConnection(DBurl, DBuname, DBpwd);
			CallableStatement cs = con.prepareCall("{call GetOrderDetails(?,?,?,?,?,?,?,?)}");
			
			System.out.println("Enter Order ID : ");
			int id = Integer.parseInt(sc.nextLine());
			
			cs.setInt(1, id);
			
			cs.registerOutParameter(2, Types.VARCHAR);
			cs.registerOutParameter(3, Types.DATE);
			cs.registerOutParameter(4, Types.INTEGER);
			cs.registerOutParameter(5, Types.INTEGER);
			cs.registerOutParameter(6, Types.VARCHAR);
			cs.registerOutParameter(7, Types.INTEGER);
			cs.registerOutParameter(8, Types.INTEGER);
			
			cs.execute();
			
			System.out.println("Order ID : "+id);
			System.out.println("Customer Name : "+cs.getString(2));
			System.out.println("Order Date : "+cs.getDate(3));
			System.out.println("Total Amount : "+cs.getInt(4));
			System.out.println("Item Id : "+cs.getInt(5));
			System.out.println("Product Name : "+cs.getString(6));
			System.out.println("Quantity : "+cs.getInt(7));
			System.out.println("Price : "+cs.getInt(8));
			
		}
		catch (Exception e) {
			e.printStackTrace();
		}
		
	}
	public static void main(String[] args) {
		CallableStatement5 obj = new CallableStatement5();
		obj.display();
	}
}

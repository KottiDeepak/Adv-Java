package com.labPack;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Scanner;

public class CallableStatement2 {
	static Scanner sc = new Scanner(System.in);
	static String driver = "oracle.jdbc.OracleDriver";
	static String DBurl = "jdbc:oracle:thin:@localhost:1521:FREE";
	static String DBuname = "kotti";
	static String DBpwd = "YOUR_PASSWORD";
	
	void display() {
		
		System.out.println("Implementing Callable statement in Customer & Address by Creating Procedure");
		
		try {
			Class.forName(driver);
			Connection con = DriverManager.getConnection(DBurl, DBuname, DBpwd);
			CallableStatement cs = con.prepareCall("{call RegisterCustomer(?,?,?,?,?,?,?,?)}");
			
			System.out.println("Enter Customer ID : ");
			int cid = Integer.parseInt(sc.nextLine());
			System.out.println("Enter Customer Name : ");
			String cname = sc.nextLine();
			System.out.println("Enter Customer Email : ");
			String cemail = sc.nextLine();
			System.out.println("Enter Customer Phone : ");
			String cphone = sc.nextLine();
			System.out.println("Enter Customer Address Id : ");
			int addid = Integer.parseInt(sc.nextLine()); 
			System.out.println("Enter Customer City : ");
			String city = sc.nextLine();
			System.out.println("Enter Customer State : ");
			String state = sc.nextLine();
			System.out.println("Enter Customer Pincode : ");
			int pin = Integer.parseInt(sc.nextLine());
			
			cs.setInt(1, cid);
			cs.setString(2, cname);
			cs.setString(3, cemail);
			cs.setString(4, cphone);
			cs.setInt(5, addid);
			cs.setString(6, city);
			cs.setString(7, state);			
			cs.setInt(8, pin);
			
			boolean flag = cs.execute();
			if(flag) {
				System.out.println("Customer and address details Not inserted.");
			}
			else {
				System.out.println("Customer and address details inserted successfully.");
			}
					
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	public static void main(String[] args) {
		CallableStatement2 obj = new CallableStatement2();
		obj.display();
	}
}

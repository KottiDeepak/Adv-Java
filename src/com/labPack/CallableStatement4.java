package com.labPack;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Types;
import java.util.Scanner;

public class CallableStatement4{

	static Scanner sc = new Scanner(System.in);
	static String driver = "oracle.jdbc.OracleDriver";
	static String DBurl = "jdbc:oracle:thin:@localhost:1521:FREE";
	static String DBuname = "kotti";
	static String DBpwd = "YOUR_PASSWORD";

	public void display() {
		
		try {
			System.out.println("Retrieve Data From Customer and Address By Creating Procedure.");
			Class.forName(driver);
			Connection con = DriverManager.getConnection(DBurl, DBuname, DBpwd);
			CallableStatement cs = con.prepareCall("{call GetCustomerAddress(?,?,?,?,?,?,?,?)}");

			System.out.println("Enter Customer ID : ");
			int id = Integer.parseInt(sc.nextLine());

			cs.setInt(1, id);

			cs.registerOutParameter(2, Types.VARCHAR);
			cs.registerOutParameter(3, Types.VARCHAR);
			cs.registerOutParameter(4, Types.VARCHAR);
			cs.registerOutParameter(5, Types.INTEGER);
			cs.registerOutParameter(6, Types.VARCHAR);
			cs.registerOutParameter(7, Types.VARCHAR);
			cs.registerOutParameter(8, Types.INTEGER);

			cs.execute();

			System.out.println("Customer ID : " + id);
			System.out.println("Customer Name : " + cs.getString(2));
			System.out.println("Email : " + cs.getString(3));
			System.out.println("Phone : " + cs.getString(4));
			System.out.println("Address Id : " + cs.getInt(5));
			System.out.println("City : " + cs.getString(6));
			System.out.println("State : " + cs.getString(7));
			System.out.println("Pincode : " + cs.getInt(8));

		} 
		catch (Exception e) {
			e.printStackTrace();
		}
	}

	public static void main(String[] args) {
		CallableStatement4 obj = new CallableStatement4();
		obj.display();
	}
}

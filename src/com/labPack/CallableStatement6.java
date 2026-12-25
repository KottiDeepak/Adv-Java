package com.labPack;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Types;
import java.util.Scanner;

public class CallableStatement6 {

	static Scanner sc = new Scanner(System.in);
	static String driver = "oracle.jdbc.OracleDriver";
	static String DBurl = "jdbc:oracle:thin:@localhost:1521:FREE";
	static String DBuname = "kotti";
	static String DBpwd = "YOUR_PASSWORD";


	public void display() {
		System.out.println("Calculate Employee Annual Salary Using Stored Function.");
		try {
			System.out.println("Enter Employee Name : ");
			String name = sc.nextLine().trim();
			if (name.isEmpty()) {
				System.out.println("Employee name must not be empty.");
				return;
			}

			System.out.println("Enter Monthly Salary : ");
			double monthlySalary = Double.parseDouble(sc.nextLine().trim());
			if (monthlySalary <= 0) {
				System.out.println("Monthly salary must be greater than zero.");
				return;
			}

			Class.forName(driver);
			Connection con = DriverManager.getConnection(DBurl, DBuname, DBpwd);
			CallableStatement cs = con.prepareCall("{? = call CalculateAnnualSalary(?)}");

			cs.registerOutParameter(1, Types.NUMERIC);
			cs.setDouble(2, monthlySalary);

			cs.execute();

			double annualSalary = cs.getDouble(1);

			System.out.println("Employee Name: " + name);
			System.out.println("Monthly Salary: " + monthlySalary);
			System.out.println("Annual Salary: " + annualSalary);
		} 
		catch (Exception e) {
			e.printStackTrace();
		}
	}

	public static void main(String[] args) {
		CallableStatement6 obj = new CallableStatement6();
		obj.display();
	}
}
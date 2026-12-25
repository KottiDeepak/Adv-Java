package com.labPack;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class EmployeeManagementSystem {

	static Scanner sc = new Scanner(System.in);
	static String driver = "oracle.jdbc.OracleDriver";
	static String DBurl = "jdbc:oracle:thin:@localhost:1521:FREE";
	static String DBuname = "kotti";
	static String DBpwd = "YOUR_PASSWORD";


	public Connection getConn() {
		Connection con = null;
		try {
			Class.forName(driver);
			con = DriverManager.getConnection(DBurl, DBuname, DBpwd);

		} catch (Exception e) {
			e.printStackTrace();
		}
		return con;
	}

	public void AddEmployee() {

		try {
			Connection con = getConn();
			PreparedStatement ps1 = con.prepareStatement("insert into employee_db values(?,?,?,?,?,?)");
			System.out.println("Add Employee in Database\n");
			System.out.println("Enter Employee Id : ");
			int id = Integer.parseInt(sc.nextLine());
			System.out.println("Enter Employee Name : ");
			String name = sc.nextLine();
			System.out.println("Enter Employee Age : ");
			int age = Integer.parseInt(sc.nextLine());
			System.out.println("Enter Employee Department : ");
			String dept = sc.nextLine();
			System.out.println("Enter Employee Salary");
			double salary = Double.parseDouble(sc.nextLine());
			System.out.println("Enter Employee Email : ");
			String email = sc.nextLine();

			ps1.setInt(1, id);
			ps1.setString(2, name);
			ps1.setInt(3, age);
			ps1.setString(4, dept);
			ps1.setDouble(5, salary);
			ps1.setString(6, email);

			int rowCount = ps1.executeUpdate();
			if (rowCount == 1) {
				System.out.println("Data Inserted Successfully.");
			} else {
				System.out.println("Insertion Fail!!!");
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void ViewAllEmployee() {
		try {
			Connection con = getConn();
			PreparedStatement ps2 = con.prepareStatement("select * from employee_db");
			System.out.println("View DataBase\n");
			ResultSet rs = ps2.executeQuery();
			while (rs.next()) {
				System.out.println(rs.getInt(1) + " " + rs.getString(2) + " " + rs.getInt(3) + " " + rs.getString(4)
						+ " " + rs.getDouble(5) + " " + rs.getString(6));
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	public void SearchEmployee() {
		try {
			Connection con = getConn();

			PreparedStatement ps3 = con.prepareStatement("select * from employee_db where emp_id = ?");
			System.out.println("Search Employee Data\n");
			System.out.println("Enter Employee ID : ");
			int id = Integer.parseInt(sc.nextLine());

			ps3.setInt(1, id);

			ResultSet rs = ps3.executeQuery();

			if (rs.next()) {
				System.out.println(rs.getInt(1) + " " + rs.getString(2) + " " + rs.getInt(3) + " " + rs.getString(4)
						+ " " + rs.getDouble(5) + " " + rs.getString(6));
			} else {
				System.out.println("Invalid Employee Id!!!");
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	public void UpdateEmployee() {
		try {
			Connection con = getConn();
			PreparedStatement ps4 = con.prepareStatement("update employee_db set salary = ? where emp_id = ? ");
			System.out.println("Update Employee Data\n");
			System.out.println("Enter Employee Salary : ");
			double salary = Double.parseDouble(sc.nextLine());
			System.out.println("Enter Employee ID : ");
			int id = Integer.parseInt(sc.nextLine());

			ps4.setDouble(1, salary);
			ps4.setInt(2, id);

			int rowCount = ps4.executeUpdate();
			if (rowCount == 1) {
				System.out.println("Employee Update Successfully.");
			} else {
				System.out.println("Updation Fail.");
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void DeleteEmployee() {
		try {
			Connection con = getConn();
			PreparedStatement ps5 = con.prepareStatement("delete employee_db where emp_id = ? ");
			System.out.println("Delete Employee Data\n");
			System.out.println("Enter Employee Id : ");
			int id = Integer.parseInt(sc.nextLine());

			ps5.setInt(1, id);

			int rowCount = ps5.executeUpdate();

			if (rowCount == 1) {
				System.out.println("Employee Data Delete Successfully.");
			} else {
				System.out.println("Data Deletion Fail.");
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void HighestPaidEmployee() {
		try {
			Connection con = getConn();
			PreparedStatement ps6 = con.prepareStatement(
					"SELECT * FROM employee_db WHERE salary = (SELECT MAX(salary) FROM employee_db)");
			System.out.println("Highest Paid Employee :\n ");
			ResultSet rs = ps6.executeQuery();

			if (rs.next()) {
				System.out.println(rs.getInt(1) + " " + rs.getString(2) + " "  + rs.getString(4)+ " " + rs.getDouble(5));
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	public void EmployeeByDepartment() {
		try {
			Connection con = getConn();
			PreparedStatement ps7 = con.prepareStatement("select * from employee_db where department = ? ");
			System.out.println("Search Employee By Department\n");
			String dept = sc.nextLine();

			ps7.setString(1, dept);

			ResultSet rs = ps7.executeQuery();

			if (rs.next()) {
				System.out.println(rs.getInt(1) + " " + rs.getString(2) + " " + rs.getInt(3) + " " + rs.getString(4)
						+ " " + rs.getDouble(5) + " " + rs.getString(6));
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	public void EXIT() {
		System.exit(0);
	}

	public static void main(String[] args) {

		EmployeeManagementSystem obj = new EmployeeManagementSystem();
	
		while(true) {
			System.out.println("Welcome to Employee Management System\n");
			System.out.println("1)Add Employee\n2)View All Employees\n3)Search Employee\n4)Update Employee\n5)Delete Employee\n6)Find Highest-Paid Employee\n7)Find Employees by Department\n8)Exit\n");
			System.out.println("Please enter your Choice : ");
		int choice = Integer.parseInt(sc.nextLine());
		switch (choice) {
		case 1 -> {
			obj.AddEmployee();
		}
		case 2 -> {
			obj.ViewAllEmployee();
		}
		case 3 -> {
			obj.SearchEmployee();
		}
		case 4 -> {
			obj.UpdateEmployee();
		}
		case 5 -> {
			obj.DeleteEmployee();
		}
		case 6 -> {
			obj.HighestPaidEmployee();
		}
		case 7 -> {
			obj.EmployeeByDepartment();
		}
		case 8 ->{
			obj.EXIT();
		}
		default ->{System.out.println("Invalid Choice!!!!!s");}
		}
		
		}
	}
}

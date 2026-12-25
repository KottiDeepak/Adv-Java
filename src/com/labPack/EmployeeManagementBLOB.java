package com.labPack;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.sql.Blob;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class EmployeeManagementBLOB {
	
	static String driver = "oracle.jdbc.OracleDriver";
	static String dbUrl = "jdbc:oracle:thin:@localhost:1521:FREE";
	static String dbUname = "kotti";
	static String dbPwd = "YOUR_PASSWORD";

	String sqlQuery1 = "INSERT INTO employeeprofile_db (employee_Id, employee_Name, profile_Photo) VALUES (?, ?, ?)";
	String sqlQuery2 = "SELECT employee_Id, employee_Name, profile_Photo FROM employeeprofile_db WHERE employee_Id = ?";
	
	static Scanner sc = new Scanner(System.in);
	Connection getCon() {
		
		Connection con = null;
		
		try {
			Class.forName(driver);
			con = DriverManager.getConnection(dbUrl, dbUname, dbPwd);
		} 
		catch (Exception e) {
			e.printStackTrace();
		}
		return con;
	}
	
	void insertData() {
		
		try {
			Connection con = getCon();
			PreparedStatement pst1 = con.prepareStatement(sqlQuery1);
			System.out.println("Enter Employee Id : ");
			int empId = Integer.parseInt(sc.nextLine());
			
			System.out.println("Enter Employee Name : ");
			String empName = sc.nextLine();
			
			System.out.println("Enter Image File Path : ");
			String path = sc.nextLine();
			
			FileInputStream fis = new FileInputStream(path);
			
			pst1.setInt(1, empId);
			pst1.setString(2,empName);
			pst1.setBlob(3,fis,fis.available());
			
			int rowCount = pst1.executeUpdate();
			if(rowCount==0) {
				throw new Exception("Insertion Failed...");
			}
			else {
				System.out.println("Employee detils and profile Photo inserted successfully.");
			}
			
			fis.close();
			pst1.close();
			con.close();
		}
		catch (Exception e) {
			e.printStackTrace();
		}
		
	}
	void retrieveData() {
		try {
			Connection con = getCon();
			PreparedStatement pst2 = con.prepareStatement(sqlQuery2);
			
			System.out.println("Enter Employee Id to retrieve Data : ");
			int empId = Integer.parseInt(sc.nextLine());
			
			pst2.setInt(1, empId);
			ResultSet rs = pst2.executeQuery();
			
			if(rs.next()) {
				int id = rs.getInt(1);
				String name = rs.getString(2);
				Blob b = rs.getBlob(3);
				
				System.out.println("Employee ID : "+id);
				System.out.println("Employee Name : "+name);
				
				if(b!=null && b.length()>0) {
					byte[] arr = b.getBytes(1, (int) b.length());
					String outputPath = "C:\\This PC\\NareshIT\\AdvanceJava\\Data\\retrieved_" + id + ".png";
					FileOutputStream fos = new FileOutputStream(outputPath);
					fos.write(arr);
					fos.close();
					
					System.out.println("Profile Photo : Confirmed stored (" + b.length() + " bytes)");
					System.out.println("saved to " + outputPath);
				}
				else {
					System.out.println("Profile Photo : Not stored");
				}				
			}
			else {
				System.out.println("No record found for Employee ID: " + empId);
			}
			rs.close();
			pst2.close();
			con.close();
			
		} 
		catch (Exception e) {
			e.printStackTrace();
		}
	}
	public static void main(String[] args) {
		EmployeeManagementBLOB obj = new EmployeeManagementBLOB();
//		obj.insertData();
		obj.retrieveData();
	}

}
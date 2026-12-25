package com.labPack;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.sql.Blob;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class StudentAssignmentBLOB {
	
	static String driver = "oracle.jdbc.OracleDriver";
	static String dbURl = "jdbc:oracle:thin:@localhost:1521:FREE";
	static String dbUname = "kotti";
	static String dbPwd = "YOUR_PASSWORD";
	
	String sqlQuery1 = "INSERT INTO studentassignment_db (ASSIGNMENT_ID, STUDENT_NAME, SUBJECT, ASSIGNMENT_FILE) VALUES (?, ?, ?, ?)";
	String sqlQuery2 = "SELECT ASSIGNMENT_ID, STUDENT_NAME, SUBJECT, ASSIGNMENT_FILE FROM studentassignment_db WHERE ASSIGNMENT_ID = ?";
	
	static Scanner sc = new Scanner(System.in);
	
	Connection getCon() {
		Connection con = null;
		try {
			Class.forName(driver);
			con = DriverManager.getConnection(dbURl, dbUname, dbPwd);
		} 
		catch (Exception e) {
			e.printStackTrace();
		}
		return con;
	}

	void insertAssignment() {
		try {
			Connection con = getCon();
			PreparedStatement pst1 = con.prepareStatement(sqlQuery1);
			
			System.out.println("Enter Assignment Id : ");
			int assignmentId = Integer.parseInt(sc.nextLine());
			
			System.out.println("Enter Student Name : ");
			String studentName = sc.nextLine();
			
			System.out.println("Enter Subject : ");
			String subject = sc.nextLine();
			
			System.out.println("Enter PDF File Path : ");
			String path = sc.nextLine();
			
			File pdfFile = new File(path);
			FileInputStream fis = new FileInputStream(pdfFile);
			
			pst1.setInt(1, assignmentId);
			pst1.setString(2, studentName);
			pst1.setString(3, subject);
			// Using setBinaryStream() as specified in the task concepts
			pst1.setBinaryStream(4, fis, (int) pdfFile.length());
			
			int rowCount = pst1.executeUpdate();
			if (rowCount == 0) {
				throw new Exception("Assignment Submission Failed...");
			} 
			else {
				System.out.println("Student assignment and PDF file submitted successfully.");
			}
			
			fis.close();
			pst1.close();
			con.close();
		} 
		catch (Exception e) {
			e.printStackTrace();
		}
	}

	void retrieveAssignment() {
		try {
			Connection con = getCon();
			PreparedStatement pst2 = con.prepareStatement(sqlQuery2);
			
			System.out.println("Enter Assignment Id to retrieve Data : ");
			int assignmentId = Integer.parseInt(sc.nextLine());
			
			pst2.setInt(1, assignmentId);
			ResultSet rs = pst2.executeQuery();
			
			if (rs.next()) {
				int id = rs.getInt(1);
				String name = rs.getString(2);
				String subject = rs.getString(3);
				Blob b = rs.getBlob(4);
				
				System.out.println("\n--- Assignment Details ---");
				System.out.println("Assignment ID   : " + id);
				System.out.println("Student Name    : " + name);
				System.out.println("Subject         : " + subject);
				
				if (b != null && b.length() > 0) {
					byte[] arr = b.getBytes(1, (int) b.length());
					String outputPath = "C:\\This PC\\NareshIT\\AdvanceJava\\Data\\assignment_" + id + ".pdf";
					FileOutputStream fos = new FileOutputStream(outputPath);
					fos.write(arr);
					fos.close();
					
					System.out.println("Assignment File : Available (" + b.length() + " bytes)");
					System.out.println("saved to " + outputPath);
				} 
				else {
					System.out.println("Assignment File : Not available");
				}
			} 
			else {
				System.out.println("No assignment found for Assignment ID: " + assignmentId);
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
		StudentAssignmentBLOB obj = new StudentAssignmentBLOB();
		obj.insertAssignment();
		obj.retrieveAssignment();
	}
}
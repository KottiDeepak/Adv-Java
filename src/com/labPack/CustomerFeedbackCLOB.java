package com.labPack;

import java.io.BufferedReader;
import java.io.PrintWriter;
import java.io.Reader;
import java.io.StringReader;
import java.sql.Clob;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class CustomerFeedbackCLOB {

	static String driver = "oracle.jdbc.OracleDriver";
	static String dbUrl = "jdbc:oracle:thin:@localhost:1521:FREE";
	static String dbUname = "kotti";
	static String dbPwd = "YOUR_PASSWORD";


	String sqlQuery1 = "INSERT INTO customerfeedback_db (FEEDBACK_ID, CUTOMERNAME, PRODUCTNAME, FEEDBACK) VALUES (?, ?, ?, ?)";
	String sqlQuery2 = "SELECT FEEDBACK_ID, CUTOMERNAME, PRODUCTNAME, FEEDBACK FROM customerfeedback_db WHERE PRODUCTNAME = ?";
	String sqlQuery3 = "UPDATE customerfeedback_db SET FEEDBACK = ? WHERE FEEDBACK_ID = ?";

	static Scanner sc = new Scanner(System.in);

	Connection getCon() {
		Connection con = null;
		try {
			Class.forName(driver);
			con = DriverManager.getConnection(dbUrl, dbUname, dbPwd);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return con;
	}

	void insertFeedback() {
		try {
			Connection con = getCon();
			PreparedStatement pst1 = con.prepareStatement(sqlQuery1);

			System.out.println("Enter Feedback Id : ");
			int feedbackId = Integer.parseInt(sc.nextLine());

			System.out.println("Enter Customer Name : ");
			String customerName = sc.nextLine();

			System.out.println("Enter Product Name : ");
			String productName = sc.nextLine();

			System.out.println("Enter Feedback : ");
			String feedback = sc.nextLine();

			Reader reader = new StringReader(feedback);

			pst1.setInt(1, feedbackId);
			pst1.setString(2, customerName);
			pst1.setString(3, productName);
			pst1.setCharacterStream(4, reader, feedback.length());

			int rowCount = pst1.executeUpdate();
			if (rowCount == 0) {
				throw new Exception("Feedback Insertion Failed...");
			} else {
				System.out.println("Customer feedback inserted successfully.");
			}

			reader.close();
			pst1.close();
			con.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	void retrieveFeedbackByProduct() {
		try {
			Connection con = getCon();
			PreparedStatement pst2 = con.prepareStatement(sqlQuery2);

			System.out.println("\nEnter Product Name to retrieve Feedback : ");
			String productName = sc.nextLine();

			pst2.setString(1, productName);
			ResultSet rs = pst2.executeQuery();

			PrintWriter pw = new PrintWriter(System.out, true);
			boolean found = false;

			while (rs.next()) {
				found = true;
				int id = rs.getInt(1);
				String cName = rs.getString(2);
				String pName = rs.getString(3);
				Clob clobData = rs.getClob(4);

				System.out.println("\n--- Customer Feedback ---");
				System.out.println("Feedback ID   : " + id);
				System.out.println("Customer Name : " + cName);
				System.out.println("Product Name  : " + pName);
				System.out.print("Feedback      : ");

				if (clobData != null) {
					Reader reader = clobData.getCharacterStream();
					BufferedReader br = new BufferedReader(reader);
					String line;
					while ((line = br.readLine()) != null) {
						pw.println(line);
					}
					br.close();
					reader.close();
				} else {
					System.out.println("No feedback available.");
				}
			}

			if (!found) {
				System.out.println("No feedback found for Product: " + productName);
			}

			rs.close();
			pst2.close();
			con.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	void updateFeedback() {
		try {
			Connection con = getCon();
			PreparedStatement pst3 = con.prepareStatement(sqlQuery3);

			System.out.println("\nEnter Feedback Id to update : ");
			int feedbackId = Integer.parseInt(sc.nextLine());

			System.out.println("Enter New Feedback : ");
			String newFeedback = sc.nextLine();

			Reader reader = new StringReader(newFeedback);

			pst3.setCharacterStream(1, reader, newFeedback.length());
			pst3.setInt(2, feedbackId);

			int rowCount = pst3.executeUpdate();
			if (rowCount == 0) {
				System.out.println("Update failed. No feedback found with ID: " + feedbackId);
			} else {
				System.out.println("Customer feedback updated successfully.");
			}

			reader.close();
			pst3.close();
			con.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public static void main(String[] args) {
		CustomerFeedbackCLOB obj = new CustomerFeedbackCLOB();
		obj.insertFeedback();
		obj.retrieveFeedbackByProduct();
		obj.updateFeedback();
		obj.retrieveFeedbackByProduct();
	}
}
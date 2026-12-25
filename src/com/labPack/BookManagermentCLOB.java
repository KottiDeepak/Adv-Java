package com.labPack;

import java.io.BufferedReader;
import java.io.Reader;
import java.io.StringReader;
import java.sql.Clob;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class BookManagermentCLOB {

	static String driver = "oracle.jdbc.OracleDriver";
	static String dbURl = "jdbc:oracle:thin:@localhost:1521:FREE";
	static String dbUname = "kotti";
	static String dbPwd = "YOUR_PASSWORD";

	String sqlQuery1 = "INSERT INTO bookdetails_db (BOOK_ID, BOOK_NAME, AUTHOR_NAME, BOOK_DESCRIPTION) VALUES (?, ?, ?, ?)";
	String sqlQuery2 = "SELECT BOOK_ID, BOOK_NAME, AUTHOR_NAME, BOOK_DESCRIPTION FROM bookdetails_db WHERE BOOK_ID = ?";
	String sqlQuery3 = "UPDATE bookdetails_db SET BOOK_DESCRIPTION = ? WHERE BOOK_ID = ?";

	static Scanner sc = new Scanner(System.in);

	Connection getCon() {
		Connection con = null;
		try {
			Class.forName(driver);
			con = DriverManager.getConnection(dbURl, dbUname, dbPwd);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return con;
	}

	void insertBook() {
		try {
			Connection con = getCon();
			PreparedStatement pst1 = con.prepareStatement(sqlQuery1);

			System.out.println("Enter Book Id : ");
			int bookId = Integer.parseInt(sc.nextLine());

			System.out.println("Enter Book Name : ");
			String bookName = sc.nextLine();

			System.out.println("Enter Author Name : ");
			String authorName = sc.nextLine();

			System.out.println("Enter Book Description : ");
			String description = sc.nextLine();

			StringReader sr = new StringReader(description);

			pst1.setInt(1, bookId);
			pst1.setString(2, bookName);
			pst1.setString(3, authorName);
			pst1.setCharacterStream(4, sr, description.length());

			int rowCount = pst1.executeUpdate();
			if (rowCount == 0) {
				throw new Exception("Book Insertion Failed...");
			} else {
				System.out.println("Book details and description inserted successfully.");
			}

			sr.close();
			pst1.close();
			con.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	void retrieveBook() {
		try {
			Connection con = getCon();
			PreparedStatement pst2 = con.prepareStatement(sqlQuery2);

			System.out.println("\nEnter Book Id to retrieve Data : ");
			int bookId = Integer.parseInt(sc.nextLine());

			pst2.setInt(1, bookId);
			ResultSet rs = pst2.executeQuery();

			if (rs.next()) {
				int id = rs.getInt(1);
				String bName = rs.getString(2);
				String aName = rs.getString(3);
				Clob clobData = rs.getClob(4);

				System.out.println("\n--- Book Details ---");
				System.out.println("Book ID          : " + id);
				System.out.println("Book Name        : " + bName);
				System.out.println("Author Name      : " + aName);
				System.out.print("Book Description : ");

				if (clobData != null) {
					Reader reader = clobData.getCharacterStream();
					BufferedReader br = new BufferedReader(reader);
					String line;
					while ((line = br.readLine()) != null) {
						System.out.println(line);
					}
					br.close();
					reader.close();
				} else {
					System.out.println("No description available.");
				}
			} else {
				System.out.println("No book found with Book ID: " + bookId);
			}

			rs.close();
			pst2.close();
			con.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	void updateBookDescription() {
		try {
			Connection con = getCon();
			PreparedStatement pst3 = con.prepareStatement(sqlQuery3);

			System.out.println("\nEnter Book Id to update description : ");
			int bookId = Integer.parseInt(sc.nextLine());

			System.out.println("Enter New Book Description : ");
			String newDescription = sc.nextLine();

			StringReader sr = new StringReader(newDescription);

			pst3.setCharacterStream(1, sr, newDescription.length());
			pst3.setInt(2, bookId);

			int rowCount = pst3.executeUpdate();
			if (rowCount == 0) {
				System.out.println("Update failed. No book found with ID: " + bookId);
			} else {
				System.out.println("Book description updated successfully.");
			}

			sr.close();
			pst3.close();
			con.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public static void main(String[] args) {
		BookManagermentCLOB obj = new BookManagermentCLOB();
		obj.insertBook();
		obj.retrieveBook();
		obj.updateBookDescription();
		obj.retrieveBook();
	}
}
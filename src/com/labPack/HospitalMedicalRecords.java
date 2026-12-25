package com.labPack;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.io.StringReader;
import java.sql.Blob;
import java.sql.Clob;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class HospitalMedicalRecords {

	static String driver = "oracle.jdbc.OracleDriver";
	static String DBurl = "jdbc:oracle:thin:@localhost:1521:FREE";
	static String DBuname = "kotti";
	static String DBpwd = "YOUR_PASSWORD";

	String sqlQuery1 = "INSERT INTO PatientMedicalRecords_db (recordId, patientName, medicalReport, doctorObservation) VALUES (?, ?, ?, ?)";
	String sqlQuery2 = "SELECT recordId, patientName, medicalReport, doctorObservation FROM PatientMedicalRecords_db WHERE recordId = ?";
	String sqlQuery3 = "UPDATE PatientMedicalRecords_db SET doctorObservation = ? WHERE recordId = ?";

	static Scanner sc = new Scanner(System.in);

	Connection getCon() throws ClassNotFoundException, SQLException {
		Class.forName(driver);
		return DriverManager.getConnection(DBurl, DBuname, DBpwd);
	}

	void insertMedicalRecord() {
		System.out.println("Enter Record Id : ");
		int recordId = Integer.parseInt(sc.nextLine());

		System.out.println("Enter Patient Name : ");
		String patientName = sc.nextLine();

		System.out.println("Enter Medical Report File Path : ");
		String filePath = sc.nextLine();

		System.out.println("Enter Doctor Observation : ");
		String observation = sc.nextLine();

		File reportFile = new File(filePath);

		try (Connection con = getCon()) {
			con.setAutoCommit(false);

			try (PreparedStatement pst1 = con.prepareStatement(sqlQuery1);
				 FileInputStream fis = new FileInputStream(reportFile);
				 Reader reader = new StringReader(observation)) {

				pst1.setInt(1, recordId);
				pst1.setString(2, patientName);
				pst1.setBinaryStream(3, fis, (int) reportFile.length());
				pst1.setCharacterStream(4, reader, observation.length());

				int rowCount = pst1.executeUpdate();
				if (rowCount > 0) {
					con.commit();
					System.out.println("Patient medical record committed successfully.");
				} else {
					con.rollback();
					System.out.println("Insertion failed. Transaction rolled back.");
				}
			} catch (SQLException | IOException e) {
				con.rollback();
				System.out.println("Error occurred. Transaction rolled back.");
				e.printStackTrace();
			}
		} catch (ClassNotFoundException | SQLException e) {
			e.printStackTrace();
		}
	}

	void retrieveMedicalRecord() {
		System.out.println("\nEnter Record Id to retrieve Data : ");
		int recordId = Integer.parseInt(sc.nextLine());

		try (Connection con = getCon();
			 PreparedStatement pst2 = con.prepareStatement(sqlQuery2)) {

			pst2.setInt(1, recordId);

			try (ResultSet rs = pst2.executeQuery()) {
				if (rs.next()) {
					int id = rs.getInt(1);
					String pName = rs.getString(2);
					Blob reportBlob = rs.getBlob(3);
					Clob obsClob = rs.getClob(4);

					System.out.println("\n--- Patient Medical Record ---");
					System.out.println("Record ID          : " + id);
					System.out.println("Patient Name       : " + pName);

					if (reportBlob != null && reportBlob.length() > 0) {
						String outputPath = "C:\\This PC\\NareshIT\\AdvanceJava\\Data\\medical_report_" + id + ".pdf";
						try (InputStream is = reportBlob.getBinaryStream();
							 FileOutputStream fos = new FileOutputStream(outputPath)) {
							byte[] buffer = new byte[4096];
							int bytesRead;
							while ((bytesRead = is.read(buffer)) != -1) {
								fos.write(buffer, 0, bytesRead);
							}
						}
						System.out.println("Medical Report     : Confirmed stored (" + reportBlob.length() + " bytes) and saved to " + outputPath);
					} else {
						System.out.println("Medical Report     : Not stored");
					}

					System.out.print("Doctor Observation : ");
					if (obsClob != null) {
						try (Reader reader = obsClob.getCharacterStream();
							 BufferedReader br = new BufferedReader(reader)) {
							String line;
							while ((line = br.readLine()) != null) {
								System.out.println(line);
							}
						}
					} else {
						System.out.println("No observations recorded.");
					}
				} else {
					System.out.println("No medical record found for Record ID: " + recordId);
				}
			}
		} catch (ClassNotFoundException | SQLException | IOException e) {
			e.printStackTrace();
		}
	}

	void updateDoctorObservation() {
		System.out.println("\nEnter Record Id to update Observation : ");
		int recordId = Integer.parseInt(sc.nextLine());

		System.out.println("Enter New Doctor Observation : ");
		String newObservation = sc.nextLine();

		try (Connection con = getCon()) {
			con.setAutoCommit(false);

			try (PreparedStatement pst3 = con.prepareStatement(sqlQuery3);
				 Reader reader = new StringReader(newObservation)) {

				pst3.setCharacterStream(1, reader, newObservation.length());
				pst3.setInt(2, recordId);

				int rowCount = pst3.executeUpdate();
				if (rowCount > 0) {
					con.commit();
					System.out.println("Doctor observation updated and committed successfully.");
				} else {
					con.rollback();
					System.out.println("Update failed. No record found with ID: " + recordId);
				}
			} catch (SQLException | IOException e) {
				con.rollback();
				System.out.println("Error occurred. Transaction rolled back.");
				e.printStackTrace();
			}
		} catch (ClassNotFoundException | SQLException e) {
			e.printStackTrace();
		}
	}

	public static void main(String[] args) {
		HospitalMedicalRecords obj = new HospitalMedicalRecords();
		obj.insertMedicalRecord();
		obj.retrieveMedicalRecord();
		obj.updateDoctorObservation();
		obj.retrieveMedicalRecord();
	}
}
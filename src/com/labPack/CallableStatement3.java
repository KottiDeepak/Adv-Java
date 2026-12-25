package com.labPack;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Types;
import java.util.Scanner;

public class CallableStatement3 {
	
	static Scanner sc = new Scanner(System.in);
	static String driver = "oracle.jdbc.OracleDriver";
	static String DBurl = "jdbc:oracle:thin:@localhost:1521:FREE";
	static String DBuname = "kotti";
	static String DBpwd = "YOUR_PASSWORD";
	
	void display() {
		
		System.out.println("Retrieve Data From Student and Course By Creating Procedure.");
		try {
			Class.forName(driver);
			Connection con=DriverManager.getConnection(DBurl, DBuname, DBpwd);
			CallableStatement cs = con.prepareCall("{call GetStudentCourseDetails(?,?,?,?,?,?)}");
			
			System.out.println("Enter Student ID : ");
			int sid = Integer.parseInt(sc.nextLine());
			
			cs.setInt(1, sid );
			
			cs.registerOutParameter(2, Types.VARCHAR);
			cs.registerOutParameter(3, Types.VARCHAR);
			cs.registerOutParameter(4, Types.INTEGER);
			cs.registerOutParameter(5, Types.VARCHAR);
			cs.registerOutParameter(6, Types.DOUBLE);
			
			cs.execute();
			
			System.out.println("Student ID   		: "+sid);
			System.out.println("Student Name		: "+cs.getString(2));
			System.out.println("Student Email		: "+cs.getString(3));
			System.out.println("Student Course ID   : "+cs.getInt(4));
			System.out.println("Student Course Name : "+cs.getString(5));
			System.out.println("Student Fee         : "+cs.getDouble(6));
			
			
		} 
		catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	public static void main(String[] args) {
		CallableStatement3 obj = new CallableStatement3();
		obj.display();
	}

}

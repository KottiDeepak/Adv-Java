package com.labPack;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Scanner;

public class CallableStatement1 {
	
	static Scanner sc = new Scanner(System.in);
	static String driver = "oracle.jdbc.OracleDriver";
	static String DBurl = "jdbc:oracle:thin:@localhost:1521:FREE";
	static String DBuname = "kotti";
	static String DBpwd = "YOUR_PASSWORD";
	
	void display(){
		System.out.println("Using Callable Statement by Creating Procedure\n");
		
		try {
			Class.forName(driver);
			Connection con = DriverManager.getConnection(DBurl, DBuname, DBpwd);
			CallableStatement cs = con.prepareCall("{call RegisterStudent(?,?,?,?,?,?)}");
			
			System.out.println("---Enter Student Data---\n");
			System.out.println("Enter Student ID : ");
			int sid = Integer.parseInt(sc.nextLine());
			System.out.println("Enter Student Name : ");
			String sname = sc.nextLine();
			System.out.println("Enter Student Email : ");
			String semail = sc.nextLine();
			
			System.out.println("Enter Course ID : ");
			int cid = Integer.parseInt(sc.nextLine());
			System.out.println("Enter Course Name : ");
			String cname = sc.nextLine();
			System.out.println("Enter Course Fee : ");
			double cfee = Double.parseDouble(sc.nextLine());
			
			cs.setInt(1, sid);
			cs.setString(2, sname);
			cs.setString(3, semail);
			cs.setInt(4, cid);
			cs.setString(5, cname);
			cs.setDouble(6, cfee);
			
			boolean flag = cs.execute();
			if(flag) {
				System.out.println("Student Data Not inserted. ");
			}else {
				System.out.println("Data Inserted Successfully...!");
			}
			
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	public static void main(String[] args) {
		CallableStatement1 obj = new CallableStatement1();
		obj.display();
	}

}

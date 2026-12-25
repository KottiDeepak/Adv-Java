package com.pack1;

import java.sql.Statement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.util.Scanner;

public class JdbcApp6 {
	static String driver= "oracle.jdbc.OracleDriver";
	static String DBurl= "jdbc:oracle:thin:@localhost:1521:FREE";
	static String DBname="kotti";
	static String DBpwd="YOUR_PASSWORD";
	String sqlQuery1="select *from employee";
	String sqlQuery2="select eid,efname,esal from employee";
	Scanner sc=new Scanner(System.in);
	Connection getCon()
	{
		Connection con=null;
		try
		{
			Class.forName(driver);
			con=DriverManager.getConnection(DBurl,DBname,DBpwd);
			
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
		return con;
	}
	void meth1()
	{
		System.out.println("Printing ResultSet Types & Modes");
		
		System.out.println(ResultSet.TYPE_FORWARD_ONLY);
		System.out.println(ResultSet.TYPE_SCROLL_INSENSITIVE);
		System.out.println(ResultSet.TYPE_SCROLL_SENSITIVE);
		System.out.println(ResultSet.CONCUR_READ_ONLY);
		System.out.println(ResultSet.CONCUR_UPDATABLE);
				
	}
	void meth2()
	{
		System.out.println("Implementing Scrollable ResultSet on Statement ====> ReadOnly\n");
		
		Connection con=getCon();
		try
		{
			Statement stmt=con.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE,ResultSet.CONCUR_READ_ONLY);
			ResultSet rs=stmt.executeQuery(sqlQuery1);
			rs.afterLast();
			while(rs.previous())
			{
				System.out.println(rs.getString(1)+", "+rs.getString(2)+", "+rs.getString(3)+", "+rs.getString(4)+", "+rs.getString(5));
			}
			System.out.println("------------------------");
			while(rs.next()) {
				System.out.println(rs.getString(1)+", "+rs.getString(2)+", "+rs.getString(3)+", "+rs.getString(4)+", "+rs.getString(5));

			}
			System.out.println("-------------------------");
			rs.absolute(-5);
			System.out.println(rs.getString(1)+", "+rs.getString(2)+", "+rs.getString(3)+", "+rs.getString(4)+", "+rs.getString(5));
			System.out.println("-------------------------");

			rs.relative(3);
			System.out.println(rs.getString(1)+", "+rs.getString(2)+", "+rs.getString(3)+", "+rs.getString(4)+", "+rs.getString(5));
			System.out.println("-------------------------");


		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
	}
	void meth3()
	{
		System.out.println("implement Scrollable Resultset on Statement ===> Updatable\n");
		Connection con=getCon();
		try
		{
			java.sql.Statement stmt=con.createStatement(1004, 1008);
			ResultSet rs=stmt.executeQuery(sqlQuery2);
			while (rs.next())
			{
				if("102".equals(rs.getString(1)))
					{
						System.out.println("Inside If Block");
						rs.updateInt("esal", 20000);
						rs.updateRow();
							
						System.out.println("Data Updated!!!!");
						System.out.println("do you want to view [Y/N");
						char choice =sc.nextLine().charAt(0);
						switch(choice)
						{
						case 'Y','y':
						{
							rs.absolute(2);
							System.out.println(rs.getString(2)+" ====>"+rs.getString(3));
							break;
						}
						case 'N','n':
							System.out.println("Thank You!!!");
							System.exit(0);
							break;
						}
											
					}
			}
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
	}
	public static void main(String args[])
	{
		JdbcApp6 obj=new JdbcApp6();
		obj.meth3();
	}
	
	
}




















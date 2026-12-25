package com.pack1;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
//import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;

//import javax.management.RuntimeErrorException;


public class JdbcApp4 
{
	static Scanner sc = new Scanner(System.in);
	static String driver="oracle.jdbc.OracleDriver";
	static String DBurl = "jdbc:oracle:thin:@localhost:1521:FREE";
	static String uname="kotti";
	static String pwd="YOUR_PASSWORD";
	
	static Connection getCon()
	{
		Connection con=null;
		try
		{
			Class.forName(driver);
			 con=DriverManager.getConnection(DBurl, uname, pwd);
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
		return con;
	}
	void connect() 
	{
		try 
		{
			Class.forName(driver);
			Connection con=DriverManager.getConnection(DBurl, uname, pwd);
			Statement stm =con.createStatement();
			ResultSet rs=stm.executeQuery("SELECT * FROM EMPLOYEE");
			while(rs.next())
			{
				System.out.println(rs.getString(1)+" "+rs.getString(2)+" "+rs.getString(3)+" "+rs.getString(4)+" "+rs.getString(5));
			}
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
		
	}
	public void meth2()
	{
		System.out.println("Inserting data into employee table");
		try
		{
			System.out.println("Enter employee id, fname, lname,esal,address in the table");
			String eid=sc.nextLine();
			String elname=sc.nextLine();
			String lname=sc.nextLine();
			int esal=Integer.parseInt(sc.nextLine());
			String eaddress=sc.nextLine();
			
			
			Statement stm = JdbcApp4.getCon().createStatement();
			int rowCount=stm.executeUpdate("INSERT INTO EMPLOYEE VALUES('"+eid+"','"+elname+"','"+lname+"','"+esal+"','"+eaddress+"')");
			if(rowCount==1)
			{
				System.out.println(eid+" record inserted");
				System.out.println("Do you want to see the table [y/n]");
				char choice=sc.nextLine().charAt(0);
				switch(choice)
				{
				case 'Y','y'->new JdbcApp4().connect();
				case 'n','N'->System.out.println("Thanks for entering the data");
				default->System.out.println("Invalid input");
				}
			}
			else
			{
				throw new RuntimeException("Data not insert in the table");
			}
		}
		catch(Exception e)
		{
			System.out.println("Duplicate eid element not allowed ");
			meth2();
		}
	}
	public void meth3()
	{
		System.out.println("Reterive specific data from employee table");
		try
		{
			System.out.println("Enter the eid you want to reterive");
			int eid=sc.nextInt();
			sc.nextLine();   
			
			Statement stm=JdbcApp4.getCon().createStatement();
			ResultSet rs=stm.executeQuery("SELECT * FROM EMPLOYEE WHERE EID='"+eid+"'");
			if(rs.next())
			{
				System.out.println(rs.getString(1)+" "+rs.getString(2)+" "+rs.getString(3)+" "+rs.getString(4)+" "+rs.getString(5));
			}
			else
			{
				System.out.println(eid+" record not found");
			}
			
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
	}
	public void meth4()
	{
		System.out.println("Update salary in the employee table");
		try
		{
			System.out.println("Enter employee salary and employee ID");
			int salary=sc.nextInt();
			int eid=sc.nextInt();
			sc.nextLine();  
			
			Statement stm=JdbcApp4.getCon().createStatement();
			int rowCount=stm.executeUpdate("UPDATE EMPLOYEE SET SAL='"+salary+"' WHERE EID='"+eid+"'");
			if(rowCount==1)
			{
				System.out.println(eid+" record Updated");
				System.out.println("Do you want to see the table [y/n]");
				char choice=sc.nextLine().charAt(0);
				switch(choice)
				{
				case 'Y','y'->new JdbcApp4().connect();
				case 'n','N'->System.out.println("Thanks for updating the data");
				default->System.out.println("Invalid input");
				}
			}
			else
			{
				System.out.println(eid+" record not found, nothing updated");
			}
			
			
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
	}
	public void meth5()
	{
		System.out.println("Delete specific data from employee table ");
		try
		{
			System.out.println("Enter employee ID you want to delete from table");
			int eid=sc.nextInt();
			sc.nextLine();   
			
			Statement stm=JdbcApp4.getCon().createStatement();
			int rowCount=stm.executeUpdate("DELETE FROM EMPLOYEE WHERE EID='"+eid+"'");
			if(rowCount==1)
			{
				System.out.println(eid+" record Deleted");
				System.out.println("Do you want to see the table [y/n]");
				char choice=sc.nextLine().charAt(0);
				switch(choice)
				{
				case 'Y','y'->new JdbcApp4().connect();
				case 'n','N'->System.out.println("Thanks for delete the data");
				default->System.out.println("Invalid input");
				}
			}
			else
			{
				System.out.println(eid+" record not found, nothing deleted");
			}
			
			
			
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
	}
	
	
	public static void main(String[] args) throws ClassNotFoundException {
		JdbcApp4 obj= new JdbcApp4();

		System.out.println("Enter 1 for seeing the data");
		System.out.println("Enter 2 for insert the data");
		System.out.println("Enter 3 for retrive specific data by eid");
		System.out.println("Enter 4 for update the data");
		System.out.println("Enter 5 for delete the data");
		int choice=sc.nextInt();
		sc.nextLine();   
		switch (choice) 
		{
		case 1->obj.connect();
		case 2->obj.meth2();
		case 3->obj.meth3();
		case 4->obj.meth4();
		case 5->obj.meth5();
		default->System.out.println("Invalid Output");
		}
		
	}
}

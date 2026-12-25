package com.pack1;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.Scanner;

public class JdbcApp15 
{
	String driver ="oracle.jdbc.OracleDriver";
	String DBurl ="jdbc:oracle:thin:@localhost:1521:FREE";
	String DBuname = "kotti";
	String DBpwd = "YOUR_PASSWORD";
	
	Scanner sc = new Scanner(System.in);
	Connection getCon()
    {
    	Connection con = null;
    	try
    	{   
    		Class.forName(driver);
    		con=DriverManager.getConnection(DBurl,DBuname,DBpwd);
    		System.out.println("Connection Created!!!");
    	}
    	catch(Exception e)
    	{
    		e.printStackTrace();
    	}
    	return con ;
    }
     
	void meth1()
	{
		System.out.println("Implementing BatchProcessing on Statement");
		
		try
		{
			Connection con =getCon();
			Statement stmt=con.createStatement();
			System.out.println("How many Queries you want to add to the batch ");
			int no_ofQueries=Integer.parseInt(sc.nextLine());
			for(int i=1 ; i<=no_ofQueries ; i++)
			{
				System.out.println("Enter "+i+" query");
				stmt.addBatch(sc.nextLine());
				
			}
			System.out.println("All "+no_ofQueries+" added to the batch");
			int arr[] =stmt.executeBatch();
			for(int data : arr)
				System.out.println("******* "+ data +" *******");
			stmt.clearBatch();
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
	}
	void meth2()
	{
		System.out.println("Implementing PrepareStatement ");
		try
		{
			Connection con=getCon();
			PreparedStatement pstm=con.prepareStatement("insert into emp11 values(?,?)");
			System.out.println("How Many record You Want to insert");
			int noOfQuery =Integer.parseInt(sc.nextLine());
			for(int i=1 ;i<=noOfQuery ;i++)
			{
				System.out.println("Enter "+i+" query");
				pstm.setString(1, "101");
				pstm.setString(2, "mukesh");
				pstm.addBatch();
			}
			System.out.println("All "+noOfQuery+" added to the batch");
			int arr[]=pstm.executeBatch();
			for(int data : arr)
			System.out.println("****** " +data+" *******");
			pstm.clearBatch();
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
	}
	public static void main(String[] args) 
	{
		 new JdbcApp15().meth2();
	}

}
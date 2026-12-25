package com.pack1;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class JdbcApp2 
{

	String driver="oracle.jdbc.OracleDriver";
	String DBurl = "jdbc:oracle:thin:@localhost:1521:FREE";
	String uname="kotti";
	String pwd="YOUR_PASSWORD";
	void connect()
	{
	try
	{
//		Class.forName(driver);
		Connection con=DriverManager.getConnection(DBurl, uname, pwd);
		Statement  stm=con.createStatement();
		ResultSet rs =stm.executeQuery("SELECT * FROM EMPLOYEE");
		while(rs.next())
		{
			System.out.println(rs.getString(1)+"   "+rs.getString(2)+"   "+rs.getString(3)+"   "+rs.getString(4)+"   "+rs.getString(5));
		}
		
	}
	catch(Exception e)
	{
		e.printStackTrace();
	}
	}

	public static void main(String[] args) 
	{
		JdbcApp2 obj = new JdbcApp2();
		obj.connect();
	}
}
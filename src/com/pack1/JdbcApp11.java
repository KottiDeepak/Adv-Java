package com.pack1;

import java.sql.Connection;

public class JdbcApp11 { 
	static String driver= "oracle.jdbc.OracleDriver";
	static String DBurl= "jdbc:oracle:thin:@localhost:1521:FREE";
	static String DBname="kotti";
	static String DBpwd="YOUR_PASSWORD";
	
	void meth1()
	{
		System.out.println("Initializing the Connection Pool");
		ConnectionPool cp=new ConnectionPool(driver, DBurl, DBname, DBpwd);
		cp.con_Initialization();
		
		System.out.println("-------user 1---------");
		Connection con1=cp.con_acquasition();
		System.out.println("After Assigning Connection Object to User 1: "+cp.v.size());
		
		System.out.println("-------user 2---------");
		Connection con2=cp.con_acquasition();
		System.out.println("After Assigning Connection Object to User 2: "+cp.v.size());
		
		System.out.println("-------user 3---------");
		Connection con3=cp.con_acquasition();
		System.out.println("After Assigning Connection Object to User 3: "+cp.v.size());
		
		cp.con_Return(con1);
		cp.con_Return(con2);
		cp.con_Return(con3);
		
	}
	public static void main(String args[])
	{
		new JdbcApp11().meth1();
	}
}

package com.pack1;

import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Vector;

public class ConnectionPool {
	private String driver,dburl,dbuname,dbpwd;
	Vector<Connection>v=new Vector<Connection>();
	public ConnectionPool(String driver, String dburl, String dbuname, String dbpwd) {
		this.driver = driver;
		this.dburl = dburl;
		this.dbuname = dbuname;
		this.dbpwd = dbpwd;
	}
	void con_Initialization()
	{
		System.out.println("Creating '5' Connection Objects");
		System.out.println("Before : "+v.size());
		while(v.size()<5)
		{
			try
			{
				Class.forName(driver);
				Connection con=DriverManager.getConnection(dburl, dbuname, dbpwd);
				v.addElement(con);
				
			}
			catch(Exception e)
			{
				      e.printStackTrace();
			}
		}
		System.out.println("After : "+v.size());
		for(Object data : v) 
			System.out.println(data);
		}
			
	public Connection con_acquasition()
	{
		System.out.println("Assigning a Connection Object");
		Connection con=null;
		con=v.get(0);
		v.remove(0);
		return con;	
	}
	void con_Return(Connection con)
	{
		System.out.println("Adding Connection Object to Vector");
		v.addElement(con);
		System.out.println("After adding the returned Connection ");
		for(Object data: v)
		{
			System.out.println(data);
		}
	}
	
}

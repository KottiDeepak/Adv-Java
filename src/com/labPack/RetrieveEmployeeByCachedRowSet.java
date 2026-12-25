package com.labPack;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import javax.sql.rowset.CachedRowSet;
import javax.sql.rowset.RowSetProvider;

public class RetrieveEmployeeByCachedRowSet {

	static String driver = "oracle.jdbc.OracleDriver";
	static String DBurl = "jdbc:oracle:thin:@localhost:1521:FREE";
	static String uname = "kotti";
	static String pwd = "YOUR_PASSWORD";

	public Connection getConn() {
		Connection con = null;
		try {
			Class.forName(driver);
			con = DriverManager.getConnection(DBurl, uname, pwd);
			System.out.println("Database Connected successfully.");
		} catch (Exception e) {
			e.printStackTrace();
		}
		return con;
	}

	public void display() {
		Connection con = getConn();
		try {
			Statement stm = con.createStatement();
			ResultSet rs = stm.executeQuery("SELECT employee_id, employee_name, salary FROM employee_db");

			CachedRowSet crs = RowSetProvider.newFactory().createCachedRowSet();
			crs.populate(rs);

			rs.close();
			stm.close();
			con.close();
			System.out.println("ResultSet and Connection closed. Reading from CachedRowSet in disconnected mode...");
			System.out.println("------------------------------------------------------------------------");

			while (crs.next()) {
				System.out.println(crs.getInt(1) + " " +crs.getString(2) + " " +crs.getDouble(3));
			}
			System.out.println("------------------------------------------------------------------------");

			crs.close();
			System.out.println("CachedRowSet closed.");
		} 
		catch (Exception e) {
			e.printStackTrace();
		}
	}

	public static void main(String[] args) {
		RetrieveEmployeeByCachedRowSet obj = new RetrieveEmployeeByCachedRowSet();
		obj.display();
	}
}
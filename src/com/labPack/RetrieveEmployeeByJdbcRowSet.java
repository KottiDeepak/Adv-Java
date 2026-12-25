package com.labPack;

import javax.sql.rowset.JdbcRowSet;
import javax.sql.rowset.RowSetFactory;
import javax.sql.rowset.RowSetProvider;

public class RetrieveEmployeeByJdbcRowSet {
	static String driver="oracle.jdbc.OracleDriver";
	static String Dburl = "jdbc:oracle:thin:@localhost:1521:FREE";
	static String uname = "kotti";
	static String pwd = "YOUR_PASSWORD";

	public void display() {
		try {
			RowSetFactory rsf = RowSetProvider.newFactory();
			JdbcRowSet jrs = rsf.createJdbcRowSet();
			
			jrs.setUrl(Dburl);
			jrs.setUsername(uname);
			jrs.setPassword(pwd);
			System.out.println("Database Connected Succesfully.\n");
			
			jrs.setCommand("select * from employee_db");
			jrs.execute();
			
			while(jrs.next()) {
				System.out.println(jrs.getInt(1)+" "+jrs.getString(2)+" "+jrs.getInt(3)+" "+jrs.getString(4)+" "+jrs.getInt(5)+" "+jrs.getString(6));
			}
		} 
		catch (Exception e) {
			e.printStackTrace();
		}
	}
	public static void main(String[] args) {
		RetrieveEmployeeByJdbcRowSet obj = new RetrieveEmployeeByJdbcRowSet();
		obj.display();
	}

}

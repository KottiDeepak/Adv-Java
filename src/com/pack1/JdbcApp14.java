package com.pack1;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.Reader;
import java.sql.Blob;
import java.sql.Clob;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class JdbcApp14 {
 
	static String driver="oracle.jdbc.OracleDriver";
	static String dbUrl="jdbc:oracle:thin:@localhost:1521:FREE";
	static String uName="kotti";
	static String pwd="YOUR_PASSWORD";

    String sqlQuery1="insert into mydata values(?,?)";
    String sqlQuery2="select pic_data from mydata where id=?";
    
    String sqlQuery3="insert into mydata2 values(?,?)";
    String sqlQuery4="select file_data from mydata2 where id=?";
    
    public Connection getCon() {
    	Connection con=null;
    	try
    	{
    		Class.forName(driver);
    		con=DriverManager.getConnection(dbUrl, uName, pwd);
    		System.out.println("Connection created!!!!");
    		
    	}
    	catch(Exception e )
    	{
    		e.printStackTrace();
    	}
    	return con;
    }

    void meth1()
    {
    	System.out.println("inserting image into database.!!");
    	try
    	{
    		Connection con=getCon();
    	PreparedStatement pstmt1=con.prepareStatement(sqlQuery1);
    	pstmt1.setString(1,"101");
    	
    	FileInputStream fis=new FileInputStream("E:\\Mypics\\\\pic1.jpeg");
    	pstmt1.setBlob(2,fis,fis.available());
    	
    	int rowCount=pstmt1.executeUpdate();
    	if(rowCount==0)
    	{
    		throw new RuntimeException("Image not Inserted!!");
    	}
    	else 
    	{
    		System.out.println("Image inserted Successfully.!!!");
    		
    		PreparedStatement pstmt2=con.prepareStatement(sqlQuery2);
    		pstmt2.setString(1, "101");
    		
    		ResultSet rs=pstmt2.executeQuery();
    		FileOutputStream fos=new FileOutputStream("E:\\Mypics\\\\pic2.jpeg");
    		if(rs.next())
    		{
    			Blob b=rs.getBlob(1);
    			byte arr[]=b.getBytes(1,(int)b.length());
    			fos.write(arr);
    			System.out.println("Pic data retreived from database !!!");
    		}
    		else
    		{
    			System.out.println("Reteriving failed...");
    			fis.close();
    			fos.close();
    		}
    	}
    	 	
    	}
    	catch(Exception e )
    	{
    		e.printStackTrace();
    	}
    }
    void meth2()
    {
    	System.out.println("Passing a file into the Database...");
    	try
    	{
    		Connection con=getCon();
        	PreparedStatement pstmt=con.prepareStatement(sqlQuery3);
        	pstmt.setString(1,"102");
        	
        	//FileInputStream fis=new FileInputStream("E:\\Mypics\\\\pic1.jpeg");
        	FileReader fr=new FileReader("E:\\Mypics\\written.txt");
        	pstmt.setClob(2,fr);
        	
        	int rowCount=pstmt.executeUpdate();
        	if(rowCount==0)
        	{
        		throw new RuntimeException("File not Inserted!!");
        	}
        	else 
        	{
        		System.out.println("File inserted Successfully.!!!");
        	}
    	}
    	catch(Exception e)
    	{
    		e.printStackTrace();
    	}
    }
    void meth3()
    {
    	System.out.println("Reteriving the file form the database..");
    	try
    	{
    		Connection con=getCon();
    		PreparedStatement pstm=con.prepareStatement(sqlQuery4);
    		pstm.setString(1, "102");
    		ResultSet rs= pstm.executeQuery();
    		if(rs.next())
    		{
    			Clob b=rs.getClob(1);
    			Reader data=b.getCharacterStream();
    			BufferedReader br=new BufferedReader(data);
    			FileWriter fw=new FileWriter("E:\\Mypics\\written2.txt");
    			String line;
    			while((line=br.readLine())!=null)
    			{
    				fw.write(line);
    				
    			}
    			br.close();
    			fw.close();
    			System.out.println("Clob data Reterived..");	
    		}
    		else
    		{
    			throw new SQLException("Invalid id");
    		}
    	}
    	catch(Exception e)
    	{
    		e.printStackTrace();
    	}
    }
    public static void main(String[] args) {
    JdbcApp14 o=new JdbcApp14();
    //o.meth1(); //executed.
   // o.meth2(); //executed.
    o.meth3();
    	

    }
}


package com.pack1;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Scanner;

public class FoodOrderingSystem {

	static String driver = "oracle.jdbc.OracleDriver";
	static String dbUrl = "jdbc:oracle:thin:@localhost:1521:FREE";
	static String uName = "kotti";
	static String pwd = "YOUR_PASSWORD";

	static String sqlQuery1 = "SELECT * FROM FOOD ORDER BY FOOD_ID";
	static String sqlQuery2 = "SELECT FOOD_NAME, PRICE FROM FOOD WHERE FOOD_ID=?";

	static String orderSqlQuery3 = "INSERT INTO ORDERS " + "(FOOD_ID, QUANTITY, TOTAL_PRICE, PAYMENT_MODE, "
			+ "PAYMENT_AMOUNT, CHANGE_AMOUNT, PAYMENT_STATUS) " + "VALUES (?, ?, ?, ?, ?, ?, ?)";

	static String itemSqlQuery4 = "INSERT INTO ORDER_ITEMS " + "(ORDER_ID, FOOD_ID, QUANTITY, ITEM_PRICE) "
			+ "VALUES (?, ?, ?, ?)";

	static String sqlQuery5 = "SELECT o.ORDER_ID, f.FOOD_NAME, oi.QUANTITY, "
			+ "oi.ITEM_PRICE, o.TOTAL_PRICE, o.PAYMENT_MODE, " + "o.PAYMENT_AMOUNT, o.CHANGE_AMOUNT, o.PAYMENT_STATUS "
			+ "FROM ORDERS o " + "JOIN ORDER_ITEMS oi ON o.ORDER_ID = oi.ORDER_ID "
			+ "JOIN FOOD f ON oi.FOOD_ID = f.FOOD_ID " + "ORDER BY o.ORDER_ID, oi.ORDER_ITEM_ID";

	static Connection con;
	static Scanner sc = new Scanner(System.in);

	static class OrderItem {
		int foodId, quantity;
		String foodName;
		double price;

		OrderItem(int foodId, String foodName, int quantity, double price) {
			this.foodId = foodId;
			this.foodName = foodName;
			this.quantity = quantity;
			this.price = price;
		}

		double getTotal() {
			return quantity * price;
		}
	}

	// Establish Oracle database connection
	static  Connection connect() {
		try {
			Class.forName(driver);
			con = DriverManager.getConnection(dbUrl, uName, pwd);
			System.out.println("Connection created!!!!");

		} catch (Exception e) {
			e.printStackTrace();
		}
	
		System.out.println("Database Connected Successfully!");
		return connect();
	}

	// Main menu
	static void menu() throws Exception {
		int choice;
		
		do {
			System.out.println("\n===== FOOD ORDERING SYSTEM =====");
			System.out.println("1. Display Food Items");
			System.out.println("2. Place New Order");
			System.out.println("3. View All Orders");
			System.out.println("4. Exit");

			choice = readInt("Enter your choice: ");

			switch (choice) {
			case 1:
				displayFoodItems();
				break;

			case 2:
				placeOrder();
				break;

			case 3:
				viewAllOrders();
				break;

			case 4:
				System.out.println("Thank you! Visit Again.");
				break;

			default:
				System.out.println("Invalid Choice!");
			}

		} while (choice != 4);
	}

	// Display available food items
	static void displayFoodItems() throws SQLException {

		try {
			PreparedStatement ps = con.prepareStatement(sqlQuery1);
			ResultSet rs = ps.executeQuery();
			System.out.println("\n========== FOOD ITEMS ==========");
			System.out.printf("%-10s %-20s %s%n", "Food ID", "Food Name", "Price");

			while (rs.next()) {
				System.out.printf("%-10d %-20s Rs.%.2f%n", rs.getInt("FOOD_ID"), rs.getString("FOOD_NAME"),
						rs.getDouble("PRICE"));
			}
		}
		catch(SQLException e )
		{
			e.printStackTrace();
		}
	}

	// Take multiple food items from customer
	static void placeOrder() throws Exception {
		ArrayList<OrderItem> items = new ArrayList<>();
		double grandTotal = 0;

		while (true) {
			displayFoodItems();

			int id = readInt("\nEnter Food ID: ");
			int quantity = readInt("Enter Quantity: ");

			if (quantity <= 0) {
				System.out.println("Quantity must be greater than zero.");
				continue;
			}

			try (PreparedStatement ps = con.prepareStatement(sqlQuery2)) {
				ps.setInt(1, id);

				try (ResultSet rs = ps.executeQuery()) {
					if (rs.next()) {
						OrderItem item = new OrderItem(id, rs.getString("FOOD_NAME"), quantity, rs.getDouble("PRICE"));

						items.add(item);
						grandTotal += item.getTotal();

						System.out.println("Item Added Successfully!");
					} else {
						System.out.println("Invalid Food ID!");
						continue;
					}
				}
			}

			System.out.print("\nDo you want to order another food item? (Y/N): ");
			String answer = sc.nextLine().trim();

			if (answer.equalsIgnoreCase("N"))
				break;

			if (!answer.equalsIgnoreCase("Y")) {
				System.out.println("Please enter Y or N.");
			}
		}

		if (items.isEmpty()) {
			System.out.println("No items selected.");
			return;
		}

		// Display combined bill
		displayBill(items, grandTotal);

		// Complete payment before saving the order
		System.out.println("\nSelect Payment Method:");
		System.out.println("1. Cash");
		System.out.println("2. Online");

		int choice = readInt("Enter choice: ");

		String paymentMode;
		double paymentAmount = 0;
		double changeAmount = 0;

		if (choice == 1) {
			paymentMode = "Cash";

			while (paymentAmount < grandTotal) {
				double amount = readDouble(
						"Enter cash amount (Remaining Rs." + String.format("%.2f", grandTotal - paymentAmount) + "): ");

				if (amount <= 0) {
					System.out.println("Enter a valid amount.");
					continue;
				}

				paymentAmount += amount;

				if (paymentAmount < grandTotal) {
					System.out.println(
							"Insufficient amount! Remaining: Rs." + String.format("%.2f", grandTotal - paymentAmount));
				}
			}

			changeAmount = paymentAmount - grandTotal;

		} else if (choice == 2) {
			paymentMode = "Online";

			while (true) {
				paymentAmount = readDouble(
						"Enter exact online payment amount Rs." + String.format("%.2f", grandTotal) + ": ");

				if (paymentAmount <= 0) {
					System.out.println("Enter a valid amount.");
				} else if (paymentAmount < grandTotal) {
					System.out.println(
							"Insufficient payment! Remaining: Rs." + String.format("%.2f", grandTotal - paymentAmount));
				} else if (paymentAmount > grandTotal) {
					System.out.println("Overpayment is not accepted.");
				} else {
					break;
				}
			}

		} else {
			System.out.println("Invalid Payment Method!");
			return;
		}

		// Save order and all its items in one transaction
		saveOrder(items, grandTotal, paymentMode, paymentAmount, changeAmount);
	}

	// Display final bill
	static void displayBill(ArrayList<OrderItem> items, double total) {
		System.out.println("\n========== FINAL BILL ==========");

		System.out.printf("%-20s %-10s %-10s %s%n", "Food Name", "Quantity", "Price", "Total");

		for (OrderItem item : items) {
			System.out.printf("%-20s %-10d %-10.2f %.2f%n", item.foodName, item.quantity, item.price, item.getTotal());
		}

		System.out.println("---------------------------------------");
		System.out.printf("Grand Total: Rs.%.2f%n", total);
	}

	// Insert one order and multiple order items
	static void saveOrder(ArrayList<OrderItem> items, double total, String mode, double paid, double change)
			throws SQLException {

		try {
			con.setAutoCommit(false);

			int orderId;

			// Create one main order and retrieve its generated ID
			try (PreparedStatement ps = con.prepareStatement(orderSqlQuery3, new String[] { "ORDER_ID" })) {

				// Existing ORDERS table requires FOOD_ID and QUANTITY.
				// Store the first selected item in these legacy columns.
				ps.setInt(1, items.get(0).foodId);
				ps.setInt(2, items.get(0).quantity);
				ps.setDouble(3, total);
				ps.setString(4, mode);
				ps.setDouble(5, paid);
				ps.setDouble(6, change);
				ps.setString(7, "PAID");

				ps.executeUpdate();

				try (ResultSet keys = ps.getGeneratedKeys()) {
					if (keys.next()) {
						orderId = keys.getInt(1);
					} else {
						throw new SQLException("Order ID was not generated.");
					}
				}
			}

			// Store every selected food item under the same order ID
			try (PreparedStatement ps = con.prepareStatement(itemSqlQuery4)) {

				for (OrderItem item : items) {
					ps.setInt(1, orderId);
					ps.setInt(2, item.foodId);
					ps.setInt(3, item.quantity);
					ps.setDouble(4, item.price);

					ps.addBatch();
				}

				ps.executeBatch();
			}

			// Save all database changes together
			con.commit();

			System.out.println("\n========== ORDER CONFIRMED ==========");
			System.out.println("Order ID: " + orderId);
			System.out.printf("Total Amount: Rs.%.2f%n", total);
			System.out.println("Payment Mode: " + mode);
			System.out.println("Payment Status: PAID");

			if (change > 0) {
				System.out.printf("Your change of Rs.%.2f has been returned.%n", change);
			}

			System.out.println("Thank you for ordering!");
			System.out.println("Visit Again!");

		} catch (SQLException e) {
			con.rollback();
			System.out.println("Order could not be saved: " + e.getMessage());

		} finally {
			con.setAutoCommit(true);
		}
	}

	// Display all orders with their food items
	static void viewAllOrders() throws SQLException {

		try (PreparedStatement ps = con.prepareStatement(sqlQuery5); ResultSet rs = ps.executeQuery()) {

			int previousId = -1;
			boolean found = false;

			while (rs.next()) {
				found = true;

				int id = rs.getInt("ORDER_ID");

				if (id != previousId) {
					if (previousId != -1)
						System.out.println("--------------------------------");

					System.out.println("\n========== ORDER DETAILS ==========");
					System.out.println("Order ID: " + id);
					System.out.println("Payment Mode: " + rs.getString("PAYMENT_MODE"));
					System.out.printf("Grand Total: Rs.%.2f%n", rs.getDouble("TOTAL_PRICE"));
					System.out.printf("Payment Amount: Rs.%.2f%n", rs.getDouble("PAYMENT_AMOUNT"));
					System.out.printf("Change: Rs.%.2f%n", rs.getDouble("CHANGE_AMOUNT"));
					System.out.println("Status: " + rs.getString("PAYMENT_STATUS"));
					System.out.println("\nItems:");

					previousId = id;
				}

				System.out.printf("%-20s Qty: %-5d Price: Rs.%.2f%n", rs.getString("FOOD_NAME"), rs.getInt("QUANTITY"),
						rs.getDouble("ITEM_PRICE"));
			}

			if (!found)
				System.out.println("No orders found.");
		}
	}

	// Read integer input safely
	static int readInt(String message) {
		while (true) {
			try {
				System.out.print(message);
				return Integer.parseInt(sc.nextLine().trim());
			} catch (NumberFormatException e) {
				System.out.println("Please enter a valid number.");
			}
		}
	}

	// Read decimal input safely
	static double readDouble(String message) {
		while (true) {
			try {
				System.out.print(message);
				return Double.parseDouble(sc.nextLine().trim());
			} catch (NumberFormatException e) {
				System.out.println("Please enter a valid amount.");
			}
		}
	}

	public static void main(String[] args) { 
		try {
			connect();
			menu();
		} catch (Exception e) {
			System.out.println("Error: " + e.getMessage());
		} finally {
			try {
				if (con != null)
					con.close();
			} catch (SQLException e) {
				System.out.println(e.getMessage());
			}
		}
	}
}
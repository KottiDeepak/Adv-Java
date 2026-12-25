
package com.pack1;

// Import JDBC classes to connect Java with Oracle Database
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Savepoint;
// Import Scanner to take input from the user
import java.util.Scanner;
// Import UUID to generate unique booking IDs
import java.util.UUID;

public class JdbcApp9 { //MovieTicketBooking {

	// Creating Scanner object for user input
	static Scanner sc = new Scanner(System.in);

	// Oracle database connection details
	static String driver = "oracle.jdbc.OracleDriver";
	static String DBurl = "jdbc:oracle:thin:@localhost:1521:FREE";
	static String DBname = "kotti";
	static String DBpwd = "YOUR_PASSWORD";

	// METHOD 1: ESTABLISH DATABASE CONNECTION

	static   Connection getCon() throws Exception {

		// Load Oracle JDBC driver
		Class.forName(driver);

		// Connect Java application to Oracle database
		Connection con = DriverManager.getConnection(DBurl, DBname, DBpwd);

		// Return the database connection
		return con;
	}

	// METHOD 2: GENERATE BOOKING ID

	static String getBookingId() {

		// Generate a random unique ID
		String id = UUID.randomUUID().toString();

		// Remove hyphens and take 9 characters
		id = id.replace("-", "").substring(0, 9);

		// Add B at the beginning of the booking ID
		return "B" + id.toUpperCase();
	}

	// METHOD 3: BOOK MOVIE TICKET

	static void bookTicket(String movieId, String customerId, int seatNumber) {

		Connection con = null;

		try {

			// Establish database connection
			con = getCon();

			// Disable automatic commit
			// We will save changes manually using commit()
			con.setAutoCommit(false);

			// Check whether the movie exists
			// FOR UPDATE locks this movie row during booking
			String query = "SELECT AVAILABLE_SEATS, TOTAL_SEATS FROM MOVIE_SEAT_AVAILABILITY WHERE MOVIE_ID=? FOR UPDATE";

			PreparedStatement ps = con.prepareStatement(query);

			ps.setString(1, movieId);

			ResultSet rs = ps.executeQuery();

			// Check whether movie ID exists
			if (!rs.next()) {

				System.out.println("Movie ID not found!");

				con.rollback();
				return;
			}

			// Get available seats and total seats
			int availableSeats = rs.getInt("AVAILABLE_SEATS");
			int totalSeats = rs.getInt("TOTAL_SEATS");

			// Validate seat number
			if (seatNumber <= 0 || seatNumber > totalSeats) {

				System.out.println("Invalid seat number!");

				con.rollback();
				return;
			}

			// Check whether seats are available
			if (availableSeats <= 0) {

				System.out.println("No seats available!");

				con.rollback();
				return;
			}

			// Check whether the selected seat is already booked
			String checkQuery = "SELECT COUNT(*) FROM MOVIE_BOOKING_DETAILS WHERE MOVIE_ID=? AND SEAT_NUMBER=? AND STATUS IN ('Pending Payment','Confirmed')";

			PreparedStatement check = con.prepareStatement(checkQuery);

			check.setString(1, movieId);
			check.setInt(2, seatNumber);

			ResultSet rs1 = check.executeQuery();

			rs1.next();

			// If count is greater than zero, seat is already booked
			if (rs1.getInt(1) > 0) {

				System.out.println("This seat is already booked!");

				con.rollback();
				return;
			}

			// Create savepoint before making database changes
		//	Savepoint sp = con.setSavepoint();

			// Generate booking ID
			String bookingId = getBookingId();

			// Reduce available seats by one
			String updateQuery = "UPDATE MOVIE_SEAT_AVAILABILITY SET AVAILABLE_SEATS=AVAILABLE_SEATS-1 WHERE MOVIE_ID=?";

			PreparedStatement update = con.prepareStatement(updateQuery);

			update.setString(1, movieId);

			update.executeUpdate();

			// Insert booking details into booking table
			String insertQuery = "INSERT INTO MOVIE_BOOKING_DETAILS VALUES(?,?,?,?,?)";

			PreparedStatement insert = con.prepareStatement(insertQuery);

			insert.setString(1, bookingId);
			insert.setString(2, movieId);
			insert.setString(3, customerId);
			insert.setInt(4, seatNumber);
			insert.setString(5, "Pending Payment");

			insert.executeUpdate();

			// Save all database changes permanently
			con.commit();

			System.out.println("Ticket booked successfully!");
			System.out.println("Booking ID: " + bookingId);
			System.out.println("Status: Pending Payment");

		} catch (Exception e) {

			try {

				// If an error occurs, undo changes
				if (con != null) {
					con.rollback();
				}

			} catch (Exception ex) {
				System.out.println(ex);
			}

			System.out.println("Booking failed: " + e.getMessage());

		} finally {

			// Close database connection
			try {
				if (con != null) {
					con.close();
				}
			} catch (Exception e) {
				System.out.println(e);
			}
		}
	}

	// METHOD 4: CHECK MOVIE SEAT AVAILABILITY

	static void checkAvailability(String movieId) {

		try {

			// Connect to database
			Connection con = getCon();

			// Get movie name and available seats
			String query = "SELECT MOVIE_NAME, AVAILABLE_SEATS FROM MOVIE_SEAT_AVAILABILITY WHERE MOVIE_ID=?";

			PreparedStatement ps = con.prepareStatement(query);

			ps.setString(1, movieId);

			ResultSet rs = ps.executeQuery();

			// Check whether movie exists
			if (rs.next()) {

				System.out.println("Movie Name: " + rs.getString("MOVIE_NAME"));

				System.out.println("Available Seats: " + rs.getInt("AVAILABLE_SEATS"));

			} else {

				System.out.println("Movie ID not found!");
			}

			// Close connection
			con.close();

		} catch (Exception e) {

			System.out.println("Error: " + e.getMessage());
		}
	}

	// METHOD 5: HANDLE CUSTOMER PAYMENT

	static void handlePayment(String bookingId, String customerId) {

		Connection con = null;

		try {

			// Connect to database
			con = getCon();

			// Disable automatic commit
			con.setAutoCommit(false);

			// Find booking using booking ID and customer ID
			String query = "SELECT MOVIE_ID, STATUS FROM MOVIE_BOOKING_DETAILS WHERE BOOKING_ID=? AND CUSTOMER_ID=? FOR UPDATE";

			PreparedStatement ps = con.prepareStatement(query);

			ps.setString(1, bookingId);
			ps.setString(2, customerId);

			ResultSet rs = ps.executeQuery();

			// Check whether booking exists
			if (!rs.next()) {

				System.out.println("Booking not found!");

				con.rollback();
				return;
			}

			// Get movie ID and booking status
			String movieId = rs.getString("MOVIE_ID");

			String status = rs.getString("STATUS");

			// Payment is allowed only for pending bookings
			if (!status.equalsIgnoreCase("Pending Payment")) {

				System.out.println("Booking is not pending payment!");

				con.rollback();
				return;
			}

			// Get customer payment status
			String paymentQuery = "SELECT PAYMENT_STATUS FROM CUSTOMER_PAYMENT WHERE CUSTOMER_ID=?";

			PreparedStatement payment = con.prepareStatement(paymentQuery);

			payment.setString(1, customerId);

			ResultSet rs1 = payment.executeQuery();

			// Check whether customer payment record exists
			if (!rs1.next()) {

				System.out.println("Customer payment record not found!");

				con.rollback();
				return;
			}

			// Get payment status
			String paymentStatus = rs1.getString("PAYMENT_STATUS");

			// If payment is successful
			if (paymentStatus.equalsIgnoreCase("Success")) {

				// Update booking status to Confirmed
				String updateQuery = "UPDATE MOVIE_BOOKING_DETAILS SET STATUS='Confirmed' WHERE BOOKING_ID=?";

				PreparedStatement update = con.prepareStatement(updateQuery);

				update.setString(1, bookingId);

				update.executeUpdate();

				// Save changes permanently
				con.commit();

				System.out.println("Payment successful!");
				System.out.println("Booking confirmed!");

				// If payment fails
			} else if (paymentStatus.equalsIgnoreCase("Failed")) {

				// Create savepoint before updating the booking
				Savepoint sp = con.setSavepoint();

				// Roll back to savepoint
				con.rollback(sp);

				// Return the seat to movie availability
				String seatQuery = "UPDATE MOVIE_SEAT_AVAILABILITY SET AVAILABLE_SEATS=AVAILABLE_SEATS+1 WHERE MOVIE_ID=?";

				PreparedStatement seat = con.prepareStatement(seatQuery);

				seat.setString(1, movieId);

				seat.executeUpdate();

				// Change booking status to Payment Failed
				String updateQuery = "UPDATE MOVIE_BOOKING_DETAILS SET STATUS='Payment Failed' WHERE BOOKING_ID=?";

				PreparedStatement update = con.prepareStatement(updateQuery);

				update.setString(1, bookingId);

				update.executeUpdate();

				// Save changes permanently
				con.commit();

				System.out.println("Payment failed!");
				System.out.println("Booking not confirmed.");
				System.out.println("Seat released successfully!");

			} else {

				System.out.println("Invalid payment status!");

				con.rollback();
			}

		} catch (Exception e) {

			try {
				if (con != null) {
					con.rollback();
				}
			} catch (Exception ex) {
				System.out.println(ex);
			}

			System.out.println("Payment error: " + e.getMessage());

		} finally {

			// Close database connection
			try {
				if (con != null) {
					con.close();
				}
			} catch (Exception e) {
				System.out.println(e);
			}
		}
	}

	// METHOD 6: CANCEL MOVIE TICKET

	static void cancelTicket(String bookingId, String customerId) {

		Connection con = null;

		try {

			// Connect to database
			con = getCon();

			// Disable automatic commit
			con.setAutoCommit(false);

			// Find booking details
			String query = "SELECT MOVIE_ID, STATUS FROM MOVIE_BOOKING_DETAILS WHERE BOOKING_ID=? AND CUSTOMER_ID=? FOR UPDATE";

			PreparedStatement ps = con.prepareStatement(query);

			ps.setString(1, bookingId);
			ps.setString(2, customerId);

			ResultSet rs = ps.executeQuery();

			// Check whether booking exists
			if (!rs.next()) {

				System.out.println("Booking not found!");

				con.rollback();
				return;
			}

			// Get movie ID and booking status
			String movieId = rs.getString("MOVIE_ID");

			String status = rs.getString("STATUS");

			// Check whether ticket is already cancelled
			if (status.equalsIgnoreCase("Cancelled")) {

				System.out.println("Ticket already cancelled!");

				con.rollback();
				return;
			}

			// If ticket is confirmed, cancel it and restore the seat
			if (status.equalsIgnoreCase("Confirmed")) {

				String updateQuery = "UPDATE MOVIE_BOOKING_DETAILS SET STATUS='Cancelled' WHERE BOOKING_ID=?";

				PreparedStatement update = con.prepareStatement(updateQuery);

				update.setString(1, bookingId);

				update.executeUpdate();

				// Increase available seats by one
				String seatQuery = "UPDATE MOVIE_SEAT_AVAILABILITY SET AVAILABLE_SEATS=AVAILABLE_SEATS+1 WHERE MOVIE_ID=?";

				PreparedStatement seat = con.prepareStatement(seatQuery);

				seat.setString(1, movieId);

				seat.executeUpdate();

				// If ticket is still pending, delete booking and restore seat
			} else if (status.equalsIgnoreCase("Pending Payment")) {

				String deleteQuery = "DELETE FROM MOVIE_BOOKING_DETAILS WHERE BOOKING_ID=?";

				PreparedStatement delete = con.prepareStatement(deleteQuery);

				delete.setString(1, bookingId);

				delete.executeUpdate();

				// Return the seat to availability
				String seatQuery = "UPDATE MOVIE_SEAT_AVAILABILITY SET AVAILABLE_SEATS=AVAILABLE_SEATS+1 WHERE MOVIE_ID=?";

				PreparedStatement seat = con.prepareStatement(seatQuery);

				seat.setString(1, movieId);

				seat.executeUpdate();

				// Payment failed already returned the seat
			} else if (status.equalsIgnoreCase("Payment Failed")) {

				String deleteQuery = "DELETE FROM MOVIE_BOOKING_DETAILS WHERE BOOKING_ID=?";

				PreparedStatement delete = con.prepareStatement(deleteQuery);

				delete.setString(1, bookingId);

				delete.executeUpdate();

			} else {

				System.out.println("Invalid booking status!");

				con.rollback();
				return;
			}

			// Save cancellation changes permanently
			con.commit();

			System.out.println("Ticket cancelled successfully!");
			System.out.println("Seat availability updated!");

		} catch (Exception e) {

			try {
				if (con != null) {
					con.rollback();
				}
			} catch (Exception ex) {
				System.out.println(ex);
			}

			System.out.println("Cancellation failed: " + e.getMessage());

		} finally {

			// Close database connection
			try {
				if (con != null) {
					con.close();
				}
			} catch (Exception e) {
				System.out.println(e);
			}
		}
	}

	// MAIN METHOD: PROGRAM EXECUTION STARTS HERE

	public static void main(String[] args) {

		// Repeat menu until the user chooses Exit
		while (true) {

			System.out.println("\n===== MOVIE TICKET BOOKING SYSTEM =====");

			System.out.println("1. Book Movie Ticket");
			System.out.println("2. Check Available Seats");
			System.out.println("3. Handle Payment");
			System.out.println("4. Cancel Ticket");
			System.out.println("5. Exit");

			System.out.print("Enter Your Choice: ");

			// Check whether user entered a number
			if (!sc.hasNextInt()) {

				System.out.println("Invalid input! Enter numbers only.");

				sc.next();
				continue;
			}

			int choice = sc.nextInt();

			// Perform operation according to user choice
			switch (choice) {

			case 1:

				// Take movie ID
				System.out.print("Enter Movie ID: ");
				String movieId = sc.next();

				// Take customer ID
				System.out.print("Enter Customer ID: ");
				String customerId = sc.next();

				// Take seat number
				System.out.print("Enter Seat Number: ");

				if (!sc.hasNextInt()) {

					System.out.println("Seat number must be numeric!");

					sc.next();
					break;
				}

				int seatNumber = sc.nextInt();

				// Validate ID lengths
				if (movieId.length() > 7 || customerId.length() > 5) {

					System.out.println("Invalid Movie ID or Customer ID length!");

					break;
				}

				// Call booking method
				bookTicket(movieId, customerId, seatNumber);

				break;

			case 2:

				System.out.print("Enter Movie ID: ");

				movieId = sc.next();

				// Check movie ID length
				if (movieId.length() > 7) {

					System.out.println("Movie ID is too long!");

					break;
				}

				// Call availability method
				checkAvailability(movieId);

				break;

			case 3:

				System.out.print("Enter Booking ID: ");

				String bookingId = sc.next();

				System.out.print("Enter Customer ID: ");

				customerId = sc.next();

				// Validate ID lengths
				if (bookingId.length() > 10 || customerId.length() > 5) {

					System.out.println("Invalid Booking ID or Customer ID!");

					break;
				}

				// Call payment method
				handlePayment(bookingId, customerId);

				break;

			case 4:

				System.out.print("Enter Booking ID: ");

				bookingId = sc.next();

				System.out.print("Enter Customer ID: ");

				customerId = sc.next();

				// Validate ID lengths
				if (bookingId.length() > 10 || customerId.length() > 5) {

					System.out.println("Invalid Booking ID or Customer ID!");

					break;
				}

				// Call cancellation method
				cancelTicket(bookingId, customerId);

				break;

			case 5:

				// Stop the program
				System.out.println("Thank you for using Movie Ticket Booking System!");

				return;

			default:

				// Display message for invalid menu choice
				System.out.println("Invalid choice! Enter between 1 and 5.");
			}
		}
	}
}

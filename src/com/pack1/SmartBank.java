package com.pack1;

import java.sql.*;
import java.util.*;
import java.security.*;
import java.sql.Timestamp;

import javax.crypto.*;
import javax.crypto.spec.*;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class SmartBank {

	static Scanner sc = new Scanner(System.in);
	static Connection con;

	static String driver = "oracle.jdbc.OracleDriver";
	static String dbUrl = "jdbc:oracle:thin:@localhost:1521:FREE";
	static String uName = "kotti";
	static String pwd = "YOUR_PASSWORD";

	static String customerId;
	static String accountNo;
	static String adminId;

	static final int ITERATIONS = 120000;
	static final int KEY_LENGTH = 256;

	// Reads the encryption and HMAC keys from environment variables.
	static byte[] getKey(String name) {
		String value = System.getenv(name);
		if (value == null || value.trim().isEmpty()) {
			throw new IllegalStateException(name + " environment variable is missing.");
		}
		return Base64.getDecoder().decode(value);
	}

	// Establishes the Oracle database connection.
	static void connectDatabase() {
		try {
			Class.forName("oracle.jdbc.OracleDriver");
			con = DriverManager.getConnection(dbUrl, uName, pwd);
			con.setAutoCommit(true);
			System.out.println("Database connected successfully!");
		} catch (Exception e) {
			System.out.println("Database connection failed: " + e.getMessage());
		}
	}

	// Starts the application and opens the main menu.
	public static void main(String[] args) {
		connectDatabase();

		if (con != null) {
			mainMenu();
			try {
				con.close();
			} catch (SQLException e) {
				System.out.println(e.getMessage());
			}
		}
	}

	// Displays the main menu and navigates to the selected module.
	static void mainMenu() {
		int choice;

		do {
			System.out.println("\n========== SMARTBANK ==========");
			System.out.println("1. Customer Registration");
			System.out.println("2. Customer Login");
			System.out.println("3. Admin Login");
			System.out.println("4. Initial Admin Setup");
			System.out.println("5. Exit");
			System.out.print("Enter choice: ");

			choice = readInt();

			switch (choice) {
			case 1:
				customerRegistration();
				break;
			case 2:
				customerLogin();
				break;
			case 3:
				adminLogin();
				break;
			case 4:
				initialAdminSetup();
				break;
			case 5:
				System.out.println("Thank you for using SmartBank!");
				break;
			default:
				System.out.println("Invalid choice!");
			}
		} while (choice != 5);
	}

	// Reads an integer safely without terminating the program on invalid input.
	static int readInt() {
		while (true) {
			try {
				return Integer.parseInt(sc.nextLine().trim());
			} catch (NumberFormatException e) {
				System.out.print("Enter a valid number: ");
			}
		}
	}

	// Reads a positive monetary amount from the user.
	static double readAmount() {
		while (true) {
			try {
				double amount = Double.parseDouble(sc.nextLine().trim());
				if (Double.isFinite(amount) && amount > 0 && amount <= 9999999999999.99) {
					return amount;
				}
			} catch (NumberFormatException e) {
				// Ask again.
			}
			System.out.print("Enter a valid positive amount: ");
		}
	}

	// Generates a unique identifier for customers, accounts and transactions.
	static String generateId(String prefix) {
		return prefix + UUID.randomUUID().toString().replace("-", "").substring(0, 15).toUpperCase();
	}

	// Creates a salted PBKDF2 hash for a PIN or password.
	static String hashPassword(String password, String salt) throws Exception {
		PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt.getBytes(StandardCharsets.UTF_8), ITERATIONS,
				KEY_LENGTH);

		SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
		byte[] hash = factory.generateSecret(spec).getEncoded();
		spec.clearPassword();

		return Base64.getEncoder().encodeToString(hash);
	}

	// Generates a random salt for password hashing.
	static String generateSalt() {
		byte[] salt = new byte[32];
		new SecureRandom().nextBytes(salt);
		return Base64.getEncoder().encodeToString(salt);
	}

	// Checks a password against its stored salted hash.
	static boolean verifyPassword(String password, String salt, String storedHash) throws Exception {
		byte[] actual = Base64.getDecoder().decode(hashPassword(password, salt));
		byte[] expected = Base64.getDecoder().decode(storedHash);
		return MessageDigest.isEqual(actual, expected);
	}

	// Encrypts Aadhaar and PAN using AES-GCM authenticated encryption.
	static String encryptData(String value) throws Exception {
		byte[] key = getKey("SMARTBANK_AES_KEY");
		if (key.length != 16 && key.length != 24 && key.length != 32) {
			throw new IllegalStateException("AES key must be 16, 24 or 32 bytes.");
		}

		byte[] nonce = new byte[12];
		new SecureRandom().nextBytes(nonce);

		Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
		cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(key, "AES"), new GCMParameterSpec(128, nonce));

		byte[] encrypted = cipher.doFinal(value.getBytes(StandardCharsets.UTF_8));
		byte[] result = new byte[nonce.length + encrypted.length];

		System.arraycopy(nonce, 0, result, 0, nonce.length);
		System.arraycopy(encrypted, 0, result, nonce.length, encrypted.length);

		return Base64.getEncoder().encodeToString(result);
	}

	// Generates a keyed HMAC token for duplicate detection of sensitive identity
	// numbers.
	static String generateToken(String value) throws Exception {
		byte[] key = getKey("SMARTBANK_HMAC_KEY");

		Mac mac = Mac.getInstance("HmacSHA256");
		mac.init(new SecretKeySpec(key, "HmacSHA256"));

		byte[] result = mac.doFinal(value.trim().toUpperCase().getBytes(StandardCharsets.UTF_8));
		return Base64.getEncoder().encodeToString(result);
	}

	// Records customer and administrator activities in the audit table.
	static void audit(String type, String id, String action, String acc, String result, String details) {
		String sql = "INSERT INTO AUDIT_LOG " + "(USER_TYPE, USER_ID, ACTION, ACCOUNT_NO, RESULT, DETAILS) "
				+ "VALUES (?, ?, ?, ?, ?, ?)";

		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, type);
			ps.setString(2, id);
			ps.setString(3, action);

			if (acc == null) {
				ps.setNull(4, Types.VARCHAR);
			} else {
				ps.setString(4, acc);
			}

			ps.setString(5, result);
			ps.setString(6, details);
			ps.executeUpdate();
		} catch (SQLException e) {
			System.out.println("Audit logging failed: " + e.getMessage());
		}
	}

	// Registers a new customer and creates the customer's bank account.
	static void customerRegistration() {
		try {
			System.out.println("\n===== CUSTOMER REGISTRATION =====");

			System.out.print("Customer name: ");
			String name = sc.nextLine().trim();

			System.out.print("Date of birth (YYYY-MM-DD): ");
			String dob = sc.nextLine().trim();

			System.out.print("Mobile: ");
			String mobile = sc.nextLine().trim();

			System.out.print("Email: ");
			String email = sc.nextLine().trim();

			System.out.print("Address: ");
			String address = sc.nextLine().trim();

			System.out.print("Aadhaar number: ");
			String aadhaar = sc.nextLine().trim();

			System.out.print("PAN number: ");
			String pan = sc.nextLine().trim();

			System.out.print("Create 4-digit PIN: ");
			String pin = sc.nextLine().trim();

			System.out.print("Initial deposit: ");
			double amount = readAmount();

			if (name.isEmpty() || address.isEmpty() || !dob.matches("\\d{4}-\\d{2}-\\d{2}")
					|| !mobile.matches("\\d{10}") || !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
					|| !aadhaar.matches("\\d{12}") || !pan.matches("[A-Za-z]{5}[0-9]{4}[A-Za-z]")
					|| !pin.matches("\\d{4}")) {
				System.out.println("Invalid registration details!");
				return;
			}

			java.sql.Date date = java.sql.Date.valueOf(dob);

			String newCustomerId = generateId("CUS");
			String newAccountNo = generateId("ACC");
			String salt = generateSalt();
			String pinHash = hashPassword(pin, salt);

			String aadhaarEnc = encryptData(aadhaar);
			String aadhaarToken = generateToken(aadhaar);
			String panEnc = encryptData(pan);
			String panToken = generateToken(pan);

			con.setAutoCommit(false);

			String customerSql = "INSERT INTO CUSTOMER " + "(CUSTOMER_ID, CUSTOMER_NAME, DOB, MOBILE, EMAIL, ADDRESS, "
					+ "AADHAAR_ENC, AADHAAR_TOKEN, PAN_ENC, PAN_TOKEN) " + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

			try (PreparedStatement ps = con.prepareStatement(customerSql)) {
				ps.setString(1, newCustomerId);
				ps.setString(2, name);
				ps.setDate(3, date);
				ps.setString(4, mobile);
				ps.setString(5, email);
				ps.setString(6, address);
				ps.setString(7, aadhaarEnc);
				ps.setString(8, aadhaarToken);
				ps.setString(9, panEnc);
				ps.setString(10, panToken);
				ps.executeUpdate();
			}

			String accountSql = "INSERT INTO ACCOUNT " + "(ACCOUNT_NO, CUSTOMER_ID, PIN_HASH, PIN_SALT, BALANCE) "
					+ "VALUES (?, ?, ?, ?, ?)";

			try (PreparedStatement ps = con.prepareStatement(accountSql)) {
				ps.setString(1, newAccountNo);
				ps.setString(2, newCustomerId);
				ps.setString(3, pinHash);
				ps.setString(4, salt);
				ps.setDouble(5, amount);
				ps.executeUpdate();
			}

			insertTransaction(newAccountNo, null, "DEPOSIT", "CREDIT", amount, amount, "Initial deposit");

			con.commit();

			System.out.println("\nRegistration successful!");
			System.out.println("Customer ID: " + newCustomerId);
			System.out.println("Account Number: " + newAccountNo);

			audit("CUSTOMER", newCustomerId, "REGISTRATION", newAccountNo, "SUCCESS", "New customer registered");

		} catch (Exception e) {
			rollback();
			System.out.println("Registration failed: " + e.getMessage());
		} finally {
			resetAutoCommit();
		}
	}

	// Authenticates a customer using account number and PIN.
	static void customerLogin() {
		try {
			System.out.println("\n===== CUSTOMER LOGIN =====");

			System.out.print("Account number: ");
			String acc = sc.nextLine().trim();

			System.out.print("PIN: ");
			String pin = sc.nextLine().trim();

			String sql = "SELECT A.CUSTOMER_ID, A.PIN_HASH, A.PIN_SALT, A.STATUS, "
					+ "A.FAILED_ATTEMPTS, A.LOCKED_UNTIL " + "FROM ACCOUNT A WHERE A.ACCOUNT_NO = ?";

			try (PreparedStatement ps = con.prepareStatement(sql)) {
				ps.setString(1, acc);

				try (ResultSet rs = ps.executeQuery()) {
					if (!rs.next()) {
						System.out.println("Invalid account number or PIN.");
						return;
					}

					String id = rs.getString("CUSTOMER_ID");
					String status = rs.getString("STATUS");
					String hash = rs.getString("PIN_HASH");
					String salt = rs.getString("PIN_SALT");
					int attempts = rs.getInt("FAILED_ATTEMPTS");
					Timestamp lockedUntil = rs.getTimestamp("LOCKED_UNTIL");

					if (!"ACTIVE".equals(status)) {
						System.out.println("Account is " + status + ".");
						return;
					}

					if (lockedUntil != null && lockedUntil.after(new Timestamp(System.currentTimeMillis()))) {
						System.out.println("Account is temporarily locked.");
						return;
					}

					if (!verifyPassword(pin, salt, hash)) {
						attempts++;

						String update = "UPDATE ACCOUNT SET FAILED_ATTEMPTS = ?, "
								+ "LOCKED_UNTIL = CASE WHEN ? >= 5 THEN SYSTIMESTAMP + INTERVAL '15' MINUTE ELSE NULL END "
								+ "WHERE ACCOUNT_NO = ?";

						try (PreparedStatement up = con.prepareStatement(update)) {
							up.setInt(1, attempts);
							up.setInt(2, attempts);
							up.setString(3, acc);
							up.executeUpdate();
						}

						audit("CUSTOMER", id, "LOGIN", acc, "FAILED", "Invalid PIN");
						System.out.println("Invalid account number or PIN.");
						return;
					}

					try (PreparedStatement up = con.prepareStatement(
							"UPDATE ACCOUNT SET FAILED_ATTEMPTS = 0, LOCKED_UNTIL = NULL WHERE ACCOUNT_NO = ?")) {
						up.setString(1, acc);
						up.executeUpdate();
					}

					customerId = id;
					accountNo = acc;

					audit("CUSTOMER", customerId, "LOGIN", accountNo, "SUCCESS", "Customer login");
					customerDashboard();
				}
			}

		} catch (Exception e) {
			System.out.println("Login failed: " + e.getMessage());
		}
	}

	// Displays customer banking operations after successful login.
	static void customerDashboard() {
		int choice;

		do {
			System.out.println("\n===== CUSTOMER DASHBOARD =====");
			System.out.println("1. Check Balance");
			System.out.println("2. Deposit Money");
			System.out.println("3. Withdraw Money");
			System.out.println("4. Fund Transfer");
			System.out.println("5. Mini Statement");
			System.out.println("6. Change PIN");
			System.out.println("7. Update Profile");
			System.out.println("8. Close Account");
			System.out.println("9. Logout");
			System.out.print("Enter choice: ");

			choice = readInt();

			switch (choice) {
			case 1:
				checkBalance();
				break;
			case 2:
				depositMoney();
				break;
			case 3:
				withdrawMoney();
				break;
			case 4:
				fundTransfer();
				break;
			case 5:
				miniStatement();
				break;
			case 6:
				changePin();
				break;
			case 7:
				updateProfile();
				break;
			case 8:
				closeAccount();
				if (accountNo == null)
					return;
				break;
			case 9:
				System.out.println("Customer logged out.");
				audit("CUSTOMER", customerId, "LOGOUT", accountNo, "SUCCESS", "Customer logout");
				customerId = null;
				accountNo = null;
				break;
			default:
				System.out.println("Invalid choice!");
			}
		} while (choice != 9);
	}

	// Displays the current balance of the logged-in customer.
	static void checkBalance() {
		String sql = "SELECT BALANCE FROM ACCOUNT WHERE ACCOUNT_NO = ? AND STATUS = 'ACTIVE'";

		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, accountNo);

			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					System.out.printf("Available balance: %.2f%n", rs.getDouble(1));
				} else {
					System.out.println("Account not available.");
				}
			}
		} catch (SQLException e) {
			System.out.println(e.getMessage());
		}
	}

	// Inserts a transaction record into the bank transaction table.
	static void insertTransaction(String acc, String related, String category, String type, double amount,
			double balance, String description) throws SQLException {

		String sql = "INSERT INTO BANK_TRANSACTION "
				+ "(TXN_ID, TXN_REF, ACCOUNT_NO, RELATED_ACCOUNT_NO, TXN_CATEGORY, "
				+ "TXN_TYPE, AMOUNT, BALANCE_AFTER, TXN_STATUS, DESCRIPTION) "
				+ "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'SUCCESS', ?)";

		String ref = generateId("REF");

		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, generateId("TXN"));
			ps.setString(2, ref);
			ps.setString(3, acc);

			if (related == null) {
				ps.setNull(4, Types.VARCHAR);
			} else {
				ps.setString(4, related);
			}

			ps.setString(5, category);
			ps.setString(6, type);
			ps.setDouble(7, amount);
			ps.setDouble(8, balance);
			ps.setString(9, description);
			ps.executeUpdate();
		}
	}

	// Deposits money into the logged-in customer's account.
	static void depositMoney() {
		try {
			System.out.print("Enter deposit amount: ");
			double amount = readAmount();

			con.setAutoCommit(false);

			double balance = getLockedBalance(accountNo);
			double newBalance = balance + amount;

			updateBalance(accountNo, newBalance);
			insertTransaction(accountNo, null, "DEPOSIT", "CREDIT", amount, newBalance, "Cash deposit");

			con.commit();

			System.out.printf("Deposit successful. New balance: %.2f%n", newBalance);
			audit("CUSTOMER", customerId, "DEPOSIT", accountNo, "SUCCESS", "Deposit completed");

		} catch (Exception e) {
			rollback();
			System.out.println("Deposit failed: " + e.getMessage());
		} finally {
			resetAutoCommit();
		}
	}

	// Withdraws money after checking the available account balance.
	static void withdrawMoney() {
		try {
			System.out.print("Enter withdrawal amount: ");
			double amount = readAmount();

			con.setAutoCommit(false);

			double balance = getLockedBalance(accountNo);

			if (balance < amount) {
				con.rollback();
				System.out.println("Insufficient balance.");
				return;
			}

			double newBalance = balance - amount;

			updateBalance(accountNo, newBalance);
			insertTransaction(accountNo, null, "WITHDRAWAL", "DEBIT", amount, newBalance, "Cash withdrawal");

			con.commit();

			System.out.printf("Withdrawal successful. New balance: %.2f%n", newBalance);
			audit("CUSTOMER", customerId, "WITHDRAWAL", accountNo, "SUCCESS", "Withdrawal completed");

		} catch (Exception e) {
			rollback();
			System.out.println("Withdrawal failed: " + e.getMessage());
		} finally {
			resetAutoCommit();
		}
	}

	// Transfers money between two active accounts in one database transaction.
	static void fundTransfer() {
		try {
			System.out.print("Enter receiver account number: ");
			String receiver = sc.nextLine().trim();

			if (receiver.equals(accountNo)) {
				System.out.println("Cannot transfer to your own account.");
				return;
			}

			System.out.print("Enter transfer amount: ");
			double amount = readAmount();

			con.setAutoCommit(false);

			String check = "SELECT ACCOUNT_NO FROM ACCOUNT WHERE ACCOUNT_NO = ? AND STATUS = 'ACTIVE'";

			try (PreparedStatement ps = con.prepareStatement(check)) {
				ps.setString(1, receiver);
				try (ResultSet rs = ps.executeQuery()) {
					if (!rs.next()) {
						con.rollback();
						System.out.println("Receiver account not found or inactive.");
						return;
					}
				}
			}

			// Lock both account rows in a consistent order to prevent conflicting
			// transfers.
			String first = accountNo.compareTo(receiver) < 0 ? accountNo : receiver;
			String second = accountNo.compareTo(receiver) < 0 ? receiver : accountNo;

			double firstBalance = getLockedBalance(first);
			double secondBalance = getLockedBalance(second);

			double senderBalance = accountNo.equals(first) ? firstBalance : secondBalance;
			double receiverBalance = receiver.equals(first) ? firstBalance : secondBalance;

			if (senderBalance < amount) {
				con.rollback();
				System.out.println("Insufficient balance.");
				return;
			}

			double senderNew = senderBalance - amount;
			double receiverNew = receiverBalance + amount;

			updateBalance(accountNo, senderNew);
			updateBalance(receiver, receiverNew);

			insertTransaction(accountNo, receiver, "TRANSFER", "DEBIT", amount, senderNew, "Money transferred");

			insertTransaction(receiver, accountNo, "TRANSFER", "CREDIT", amount, receiverNew, "Money received");

			con.commit();

			System.out.println("Transfer successful!");
			System.out.printf("Your new balance: %.2f%n", senderNew);

			audit("CUSTOMER", customerId, "TRANSFER", accountNo, "SUCCESS", "Fund transfer completed");

		} catch (Exception e) {
			rollback();
			System.out.println("Transfer failed: " + e.getMessage());
		} finally {
			resetAutoCommit();
		}
	}

	// Retrieves and locks an active account balance for a financial operation.
	static double getLockedBalance(String acc) throws SQLException {
		String sql = "SELECT BALANCE FROM ACCOUNT WHERE ACCOUNT_NO = ? AND STATUS = 'ACTIVE' FOR UPDATE";

		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, acc);

			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return rs.getDouble(1);
				}
			}
		}

		throw new SQLException("Account not found or inactive.");
	}

	// Updates the balance of an account.
	static void updateBalance(String acc, double balance) throws SQLException {
		String sql = "UPDATE ACCOUNT SET BALANCE = ? WHERE ACCOUNT_NO = ? AND STATUS = 'ACTIVE'";

		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setDouble(1, balance);
			ps.setString(2, acc);

			if (ps.executeUpdate() != 1) {
				throw new SQLException("Account balance could not be updated.");
			}
		}
	}

	// Displays the latest ten transactions of the logged-in customer.
	static void miniStatement() {
		String sql = "SELECT TXN_ID, TXN_CATEGORY, TXN_TYPE, AMOUNT, "
				+ "BALANCE_AFTER, TXN_DATE FROM BANK_TRANSACTION "
				+ "WHERE ACCOUNT_NO = ? ORDER BY TXN_DATE DESC FETCH FIRST 10 ROWS ONLY";

		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, accountNo);

			try (ResultSet rs = ps.executeQuery()) {
				System.out.println("\n========== MINI STATEMENT ==========");

				while (rs.next()) {
					System.out.println(rs.getString("TXN_ID") + " | " + rs.getString("TXN_CATEGORY") + " | "
							+ rs.getString("TXN_TYPE") + " | " + rs.getDouble("AMOUNT") + " | "
							+ rs.getDouble("BALANCE_AFTER") + " | " + rs.getTimestamp("TXN_DATE"));
				}
			}
		} catch (SQLException e) {
			System.out.println(e.getMessage());
		}
	}

	// Changes the customer's PIN after verifying the old PIN.
	static void changePin() {
		try {
			System.out.print("Enter old PIN: ");
			String oldPin = sc.nextLine().trim();

			System.out.print("Enter new 4-digit PIN: ");
			String newPin = sc.nextLine().trim();

			System.out.print("Confirm new PIN: ");
			String confirm = sc.nextLine().trim();

			if (!newPin.matches("\\d{4}") || !newPin.equals(confirm)) {
				System.out.println("Invalid PIN or confirmation mismatch.");
				return;
			}

			String sql = "SELECT PIN_HASH, PIN_SALT FROM ACCOUNT WHERE ACCOUNT_NO = ?";

			try (PreparedStatement ps = con.prepareStatement(sql)) {
				ps.setString(1, accountNo);

				try (ResultSet rs = ps.executeQuery()) {
					if (!rs.next() || !verifyPassword(oldPin, rs.getString(2), rs.getString(1))) {
						System.out.println("Incorrect old PIN.");
						return;
					}
				}
			}

			String salt = generateSalt();
			String hash = hashPassword(newPin, salt);

			String update = "UPDATE ACCOUNT SET PIN_HASH = ?, PIN_SALT = ? WHERE ACCOUNT_NO = ?";

			try (PreparedStatement ps = con.prepareStatement(update)) {
				ps.setString(1, hash);
				ps.setString(2, salt);
				ps.setString(3, accountNo);
				ps.executeUpdate();
			}

			System.out.println("PIN changed successfully.");
			audit("CUSTOMER", customerId, "CHANGE_PIN", accountNo, "SUCCESS", "PIN changed");

		} catch (Exception e) {
			System.out.println("PIN change failed: " + e.getMessage());
		}
	}

	// Updates the mobile number, email address and residential address.
	static void updateProfile() {
		try {
			System.out.print("Enter new mobile number: ");
			String mobile = sc.nextLine().trim();

			System.out.print("Enter new email: ");
			String email = sc.nextLine().trim();

			System.out.print("Enter new address: ");
			String address = sc.nextLine().trim();

			if (!mobile.matches("\\d{10}") || !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$") || address.isEmpty()) {
				System.out.println("Invalid profile details.");
				return;
			}

			String sql = "UPDATE CUSTOMER SET MOBILE = ?, EMAIL = ?, ADDRESS = ? WHERE CUSTOMER_ID = ?";

			try (PreparedStatement ps = con.prepareStatement(sql)) {
				ps.setString(1, mobile);
				ps.setString(2, email);
				ps.setString(3, address);
				ps.setString(4, customerId);
				ps.executeUpdate();
			}

			System.out.println("Profile updated successfully.");
			audit("CUSTOMER", customerId, "UPDATE_PROFILE", accountNo, "SUCCESS", "Profile updated");

		} catch (SQLException e) {
			System.out.println("Profile update failed: " + e.getMessage());
		}
	}

	// Closes the customer's account only when its balance is zero.
	static void closeAccount() {
		try {
			System.out.print("Are you sure you want to close your account? (YES/NO): ");
			String confirm = sc.nextLine().trim();

			if (!confirm.equalsIgnoreCase("YES")) {
				return;
			}

			con.setAutoCommit(false);

			double balance = getLockedBalance(accountNo);

			if (balance != 0) {
				con.rollback();
				System.out.println("Please withdraw or transfer your remaining balance first.");
				return;
			}

			String sql = "UPDATE ACCOUNT SET STATUS = 'CLOSED' WHERE ACCOUNT_NO = ?";

			try (PreparedStatement ps = con.prepareStatement(sql)) {
				ps.setString(1, accountNo);
				ps.executeUpdate();
			}

			con.commit();

			audit("CUSTOMER", customerId, "CLOSE_ACCOUNT", accountNo, "SUCCESS", "Account closed");

			System.out.println("Account closed successfully.");
			accountNo = null;
			customerId = null;

		} catch (Exception e) {
			rollback();
			System.out.println("Account closure failed: " + e.getMessage());
		} finally {
			resetAutoCommit();
		}
	}

	// Creates the first administrator account when the ADMIN table is empty.
	static void initialAdminSetup() {
		try {
			String countSql = "SELECT COUNT(*) FROM ADMIN";

			try (PreparedStatement ps = con.prepareStatement(countSql); ResultSet rs = ps.executeQuery()) {
				rs.next();

				if (rs.getInt(1) != 0) {
					System.out.println("Admin setup is already completed.");
					return;
				}
			}

			System.out.print("Create admin username: ");
			String username = sc.nextLine().trim();

			System.out.print("Create admin password (minimum 10 characters): ");
			String password = sc.nextLine();

			if (username.isEmpty() || password.length() < 10) {
				System.out.println("Invalid username or password.");
				return;
			}

			String id = generateId("ADM");
			String salt = generateSalt();
			String hash = hashPassword(password, salt);

			String sql = "INSERT INTO ADMIN "
					+ "(ADMIN_ID, USERNAME, PASSWORD_HASH, PASSWORD_SALT) VALUES (?, ?, ?, ?)";

			try (PreparedStatement ps = con.prepareStatement(sql)) {
				ps.setString(1, id);
				ps.setString(2, username);
				ps.setString(3, hash);
				ps.setString(4, salt);
				ps.executeUpdate();
			}

			System.out.println("Initial admin created successfully.");

		} catch (Exception e) {
			System.out.println("Admin setup failed: " + e.getMessage());
		}
	}

	// Authenticates the administrator using the stored password hash.
	static void adminLogin() {
		try {
			System.out.println("\n========== ADMIN LOGIN ==========");

			System.out.print("Username: ");
			String username = sc.nextLine().trim();

			System.out.print("Password: ");
			String password = sc.nextLine();

			String sql = "SELECT ADMIN_ID, PASSWORD_HASH, PASSWORD_SALT, " + "FAILED_ATTEMPTS, LOCKED_UNTIL, STATUS "
					+ "FROM ADMIN WHERE USERNAME = ?";

			try (PreparedStatement ps = con.prepareStatement(sql)) {
				ps.setString(1, username);

				try (ResultSet rs = ps.executeQuery()) {
					if (!rs.next()) {
						System.out.println("Invalid username or password.");
						return;
					}

					String id = rs.getString("ADMIN_ID");
					String hash = rs.getString("PASSWORD_HASH");
					String salt = rs.getString("PASSWORD_SALT");
					int attempts = rs.getInt("FAILED_ATTEMPTS");
					Timestamp locked = rs.getTimestamp("LOCKED_UNTIL");
					String status = rs.getString("STATUS");

					if (!"ACTIVE".equals(status)) {
						System.out.println("Admin account is not active.");
						return;
					}

					if (locked != null && locked.after(new Timestamp(System.currentTimeMillis()))) {
						System.out.println("Admin account is temporarily locked.");
						return;
					}

					if (!verifyPassword(password, salt, hash)) {
						attempts++;

						String update = "UPDATE ADMIN SET FAILED_ATTEMPTS = ?, "
								+ "LOCKED_UNTIL = CASE WHEN ? >= 5 THEN SYSTIMESTAMP + INTERVAL '15' MINUTE ELSE NULL END "
								+ "WHERE ADMIN_ID = ?";

						try (PreparedStatement up = con.prepareStatement(update)) {
							up.setInt(1, attempts);
							up.setInt(2, attempts);
							up.setString(3, id);
							up.executeUpdate();
						}

						audit("ADMIN", id, "LOGIN", null, "FAILED", "Invalid password");
						System.out.println("Invalid username or password.");
						return;
					}

					try (PreparedStatement up = con.prepareStatement(
							"UPDATE ADMIN SET FAILED_ATTEMPTS = 0, LOCKED_UNTIL = NULL WHERE ADMIN_ID = ?")) {
						up.setString(1, id);
						up.executeUpdate();
					}

					adminId = id;
					audit("ADMIN", adminId, "LOGIN", null, "SUCCESS", "Admin login");
					adminDashboard();
				}
			}

		} catch (Exception e) {
			System.out.println("Admin login failed: " + e.getMessage());
		}
	}

	// Displays administrator operations and navigates to the selected operation.
	static void adminDashboard() {
		int choice;

		do {
			System.out.println("\n========== ADMIN DASHBOARD ==========");
			System.out.println("1. View All Customers");
			System.out.println("2. Search Customer");
			System.out.println("3. View All Accounts");
			System.out.println("4. View All Transactions");
			System.out.println("5. Search Transactions");
			System.out.println("6. Freeze Account");
			System.out.println("7. Unfreeze Account");
			System.out.println("8. Close Customer Account");
			System.out.println("9. Daily Transaction Summary");
			System.out.println("10. Logout");
			System.out.print("Enter choice: ");

			choice = readInt();

			switch (choice) {
			case 1:
				viewAllCustomers();
				break;
			case 2:
				searchCustomer();
				break;
			case 3:
				viewAllAccounts();
				break;
			case 4:
				viewAllTransactions();
				break;
			case 5:
				searchTransactions();
				break;
			case 6:
				changeAccountStatus("FROZEN");
				break;
			case 7:
				changeAccountStatus("ACTIVE");
				break;
			case 8:
				adminCloseAccount();
				break;
			case 9:
				dailyTransactionSummary();
				break;
			case 10:
				System.out.println("Admin logged out.");
				audit("ADMIN", adminId, "LOGOUT", null, "SUCCESS", "Admin logout");
				adminId = null;
				break;
			default:
				System.out.println("Invalid choice!");
			}

		} while (choice != 10);
	}

	// Displays all registered customers.
	static void viewAllCustomers() {
		String sql = "SELECT CUSTOMER_ID, CUSTOMER_NAME, DOB, MOBILE, EMAIL, ADDRESS FROM CUSTOMER ORDER BY CUSTOMER_ID";

		try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

			while (rs.next()) {
				System.out.println(rs.getString("CUSTOMER_ID") + " | " + rs.getString("CUSTOMER_NAME") + " | "
						+ rs.getDate("DOB") + " | " + rs.getString("MOBILE") + " | " + rs.getString("EMAIL") + " | "
						+ rs.getString("ADDRESS"));
			}

		} catch (SQLException e) {
			System.out.println(e.getMessage());
		}
	}

	// Searches customers using customer ID, account number, mobile, email or PAN.
	static void searchCustomer() {
		try {
			System.out.println("1. Customer ID");
			System.out.println("2. Account Number");
			System.out.println("3. Mobile");
			System.out.println("4. Email");
			System.out.println("5. PAN");

			System.out.print("Search by: ");
			int choice = readInt();

			System.out.print("Enter search value: ");
			String value = sc.nextLine().trim();

			String sql;

			switch (choice) {
			case 1:
				sql = "SELECT C.* FROM CUSTOMER C WHERE C.CUSTOMER_ID = ?";
				break;
			case 2:
				sql = "SELECT C.* FROM CUSTOMER C JOIN ACCOUNT A ON C.CUSTOMER_ID = A.CUSTOMER_ID WHERE A.ACCOUNT_NO = ?";
				break;
			case 3:
				sql = "SELECT C.* FROM CUSTOMER C WHERE C.MOBILE = ?";
				break;
			case 4:
				sql = "SELECT C.* FROM CUSTOMER C WHERE C.EMAIL = ?";
				break;
			case 5:
				sql = "SELECT C.* FROM CUSTOMER C WHERE C.PAN_TOKEN = ?";
				value = generateToken(value);
				break;
			default:
				System.out.println("Invalid search choice.");
				return;
			}

			try (PreparedStatement ps = con.prepareStatement(sql)) {
				ps.setString(1, value);

				try (ResultSet rs = ps.executeQuery()) {
					if (!rs.next()) {
						System.out.println("Customer not found.");
						return;
					}

					do {
						System.out.println("Customer ID: " + rs.getString("CUSTOMER_ID"));
						System.out.println("Name: " + rs.getString("CUSTOMER_NAME"));
						System.out.println("DOB: " + rs.getDate("DOB"));
						System.out.println("Mobile: " + rs.getString("MOBILE"));
						System.out.println("Email: " + rs.getString("EMAIL"));
						System.out.println("Address: " + rs.getString("ADDRESS"));
						System.out.println("-----------------------------");
					} while (rs.next());
				}
			}

		} catch (Exception e) {
			System.out.println("Search failed: " + e.getMessage());
		}
	}

	// Displays all bank accounts with their customer IDs and current status.
	static void viewAllAccounts() {
		String sql = "SELECT ACCOUNT_NO, CUSTOMER_ID, BALANCE, STATUS, CREATED_AT FROM ACCOUNT ORDER BY ACCOUNT_NO";

		try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

			while (rs.next()) {
				System.out.println(rs.getString("ACCOUNT_NO") + " | " + rs.getString("CUSTOMER_ID") + " | "
						+ rs.getDouble("BALANCE") + " | " + rs.getString("STATUS") + " | "
						+ rs.getTimestamp("CREATED_AT"));
			}

		} catch (SQLException e) {
			System.out.println(e.getMessage());
		}
	}

	// Displays all successful and failed transaction records.
	static void viewAllTransactions() {
		String sql = "SELECT * FROM BANK_TRANSACTION ORDER BY TXN_DATE DESC";

		try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

			while (rs.next()) {
				displayTransaction(rs);
			}

		} catch (SQLException e) {
			System.out.println(e.getMessage());
		}
	}

	// Searches transaction records using an account number or transaction
	// reference.
	static void searchTransactions() {
		System.out.println("1. Search by account number");
		System.out.println("2. Search by transaction reference");
		System.out.print("Enter choice: ");

		int choice = readInt();

		System.out.print("Enter search value: ");
		String value = sc.nextLine().trim();

		String sql;

		if (choice == 1) {
			sql = "SELECT * FROM BANK_TRANSACTION WHERE ACCOUNT_NO = ? OR RELATED_ACCOUNT_NO = ? ORDER BY TXN_DATE DESC";
		} else if (choice == 2) {
			sql = "SELECT * FROM BANK_TRANSACTION WHERE TXN_REF = ? ORDER BY TXN_DATE DESC";
		} else {
			System.out.println("Invalid choice.");
			return;
		}

		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, value);

			if (choice == 1) {
				ps.setString(2, value);
			}

			try (ResultSet rs = ps.executeQuery()) {
				boolean found = false;

				while (rs.next()) {
					displayTransaction(rs);
					found = true;
				}

				if (!found) {
					System.out.println("No transactions found.");
				}
			}

		} catch (SQLException e) {
			System.out.println(e.getMessage());
		}
	}

	// Prints the details of a single transaction record.
	static void displayTransaction(ResultSet rs) throws SQLException {
		System.out.println(rs.getString("TXN_ID") + " | " + rs.getString("TXN_REF") + " | " + rs.getString("ACCOUNT_NO")
				+ " | " + rs.getString("TXN_CATEGORY") + " | " + rs.getString("TXN_TYPE") + " | "
				+ rs.getDouble("AMOUNT") + " | " + rs.getString("TXN_STATUS") + " | " + rs.getTimestamp("TXN_DATE"));
	}

	// Freezes or unfreezes an account after checking its current status.
	static void changeAccountStatus(String status) {
		try {
			System.out.print("Enter account number: ");
			String acc = sc.nextLine().trim();

			String sql = "UPDATE ACCOUNT SET STATUS = ? WHERE ACCOUNT_NO = ?";

			try (PreparedStatement ps = con.prepareStatement(sql)) {
				ps.setString(1, status);
				ps.setString(2, acc);

				int count = ps.executeUpdate();

				if (count > 0) {
					System.out.println("Account status changed to " + status);
					audit("ADMIN", adminId, status + "_ACCOUNT", acc, "SUCCESS", "Account status updated");
				} else {
					System.out.println("Account not found.");
				}
			}

		} catch (SQLException e) {
			System.out.println(e.getMessage());
		}
	}

	// Allows an administrator to close a customer account with zero balance.
	static void adminCloseAccount() {
		try {
			System.out.print("Enter account number: ");
			String acc = sc.nextLine().trim();

			con.setAutoCommit(false);

			double balance = getLockedBalance(acc);

			if (balance != 0) {
				con.rollback();
				System.out.println("Account has a remaining balance and cannot be closed.");
				return;
			}

			String sql = "UPDATE ACCOUNT SET STATUS = 'CLOSED' WHERE ACCOUNT_NO = ?";

			try (PreparedStatement ps = con.prepareStatement(sql)) {
				ps.setString(1, acc);
				ps.executeUpdate();
			}

			con.commit();

			System.out.println("Account closed successfully.");
			audit("ADMIN", adminId, "CLOSE_ACCOUNT", acc, "SUCCESS", "Account closed by administrator");

		} catch (Exception e) {
			rollback();
			System.out.println("Account closure failed: " + e.getMessage());
		} finally {
			resetAutoCommit();
		}
	}

	// Generates a daily summary of transaction categories and amounts.
	static void dailyTransactionSummary() {
		try {
			System.out.print("Enter report date (YYYY-MM-DD): ");
			String date = sc.nextLine().trim();

			java.sql.Date reportDate = java.sql.Date.valueOf(date);

			String sql = "SELECT COUNT(*) TOTAL_TRANSACTIONS, "
					+ "SUM(CASE WHEN TXN_CATEGORY = 'DEPOSIT' AND TXN_TYPE = 'CREDIT' THEN AMOUNT ELSE 0 END) DEPOSITS, "
					+ "SUM(CASE WHEN TXN_CATEGORY = 'WITHDRAWAL' AND TXN_TYPE = 'DEBIT' THEN AMOUNT ELSE 0 END) WITHDRAWALS, "
					+ "SUM(CASE WHEN TXN_CATEGORY = 'TRANSFER' AND TXN_TYPE = 'DEBIT' THEN AMOUNT ELSE 0 END) TRANSFERS, "
					+ "SUM(CASE WHEN TXN_STATUS = 'SUCCESS' THEN 1 ELSE 0 END) SUCCESS_COUNT, "
					+ "SUM(CASE WHEN TXN_STATUS = 'FAILED' THEN 1 ELSE 0 END) FAILED_COUNT "
					+ "FROM BANK_TRANSACTION WHERE TXN_DATE >= ? AND TXN_DATE < ?";

			try (PreparedStatement ps = con.prepareStatement(sql)) {
				ps.setTimestamp(1, new Timestamp(reportDate.getTime()));
				ps.setTimestamp(2, new Timestamp(reportDate.getTime() + 86400000L));

				try (ResultSet rs = ps.executeQuery()) {
					if (rs.next()) {
						System.out.println("\n===== DAILY TRANSACTION SUMMARY =====");
						System.out.println("Date: " + reportDate);
						System.out.println("Total records: " + rs.getInt("TOTAL_TRANSACTIONS"));
						System.out.println("Deposits: " + rs.getDouble("DEPOSITS"));
						System.out.println("Withdrawals: " + rs.getDouble("WITHDRAWALS"));
						System.out.println("Transfers (debit side): " + rs.getDouble("TRANSFERS"));
						System.out.println("Successful records: " + rs.getInt("SUCCESS_COUNT"));
						System.out.println("Failed records: " + rs.getInt("FAILED_COUNT"));
					}
				}
			}

		} catch (Exception e) {
			System.out.println("Report failed: " + e.getMessage());
		}
	}

	// Rolls back the current database transaction after an error.
	// Rolls back only when manual transaction mode is active.
	static void rollback() {
	    try {
	        if (con != null && !con.getAutoCommit()) {
	            con.rollback();
	        }
	    } catch (SQLException e) {
	        System.out.println("Rollback failed: " + e.getMessage());
	    }
	}

	// Restores automatic commit after a manual database transaction.
	static void resetAutoCommit() {
		try {
			if (con != null) {
				con.setAutoCommit(true);
			}
		} catch (SQLException e) {
			System.out.println("Auto-commit reset failed: " + e.getMessage());
		}
	}
}

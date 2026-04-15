# Business Management System Installation Guide

This guide provides steps to install, build an Exe file, and run the Business Management System.

## Prerequisites

1. **MySQL Server:** You must have MySQL installed and running locally.
2. **Database Credentials:** Ensure your local MySQL `root` user has the password `2042124064`. The application will automatically create the `bms_db` and necessary tables upon the first run.
3. **Java Development Kit (JDK):** Ensure you have JDK 17 (or 11+) installed.
4. **Apache Maven:** Ensure you have Maven installed and added to your system `PATH`.

## How to Build the EXE

This project includes a fully configured `pom.xml` with two special plugins:
1. `maven-assembly-plugin` to build a Fat JAR with all dependencies (including MySQL JDBC).
2. `launch4j-maven-plugin` to automatically wrap the Fat JAR as a native Windows Exe file.

To build the executable file:
1. Open up Command Prompt / PowerShell.
2. Navigate to the `e:\java project` directory:
   ```cmd
   cd "e:\java project"
   ```
3. Run the following command to build the project and output the Exe file:
   ```cmd
   mvn clean package
   ```
4. Check your `target` folder. You will find `BMS-1.0-SNAPSHOT.exe`.

## How to Run the App (Desktop Exe)

1. Navigate into the `target` folder.
2. Double click on `BMS-1.0-SNAPSHOT.exe` to launch the Desktop application safely.
3. On the first run, the system will connect to your local MySQL database, generate all tables, and insert a default Owner account.

## Default Credentials

For initial login, use the following generated credentials:
- **Username:** `owner`
- **Password:** `admin`

As an owner, you can:
- Add `STAFF` users in the Manage Users tab.
- Add products and view their lists.
- View and manage orders globally.

## Portals & Features
- **Owner:** Full capability. Add Staff, add Products, manage global users and orders. 
- **Staff:** Manage stock (Inventory updates) and update Order status (e.g., mark it shipped).
- **Customer:** Create a new account from the Login page using the "Register Customer" button. Browse products and place orders.

## Technical Requirements Coverage:
- ✓ **Java Swing:** Desktop UI implementation.
- ✓ **JDBC / DB Connection:** Handled in `DatabaseConnection.java`.
- ✓ **MySQL:** Connects to `localhost:3306` with your specific password `2042124064`.
- ✓ **CRUD Operations:** Read, Write, Delete, Update implemented using `PreparedStatement` correctly inside Data Access Objects (`UserDAO.java`, `ProductDAO.java`, `OrderDAO.java`).
- ✓ **3 Distinct Portals:** Dedicated Frames for Owner, Staff, and Customer. 
- ✓ **Exe Compilation:** Maven Launch4j configuration handles this in phase `package`.

package com.utility;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// [Concept] Utility class: one place that creates the DB connection, so every repository reuses it.
// [Concept] JDBC (Java Database Connectivity): the Java API used to talk to a database like MySQL.
public class DBConnection {

    // [Concept] static field: belongs to the class (one shared copy), not to each object.
    static Connection con;

    // [Concept] static method: call it with the class name -> DBConnection.dbConnect(), no object needed.
    public static Connection dbConnect(){
        // Step 1: loading the driver
        try{
            // [Concept] Class.forName loads the MySQL driver class (the jar mysql-connector-j) into memory.
            Class.forName("com.mysql.cj.jdbc.Driver");
            IO.println("Driver loaded...");
        // [Concept] try-catch: if the driver jar is missing, Java throws ClassNotFoundException; we catch it and print it.
        } catch (ClassNotFoundException e) {
            IO.println("Driver issue " + e.getMessage());
        }

        // Step 2: Establish the connection
        try {
            // [Concept] DriverManager.getConnection(url, username, password) opens the connection to MySQL.
            // url format -> jdbc:mysql://host:port/databaseName
            con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/learning",
                    "root",
                    "");
            IO.println("Connection established at loc: " + con);
        } catch (Exception e) {
            IO.println("Connection issue " + e.getMessage());
        }
        return con;
    }

    // closes the connection when we are done (frees the DB resource)
    public static void dbClose(){
        try {
            // close only if a connection exists and is still open (null check avoids NullPointerException)
            if (con != null && !con.isClosed()) {
                con.close();
                IO.println("Db Connection closed..");
            }
        } catch (SQLException e) {
            IO.println("DB close issue " + e.getMessage());
        }
    }

    // small main to quickly test: can we connect and close? (run this file alone to check DB setup)
    void main(){
        DBConnection.dbConnect();
        DBConnection.dbClose();
    }
}
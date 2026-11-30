package com.mycompany.hospitalmanagement;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    // WAMP defaults: MySQL on port 3306, user "root", empty password
    private static final String URL = "jdbc:mysql://localhost:3306/hospital_db";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static Connection getConnection() throws SQLException {
        try{
            Class.forName("com.mysql.cj.jdbc.Driver");
        }catch(ClassNotFoundException ex){
            throw new SQLException("MySQL driver not found. Add mysql-connector-j to the project.", ex);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
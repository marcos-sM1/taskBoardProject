package com.JBoard.JBoard.config;

import lombok.NoArgsConstructor;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import static lombok.AccessLevel.PRIVATE;

@NoArgsConstructor(access = PRIVATE)
public class ConnectionConfig {


    public static Connection getConnection() throws SQLException {
        var conn = DriverManager.getConnection(
                "jdbc:mysql://localhost/board", "root", "myP1.0-M2#");
        conn.setAutoCommit(false);
        return conn;
    }
}

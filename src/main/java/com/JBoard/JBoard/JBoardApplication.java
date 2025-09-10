package com.JBoard.JBoard;

import com.JBoard.JBoard.ui.MainMenu;
import org.flywaydb.core.Flyway;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

@SpringBootApplication
public class JBoardApplication {

	public static void main(String[] args) throws SQLException{
		SpringApplication.run(JBoardApplication.class, args);

        var flyway = Flyway.configure()
                .dataSource("jdbc:mysql://localhost:3306/board", "root", "myP1.0-M2#")
                .load();
        flyway.migrate();

        new MainMenu().execute();

	}

}

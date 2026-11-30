/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package taziz;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    public static Connection connect() throws SQLException {

        String url = "jdbc:mysql://localhost:3306/TazizDB";
        String username = "root";
        String password = "Taaziz_123";

        Connection connection =
                DriverManager.getConnection(url, username, password);

        return connection;
    }

    public static void main(String[] args) {

        try {
            Connection connection = connect();

            System.out.println("Connected to database");

            connection.close();

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
}

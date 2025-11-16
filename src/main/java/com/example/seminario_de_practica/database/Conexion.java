package com.example.seminario_de_practica.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion {

    private static final String URL = "jdbc:mysql://localhost:3306/sistema_contable";
    private static final String USER = "root"; // usuario de MySQL
    private static final String PASSWORD = ""; // contraseña

    // Objeto que representa la conexión con la base de datos.
    private static Connection connection;

    // Metodo público para obtener la conexión.
    public static Connection getConnection() {
        try {
            // Si no hay conexión abierta, o la conexión existente se cerró, se crea una nueva.
            if (connection == null || connection.isClosed()) {
                // DriverManager se encarga de establecer la conexión usando los datos definidos
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("Conexión establecida correctamente.");
            }
        } catch (SQLException e) {
            System.out.println("Error de conexión: " + e.getMessage());
        }
        return connection;
    }
}

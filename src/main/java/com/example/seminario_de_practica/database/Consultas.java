package com.example.seminario_de_practica.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Consultas {

    // Metodo estático que valida el email y contraseña en la base de datos
    public static boolean verificarLogin(String email, String contrasena) {

        // Consulta SQL con parámetros (?) para evitar inyección SQL
        String sql = "SELECT * FROM usuarios WHERE email = ? AND contrasena = ?";

        // try-with-resources: cierra automáticamente la conexión y el prepared statement al finalizar
        try (Connection conn = Conexion.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            // Asignar valores a los parámetros de la consulta
            stmt.setString(1, email);
            stmt.setString(2, contrasena);

            // Ejecutar la consulta y obtener los resultados
            ResultSet rs = stmt.executeQuery();

            // rs.next() devuelve true si existe al menos un registro, lo que significa
            // que el email y contraseña coinciden con un usuario registrado
            return rs.next();

        } catch (SQLException e) {
            // Si ocurre un error de SQL, se imprime en consola para diagnóstico
            e.printStackTrace();
        }
        // Si hay error o no hay coincidencias, se retorna false
        return false;
    }
}

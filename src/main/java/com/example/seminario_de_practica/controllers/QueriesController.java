package com.example.seminario_de_practica.controllers;

import com.example.seminario_de_practica.database.Conexion;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.sql.*;

//Controlador encargado de mostrar consultas generalizadas en formato tabla.
//Contiene 4 tablas: usuarios, cuentas, movimientos y balance.
//Cada una se carga dinámicamente según las consultas SQL.

public class QueriesController {

    @FXML private TableView<ObservableList<String>> tablaUsuarios;
    @FXML private TableView<ObservableList<String>> tablaCuentas;
    @FXML private TableView<ObservableList<String>> tablaMovimientos;
    @FXML private TableView<ObservableList<String>> tablaBalance;

    @FXML private Button btnRefrescar;

    //Se ejecuta al iniciar. Carga todas las tablas y configura el botón de refresco.

    @FXML
    public void initialize() {
        cargarUsuarios();
        cargarCuentas();
        cargarMovimientos();
        cargarBalance();

        cargarTodosLosDatos();
        btnRefrescar.setOnAction(e -> cargarTodosLosDatos());
    }

    //Carga la tabla de usuarios

    private void cargarUsuarios() {
        cargarQuery(
                tablaUsuarios,
                "SELECT u.id, u.nombres, u.apellido, r.nombre AS rol, u.email FROM usuarios u JOIN roles r ON u.rol=r.id"
        );
    }

    //Carga la tabla de cuentas

    private void cargarCuentas() {
        cargarQuery(
                tablaCuentas,
                "SELECT c.id, c.nombre AS cuenta, t.nombre AS tipo FROM cuentas c JOIN tipo_cuenta t ON c.tipo=t.id"
        );
    }

    //Carga la tabla de movimientos

    private void cargarMovimientos() {
        cargarQuery(
                tablaMovimientos,
                "SELECT a.descripcion, c.nombre, t.nombre AS tipo_cuenta, m.debe, m.haber, a.fecha " +
                        "FROM movimientos m " +
                        "JOIN asientos a ON a.id=m.id_asiento " +
                        "JOIN cuentas c ON c.id=m.id_cuenta " +
                        "JOIN tipo_cuenta t ON c.tipo=t.id"
        );
    }

    //Carga la tabla de balance

    private void cargarBalance() {
        cargarQuery(
                tablaBalance,
                "SELECT t.nombre AS tipo, SUM(m.debe - m.haber) AS saldo " +
                        "FROM movimientos m " +
                        "JOIN cuentas c ON c.id=m.id_cuenta " +
                        "JOIN tipo_cuenta t ON t.id=c.tipo " +
                        "WHERE t.nombre IN ('Activo','Pasivo','Patrimonio') " +
                        "GROUP BY t.nombre"
        );
    }

    //Metodo genérico para cargar cualquier consulta en una TableView.
    //Genera columnas dinámicamente según el ResultSet.

    private void cargarQuery(TableView<ObservableList<String>> tabla, String sql) {
        tabla.getItems().clear();
        tabla.getColumns().clear();

        try (Connection conn = Conexion.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            int columnas = rs.getMetaData().getColumnCount();

            // Crear columnas dinámicas segun metadatos
            for (int i = 1; i <= columnas; i++) {
                final int col = i;
                TableColumn<ObservableList<String>, String> column =
                        new TableColumn<>(rs.getMetaData().getColumnName(i));

                // Cada celda toma su valor segun índice de la lista

                column.setCellValueFactory(param ->
                        new ReadOnlyStringWrapper(param.getValue().get(col - 1)));

                tabla.getColumns().add(column);
            }

            // Agregar cada fila al TableView
            while (rs.next()) {
                ObservableList<String> fila = FXCollections.observableArrayList();
                for (int i = 1; i <= columnas; i++) fila.add(rs.getString(i));
                tabla.getItems().add(fila);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //Recarga todas las tablas al mismo tiempo

    private void cargarTodosLosDatos() {
        cargarUsuarios();
        cargarCuentas();
        cargarMovimientos();
        cargarBalance();
    }
}

package com.example.seminario_de_practica.controllers;

import com.example.seminario_de_practica.database.Conexion;
import javafx.fxml.FXML;
import javafx.scene.chart.*;
import java.sql.*;

/*
Controlador del menú principal.
1: Se encarga de cargar los gráficos: Balance General (PieChart)
2: Gráfico de Movimientos por Cuenta (BarChart).
*/

public class MenuController {

    @FXML private PieChart pieBalance; // Gráfico circular con el saldo por tipo de cuenta
    @FXML private BarChart<String, Number> barMovimientos; // Gráfico de barras por cuentas


     //Ejecución automática al cargar la vista.
     //Inicializa ambos gráficos.

    public void initialize() {
        cargarBalanceGeneral();
        cargarMovimientosPorCuenta();
    }

    //Carga en el PieChart los totales de Activo, Pasivo y Patrimonio.
    //Calcula SUM(debe - haber) agrupado por tipo de cuenta.

    private void cargarBalanceGeneral() {
        String sql = """
            SELECT t.nombre, SUM(m.debe - m.haber) AS saldo
            FROM movimientos m
            JOIN cuentas c ON m.id_cuenta = c.id
            JOIN tipo_cuenta t ON c.tipo = t.id
            WHERE t.nombre IN ('Activo', 'Pasivo', 'Patrimonio')
            GROUP BY t.nombre
        """;

        //Calcula SUM(debe - haber) agrupado por tipo de cuenta.

        try (Connection conn = Conexion.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                pieBalance.getData().add(new PieChart.Data(
                        rs.getString("nombre"),
                        rs.getDouble("saldo")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //Carga en el BarChart los totales de Debe y Haber por cada cuenta.

    private void cargarMovimientosPorCuenta() {
        String sql = """
            SELECT c.nombre, SUM(m.debe) AS total_debe, SUM(m.haber) AS total_haber
            FROM movimientos m
            JOIN cuentas c ON m.id_cuenta = c.id
            GROUP BY c.nombre
        """;

        // Serie para columnas "Debe"

        XYChart.Series<String, Number> serieDebe = new XYChart.Series<>();
        serieDebe.setName("Debe");

        // Serie para columnas "Haber"

        XYChart.Series<String, Number> serieHaber = new XYChart.Series<>();
        serieHaber.setName("Haber");

        try (Connection conn = Conexion.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                // Agregar valor a la serie Debe

                serieDebe.getData().add(new XYChart.Data<>(
                        rs.getString("nombre"), rs.getDouble("total_debe")
                ));

                // Agregar valor a la serie Haber

                serieHaber.getData().add(new XYChart.Data<>(
                        rs.getString("nombre"), rs.getDouble("total_haber")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        // Se agregan ambas series al gráfico

        barMovimientos.getData().addAll(serieDebe, serieHaber);
    }
}

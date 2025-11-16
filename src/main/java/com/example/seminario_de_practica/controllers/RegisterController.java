package com.example.seminario_de_practica.controllers;

import com.example.seminario_de_practica.database.Conexion;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.sql.*;
import javafx.collections.*;

// Controlador encargado de registrar toda la información:
// - Usuarios
// - Cuentas
// - Asientos
// - Movimientos contables
// También carga dinámicamente los ComboBox.

public class RegisterController {

    // Campos para registrar usuarios
    @FXML private TextField txtNombre;
    @FXML private TextField txtApellido;
    @FXML private TextField txtEmail;
    @FXML private PasswordField txtContrasena;
    @FXML private ComboBox<String> comboRol;

    // Campos para registrar cuentas
    @FXML private TextField txtCuenta;
    @FXML private ComboBox<String> comboTipoCuenta;

    // Campos para registrar asientos
    @FXML private ComboBox<String> comboUsuario;
    @FXML private DatePicker pickerFecha;
    @FXML private TextField txtDescripcion;

    @FXML private Button btnRegistrarUsuario;
    @FXML private Button btnRegistrarCuenta;
    @FXML private Button btnCrearAsiento;

    // Campos para registrar movimientos
    @FXML private ComboBox<String> comboAsiento;
    @FXML private ComboBox<String> comboCuenta;
    @FXML private TextField txtDebe;
    @FXML private TextField txtHaber;
    @FXML private Button btnRegistrarMovimiento;

    //Inicializa la vista cargando combos y configurando botones.

    @FXML
    public void initialize() {
        cargarRoles();
        cargarTiposCuenta();
        cargarUsuarios();
        cargarAsientos();
        cargarCuentas();

        btnRegistrarMovimiento.setOnAction(e -> registrarMovimiento());
        btnRegistrarUsuario.setOnAction(e -> registrarUsuario());
        btnRegistrarCuenta.setOnAction(e -> registrarCuenta());
        btnCrearAsiento.setOnAction(e -> crearAsiento());
    }

    //Carga los roles en el ComboBox

    private void cargarRoles() {
        try (Connection conn = Conexion.getConnection()) {
            ResultSet rs = conn.createStatement().executeQuery("SELECT nombre FROM roles");
            ObservableList<String> roles = FXCollections.observableArrayList();
            while (rs.next()) roles.add(rs.getString("nombre"));
            comboRol.setItems(roles);
        } catch (Exception e) { e.printStackTrace(); }
    }

    //Carga tipos de cuenta

    private void cargarTiposCuenta() {
        try (Connection conn = Conexion.getConnection()) {
            ResultSet rs = conn.createStatement().executeQuery("SELECT nombre FROM tipo_cuenta");
            ObservableList<String> tipos = FXCollections.observableArrayList();
            while (rs.next()) tipos.add(rs.getString("nombre"));
            comboTipoCuenta.setItems(tipos);
        } catch (Exception e) { e.printStackTrace(); }
    }

    //Carga lista de usuarios (id + nombre) para seleccionar en creación de asientos

    private void cargarUsuarios() {
        try (Connection conn = Conexion.getConnection()) {
            ResultSet rs = conn.createStatement().executeQuery("SELECT id, nombres FROM usuarios");
            ObservableList<String> usuarios = FXCollections.observableArrayList();
            while (rs.next()) usuarios.add(rs.getInt("id") + " - " + rs.getString("nombres"));
            comboUsuario.setItems(usuarios);
        } catch (Exception e) { e.printStackTrace(); }
    }

    //Registra un nuevo usuario en la BD.

    private void registrarUsuario() {
        String sql = "INSERT INTO usuarios (rol, nombres, apellido, contrasena, email) VALUES "
                + "((SELECT id FROM roles WHERE nombre = ?), ?, ?, ?, ?)";

        try (Connection conn = Conexion.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, comboRol.getValue());
            stmt.setString(2, txtNombre.getText());
            stmt.setString(3, txtApellido.getText());
            stmt.setString(4, txtContrasena.getText());
            stmt.setString(5, txtEmail.getText());
            stmt.executeUpdate();

            mostrar("Usuario registrado");
        } catch (Exception e) { e.printStackTrace(); }
    }

    //Registra una cuenta contable.

    private void registrarCuenta() {
        String sql = "INSERT INTO cuentas (nombre, tipo) VALUES (?, (SELECT id FROM tipo_cuenta WHERE nombre=?))";

        try (Connection conn = Conexion.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, txtCuenta.getText());
            stmt.setString(2, comboTipoCuenta.getValue());
            stmt.executeUpdate();

            mostrar("Cuenta registrada");
        } catch (Exception e) { e.printStackTrace(); }
    }

    //Crea un asiento contable con fecha, usuario y descripción.

    private void crearAsiento() {
        String sql = "INSERT INTO asientos (id_usuario, fecha, descripcion) VALUES (?, ?, ?)";

        try (Connection conn = Conexion.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            int idUsuario = Integer.parseInt(comboUsuario.getValue().split(" - ")[0]);

            stmt.setInt(1, idUsuario);
            stmt.setDate(2, java.sql.Date.valueOf(pickerFecha.getValue()));
            stmt.setString(3, txtDescripcion.getText());
            stmt.executeUpdate();

            mostrar("Asiento creado");
        } catch (Exception e) { e.printStackTrace(); }
    }

    //Muestra alertas informativas

    private void mostrar(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, msg);
        alert.show();
    }

    //Carga la lista de asientos

    private void cargarAsientos() {
        try (Connection conn = Conexion.getConnection()) {
            ResultSet rs = conn.createStatement().executeQuery("SELECT id, descripcion FROM asientos");
            ObservableList<String> asientos = FXCollections.observableArrayList();
            while (rs.next()) asientos.add(rs.getInt("id") + " - " + rs.getString("descripcion"));
            comboAsiento.setItems(asientos);
        } catch (Exception e) { e.printStackTrace(); }
    }

    //Carga la lista de cuentas

    private void cargarCuentas() {
        try (Connection conn = Conexion.getConnection()) {
            ResultSet rs = conn.createStatement().executeQuery("SELECT id, nombre FROM cuentas");
            ObservableList<String> cuentas = FXCollections.observableArrayList();
            while (rs.next()) cuentas.add(rs.getInt("id") + " - " + rs.getString("nombre"));
            comboCuenta.setItems(cuentas);
        } catch (Exception e) { e.printStackTrace(); }
    }

    //Registra movimientos contables dentro de un asiento.

    private void registrarMovimiento() {
        String sql = "INSERT INTO movimientos (id_asiento, id_cuenta, debe, haber) VALUES (?, ?, ?, ?)";

        try (Connection conn = Conexion.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            int idAsiento = Integer.parseInt(comboAsiento.getValue().split(" - ")[0]);
            int idCuenta = Integer.parseInt(comboCuenta.getValue().split(" - ")[0]);

            double debe = txtDebe.getText().isEmpty() ? 0 : Double.parseDouble(txtDebe.getText());
            double haber = txtHaber.getText().isEmpty() ? 0 : Double.parseDouble(txtHaber.getText());

            stmt.setInt(1, idAsiento);
            stmt.setInt(2, idCuenta);
            stmt.setDouble(3, debe);
            stmt.setDouble(4, haber);

            stmt.executeUpdate();

            mostrar("Movimiento registrado");

        } catch (Exception e) { e.printStackTrace(); }
    }

}

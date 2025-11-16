package com.example.seminario_de_practica.controllers;

import com.example.seminario_de_practica.database.Consultas;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

/* Funciones:
1: Tomar los valores de los campos del login
2: Valida que los campos no esten vacios
3: Llama a la clase Consultas para verificar si el usuario existe en la base de datos
4: Si los datos son validados, carga la ventana app.fxml y cierra el login
5: Si los datos no son validos, muestra un mensaje de alerta
 */

public class LoginController {

    // Conecta elementos del FXML utilizando @FXML
    @FXML
    private TextField txtEmail;

    @FXML
    private PasswordField txtContrasena;

    // Metodo que se ejecuta cuando el usuario hace click en el botón "Iniciar sesión"
    @FXML
    protected void onLoginClick(ActionEvent event) {

        // Obtener los valores de los campos y eliminar espacios extra

        String email = txtEmail.getText().trim();
        String contrasena = txtContrasena.getText().trim();

        // Verificar que no haya campos vacíos
        if (email.isEmpty() || contrasena.isEmpty()) {
            mostrarAlerta("Campos vacíos", "Por favor complete todos los campos.");
            return;
        }

        // Llamada a la base de datos: verificamos si el email y contraseña existen
        boolean accesoValido = Consultas.verificarLogin(email, contrasena);

        if (accesoValido) {
            // Si las credenciales son correctas, se intenta cargar la pantalla de menú
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/seminario_de_practica/views/app.fxml"));
                Parent root = loader.load();

                // Cambiar la escena a la del menú
                Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                stage.setScene(new Scene(root));
                stage.setTitle("Menú Principal - Sistema Contable");
                stage.show();

            } catch (IOException e) {
                // Si el archivo FXML no se encuentra o no puede cargarse, muestra error en consola
                e.printStackTrace();
            }
        } else {
            mostrarAlerta("Error de autenticación", "Email o contraseña incorrectos.");
        }
    }

    // Metodo reutilizable para mostrar alertas simples
    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}

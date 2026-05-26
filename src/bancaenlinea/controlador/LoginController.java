package bancaenlinea.controlador;

import bancaenlinea.Main;
import bancaenlinea.modelo.Cuenta;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * Controlador de la ventana de Login.
 * Maneja la validación de credenciales y la navegación hacia la ventana principal.
 *
 * @author Alumno
 */
public class LoginController implements Initializable {

    // ── Componentes del FXML ───────────────────────────────────────────────────
    @FXML private TextField     txtUsuario;
    @FXML private PasswordField txtPassword;
    @FXML private Label         lblError;

    // ── Inicialización ─────────────────────────────────────────────────────────
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Ocultar el mensaje de error al iniciar
        lblError.setVisible(false);
        lblError.setManaged(false);
    }

    // ── Acciones ───────────────────────────────────────────────────────────────

    /**
     * Se ejecuta al presionar el botón "Iniciar Sesión".
     * Valida los campos y las credenciales ingresadas.
     */
    @FXML
    private void iniciarSesion() {
        String usuario  = txtUsuario.getText().trim();
        String password = txtPassword.getText().trim();

        // ── Validación de campos vacíos ────────────────────────────────────────
        if (usuario.isEmpty()) {
            mostrarError("El usuario no puede estar vacío.");
            return;
        }
        if (password.isEmpty()) {
            mostrarError("La contraseña no puede estar vacía.");
            return;
        }

        // ── Buscar el usuario en el arreglo de cuentas ─────────────────────────
        Cuenta cuentaEncontrada = null;
        for (Cuenta c : Main.cuentas) {
            if (c.getLogin().equals(usuario)) {
                cuentaEncontrada = c;
                break;
            }
        }

        // ── Validar si el usuario existe ───────────────────────────────────────
        if (cuentaEncontrada == null) {
            mostrarError("Usuario incorrecto. Verifica tus datos.");
            return;
        }

        // ── Validar si la contraseña es correcta ───────────────────────────────
        if (!cuentaEncontrada.validarCuenta(usuario, password)) {
            mostrarError("Contraseña incorrecta. Inténtalo de nuevo.");
            return;
        }

        // ── Credenciales correctas: abrir ventana principal ────────────────────
        try {
            abrirVentanaPrincipal(cuentaEncontrada);
        } catch (IOException e) {
            mostrarError("Error al abrir la aplicación: " + e.getMessage());
        }
    }

    /**
     * Abre la ventana principal pasando la cuenta autenticada al controlador.
     *
     * @param cuenta Cuenta del usuario que inició sesión correctamente
     * @throws IOException Si no se puede cargar el archivo FXML
     */
    private void abrirVentanaPrincipal(Cuenta cuenta) throws IOException {
        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("/bancaenlinea/vista/Principal.fxml")
        );
        Parent root = loader.load();

        // Pasar la cuenta al controlador principal ANTES de mostrar la ventana
        PrincipalController controller = loader.getController();
        controller.setCuenta(cuenta);

        Stage stagePrincipal = new Stage();
        stagePrincipal.setTitle("Banca en Línea");
        stagePrincipal.setScene(new Scene(root));
        stagePrincipal.setMaximized(true); // Ventana maximizada según requerimiento

        // Cerrar la ventana de login
        Stage stageLogin = (Stage) txtUsuario.getScene().getWindow();
        stageLogin.close();

        stagePrincipal.show();
    }

    /**
     * Muestra un mensaje de error debajo del formulario.
     *
     * @param mensaje Texto del error a mostrar
     */
    private void mostrarError(String mensaje) {
        lblError.setText(mensaje);
        lblError.setVisible(true);
        lblError.setManaged(true);
    }
}

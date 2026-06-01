package teoria.bancaenlinea;

import java.io.IOException;
import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.control.PasswordField;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;

/**
 * Controlador encargado de gestionar la pantalla de inicio de sesión (Login)
 * dentro del sistema de banca en línea.
 * * Funciones principales:
 * - Validar que los campos de texto no estén vacíos antes de la autenticación.
 * - Invocar el mecanismo de validación de credenciales del Banco.
 * - Redirigir el flujo hacia la interfaz de Administrador o Cliente según el rol.
 * - Limpiar y ocultar los mensajes de error dinámicamente al escribir.
 * - Transferir el foco inicial al panel contenedor para evitar la selección automática del TextField.
 * * @author Leonardo, Emilio y Xavi
 */
public class LoginController {

    // =========================
    // COMPONENTES FXML
    // =========================

    @FXML
    private TextField txtUsuario;

    @FXML
    private PasswordField txtPassword;

    @FXML
    private Label lblMensaje;

    @FXML
    private Button btnLogin;

    @FXML
    private Pane loginRoot;

    // =========================
    // MÉTODO INITIALIZE
    // =========================

    /**
     * Inicializa los componentes de la vista tras cargar el archivo FXML.
     * * Configura el estado inicial de la etiqueta de error y añade listeners
     * activos a las propiedades de texto para ocultar los mensajes informativos
     * tan pronto como el usuario empiece a corregir sus entradas.
     */
    @FXML
    public void initialize() {
        // Inicializar la etiqueta de error oculta y vacía
        lblMensaje.setVisible(false);
        lblMensaje.setText("");

        // Ocultar el mensaje de error cuando el usuario modifique el campo usuario
        txtUsuario.textProperty().addListener((obs, oldText, newText) -> {
            lblMensaje.setVisible(false);
            lblMensaje.setText("");
        });

        // Ocultar el mensaje de error cuando el usuario modifique la contraseña
        txtPassword.textProperty().addListener((obs, oldText, newText) -> {
            lblMensaje.setVisible(false);
            lblMensaje.setText("");
        });

        // Solicitar de forma asíncrona el foco en el panel base para no enfocar el cuadro de texto
        Platform.runLater(() -> {
            loginRoot.requestFocus();
        });
    }

    // =========================
    // ACCIÓN INICIAR SESIÓN
    // =========================

    /**
     * Evento que se ejecuta al presionar el botón de inicio de sesión.
     * * Purifica las cadenas de entrada, valida las restricciones de campos vacíos
     * e interactúa con la lógica de persistencia estática de la clase Banco. Si las 
     * credenciales son válidas, conmuta la escena de la ventana principal y maximiza la vista.
     */
    @FXML
    private void onLoginButtonClick() {
        // Recuperar y limpiar los espacios en blanco externos de las entradas
        String usuario = txtUsuario.getText().trim();
        String password = txtPassword.getText().trim();

        // Validar la presencia de texto en el nombre de usuario
        if (usuario.isEmpty()) {
            lblMensaje.setVisible(true);
            lblMensaje.setText("Ingresa el usuario");
            return;
        }

        // Validar la presencia de texto en la contraseña
        if (password.isEmpty()) {
            lblMensaje.setVisible(true);
            lblMensaje.setText("Ingresa la contraseña");
            return;
        }

        // Consultar el servicio estático de autenticación
        Cuenta cuenta = Banco.autenticar(usuario, password);

        // Validar si la cuenta devuelta es válida
        if (cuenta != null) {

            try {
                // Derivar la navegación del escenario principal basándose en el tipo de cuenta
                if (cuenta.getTipo().equals("ADMIN")) {
                    App.setRoot("admin-view");
                } else {
                    App.setRoot("principal-view");
                }

                // Ajustar las dimensiones de la aplicación a pantalla completa
                App.maximizar();

            } catch (IOException e) {
                // Manejar excepciones de fallos en la lectura del archivo FXML de destino
                e.printStackTrace();
            }
        } else {
            // Desplegar advertencia en caso de discrepancia en las credenciales
            lblMensaje.setVisible(true);
            lblMensaje.setText("Usuario o contraseña incorrectos");
        }
    }
}
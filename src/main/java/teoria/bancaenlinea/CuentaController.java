package teoria.bancaenlinea;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;

/**
 * Controlador encargado de gestionar la vista del perfil de un usuario
 * (Cliente) autenticado en el sistema de banca en línea.
 * * Funciones principales:
 * - Recuperar la sesión de la cuenta activa desde el Banco.
 * - Desplegar la información personal del usuario en etiquetas de texto.
 * - Cargar y mostrar la foto de perfil correspondiente desde los recursos.
 * - Gestionar el cierre seguro de la ventana actual.
 * * @author Leonardo, Emilio y Xavi
 */
public class CuentaController {

    // =========================
    // COMPONENTES FXML
    // =========================

    @FXML
    private Label lblNombre;

    @FXML
    private Label lblNumeroCuenta;

    @FXML
    private Label lblTelefono;

    @FXML
    private Label lblCorreo;

    @FXML
    private ImageView imgFoto;

    // =========================
    // MÉTODO INITIALIZE
    // =========================

    /**
     * Inicializa los componentes de la vista tras cargar el archivo FXML.
     * * Recupera el objeto de la cuenta que mantiene la sesión activa en el
     * sistema y, si existe, inyecta todos sus atributos dentro de las
     * etiquetas e imágenes correspondientes en la interfaz gráfica.
     */
    @FXML
    public void initialize() {
        
        // Obtener la sesión activa de la banca en línea
        Cuenta cuenta = Banco.getCuentaActual();

        // Validar que exista un usuario autenticado antes de asignar datos
        if (cuenta != null) {
            lblNombre.setText(cuenta.getNombre());
            lblNumeroCuenta.setText(cuenta.getNumeroCuenta());
            lblTelefono.setText(cuenta.getTelefono());
            lblCorreo.setText(cuenta.getEmail());
            
            // Cargar la imagen de perfil desde el stream de recursos del proyecto
            Image image = new Image(getClass().getResourceAsStream(cuenta.getFoto()));
            imgFoto.setImage(image);
        }
    }

    // =========================
    // ACCIÓN CERRAR VENTANA
    // =========================

    /**
     * Evento que se ejecuta al presionar el botón de cerrar sesión o salir.
     * * Identifica el nodo de origen que disparó la acción para rastrear la escena
     * y el escenario (Stage) actual, logrando cerrar la ventana de manera segura.
     * * @param event Evento de acción capturado desde la interfaz gráfica.
     */
    @FXML
    public void onCerrarClick(javafx.event.ActionEvent event) {
        
        // 1. Obtenemos el elemento visual que disparó el evento (el botón 'X' o el botón 'Cerrar')
        javafx.scene.Node source = (javafx.scene.Node) event.getSource();

        // 2. A partir de ese botón, buscamos en qué ventana (Stage) está metido
        javafx.stage.Stage stage = (javafx.stage.Stage) source.getScene().getWindow();

        // 3. ¡Cerramos esa ventana!
        stage.close();
    }
}
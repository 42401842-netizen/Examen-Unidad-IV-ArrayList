package bancaenlinea.controlador;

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
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * Controlador de la ventana principal de la aplicación.
 * Muestra el saldo, permite depósitos y retiros, y accede a los datos de cuenta.
 *
 * @author Alumno
 */
public class PrincipalController implements Initializable {

    // ── Componentes del FXML ───────────────────────────────────────────────────
    @FXML private Label  lblBienvenida;       // "Bienvenido, admin"
    @FXML private Label  lblSaldo;            // "$10,000.00"

    // Panel de transacción (aparece/desaparece)
    @FXML private VBox   panelTransaccion;
    @FXML private Label  lblTituloPanel;      // "Depositar Efectivo" o "Retirar Efectivo"
    @FXML private Label  lblMaximo;           // "Máximo: $100,000" o "Máximo: $X"
    @FXML private TextField txtCantidad;
    @FXML private Label  lblErrorTransaccion;

    // ── Estado interno ─────────────────────────────────────────────────────────
    private Cuenta cuentaActual;
    private boolean modoDeposito = true; // true = depositar, false = retirar

    // ── Inicialización ─────────────────────────────────────────────────────────
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // El panel de transacción inicia oculto
        panelTransaccion.setVisible(false);
        panelTransaccion.setManaged(false);
        lblErrorTransaccion.setVisible(false);
        lblErrorTransaccion.setManaged(false);
    }

    /**
     * Recibe la cuenta autenticada desde el LoginController y actualiza la UI.
     *
     * @param cuenta Cuenta del usuario que inició sesión
     */
    public void setCuenta(Cuenta cuenta) {
        this.cuentaActual = cuenta;
        actualizarUI();
    }

    // ── Actualización de interfaz ──────────────────────────────────────────────

    /**
     * Refresca el saldo y la bienvenida en la pantalla.
     */
    private void actualizarUI() {
        lblBienvenida.setText("Bienvenido, " + cuentaActual.getLogin());
        lblSaldo.setText(String.format("$%,.2f", cuentaActual.getSaldo()));
    }

    // ── Acciones de botones ────────────────────────────────────────────────────

    /**
     * Muestra el panel de depósito en la parte inferior.
     */
    @FXML
    private void mostrarDeposito() {
        modoDeposito = true;
        lblTituloPanel.setText("Depositar Efectivo");
        lblMaximo.setText("Máximo: $100,000");
        txtCantidad.clear();
        ocultarErrorTransaccion();
        mostrarPanelTransaccion();
    }

    /**
     * Muestra el panel de retiro en la parte inferior.
     */
    @FXML
    private void mostrarRetiro() {
        modoDeposito = false;
        lblTituloPanel.setText("Retirar Efectivo");
        lblMaximo.setText("Máximo: " + String.format("$%,.2f", cuentaActual.getSaldo()));
        txtCantidad.clear();
        ocultarErrorTransaccion();
        mostrarPanelTransaccion();
    }

    /**
     * Confirma la operación de depósito o retiro.
     * Valida la cantidad ingresada y actualiza el saldo.
     */
    @FXML
    private void confirmarOperacion() {
        String texto = txtCantidad.getText().trim();

        // ── Validar que no esté vacío ──────────────────────────────────────────
        if (texto.isEmpty()) {
            mostrarErrorTransaccion("Ingresa una cantidad válida.");
            return;
        }

        // ── Validar que sea un número ──────────────────────────────────────────
        double cantidad;
        try {
            cantidad = Double.parseDouble(texto.replace(",", "."));
        } catch (NumberFormatException e) {
            mostrarErrorTransaccion("Ingresa una cantidad válida.");
            return;
        }

        // ── Ejecutar la operación ──────────────────────────────────────────────
        boolean exito;
        if (modoDeposito) {
            exito = cuentaActual.depositar(cantidad);
            if (!exito) {
                mostrarErrorTransaccion("La cantidad debe ser mayor a $0 y máximo $100,000.");
                return;
            }
        } else {
            exito = cuentaActual.retirar(cantidad);
            if (!exito) {
                mostrarErrorTransaccion("Ingresa una cantidad válida (máximo: $"
                    + String.format("%,.2f", cuentaActual.getSaldo()) + ").");
                return;
            }
        }

        // ── Operación exitosa: actualizar UI y ocultar panel ──────────────────
        actualizarUI();
        cancelarOperacion();
    }

    /**
     * Cancela la operación y oculta el panel de transacción.
     */
    @FXML
    private void cancelarOperacion() {
        panelTransaccion.setVisible(false);
        panelTransaccion.setManaged(false);
        ocultarErrorTransaccion();
        txtCantidad.clear();
    }

    /**
     * Abre la ventana modal con los datos de la cuenta actual.
     */
    @FXML
    private void abrirMiCuenta() {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/bancaenlinea/vista/MiCuenta.fxml")
            );
            Parent root = loader.load();

            // Pasar la cuenta al controlador de MiCuenta
            CuentaController controller = loader.getController();
            controller.setCuenta(cuentaActual);

            Stage modal = new Stage();
            modal.setTitle("Información de Cuenta");
            modal.setScene(new Scene(root));
            modal.initModality(Modality.APPLICATION_MODAL); // Ventana modal
            modal.setResizable(false);
            modal.showAndWait();

        } catch (IOException e) {
            System.err.println("Error al abrir Mi Cuenta: " + e.getMessage());
        }
    }

    /**
     * Cierra la sesión y termina la aplicación.
     */
    @FXML
    private void cerrarSesion() {
        Stage stage = (Stage) lblSaldo.getScene().getWindow();
        stage.close();
    }

    // ── Auxiliares ─────────────────────────────────────────────────────────────

    private void mostrarPanelTransaccion() {
        panelTransaccion.setVisible(true);
        panelTransaccion.setManaged(true);
    }

    private void mostrarErrorTransaccion(String mensaje) {
        lblErrorTransaccion.setText(mensaje);
        lblErrorTransaccion.setVisible(true);
        lblErrorTransaccion.setManaged(true);
    }

    private void ocultarErrorTransaccion() {
        lblErrorTransaccion.setVisible(false);
        lblErrorTransaccion.setManaged(false);
    }
}

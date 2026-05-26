package teoria.bancaenlinea;

import java.io.IOException;
import java.util.Optional;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

public class PrincipalController {
    // =========================
    // COMPONENTES PRINCIPALES
    // =========================

    @FXML
    private Label lblSaldo;

    @FXML
    private Label lblBienvenida;

    @FXML
    private Button btnDepositar;

    @FXML
    private Button btnRetirar;

    @FXML
    private Button btnMiCuenta;

    @FXML
    private Button btnSalir;

    // =========================
    // PANEL DE TRANSACCIONES
    // =========================
    @FXML
    private Pane panelTransaccion;

    @FXML
    private Label lblTituloOperacion;

    @FXML
    private TextField txtCantidad;

    @FXML
    private Label lblMensaje;

    @FXML
    private Label lblMaximo;

    // =========================
    // VARIABLES
    // =========================
    private Cuenta cuentaActual;
    private boolean esDeposito = true;

    private static final double LIMITE_DEPOSITO = 1000000.00;

    // =========================
    // INITIALIZE
    // =========================
    @FXML
    public void initialize() {

        // Obtener la cuenta que inició sesión
        cuentaActual = Banco.getCuentaActual();

        // Validar que exista una cuenta activa
        if (cuentaActual == null) {
            lblBienvenida.setText("No hay sesión iniciada");
            lblSaldo.setText("$0.00");
            panelTransaccion.setVisible(false);
            return;
        }

        // Mostrar nombre del usuario
        lblBienvenida.setText("Bienvenido, " + cuentaActual.getNombre());

        // Mostrar saldo actual
        actualizarSaldo();

        // Ocultar panel al iniciar
        panelTransaccion.setVisible(false);

        // Limpiar mensajes
        lblMensaje.setText("");

        lblMensaje.setVisible(false);
        lblMensaje.setManaged(false);

        // Cuando el usuario escriba, ocultar automáticamente el mensaje de error
        txtCantidad.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*(\\.\\d*)?")) {

                javafx.application.Platform.runLater(() -> {
                    txtCantidad.setText(oldValue);
                    txtCantidad.positionCaret(oldValue.length());
                });

                return;
            }
            lblMensaje.setText("");
            lblMensaje.setVisible(false);
            lblMensaje.setManaged(false);
        });

        // Mostrar saldo máximo permitido
        actualizarLimiteOperacion();

        Platform.runLater(() -> {

            Stage stage = (Stage) btnSalir.getScene().getWindow();

            stage.setOnCloseRequest((WindowEvent event) -> {

                boolean deseaSalir = confirmarSalida();

                if (deseaSalir) {

                    Banco.cerrarSesion();
                    System.exit(0);

                } else {

                    event.consume();

                }
            });
        });
    }

    // =========================
    // ACTUALIZAR SALDO
    // =========================
    private void actualizarSaldo() {
        lblSaldo.setText(String.format("$%,.2f", cuentaActual.getSaldo()));
    }

    // =========================
    // MOSTRAR PANEL DE DEPÓSITO
    // =========================
    @FXML
    private void onDepositarClick() {
        esDeposito = true;
        lblTituloOperacion.setText("Depositar Efectivo");
        txtCantidad.clear();
        lblMensaje.setText("");

        // En depósito no hay límite, pero mostramos el saldo actual
        actualizarLimiteOperacion();

        panelTransaccion.setVisible(true);
    }

    // =========================
    // MOSTRAR PANEL DE RETIRO
    // =========================
    @FXML
    private void onRetirarClick() {
        esDeposito = false;
        lblTituloOperacion.setText("Retirar Efectivo");
        txtCantidad.clear();
        lblMensaje.setText("");

        // Mostrar el saldo disponible como máximo
        actualizarLimiteOperacion();

        panelTransaccion.setVisible(true);
    }

    // =========================
    // CONFIRMAR OPERACIÓN
    // =========================
    @FXML
    private void onConfirmarClick() {
        try {
            double cantidad = Double.parseDouble(txtCantidad.getText());

            // Validar cantidad mayor que cero
            if (cantidad <= 0) {
                mostrarError("Ingresa una cantidad válida");
                return;
            }

            // VALIDAR LÍMITE MÁXIMO DE DEPÓSITO
            if (esDeposito && cantidad > LIMITE_DEPOSITO) {
                mostrarError(String.format("El depósito máximo permitido es de $%,.2f", LIMITE_DEPOSITO));
                return;
            }

            boolean operacionExitosa;

            if (esDeposito) {
                operacionExitosa = cuentaActual.depositar(cantidad);
            } else {
                operacionExitosa = cuentaActual.retirar(cantidad);
            }

            // Si no hay saldo suficiente
            if (!operacionExitosa) {
                mostrarError("Saldo insuficiente");
                return;
            }

            // Operación exitosa
            actualizarSaldo();
            actualizarLimiteOperacion();

            // Ocultar mensaje de error
            lblMensaje.setVisible(false);
            lblMensaje.setManaged(false);
            lblMensaje.setText("");

            // Limpiar campo
            txtCantidad.clear();

            // Ocultar panel
            panelTransaccion.setVisible(false);

        } catch (NumberFormatException e) {
            mostrarError("Solo se permiten números");
        }
    }

    // =========================
    // CANCELAR OPERACIÓN
    // =========================
    @FXML
    private void onCancelarClick() {
        panelTransaccion.setVisible(false);
        txtCantidad.clear();
        lblMensaje.setText("");
        lblMensaje.setVisible(false);
        lblMensaje.setManaged(false);
    }

    // =========================
    // MI CUENTA
    // =========================
    @FXML
    private void onMiCuentaClick() {

        try {
            javafx.fxml.FXMLLoader fxmlLoader = new javafx.fxml.FXMLLoader(getClass().getResource("cuenta-view.fxml"));
            javafx.scene.Parent root = fxmlLoader.load();

            javafx.stage.Stage stage = new javafx.stage.Stage();

            stage.initStyle(javafx.stage.StageStyle.TRANSPARENT);

            stage.initModality(javafx.stage.Modality.APPLICATION_MODAL);

            javafx.scene.Scene scene = new javafx.scene.Scene(root);
            scene.setFill(javafx.scene.paint.Color.TRANSPARENT);
            stage.setScene(scene);
            stage.showAndWait();

        } catch (java.io.IOException e) {
            System.out.println("No se pudo cargar la ventana de Mi Cuenta.");
            e.printStackTrace();
        }
    }

    // =========================
    // SALIR
    // =========================
    @FXML
    private void onSalirClick() {

        boolean deseaSalir = confirmarSalida();

        if (deseaSalir) {

            Banco.cerrarSesion();
            System.exit(0);

        }
    }

    private boolean confirmarSalida() {

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);

        alert.setTitle("Cerrar sesión");
        alert.setHeaderText("¿Deseas salir de la aplicación?");
        alert.setContentText("Se cerrará tu sesión actual.");

        alert.initModality(javafx.stage.Modality.APPLICATION_MODAL);

        Optional<ButtonType> resultado = alert.showAndWait();

        return resultado.isPresent() && resultado.get() == ButtonType.OK;
    }

    // =========================
    // Saldo Maximo
    // =========================
    private void actualizarLimiteOperacion() {
        if (esDeposito) {
            // En depósito mostrar un máximo fijo
            lblMaximo.setText(String.format("Máximo: $%,.2f", LIMITE_DEPOSITO));
        } else {
            // En retiro mostrar el saldo disponible
            lblMaximo.setText(String.format("Máximo: $%,.2f", cuentaActual.getSaldo()));
        }
    }

    // =========================
    // Mostrar el error
    // =========================
    private void mostrarError(String mensaje) {
        lblMensaje.setText(mensaje);

        // Hacer visible el Label
        lblMensaje.setVisible(true);

        // managed=true hace que JavaFX reserve espacio y lo muestre
        lblMensaje.setManaged(true);

        // Seleccionar todo el texto del TextField
        txtCantidad.requestFocus();
        txtCantidad.selectAll();
    }
}

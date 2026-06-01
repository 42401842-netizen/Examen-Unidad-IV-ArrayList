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

/**
 * Controlador principal encargado de gestionar el panel de control (Dashboard)
 * de un cliente autenticado dentro del sistema de banca en línea.
 * * Funciones principales:
 * - Desplegar el saludo de bienvenida personalizado y el saldo en tiempo real.
 * - Alternar de forma dinámica el panel de transacciones para depósitos o retiros.
 * - Controlar y restringir los montos máximos tanto de retiro (saldo) como de depósito (límite fijo).
 * - Sanitizar la entrada de datos monetarios en tiempo real usando listeners y expresiones regulares.
 * - Gestionar el cierre controlado de la sesión mediante alertas de confirmación del sistema.
 * * @author Leonardo, Emilio y Xavi
 */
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
    
    /**
     * Modelo de la cuenta que mantiene la sesión abierta en el controlador.
     */
    private Cuenta cuentaActual;
    
    /**
     * Bandera para discriminar la operación en curso (true para Depósito, false para Retiro).
     */
    private boolean esDeposito = true;

    /**
     * Constante que dictamina el límite financiero máximo permitido por transacción de depósito.
     */
    private static final double LIMITE_DEPOSITO = 1000000.00;

    // =========================
    // INITIALIZE
    // =========================
    
    /**
     * Inicializa los componentes y listeners de la interfaz principal tras cargar el FXML.
     * * Recupera la sesión activa, inicializa las etiquetas de texto, oculta los contenedores 
     * transaccionales y asocia un filtro regex al TextField de montos para admitir únicamente
     * formatos decimales válidos, además de interceptar el cierre nativo de la ventana (X).
     */
    @FXML
    public void initialize() {

        // Obtener la cuenta que inició sesión
        cuentaActual = Banco.getCuentaActual();

        // Validar que exista una cuenta activa en el sistema para prevenir NullPointerException
        if (cuentaActual == null) {
            lblBienvenida.setText("No hay sesión iniciada");
            lblSaldo.setText("$0.00");
            panelTransaccion.setVisible(false);
            return;
        }

        // Mostrar nombre del usuario titular
        lblBienvenida.setText("Bienvenido, " + cuentaActual.getNombre());

        // Mostrar saldo actual formateado
        actualizarSaldo();

        // Ocultar panel transaccional en el arranque
        panelTransaccion.setVisible(false);

        // Limpiar y retirar del layout la etiqueta de mensajes de error
        lblMensaje.setText("");
        lblMensaje.setVisible(false);
        lblMensaje.setManaged(false);

        // Validar la entrada de texto: admite enteros y hasta un punto decimal
        txtCantidad.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*(\\.\\d*)?")) {
                // Forzar la restauración del valor previo en el siguiente ciclo de eventos de UI
                javafx.application.Platform.runLater(() -> {
                    txtCantidad.setText(oldValue);
                    txtCantidad.positionCaret(oldValue.length());
                });
                return;
            }
            // Ocultar y liberar espacio del mensaje de error si el usuario modifica el campo
            lblMensaje.setText("");
            lblMensaje.setVisible(false);
            lblMensaje.setManaged(false);
        });

        // Mostrar el tope máximo permitido según la operación seleccionada
        actualizarLimiteOperacion();

        // Configurar el comportamiento de cierre de la ventana nativa (botón X del SO)
        Platform.runLater(() -> {
            Stage stage = (Stage) btnSalir.getScene().getWindow();
            stage.setOnCloseRequest((WindowEvent event) -> {
                boolean deseaSalir = confirmarSalida();
                if (deseaSalir) {
                    Banco.cerrarSesion();
                    System.exit(0);
                } else {
                    // Consumir el evento para cancelar la destrucción de la ventana
                    event.consume();
                }
            });
        });
    }

    // =========================
    // ACTUALIZAR SALDO
    // =========================
    
    /**
     * Sincroniza la etiqueta de saldo visual aplicando un formato de moneda local
     * con separador de miles y dos posiciones decimales fijas.
     */
    private void actualizarSaldo() {
        lblSaldo.setText(String.format("$%,.2f", cuentaActual.getSaldo()));
    }

    // =========================
    // MOSTRAR PANEL DE DEPÓSITO
    // =========================
    
    /**
     * Configura los textos e indicadores visuales para la operación de abono, 
     * limpia el formulario y despliega el panel de transacciones.
     */
    @FXML
    private void onDepositarClick() {
        esDeposito = true;
        lblTituloOperacion.setText("Depositar Efectivo");
        txtCantidad.clear();
        lblMensaje.setText("");

        // Cargar el límite fijo correspondiente a depósitos
        actualizarLimiteOperacion();
        panelTransaccion.setVisible(true);
    }

    // =========================
    // MOSTRAR PANEL DE RETIRO
    // =========================
    
    /**
     * Configura los textos e indicadores visuales para la operación de extracción,
     * limpia el formulario y despliega el panel de transacciones.
     */
    @FXML
    private void onRetirarClick() {
        esDeposito = false;
        lblTituloOperacion.setText("Retirar Efectivo");
        txtCantidad.clear();
        lblMensaje.setText("");

        // Cargar el saldo disponible de la cuenta como límite máximo
        actualizarLimiteOperacion();
        panelTransaccion.setVisible(true);
    }

    // =========================
    // CONFIRMAR OPERACIÓN
    // =========================
    
    /**
     * Procesa la solicitud financiera del panel de transacciones.
     * * Realiza el parsing numérico de la cantidad, comprueba que sea un valor estrictamente
     * positivo, valida los techos máximos de depósito/retiro y delega la mutación al 
     * modelo Cuenta. En caso de éxito, actualiza la UI y resetea los campos.
     */
    @FXML
    private void onConfirmarClick() {
        try {
            double cantidad = Double.parseDouble(txtCantidad.getText());

            // Validar que la cantidad ingresada no sea negativa ni nula
            if (cantidad <= 0) {
                mostrarError("Ingresa una cantidad válida");
                return;
            }

            // VALIDAR LÍMITE MÁXIMO DE DEPÓSITO INSTITUCIONAL
            if (esDeposito && cantidad > LIMITE_DEPOSITO) {
                mostrarError(String.format("El depósito máximo permitido es de $%,.2f", LIMITE_DEPOSITO));
                return;
            }

            boolean operacionExitosa;

            // Delegar la lógica financiera directa al modelo de negocio de la cuenta
            if (esDeposito) {
                operacionExitosa = cuentaActual.depositar(cantidad);
            } else {
                operacionExitosa = cuentaActual.retirar(cantidad);
            }

            // Validar si el modelo rechazó la transacción (e.g., fondos insuficientes)
            if (!operacionExitosa) {
                mostrarError("Saldo insuficiente");
                return;
            }

            // Sincronizar cambios en los componentes informativos ante una operación exitosa
            actualizarSaldo();
            actualizarLimiteOperacion();

            // Limpiar, ocultar y retirar la etiqueta de error del árbol de renderizado
            lblMensaje.setVisible(false);
            lblMensaje.setManaged(false);
            lblMensaje.setText("");

            // Limpiar el campo de texto y descartar el panel secundario
            txtCantidad.clear();
            panelTransaccion.setVisible(false);

        } catch (NumberFormatException e) {
            // Mitigar excepciones en caso de cadenas vacías o strings mal estructurados
            mostrarError("Solo se permiten números");
        }
    }

    // =========================
    // CANCELAR OPERACIÓN
    // =========================
    
    /**
     * Oculta el panel transaccional y restablece las variables gráficas de error
     * y campos de texto a sus estados iniciales.
     */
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
    
    /**
     * Carga de manera dinámica el archivo FXML del perfil del cliente en una nueva 
     * ventana con propiedades de transparencia y de tipo modal de aplicación.
     */
    @FXML
    private void onMiCuentaClick() {
        try {
            javafx.fxml.FXMLLoader fxmlLoader = new javafx.fxml.FXMLLoader(getClass().getResource("cuenta-view.fxml"));
            javafx.scene.Parent root = fxmlLoader.load();

            javafx.stage.Stage stage = new javafx.stage.Stage();
            
            // Configurar estilos decorativos transparentes para vistas personalizadas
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
    
    /**
     * Evento asociado al botón de salida. Despliega la confirmación de diálogo y, 
     * si se aprueba, destruye la sesión en el Banco y detiene la JVM.
     */
    @FXML
    private void onSalirClick() {
        boolean deseaSalir = confirmarSalida();
        if (deseaSalir) {
            Banco.cerrarSesion();
            System.exit(0);
        }
    }

    /**
     * Despliega una alerta emergente de tipo CONFIRMATION bloqueando la interfaz.
     * * @return true si el usuario presiona el botón 'Aceptar/OK', false en caso contrario.
     */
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
    // ACTUALIZAR LIMITE OPERACIÓN
    // =========================
    
    /**
     * Evalúa el tipo de transacción activa para actualizar la etiqueta descriptiva del monto 
     * máximo, alternando entre la constante de depósito y los fondos líquidos del cliente.
     */
    private void actualizarLimiteOperacion() {
        if (esDeposito) {
            // En depósito mostrar un máximo fijo institucional
            lblMaximo.setText(String.format("Máximo: $%,.2f", LIMITE_DEPOSITO));
        } else {
            // En retiro mostrar el saldo líquido disponible de la cuenta
            lblMaximo.setText(String.format("Máximo: $%,.2f", cuentaActual.getSaldo()));
        }
    }

    // =========================
    // MOSTRAR EL ERROR
    // =========================
    
    /**
     * Gestiona la visualización del mensaje de error dentro de la ventana de transacciones.
     * * Configura el texto del label, activa sus parámetros de renderizado en el Layout 
     * (managed) y realiza una selección total sobre el campo numérico para facilitar la reescritura.
     * * @param mensaje Cadena de caracteres que describe el error financiero.
     */
    private void mostrarError(String mensaje) {
        lblMensaje.setText(mensaje);

        // Hacer visible el Label
        lblMensaje.setVisible(true);

        // managed=true le indica a JavaFX que recalcule el Layout reservando espacio para el nodo
        lblMensaje.setManaged(true);

        // Focalizar y seleccionar todo el texto del TextField para agilizar la corrección
        txtCantidad.requestFocus();
        txtCantidad.selectAll();
    }
}
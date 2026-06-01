package teoria.bancaenlinea;

import java.text.Normalizer;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * Controlador de la interfaz de administración para el sistema
 * de banca en línea.
 * * Funciones principales:
 * - Cargar de forma dinámica las tarjetas visuales de los clientes.
 * - Filtrar clientes en tiempo real por nombre, usuario, teléfono, email o cuenta.
 * - Normalizar textos eliminando acentos, mayúsculas y espacios innecesarios.
 * - Desplegar la ventana modal para el registro de nuevos clientes.
 * - Actualizar automáticamente la vista ante cambios (altas, bajas o búsquedas).
 * * @author Leonardo, Emilio y Xavi
 */
public class AdminController {

    // =========================
    // COMPONENTES FXML
    // =========================

    @FXML
    private Button btnNuevoCliente;

    @FXML
    private TextField txtBuscar;

    @FXML
    private FlowPane contenedorClientes;

    // =========================
    // MÉTODO INITIALIZE
    // =========================

    /**
     * Inicializa la vista del administrador tras cargar el archivo FXML.
     * * Configura el listener de escucha activa en el campo de texto de búsqueda
     * para filtrar los registros en tiempo real e invoca la carga inicial.
     */
    @FXML
    public void initialize() {

        // Añadir un listener al cambio de texto de la barra de búsqueda
        txtBuscar.textProperty().addListener((observable, oldValue, newValue) -> {
            filtrarClientes(newValue);
        });

        // Realizar la carga inicial de las cuentas registradas
        cargarCuentas();
    }

    // =========================
    // ACCIÓN NUEVO CLIENTE
    // =========================

    /**
     * Evento que se ejecuta al presionar el botón para agregar un nuevo cliente.
     * * Carga el formulario de creación de forma modal bloqueando la ventana de origen.
     * Al cerrarse la ventana modal, actualiza el contenedor respetando el filtro actual.
     */
    @FXML
    private void onNuevoClienteClick() {
        try {

            // Cargar el archivo FXML correspondiente a la vista de alta
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("nuevo-cliente-view.fxml")
            );

            Parent root = loader.load();

            // Configurar el nuevo escenario de forma modal
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle("Nuevo Cliente");
            stage.setScene(new Scene(root));
            stage.showAndWait();

            // Recargar respetando lo que esté escrito en la búsqueda
            cargarCuentas(txtBuscar.getText());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // =========================
    // FILTRAR CLIENTES
    // =========================

    /**
     * Invoca la recarga del panel de visualización basándose
     * en el criterio de búsqueda ingresado por el usuario.
     * * @param textoBusqueda Cadena de texto empleada como filtro.
     */
    private void filtrarClientes(String textoBusqueda) {
        cargarCuentas(textoBusqueda);
    }

    // =========================
    // CARGAR CUENTAS (SIN FILTRO)
    // =========================

    /**
     * Sobrecarga del método encargado de renderizar las cuentas en la vista.
     * Realiza una llamada por defecto enviando una cadena vacía (sin filtro).
     */
    private void cargarCuentas() {
        cargarCuentas("");
    }

    // =========================
    // CARGAR CUENTAS (CON FILTRO)
    // =========================

    /**
     * Limpia el contenedor visual y recorre la lista global de cuentas del sistema.
     * * Genera dinámicamente una tarjeta visual para cada cuenta que cumpla las
     * condiciones de ser un "CLIENTE" y coincidir con el texto de búsqueda. También
     * inyecta el callback para responder a eventos de eliminación.
     * * @param textoBusqueda Cadena de texto purificada para evaluar coincidencias.
     */
    private void cargarCuentas(String textoBusqueda) {

        // Vaciar por completo el panel contenedor antes de redibujar
        contenedorClientes.getChildren().clear();

        // Normalizar el texto de búsqueda para evitar conflictos de formato
        String busqueda = normalizar(textoBusqueda);

        try {

            // Recorrer la lista dinámica global en el modelo Banco
            for (Cuenta cliente : Banco.getCuentas()) {

                // SOLO MOSTRAR CLIENTES (ignorar administradores)
                if (!cliente.getTipo().equals("CLIENTE")) {
                    continue;
                }

                // SI HAY TEXTO DE BÚSQUEDA, FILTRAR
                if (!busqueda.isEmpty() && !coincideConBusqueda(cliente, busqueda)) {
                    continue;
                }

                // Cargar dinámicamente la subvista de la tarjeta del cliente
                FXMLLoader loader = new FXMLLoader(
                        getClass().getResource("cliente-tarjeta-view.fxml")
                );

                VBox tarjeta = loader.load();

                // Obtener y configurar el controlador de la tarjeta asignando el modelo
                ClienteTarjetaController controller = loader.getController();
                controller.setCliente(cliente);

                // Configurar el Runnable para refrescar el panel principal al eliminar
                controller.setOnEliminar(() -> {
                    cargarCuentas(txtBuscar.getText());
                });

                // Insertar el componente gráfico procesado al FlowPane contenedor
                contenedorClientes.getChildren().add(tarjeta);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // =========================
    // COINCIDE CON BÚSQUEDA
    // =========================

    /**
     * Compara los campos del cliente contra la cadena ingresada por el usuario.
     * * Aplica normalización a cada atributo string del objeto cuenta para garantizar
     * que la búsqueda no se vea afectada por acentos o mayúsculas.
     * * @param cliente  Objeto Cuenta a evaluar.
     * @param busqueda Texto del filtro ya normalizado.
     * @return true si el texto coincide con al menos uno de los campos,
     * false en caso contrario.
     */
    private boolean coincideConBusqueda(Cuenta cliente, String busqueda) {

        // Validar coincidencias parciales en cualquiera de los atributos del cliente
        return normalizar(cliente.getNombre()).contains(busqueda)
                || normalizar(cliente.getLogin()).contains(busqueda)
                || normalizar(cliente.getTelefono()).contains(busqueda)
                || normalizar(cliente.getEmail()).contains(busqueda)
                || normalizar(cliente.getNumeroCuenta()).contains(busqueda);
    }

    // =========================
    // NORMALIZAR
    // =========================

    /**
     * Transforma una cadena de caracteres quitándole tildes, signos diacríticos,
     * convirtiéndola por completo a minúsculas y removiendo espacios externos.
     * * @param texto Cadena original con posibles irregularidades de escritura.
     * @return Cadena procesada limpia, lista para comparaciones.
     */
    private String normalizar(String texto) {

        // Controlar punteros nulos regresando una cadena vacía limpia
        if (texto == null) {
            return "";
        }

        // Descomponer los caracteres con acento en sus componentes base
        String textoNormalizado = Normalizer.normalize(texto, Normalizer.Form.NFD);

        // Remover mediante expresión regular todas las marcas diacríticas (acentos)
        textoNormalizado = textoNormalizado.replaceAll("\\p{M}", "");

        // Retornar en minúsculas y sin espacios al inicio ni al final
        return textoNormalizado.toLowerCase().trim();
    }
}
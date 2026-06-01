package teoria.bancaenlinea;

import java.io.File;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

/**
 * Controlador encargado de gestionar la ventana de modificación de datos
 * de un cliente existente dentro del sistema de banca en línea.
 * * Funciones principales:
 * - Cargar los datos actuales del cliente en el formulario.
 * - Discernir el origen de la imagen de perfil (recurso interno o archivo externo).
 * - Permitir la selección de una nueva imagen mediante un FileChooser de imágenes.
 * - Restablecer la foto de perfil del usuario a una imagen por defecto.
 * - Guardar las modificaciones directamente en el modelo de la cuenta y cerrar la ventana.
 * * @author Leonardo, Emilio y Xavi
 */
public class EditarClienteController {

    // =========================
    // COMPONENTES FXML
    // =========================

    @FXML
    private TextField txtNombre;

    @FXML
    private TextField txtCuenta;

    @FXML
    private TextField txtTelefono;

    @FXML
    private TextField txtEmail;

    @FXML
    private TextField txtUsuario;

    @FXML
    private Button btnActualizar;

    @FXML
    private Button btnCancelar;

    @FXML
    private ImageView imgFoto;

    // =========================
    // ATRIBUTOS
    // =========================

    /**
     * Instancia del cliente cuyas propiedades están siendo editadas.
     */
    private Cuenta cliente;

    /**
     * Cadena que almacena de forma temporal la ruta de la foto seleccionada.
     */
    private String rutaFoto;

    // =========================
    // ASIGNAR CLIENTE
    // =========================

    /**
     * Vincula el objeto Cuenta al controlador y rellena los campos del 
     * formulario gráfico con los valores actuales del cliente.
     * * @param cliente Instancia del cliente a editar.
     */
    public void setCliente(Cuenta cliente) {

        this.cliente = cliente;

        // Cargar los valores de texto del cliente en los componentes gráficos
        txtUsuario.setText(cliente.getLogin());
        txtNombre.setText(cliente.getNombre());
        txtTelefono.setText(cliente.getTelefono());
        txtEmail.setText(cliente.getEmail());
        txtCuenta.setText(cliente.getNumeroCuenta());
        
        // Almacenar y cargar la foto actual
        rutaFoto = cliente.getFoto();

        try {
            Image imagen;

            // Validar si la foto proviene del sistema de archivos local o del proyecto
            if (rutaFoto.startsWith("file:")) {
                imagen = new Image(rutaFoto);
            } else {
                imagen = new Image(
                        getClass().getResourceAsStream(rutaFoto)
                );
            }

            imgFoto.setImage(imagen);

        } catch (Exception e) {
            // Manejar error en caso de fallo en la ruta o archivo corrupto
            System.out.println("No se pudo cargar la foto");
        }
    }

    // =========================
    // ACCIÓN SELECCIONAR FOTO
    // =========================

    /**
     * Evento que abre un explorador de archivos nativo del sistema operativo.
     * * Filtra la selección para permitir únicamente extensiones de imagen (.png, 
     * .jpg, .jpeg) y, si el usuario selecciona un archivo válido, actualiza el
     * contenedor y guarda su URI.
     * * @param event Evento de acción capturado desde la interfaz gráfica.
     */
    @FXML
    private void onSeleccionarFotoClick(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();

        // Aplicar filtros de extensión para restringir la selección a imágenes
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(
                        "Imágenes", "*.png", "*.jpg", "*.jpeg"
                )
        );

        // Desplegar el cuadro de diálogo de apertura de archivo
        File archivo = fileChooser.showOpenDialog(null);

        // Si se seleccionó un archivo válido, cargar la nueva imagen
        if (archivo != null) {
            rutaFoto = archivo.toURI().toString();
            Image imagen = new Image(rutaFoto);
            imgFoto.setImage(imagen);
        }
    }

    // =========================
    // ACCIÓN QUITAR FOTO
    // =========================

    /**
     * Evento que restablece la foto del cliente asignando la ruta de la
     * imagen genérica por defecto contenida en los recursos del proyecto.
     * * @param event Evento de acción capturado desde la interfaz gráfica.
     */
    @FXML
    private void onQuitarFotoClick(ActionEvent event) {
        
        // Definir la ruta del recurso por defecto
        rutaFoto = "/teoria/bancaenlinea/fotos/default.png";

        // Cargar el stream de la imagen por defecto
        Image imagenDefault = new Image(
                getClass().getResourceAsStream("/teoria/bancaenlinea/fotos/default.png")
        );

        imgFoto.setImage(imagenDefault);
    }

    // =========================
    // ACCIÓN CANCELAR
    // =========================

    /**
     * Cierra la ventana actual sin salvar ningún cambio realizado en el formulario.
     * * @param event Evento de acción capturado desde la interfaz gráfica.
     */
    @FXML
    private void onCancelarClick(ActionEvent event) {
        // Rastrear la ventana desde el botón de cancelar para proceder a cerrarla
        Stage stage = (Stage) btnCancelar.getScene().getWindow();
        stage.close();
    }

    // =========================
    // ACCIÓN ACTUALIZAR
    // =========================

    /**
     * Transfiere las cadenas de texto del formulario gráfico hacia las propiedades
     * mutadoras (setters) del objeto cliente para guardar los cambios y cierra la vista.
     * * @param event Evento de acción capturado desde la interfaz gráfica.
     */
    @FXML
    private void onActualizarButtonClick(ActionEvent event) {

        // Modificar los atributos en el objeto original del modelo
        cliente.setLogin(txtUsuario.getText());
        cliente.setNombre(txtNombre.getText());
        cliente.setTelefono(txtTelefono.getText());
        cliente.setEmail(txtEmail.getText());
        cliente.setNumeroCuenta(txtCuenta.getText());
        cliente.setFoto(rutaFoto);

        // Rastrear la ventana desde el botón de actualizar para cerrarla de forma exitosa
        Stage stage = (Stage) btnActualizar.getScene().getWindow();
        stage.close();
    }
}
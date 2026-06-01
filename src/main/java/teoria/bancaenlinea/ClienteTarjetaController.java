package teoria.bancaenlinea;

import java.util.Optional;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.stage.Stage;

/**
 * Controlador encargado de gestionar la vista de tarjeta de un cliente
 * dentro del sistema de banca en línea.
 * * Funciones principales:
 * - Mostrar la información detallada del cliente de forma visual.
 * - Recortar la foto de perfil en forma circular.
 * - Permitir la edición de los datos del cliente abriendo una ventana externa.
 * - Gestionar la eliminación del cliente mediante un diálogo de confirmación personalizado.
 * - Notificar mediante un callback (Runnable) cuando el cliente ha sido eliminado.
 * * @author Leonardo, Emilio y Xavi
 */
public class ClienteTarjetaController {

    // =========================
    // COMPONENTES FXML
    // =========================

    @FXML
    private Label lblNombre;
    @FXML
    private Label lblUsuario;
    @FXML
    private Label lblTelefono;
    @FXML
    private Label lblEmail;
    @FXML
    private Label lblCuenta;
    @FXML
    private ImageView imgFoto;

    // =========================
    // ATRIBUTOS
    // =========================

    /**
     * Modelo de la cuenta del cliente asociado a esta tarjeta.
     */
    private Cuenta cliente;

    /**
     * Acción o callback que se ejecuta tras eliminar exitosamente al cliente.
     */
    private Runnable alEliminar;

    // =========================
    // MÉTODO INITIALIZE
    // =========================

    /**
     * Inicializa los componentes de la vista tras cargar el archivo FXML.
     * * Configura un recorte circular sobre el contenedor de la imagen
     * para mostrar la foto de perfil con estética redondeada.
     */
    @FXML
    public void initialize() {

        // Crear un círculo para recortar la imagen (X=40, Y=40, Radio=40)
        Circle clip = new Circle(40, 40, 40);
        imgFoto.setClip(clip);
    }

    // =========================
    // ASIGNAR DATOS CLIENTE
    // =========================

    /**
     * Asigna y despliega los textos e imagen del cliente en los componentes gráficos.
     * * Valida si la ruta de la foto proviene del sistema de archivos local
     * o del almacenamiento interno de recursos del proyecto.
     * * @param nombre   Nombre completo del cliente.
     * @param usuario  Nombre de usuario (login).
     * @param telefono Número telefónico.
     * @param email    Correo electrónico.
     * @param cuenta   Número de cuenta bancaria.
     * @param foto     Ruta o URL de la imagen de perfil.
     */
    public void setDatosCliente(String nombre, String usuario, String telefono, String email, String cuenta, String foto) {
        lblNombre.setText(nombre);
        lblUsuario.setText(usuario);
        lblTelefono.setText(telefono);
        lblEmail.setText(email);
        lblCuenta.setText(cuenta);

        try {
            Image imagen;

            // Validar el origen de la imagen
            if (foto.startsWith("file:")) {
                imagen = new Image(foto);
            } else {
                imagen = new Image(getClass().getResourceAsStream(foto));
            }

            imgFoto.setImage(imagen);

        } catch (Exception e) {
            // Manejar error en caso de que la ruta de la imagen sea inválida
            System.out.println("No se pudo cargar la imagen");
        }
    }

    // =========================
    // ASIGNAR CLIENTE
    // =========================

    /**
     * Vincula el objeto Cuenta al controlador y actualiza la tarjeta visual.
     * * @param cliente Instancia del cliente a mostrar.
     */
    public void setCliente(Cuenta cliente) {

        this.cliente = cliente;

        // Extraer los datos del modelo para enviarlos a la vista
        setDatosCliente(
                cliente.getNombre(),
                cliente.getLogin(),
                cliente.getTelefono(),
                cliente.getEmail(),
                cliente.getNumeroCuenta(),
                cliente.getFoto()
        );
    }

    // =========================
    // ACCIÓN EDITAR
    // =========================

    /**
     * Evento que se ejecuta al presionar el botón de editar.
     * * Carga el archivo FXML de edición de manera modal, transfiere el modelo del
     * cliente actual al nuevo controlador y refresca la tarjeta al cerrar la ventana.
     */
    @FXML
    private void onEditarClick() {

        try {
            // Cargar la vista de edición
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("editar-cliente-view.fxml")
            );
            Parent root = loader.load();

            // Configurar el controlador secundario pasándole el cliente actual
            EditarClienteController controller = loader.getController();
            controller.setCliente(cliente);

            // Crear y configurar el nuevo escenario modal
            Stage stage = new Stage();
            stage.setTitle("Editar Cliente");
            stage.setScene(new Scene(root));
            stage.sizeToScene();

            // Esperar a que el usuario termine de editar
            stage.showAndWait();

            // Refrescar los componentes gráficos con los datos modificados
            setDatosCliente(
                    cliente.getNombre(),
                    cliente.getLogin(),
                    cliente.getTelefono(),
                    cliente.getEmail(),
                    cliente.getNumeroCuenta(),
                    cliente.getFoto()
            );

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // =========================
    // ACCIÓN ELIMINAR
    // =========================

    /**
     * Evento que se ejecuta al presionar el botón de eliminar.
     * * Construye un cuadro de diálogo de confirmación altamente estilizado mediante CSS
     * incrustado. Si el usuario confirma, remueve la cuenta del sistema y ejecuta
     * el proceso de actualización de la interfaz mediante un Runnable.
     */
    @FXML
    private void onEliminarClick() {

        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Confirmar Eliminación");
        alerta.setHeaderText(null);
        alerta.setGraphic(null);

        // Botones personalizados
        ButtonType btnCancelar = new ButtonType("CANCELAR", ButtonBar.ButtonData.OK_DONE);
        ButtonType btnEliminar = new ButtonType("ELIMINAR", ButtonBar.ButtonData.CANCEL_CLOSE);

        // Este orden hará que CANCELAR quede a la izquierda y ELIMINAR a la derecha
        alerta.getButtonTypes().setAll(btnCancelar, btnEliminar);

        // Elementos del contenido: Título
        Label titulo = new Label("Confirmar Eliminación");
        titulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #111827;");

        // Elementos del contenido: Texto con formato mixto
        Text textoInicio = new Text("¿Estás seguro de que deseas eliminar al cliente ");
        Text textoNombre = new Text(cliente.getNombre());
        Text textoFinal = new Text("?");

        textoInicio.setStyle("-fx-font-size: 14px;");
        textoNombre.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        textoFinal.setStyle("-fx-font-size: 14px;");

        TextFlow pregunta = new TextFlow(textoInicio, textoNombre, textoFinal);
        pregunta.setPrefWidth(380);

        // Elementos del contenido: Advertencia inferior
        Label advertencia = new Label("Esta acción no se puede deshacer.");
        advertencia.setStyle("-fx-font-size: 12px; -fx-text-fill: #6b7280;");

        // Contenedor principal del diálogo
        VBox contenido = new VBox(12);
        contenido.setPrefWidth(390);
        contenido.getChildren().addAll(titulo, pregunta, advertencia);

        alerta.getDialogPane().setContent(contenido);
        alerta.getDialogPane().setPrefWidth(460);
        alerta.getDialogPane().setStyle("-fx-background-color: white; -fx-padding: 20;");

        // Estilizar botón Cancelar
        Button botonCancelar = (Button) alerta.getDialogPane().lookupButton(btnCancelar);
        botonCancelar.setStyle(
                "-fx-background-color: transparent;"
                + "-fx-text-fill: #2563eb;"
                + "-fx-font-weight: bold;"
                + "-fx-padding: 8 18 8 18;"
        );

        // Estilizar botón Eliminar
        Button botonEliminar = (Button) alerta.getDialogPane().lookupButton(btnEliminar);
        botonEliminar.setStyle(
                "-fx-background-color: #dc2626;"
                + "-fx-text-fill: white;"
                + "-fx-font-weight: bold;"
                + "-fx-background-radius: 4;"
                + "-fx-padding: 8 18 8 18;"
        );

        // Desplegar la alerta y recuperar la opción seleccionada
        Optional<ButtonType> resultado = alerta.showAndWait();

        // Validar la respuesta del usuario
        if (resultado.isPresent() && resultado.get() == btnEliminar) {

            // Remover el cliente de la lista global del Banco
            Banco.getCuentas().remove(cliente);

            // Ejecutar el callback para refrescar la lista en la pantalla principal
            if (alEliminar != null) {
                alEliminar.run();
            }
        }
    }

    // =========================
    // SET CALLBACK ELIMINAR
    // =========================

    /**
     * Establece el callback encargado de actualizar la interfaz visual de la
     * ventana principal (el panel que contiene a las tarjetas) al eliminar un usuario.
     * * @param alEliminar Objeto que implementa la interfaz funcional Runnable.
     */
    public void setOnEliminar(Runnable alEliminar) {
        this.alEliminar = alEliminar;
    }
}
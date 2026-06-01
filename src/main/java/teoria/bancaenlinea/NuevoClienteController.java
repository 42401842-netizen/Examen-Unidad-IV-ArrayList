package teoria.bancaenlinea;

import java.io.File;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

/**
 * Controlador encargado de gestionar la ventana modal para el registro 
 * e incorporación de nuevos clientes dentro del sistema de banca en línea.
 * * Funciones principales:
 * - Cargar y asignar una imagen de perfil genérica por defecto.
 * - Restringir la entrada de los campos telefónicos y numéricos mediante expresiones regulares.
 * - Validar que no existan campos vacíos ni duplicidad en los nombres de usuario (logins).
 * - Corroborar la estructura del correo electrónico y la coincidencia de contraseñas.
 * - Instanciar la nueva Cuenta con rol "CLIENTE" y guardarla en la lista global del Banco.
 * * @author Leonardo, Emilio y Xavi
 */
public class NuevoClienteController {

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
    private PasswordField txtPassword;
    @FXML
    private PasswordField txtRepetirPassword;

    @FXML
    private Label lblMensaje;

    @FXML
    private Button btnCancelar;

    @FXML
    private Button btnGuardar;

    @FXML
    private ImageView imgFoto;

    // =========================
    // ATRIBUTOS
    // =========================

    /**
     * Almacena la ubicación del recurso o archivo de la foto del nuevo cliente.
     * Se inicializa apuntando a la imagen genérica por defecto del sistema.
     */
    private String rutaFoto = "/teoria/bancaenlinea/fotos/default.png";

    // =========================
    // MÉTODO INITIALIZE
    // =========================

    /**
     * Inicializa los componentes de la vista tras cargar el archivo FXML.
     * * Configura el estado inicial del mensaje de error, inyecta la imagen predeterminada
     * y añade listeners de filtrado numérico para restringir caracteres inválidos
     * en tiempo real sobre los campos de teléfono y número de cuenta.
     */
    @FXML
    public void initialize() {

        // Ocultar la etiqueta de advertencia en el arranque de la vista
        lblMensaje.setVisible(false);

        // Establecer la imagen de perfil predeterminada desde los recursos internos
        Image imagenDefault = new Image(
                getClass().getResourceAsStream("/teoria/bancaenlinea/fotos/default.png"));
        imgFoto.setImage(imagenDefault);

        // Filtrar la entrada del teléfono: solo permite números, espacios y el símbolo '+'
        txtTelefono.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("[0-9+ ]*")) {
                txtTelefono.setText(oldValue);
            }
        });

        // Filtrar la entrada del número de cuenta: restringe a caracteres puramente numéricos
        txtCuenta.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("[0-9+ ]*")) {
                txtCuenta.setText(oldValue);
            }
        });

        // Configurar listeners dinámicos para ocultar errores al reescribir en TextFields
        ocultarMensajeAlEscribir(txtUsuario);
        ocultarMensajeAlEscribir(txtNombre);
        ocultarMensajeAlEscribir(txtTelefono);
        ocultarMensajeAlEscribir(txtEmail);
        ocultarMensajeAlEscribir(txtCuenta);

        // Configurar listeners dinámicos para ocultar errores al reescribir en PasswordFields
        ocultarMensajePassword(txtPassword);
        ocultarMensajePassword(txtRepetirPassword);
    }

    // =========================
    // ACCIÓN CANCELAR
    // =========================

    /**
     * Interrumpe el flujo de alta y cierra la ventana modal actual sin salvar datos.
     */
    @FXML
    private void onCancelarClick() {
        Stage stage = (Stage) btnCancelar.getScene().getWindow();
        stage.close();
    }

    // =========================
    // ACCIÓN GUARDAR
    // =========================

    /**
     * Evento central que procesa la persistencia del nuevo cliente.
     * * Recupera y limpia las cadenas del formulario, ejecuta las rutinas de validación 
     * estructural (campos vacíos, formato regex de email, match de claves y usuarios 
     * duplicados) y consolida la inserción del objeto en el almacén de datos del Banco.
     */
    @FXML
    private void onGuardarClick() {

        // Recuperar valores limpiando espacios espurios en los extremos
        String usuario = txtUsuario.getText().trim();
        String nombre = txtNombre.getText().trim();
        String telefono = txtTelefono.getText().trim();
        String email = txtEmail.getText().trim();
        String cuenta = txtCuenta.getText().trim();
        String password = txtPassword.getText();
        String repetirPassword = txtRepetirPassword.getText();

        // VALIDAR CAMPOS VACÍOS
        if (usuario.isEmpty()
                || nombre.isEmpty()
                || telefono.isEmpty()
                || email.isEmpty()
                || cuenta.isEmpty()
                || password.isEmpty()
                || repetirPassword.isEmpty()) {

            mostrarMensaje("Todos los campos son obligatorios");
            return;
        }

        // VALIDAR EMAIL MEDIANTE EXPRESIÓN REGULAR COMPUESTA
        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            mostrarMensaje("Email inválido");
            return;
        }

        // VALIDAR COINCIDENCIA DE CONTRASENAS
        if (!password.equals(repetirPassword)) {
            mostrarMensaje("Las contraseñas no coinciden");
            return;
        }

        // VALIDAR USUARIO REPETIDO (IGNORANDO MAYÚSCULAS/MINÚSCULAS)
        for (Cuenta c : Banco.getCuentas()) {
            if (c.getLogin().equalsIgnoreCase(usuario)) {
                mostrarMensaje("Ese usuario ya existe");
                return;
            }
        }

        // INSTANCIAR NUEVO MODELO DE CUENTA (Saldo inicial de 0.0 y rol CLIENTE)
        Cuenta nuevoCliente = new Cuenta(
                nombre,
                cuenta,
                telefono,
                email,
                usuario,
                password,
                0.0,
                rutaFoto,
                "CLIENTE"
        );

        // AGREGAR AL ARRAYLIST GLOBAL DE PERSISTENCIA
        Banco.getCuentas().add(nuevoCliente);

        System.out.println(nuevoCliente.getTipo());

        // CONCLUIR OPERACIÓN Y CERRAR MODAL
        Stage stage = (Stage) btnGuardar.getScene().getWindow();
        stage.close();
    }

    // =========================
    // MÉTODOS DE SOPORTE INTERNO
    // =========================

    /**
     * Inyecta un mensaje informativo en la etiqueta de advertencia de la interfaz 
     * y altera su visibilidad para desplegarlo ante el usuario.
     * * @param mensaje Cadena de texto descriptiva del error detectado.
     */
    private void mostrarMensaje(String mensaje) {
        lblMensaje.setText(mensaje);
        lblMensaje.setVisible(true);
    }

    /**
     * Adjunta un listener de cambio de propiedad a un componente TextField estándar 
     * para ocultar de inmediato el aviso de error tan pronto como se digite texto.
     * * @param campo Componente TextField bajo monitoreo.
     */
    private void ocultarMensajeAlEscribir(TextField campo) {
        campo.textProperty().addListener((observable, oldValue, newValue) -> {
            lblMensaje.setVisible(false);
        });
    }

    /**
     * Adjunta un listener de cambio de propiedad a un componente PasswordField enmascarado 
     * para ocultar de inmediato el aviso de error tan pronto como se digite texto.
     * * @param campo Componente PasswordField bajo monitoreo.
     */
    private void ocultarMensajePassword(PasswordField campo) {
        campo.textProperty().addListener((observable, oldValue, newValue) -> {
            lblMensaje.setVisible(false);
        });
    }

    // =========================
    // ACCIÓN SELECCIONAR FOTO
    // =========================

    /**
     * Despliega un explorador de archivos nativo filtrado por extensiones de imagen (.png, 
     * .jpg, .jpeg). Si el usuario selecciona exitosamente un archivo, renderiza la previsualización 
     * en el ImageView y sobreescribe el string de la ruta en formato URI.
     */
    @FXML
    private void onSeleccionarFotoClick() {

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Seleccionar Foto");

        // Configurar los criterios de extensión permitidos para el avatar
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter(
                        "Imágenes",
                        "*.png",
                        "*.jpg",
                        "*.jpeg"
                )
        );

        // Abrir ventana de selección restringida
        File archivo = fileChooser.showOpenDialog(null);

        // Validar e inyectar el nuevo recurso local si el archivo es válido
        if (archivo != null) {
            Image imagen = new Image(archivo.toURI().toString());
            imgFoto.setImage(imagen);
            
            // Mutar la ruta interna a formato string legible para JavaFX Image
            rutaFoto = archivo.toURI().toString();
            System.out.println(rutaFoto);
        }
    }
}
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
 *
 * @author Leonardo
 */
public class NuevoClienteController {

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

    private String rutaFoto = "/teoria/bancaenlinea/fotos/default.png";

    @FXML
    public void initialize() {

        lblMensaje.setVisible(false);

        Image imagenDefault = new Image(
                getClass().getResourceAsStream("/teoria/bancaenlinea/fotos/default.png"));

        imgFoto.setImage(imagenDefault);

        txtTelefono.textProperty().addListener((observable, oldValue, newValue) -> {

            if (!newValue.matches("[0-9+ ]*")) {

                txtTelefono.setText(oldValue);

            }

        });

        txtCuenta.textProperty().addListener((observable, oldValue, newValue) -> {

            if (!newValue.matches("[0-9+ ]*")) {

                txtCuenta.setText(oldValue);

            }

        });

        // OCULTAR MENSAJE AL ESCRIBIR
        ocultarMensajeAlEscribir(txtUsuario);

        ocultarMensajeAlEscribir(txtNombre);

        ocultarMensajeAlEscribir(txtTelefono);

        ocultarMensajeAlEscribir(txtEmail);

        ocultarMensajeAlEscribir(txtCuenta);

        ocultarMensajePassword(txtPassword);

        ocultarMensajePassword(txtRepetirPassword);

    }

    @FXML
    private void onCancelarClick() {

        Stage stage = (Stage) btnCancelar.getScene().getWindow();
        stage.close();

    }

    @FXML
    private void onGuardarClick() {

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

        // VALIDAR EMAIL
        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {

            mostrarMensaje("Email inválido");
            return;

        }

        // VALIDAR PASSWORDS
        if (!password.equals(repetirPassword)) {

            mostrarMensaje("Las contraseñas no coinciden");
            return;
        }

        // VALIDAR USUARIO REPETIDO
        for (Cuenta c : Banco.getCuentas()) {

            if (c.getLogin().equalsIgnoreCase(usuario)) {

                mostrarMensaje("Ese usuario ya existe");
                return;
            }
        }

        // CREAR CLIENTE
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

        // AGREGAR AL ARRAYLIST
        Banco.getCuentas().add(nuevoCliente);

        System.out.println(nuevoCliente.getTipo());

        // CERRAR MODAL
        Stage stage = (Stage) btnGuardar.getScene().getWindow();
        stage.close();
    }

    private void mostrarMensaje(String mensaje) {

        lblMensaje.setText(mensaje);
        lblMensaje.setVisible(true);

    }

    private void ocultarMensajeAlEscribir(TextField campo) {

        campo.textProperty().addListener((observable, oldValue, newValue) -> {

            lblMensaje.setVisible(false);

        });

    }

    private void ocultarMensajePassword(PasswordField campo) {

        campo.textProperty().addListener((observable, oldValue, newValue) -> {

            lblMensaje.setVisible(false);

        });

    }

    @FXML
    private void onSeleccionarFotoClick() {

        FileChooser fileChooser = new FileChooser();

        fileChooser.setTitle("Seleccionar Foto");

        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter(
                        "Imágenes",
                        "*.png",
                        "*.jpg",
                        "*.jpeg"
                )
        );

        File archivo = fileChooser.showOpenDialog(null);

        if (archivo != null) {

            Image imagen = new Image(archivo.toURI().toString());

            imgFoto.setImage(imagen);

            rutaFoto = archivo.toURI().toString();

            System.out.println(rutaFoto);
        }
    }
}

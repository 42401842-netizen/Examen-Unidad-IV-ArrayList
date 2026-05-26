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
 *
 * @author Leonardo
 */
public class EditarClienteController {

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

    private Cuenta cliente;

    private String rutaFoto;

    public void setCliente(Cuenta cliente) {

        this.cliente = cliente;

        txtUsuario.setText(cliente.getLogin());

        txtNombre.setText(cliente.getNombre());

        txtTelefono.setText(cliente.getTelefono());

        txtEmail.setText(cliente.getEmail());

        txtCuenta.setText(cliente.getNumeroCuenta());

        rutaFoto = cliente.getFoto();

        try {

            Image imagen;

            if (rutaFoto.startsWith("file:")) {

                imagen = new Image(rutaFoto);

            } else {

                imagen = new Image(
                        getClass().getResourceAsStream(rutaFoto)
                );

            }

            imgFoto.setImage(imagen);

        } catch (Exception e) {

            System.out.println("No se pudo cargar la foto");

        }

    }

    @FXML
    private void onSeleccionarFotoClick(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();

        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(
                        "Imágenes", "*.png", "*.jpg", "*.jpeg"
                )
        );

        File archivo = fileChooser.showOpenDialog(null);

        if (archivo != null) {
            rutaFoto = archivo.toURI().toString();
            Image imagen = new Image(rutaFoto);
            imgFoto.setImage(imagen);
        }
    }

    @FXML
    private void onQuitarFotoClick(ActionEvent event) {
        
        rutaFoto = "/teoria/bancaenlinea/fotos/default.png";

        Image imagenDefault = new Image(
                getClass().getResourceAsStream("/teoria/bancaenlinea/fotos/default.png")
        );

        imgFoto.setImage(imagenDefault);

        
    }

    @FXML
    private void onCancelarClick(ActionEvent event) {
        Stage stage = (Stage) btnCancelar.getScene().getWindow();
        stage.close();
    }

    @FXML
    private void onActualizarButtonClick(ActionEvent event) {

        cliente.setLogin(txtUsuario.getText());

        cliente.setNombre(txtNombre.getText());

        cliente.setTelefono(txtTelefono.getText());

        cliente.setEmail(txtEmail.getText());

        cliente.setNumeroCuenta(txtCuenta.getText());

        cliente.setFoto(rutaFoto);

        Stage stage = (Stage) btnActualizar.getScene().getWindow();
        stage.close();
    }
}

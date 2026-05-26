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
 *
 * @author xavis
 */
public class CuentaController {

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

    @FXML
    public void initialize() {
        Cuenta cuenta = Banco.getCuentaActual();

        if (cuenta != null) {
            lblNombre.setText(cuenta.getNombre());
            lblNumeroCuenta.setText(cuenta.getNumeroCuenta());
            lblTelefono.setText(cuenta.getTelefono());
            lblCorreo.setText(cuenta.getEmail());
            Image image = new Image(getClass().getResourceAsStream(cuenta.getFoto()));
            imgFoto.setImage(image);
        }

    }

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

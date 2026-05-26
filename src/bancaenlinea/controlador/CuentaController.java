package bancaenlinea.controlador;

import bancaenlinea.modelo.Cuenta;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

/**
 * Controlador de la ventana modal "Mi Cuenta".
 * Muestra los datos personales y bancarios del cliente autenticado.
 *
 * @author Alumno
 */
public class CuentaController implements Initializable {

    // ── Componentes del FXML ───────────────────────────────────────────────────
    @FXML private ImageView imgFoto;
    @FXML private Label     lblNombre;
    @FXML private Label     lblNumeroCuenta;
    @FXML private Label     lblTelefono;
    @FXML private Label     lblEmail;

    // ── Inicialización ─────────────────────────────────────────────────────────
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Los datos se cargan en setCuenta()
    }

    /**
     * Recibe la cuenta desde el PrincipalController y llena los campos de la UI.
     *
     * @param cuenta Cuenta del usuario autenticado
     */
    public void setCuenta(Cuenta cuenta) {
        lblNombre.setText(cuenta.getNombre());
        lblNumeroCuenta.setText(cuenta.getNumeroCuenta());
        lblTelefono.setText(cuenta.getTelefono());
        lblEmail.setText(cuenta.getEmail());

        // ── Cargar la foto del cliente ────────────────────────────────────────
        cargarFoto(cuenta.getRutaFoto());
    }

    /**
     * Carga la imagen del cliente desde la carpeta resources/fotos/.
     * Si la imagen no existe, no lanza excepción (manejo de errores).
     *
     * @param nombreArchivo Nombre del archivo de imagen (ej. "admin.png")
     */
    private void cargarFoto(String nombreArchivo) {
        try {
            String ruta = "/bancaenlinea/resources/fotos/" + nombreArchivo;
            URL url = getClass().getResource(ruta);

            if (url != null) {
                imgFoto.setImage(new Image(url.toExternalForm()));
            } else {
                // Si no existe la foto, mostrar imagen por defecto o dejar vacío
                System.out.println("Foto no encontrada: " + nombreArchivo);
                cargarFotoPorDefecto();
            }
        } catch (Exception e) {
            // Evitar cierre inesperado si la imagen no puede cargarse
            System.err.println("Error al cargar foto: " + e.getMessage());
            cargarFotoPorDefecto();
        }
    }

    /**
     * Intenta cargar una imagen de avatar por defecto.
     */
    private void cargarFotoPorDefecto() {
        try {
            URL url = getClass().getResource("/bancaenlinea/resources/fotos/default.png");
            if (url != null) {
                imgFoto.setImage(new Image(url.toExternalForm()));
            }
        } catch (Exception e) {
            System.err.println("Imagen por defecto no encontrada.");
        }
    }

    // ── Acciones ───────────────────────────────────────────────────────────────

    /**
     * Cierra la ventana modal al presionar el botón "Cerrar".
     */
    @FXML
    private void cerrarVentana() {
        Stage stage = (Stage) lblNombre.getScene().getWindow();
        stage.close();
    }
}

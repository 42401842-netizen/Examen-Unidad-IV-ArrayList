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
 *
 * @author Leonardo
 */
public class ClienteTarjetaController {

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

    private Cuenta cliente;

    private Runnable alEliminar;

    @FXML
    public void initialize() {

        Circle clip = new Circle(40, 40, 40);

        imgFoto.setClip(clip);
    }

    public void setDatosCliente(String nombre, String usuario, String telefono, String email, String cuenta, String foto) {
        lblNombre.setText(nombre);
        lblUsuario.setText(usuario);
        lblTelefono.setText(telefono);
        lblEmail.setText(email);
        lblCuenta.setText(cuenta);

        try {

            Image imagen;

            if (foto.startsWith("file:")) {

                imagen = new Image(foto);

            } else {

                imagen = new Image(getClass().getResourceAsStream(foto));
            }

            imgFoto.setImage(imagen);

        } catch (Exception e) {

            System.out.println("No se pudo cargar la imagen");

        }
    }

    public void setCliente(Cuenta cliente) {

        this.cliente = cliente;

        setDatosCliente(
                cliente.getNombre(),
                cliente.getLogin(),
                cliente.getTelefono(),
                cliente.getEmail(),
                cliente.getNumeroCuenta(),
                cliente.getFoto()
        );

    }

    @FXML
    private void onEditarClick() {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("editar-cliente-view.fxml")
            );

            Parent root = loader.load();

            EditarClienteController controller = loader.getController();

            controller.setCliente(cliente);

            Stage stage = new Stage();

            stage.setTitle("Editar Cliente");

            stage.setScene(new Scene(root));

            stage.sizeToScene();

            stage.showAndWait();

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

        Label titulo = new Label("Confirmar Eliminación");
        titulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #111827;");

        Text textoInicio = new Text("¿Estás seguro de que deseas eliminar al cliente ");
        Text textoNombre = new Text(cliente.getNombre());
        Text textoFinal = new Text("?");

        textoInicio.setStyle("-fx-font-size: 14px;");
        textoNombre.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        textoFinal.setStyle("-fx-font-size: 14px;");

        TextFlow pregunta = new TextFlow(textoInicio, textoNombre, textoFinal);
        pregunta.setPrefWidth(380);

        Label advertencia = new Label("Esta acción no se puede deshacer.");
        advertencia.setStyle("-fx-font-size: 12px; -fx-text-fill: #6b7280;");

        VBox contenido = new VBox(12);
        contenido.setPrefWidth(390);
        contenido.getChildren().addAll(titulo, pregunta, advertencia);

        alerta.getDialogPane().setContent(contenido);
        alerta.getDialogPane().setPrefWidth(460);
        alerta.getDialogPane().setStyle("-fx-background-color: white; -fx-padding: 20;");

        Button botonCancelar = (Button) alerta.getDialogPane().lookupButton(btnCancelar);
        botonCancelar.setStyle(
                "-fx-background-color: transparent;"
                + "-fx-text-fill: #2563eb;"
                + "-fx-font-weight: bold;"
                + "-fx-padding: 8 18 8 18;"
        );

        Button botonEliminar = (Button) alerta.getDialogPane().lookupButton(btnEliminar);
        botonEliminar.setStyle(
                "-fx-background-color: #dc2626;"
                + "-fx-text-fill: white;"
                + "-fx-font-weight: bold;"
                + "-fx-background-radius: 4;"
                + "-fx-padding: 8 18 8 18;"
        );

        Optional<ButtonType> resultado = alerta.showAndWait();

        if (resultado.isPresent() && resultado.get() == btnEliminar) {

            Banco.getCuentas().remove(cliente);

            if (alEliminar != null) {
                alEliminar.run();
            }
        }
    }

    public void setOnEliminar(Runnable alEliminar) {
        this.alEliminar = alEliminar;
    }
}

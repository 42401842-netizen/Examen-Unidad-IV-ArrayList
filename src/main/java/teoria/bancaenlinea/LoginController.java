package teoria.bancaenlinea;

import java.io.IOException;
import javafx.application.Platform;

import javafx.scene.control.Button;

import javafx.scene.control.Label;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.control.PasswordField;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;

public class LoginController {

    @FXML
    private TextField txtUsuario;

    @FXML
    private PasswordField txtPassword;

    @FXML
    private Label lblMensaje;

    @FXML
    private Button btnLogin;

    @FXML
    private Pane loginRoot;

    @FXML
    public void initialize() {
        lblMensaje.setVisible(false);
        lblMensaje.setText("");

        txtUsuario.textProperty().addListener((obs, oldText, newText) -> {
            lblMensaje.setVisible(false);
            lblMensaje.setText("");
        });

        txtPassword.textProperty().addListener((obs, oldText, newText) -> {
            lblMensaje.setVisible(false);
            lblMensaje.setText("");
        });

        Platform.runLater(() -> {
            loginRoot.requestFocus();
        });
    }

    @FXML
    private void onLoginButtonClick() {
        String usuario = txtUsuario.getText().trim();
        String password = txtPassword.getText().trim();

        if (usuario.isEmpty()) {
            lblMensaje.setVisible(true);
            lblMensaje.setText("Ingresa el usuario");
            return;
        }

        if (password.isEmpty()) {
            lblMensaje.setVisible(true);
            lblMensaje.setText("Ingresa la contraseña");
            return;
        }

        Cuenta cuenta = Banco.autenticar(usuario, password);

        if (cuenta != null) {

            try {

                if (cuenta.getTipo().equals("ADMIN")) {

                    App.setRoot("admin-view");

                } else {

                    App.setRoot("principal-view");
                }

                App.maximizar();

            } catch (IOException e) {

                e.printStackTrace();
            }
        } else {

            lblMensaje.setVisible(true);
            lblMensaje.setText("Usuario o contraseña incorrectos");
        }
    }
}

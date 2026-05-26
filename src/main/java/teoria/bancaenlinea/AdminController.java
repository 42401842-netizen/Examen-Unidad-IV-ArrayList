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
 *
 * @author Leonardo
 */
public class AdminController {

    @FXML
    private Button btnNuevoCliente;

    @FXML
    private TextField txtBuscar;

    @FXML
    private FlowPane contenedorClientes;

    @FXML
    public void initialize() {

        txtBuscar.textProperty().addListener((observable, oldValue, newValue) -> {
            filtrarClientes(newValue);
        });

        cargarCuentas();
    }

    @FXML
    private void onNuevoClienteClick() {
        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("nuevo-cliente-view.fxml")
            );

            Parent root = loader.load();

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

    private void filtrarClientes(String textoBusqueda) {
        cargarCuentas(textoBusqueda);
    }

    private void cargarCuentas() {
        cargarCuentas("");
    }

    private void cargarCuentas(String textoBusqueda) {

        contenedorClientes.getChildren().clear();

        String busqueda = normalizar(textoBusqueda);

        try {

            for (Cuenta cliente : Banco.getCuentas()) {

                // SOLO MOSTRAR CLIENTES
                if (!cliente.getTipo().equals("CLIENTE")) {
                    continue;
                }

                // SI HAY TEXTO DE BÚSQUEDA, FILTRAR
                if (!busqueda.isEmpty() && !coincideConBusqueda(cliente, busqueda)) {
                    continue;
                }

                FXMLLoader loader = new FXMLLoader(
                        getClass().getResource("cliente-tarjeta-view.fxml")
                );

                VBox tarjeta = loader.load();

                ClienteTarjetaController controller = loader.getController();

                controller.setCliente(cliente);

                controller.setOnEliminar(() -> {
                    cargarCuentas(txtBuscar.getText());
                });

                contenedorClientes.getChildren().add(tarjeta);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private boolean coincideConBusqueda(Cuenta cliente, String busqueda) {

        return normalizar(cliente.getNombre()).contains(busqueda)
                || normalizar(cliente.getLogin()).contains(busqueda)
                || normalizar(cliente.getTelefono()).contains(busqueda)
                || normalizar(cliente.getEmail()).contains(busqueda)
                || normalizar(cliente.getNumeroCuenta()).contains(busqueda);
    }

    private String normalizar(String texto) {

        if (texto == null) {
            return "";
        }

        String textoNormalizado = Normalizer.normalize(texto, Normalizer.Form.NFD);

        textoNormalizado = textoNormalizado.replaceAll("\\p{M}", "");

        return textoNormalizado.toLowerCase().trim();
    }
}

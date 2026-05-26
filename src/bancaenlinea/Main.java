package bancaenlinea;

import bancaenlinea.modelo.Cuenta;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Clase principal de la aplicación Banca en Línea.
 * Inicializa las cuentas predefinidas y abre la ventana de Login.
 *
 * @author Alumno
 */
public class Main extends Application {

    /**
     * Arreglo global con las cuentas registradas en el sistema.
     * Se accede desde los controladores mediante Main.cuentas
     */
    public static Cuenta[] cuentas;

    /**
     * Inicializa el arreglo de cuentas predefinidas.
     * Mínimo 3 cuentas requeridas por el enunciado.
     */
    private static void inicializarCuentas() {
        cuentas = new Cuenta[]{
            new Cuenta(
                "Admin Demo",
                "4532-0598-7404-6533",
                "+52 698-136-3931",
                "admin@bancaenlinea.com",
                "admin",
                "admin123",
                10000.00,
                "admin.png"
            ),
            new Cuenta(
                "Juan Pérez García",
                "4532-1234-5678-9012",
                "+52 614-555-1234",
                "juan.perez@email.com",
                "juan",
                "juan123",
                25000.00,
                "juan.png"
            ),
            new Cuenta(
                "María López Ruiz",
                "4532-9876-5432-1098",
                "+52 492-555-9876",
                "maria.lopez@email.com",
                "maria",
                "maria123",
                15500.00,
                "maria.png"
            )
        };
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Cargar las cuentas antes de mostrar cualquier ventana
        inicializarCuentas();

        // Cargar la vista de Login
        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("/bancaenlinea/vista/Login.fxml")
        );
        Parent root = loader.load();

        Scene scene = new Scene(root);

        primaryStage.setTitle("Banca en Línea - Iniciar Sesión");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    /**
     * Punto de entrada principal de la aplicación.
     *
     * @param args Argumentos de línea de comandos (no utilizados)
     */
    public static void main(String[] args) {
        launch(args);
    }
}

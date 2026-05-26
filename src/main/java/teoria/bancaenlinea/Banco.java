package teoria.bancaenlinea;

import java.util.ArrayList;

/**
 *
 * @author Leonardo
 */
public class Banco {

    // ArrayList de las cuentas
    private static ArrayList<Cuenta> cuentas = new ArrayList<>();

    // Cuenta que inició sesión
    private static Cuenta cuentaActual;

    // Inicialización del arreglo
    static {

        // ADMIN
        cuentas.add(new Cuenta(
                "Administrador",
                "000000",
                "4490000000",
                "admin@banco.com",
                "a",
                "a",
                0,
                "admin.png",
                "ADMIN"
        ));

        // CLIENTES
        cuentas.add(new Cuenta(
                "Juan Pérez",
                "123456789",
                "4491112233",
                "juan@correo.com",
                "juan",
                "1234",
                5000,
                "/teoria/bancaenlinea/fotos/juan.png",
                "CLIENTE"
        ));

        cuentas.add(new Cuenta(
                "María López",
                "987654321",
                "4492223344",
                "maria@correo.com",
                "maria",
                "1234",
                8200,
                "/teoria/bancaenlinea/fotos/maria.png",
                "CLIENTE"
        ));

        cuentas.add(new Cuenta(
                "Carlos García",
                "456789123",
                "4493334455",
                "carlos@correo.com",
                "carlos",
                "1234",
                12000,
                "/teoria/bancaenlinea/fotos/carlos.png",
                "CLIENTE"
        ));
    }

    // Método para autenticar
    public static Cuenta autenticar(String usuario, String password) {

        for (Cuenta cuenta : cuentas) {

            if (cuenta.validarCuenta(usuario, password)) {

                cuentaActual = cuenta;

                return cuenta;
            }
        }

        return null;
    }

    // Obtener cuenta actual
    public static Cuenta getCuentaActual() {
        return cuentaActual;
    }

    // Cerrar sesión
    public static void cerrarSesion() {
        cuentaActual = null;
    }

    // Obtener todas las cuentas
    public static ArrayList<Cuenta> getCuentas() {
        return cuentas;
    }
}

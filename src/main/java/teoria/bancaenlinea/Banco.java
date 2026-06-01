package teoria.bancaenlinea;

import java.util.ArrayList;

/**
 * Clase encargada de administrar las cuentas bancarias
 * del sistema de banca en línea utilizando listas dinámicas.
 * * Funciones principales:
 * - Almacenar las cuentas registradas dinámicamente.
 * - Autenticar usuarios (Administradores y Clientes).
 * - Mantener la sesión activa.
 * - Cerrar sesión.
 * - Proporcionar acceso a las cuentas.
 * * Esta clase utiliza atributos y métodos estáticos,
 * por lo que no es necesario crear objetos de Banco.
 * * @author Leonardo, Emilio y Xavi
 */
public class Banco {

    // =========================
    // ATRIBUTOS
    // =========================

    /**
     * Lista dinámica (ArrayList) que almacena todas las cuentas
     * registradas en el sistema (clientes y administradores).
     */
    private static ArrayList<Cuenta> cuentas = new ArrayList<>();

    /**
     * Cuenta actualmente autenticada en el sistema.
     */
    private static Cuenta cuentaActual;

    // =========================
    // BLOQUE STATIC
    // =========================

    /**
     * Bloque de inicialización estática.
     * * Se ejecuta automáticamente al iniciar la clase
     * y registra las cuentas iniciales del sistema,
     * incluyendo al administrador y los clientes predefinidos.
     */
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
        // Cuenta 1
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

        // Cuenta 2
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

        // Cuenta 3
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

    // =========================
    // AUTENTICAR
    // =========================

    /**
     * Verifica si las credenciales ingresadas
     * pertenecen a alguna cuenta registrada en la lista.
     * * Si la autenticación es correcta:
     * - Guarda la cuenta como sesión activa.
     * - Retorna la cuenta autenticada.
     * * @param usuario Usuario ingresado.
     * @param password Contraseña ingresada.
     * @return Cuenta autenticada si existe,
     * null en caso contrario.
     */
    public static Cuenta autenticar(String usuario, String password) {

        // Recorrer todas las cuentas registradas con un ciclo for-each
        for (Cuenta cuenta : cuentas) {

            // Validar usuario y contraseña
            if (cuenta.validarCuenta(usuario, password)) {

                // Guardar sesión actual
                cuentaActual = cuenta;

                return cuenta;
            }
        }

        // Retornar null si no existe coincidencia
        return null;
    }

    // =========================
    // OBTENER CUENTA ACTUAL
    // =========================

    /**
     * Obtiene la cuenta actualmente autenticada.
     * * @return Cuenta activa del sistema.
     */
    public static Cuenta getCuentaActual() {
        
        return cuentaActual;
    }

    // =========================
    // CERRAR SESIÓN
    // =========================

    /**
     * Finaliza la sesión actual del usuario.
     * * La cuenta activa se establece en null.
     */
    public static void cerrarSesion() {
        
        cuentaActual = null;
    }

    // =========================
    // OBTENER CUENTAS
    // =========================

    /**
     * Obtiene la lista completa de todas las cuentas
     * registradas en el sistema.
     * * @return ArrayList de objetos Cuenta.
     */
    public static ArrayList<Cuenta> getCuentas() {
        
        return cuentas;
    }
}
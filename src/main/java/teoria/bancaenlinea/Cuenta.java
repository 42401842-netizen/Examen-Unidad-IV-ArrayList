package teoria.bancaenlinea;

/**
 * Clase que representa un modelo de cuenta bancaria
 * dentro del sistema de banca en línea.
 * * Funciones principales:
 * - Almacenar la información del usuario y del perfil.
 * - Validar credenciales de acceso al sistema.
 * - Gestionar transacciones financieras (depósitos y retiros).
 * - Proveer métodos de acceso y modificación para sus propiedades.
 * * @author Leonardo, Emilio y Xavi
 */
public class Cuenta {

    // =========================
    // ATRIBUTOS
    // =========================

    private String nombre;
    private String numeroCuenta;
    private String telefono;
    private String email;
    private String login;
    private String password;
    private double saldo;
    private String foto;
    private String tipo;

    // =========================
    // CONSTRUCTOR
    // =========================

    /**
     * Constructor completo para inicializar todas las propiedades
     * de una cuenta bancaria en el sistema.
     * * @param nombre       Nombre completo del titular.
     * @param numeroCuenta Identificador numérico de la cuenta.
     * @param telefono     Número de teléfono de contacto.
     * @param email        Dirección de correo electrónico.
     * @param login        Nombre de usuario para el inicio de sesión.
     * @param password     Contraseña de acceso.
     * @param saldo        Monto económico inicial de la cuenta.
     * @param foto         Ruta o ubicación de la foto de perfil.
     * @param tipo         Rol o tipo de cuenta (e.g., ADMIN, CLIENTE).
     */
    public Cuenta(
            String nombre, 
            String numeroCuenta, 
            String telefono, 
            String email, 
            String login, 
            String password, 
            double saldo, 
            String foto, 
            String tipo
    ) {
        this.nombre = nombre;
        this.numeroCuenta = numeroCuenta;
        this.telefono = telefono;
        this.email = email;
        this.login = login;
        this.password = password;
        this.saldo = saldo;
        this.foto = foto;
        this.tipo = tipo;
    }

    // =========================
    // VALIDAR CUENTA
    // =========================

    /**
     * Verifica si el usuario y la contraseña proporcionados
     * coinciden con los registrados en esta cuenta.
     * * @param usuario Usuario ingresado en la validación.
     * @param clave   Contraseña ingresada en la validación.
     * @return true si ambas credenciales coinciden, 
     * false en caso contrario.
     */
    public boolean validarCuenta(String usuario, String clave) {
        
        // Comparar de forma exacta las credenciales guardadas
        return login.equals(usuario) && password.equals(clave);
    }

    // =========================
    // DEPOSITAR
    // =========================

    /**
     * Incrementa el saldo de la cuenta a partir de una cantidad dada.
     * * Si el monto ingresado es menor o igual a cero, la operación se cancela.
     * * @param cantidad Monto económico a ingresar.
     * @return true si el depósito se efectuó correctamente,
     * false si la cantidad no es válida.
     */
    public boolean depositar(double cantidad) {
        
        // Validar que la cantidad ingresada sea positiva
        if (cantidad <= 0) {
            return false;
        }
        
        // Modificar el saldo agregando la nueva cantidad
        setSaldo(saldo + cantidad);
        return true;
    }

    // =========================
    // RETIRAR
    // =========================

    /**
     * Reduce el saldo de la cuenta a partir de una cantidad dada.
     * * Si la cantidad es menor o igual a cero, o excede el saldo
     * actualmente disponible, la operación se cancela.
     * * @param cantidad Monto económico a extraer.
     * @return true si el retiro se efectuó correctamente,
     * false si no cumple con las condiciones requeridas.
     */
    public boolean retirar(double cantidad) {
        
        // Validar que sea un monto positivo y que haya fondos suficientes
        if (cantidad <= 0 || cantidad > saldo) {
            return false;
        }
        
        // Modificar el saldo deduciendo la cantidad retirada
        setSaldo(saldo - cantidad);
        return true;
    }

    // =========================
    // MÉTODOS GETTER
    // =========================

    /**
     * Obtiene el nombre completo del titular.
     * * @return El nombre del titular.
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Obtiene el número identificador de la cuenta.
     * * @return El número de la cuenta.
     */
    public String getNumeroCuenta() {
        return numeroCuenta;
    }

    /**
     * Obtiene el número telefónico de contacto.
     * * @return El teléfono del titular.
     */
    public String getTelefono() {
        return telefono;
    }

    /**
     * Obtiene la dirección de correo electrónico.
     * * @return El email del titular.
     */
    public String getEmail() {
        return email;
    }

    /**
     * Obtiene el nombre de usuario de la cuenta.
     * * @return El login de la cuenta.
     */
    public String getLogin() {
        return login;
    }

    /**
     * Obtiene la contraseña de acceso de la cuenta.
     * * @return La contraseña de la cuenta.
     */
    public String getPassword() {
        return password;
    }

    /**
     * Obtiene el saldo económico actual de la cuenta.
     * * @return El saldo de la cuenta.
     */
    public double getSaldo() {
        return saldo;
    }

    /**
     * Obtiene la ruta o URL de la foto de perfil.
     * * @return La ruta de la foto.
     */
    public String getFoto() {
        return foto;
    }

    /**
     * Obtiene el rol o tipo asignado a esta cuenta.
     * * @return El tipo de cuenta (e.g., ADMIN, CLIENTE).
     */
    public String getTipo() {
        return tipo;
    }

    // =========================
    // MÉTODOS SETTER
    // =========================

    /**
     * Modifica el rol o tipo de la cuenta.
     * * @param tipo El nuevo tipo de cuenta a establecer.
     */
    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    /**
     * Modifica el nombre completo del titular.
     * * @param nombre El nuevo nombre del titular a establecer.
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /**
     * Modifica el número identificador de la cuenta.
     * * @param numeroCuenta El nuevo número de cuenta a establecer.
     */
    public void setNumeroCuenta(String numeroCuenta) {
        this.numeroCuenta = numeroCuenta;
    }

    /**
     * Modifica el número telefónico de contacto.
     * * @param telefono El nuevo teléfono a establecer.
     */
    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    /**
     * Modifica la dirección de correo electrónico.
     * * @param email El nuevo email a establecer.
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Modifica el nombre de usuario de la cuenta.
     * * @param login El nuevo login a establecer.
     */
    public void setLogin(String login) {
        this.login = login;
    }

    /**
     * Modifica la contraseña de acceso de la cuenta.
     * * @param password La nueva contraseña a establecer.
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * Modifica el saldo económico disponible de la cuenta.
     * * @param saldo El nuevo monto de saldo a establecer.
     */
    public void setSaldo(double saldo) {
        this.saldo = saldo;
    }

    /**
     * Modifica la ruta o URL de la foto de perfil.
     * * @param foto La nueva ruta de la foto a establecer.
     */
    public void setFoto(String foto) {
        this.foto = foto;
    }
}
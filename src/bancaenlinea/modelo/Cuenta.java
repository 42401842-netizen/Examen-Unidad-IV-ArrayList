package bancaenlinea.modelo;

/**
 * Clase que representa una cuenta bancaria de un cliente.
 * Contiene los datos personales, credenciales y saldo,
 * así como los métodos para operar sobre la cuenta.
 *
 * @author Alumno
 */
public class Cuenta {

    // ── Atributos ──────────────────────────────────────────────────────────────
    private String nombre;
    private String numeroCuenta;
    private String telefono;
    private String email;
    private String login;
    private String password;
    private double saldo;
    private String rutaFoto; // nombre del archivo de foto dentro de resources/fotos/

    // ── Constructor ────────────────────────────────────────────────────────────
    /**
     * Crea una nueva cuenta con todos sus datos.
     *
     * @param nombre       Nombre completo del titular
     * @param numeroCuenta Número de cuenta con formato XXXX-XXXX-XXXX-XXXX
     * @param telefono     Teléfono del titular
     * @param email        Correo electrónico del titular
     * @param login        Nombre de usuario para iniciar sesión
     * @param password     Contraseña para iniciar sesión
     * @param saldo        Saldo inicial de la cuenta
     * @param rutaFoto     Nombre del archivo de imagen del titular
     */
    public Cuenta(String nombre, String numeroCuenta, String telefono,
                  String email, String login, String password,
                  double saldo, String rutaFoto) {
        this.nombre       = nombre;
        this.numeroCuenta = numeroCuenta;
        this.telefono     = telefono;
        this.email        = email;
        this.login        = login;
        this.password     = password;
        this.saldo        = saldo;
        this.rutaFoto     = rutaFoto;
    }

    // ── Métodos de negocio ─────────────────────────────────────────────────────

    /**
     * Valida las credenciales de acceso del usuario.
     *
     * @param login    Usuario ingresado
     * @param password Contraseña ingresada
     * @return true si las credenciales coinciden, false en caso contrario
     */
    public boolean validarCuenta(String login, String password) {
        return this.login.equals(login) && this.password.equals(password);
    }

    /**
     * Deposita una cantidad positiva al saldo de la cuenta.
     *
     * @param cantidad Monto a depositar (debe ser mayor a 0 y máximo 100,000)
     * @return true si el depósito fue exitoso, false si la cantidad es inválida
     */
    public boolean depositar(double cantidad) {
        if (cantidad <= 0 || cantidad > 100000) {
            return false;
        }
        saldo += cantidad;
        return true;
    }

    /**
     * Retira una cantidad del saldo de la cuenta.
     *
     * @param cantidad Monto a retirar (debe ser mayor a 0 y no exceder el saldo)
     * @return true si el retiro fue exitoso, false si la cantidad es inválida
     */
    public boolean retirar(double cantidad) {
        if (cantidad <= 0 || cantidad > saldo) {
            return false;
        }
        saldo -= cantidad;
        return true;
    }

    // ── Getters y Setters ──────────────────────────────────────────────────────

    public String getNombre()       { return nombre; }
    public String getNumeroCuenta() { return numeroCuenta; }
    public String getTelefono()     { return telefono; }
    public String getEmail()        { return email; }
    public String getLogin()        { return login; }
    public String getPassword()     { return password; }
    public double getSaldo()        { return saldo; }
    public String getRutaFoto()     { return rutaFoto; }

    public void setNombre(String nombre)             { this.nombre = nombre; }
    public void setNumeroCuenta(String numeroCuenta) { this.numeroCuenta = numeroCuenta; }
    public void setTelefono(String telefono)         { this.telefono = telefono; }
    public void setEmail(String email)               { this.email = email; }
    public void setLogin(String login)               { this.login = login; }
    public void setPassword(String password)         { this.password = password; }
    public void setSaldo(double saldo)               { this.saldo = saldo; }
    public void setRutaFoto(String rutaFoto)         { this.rutaFoto = rutaFoto; }
}

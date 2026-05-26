package teoria.bancaenlinea;

/**
 *
 * @author leonardo
 */
public class Cuenta {

    private String nombre;
    private String numeroCuenta;
    private String telefono;
    private String email;
    private String login;
    private String password;
    private double saldo;
    private String foto;
    private String tipo;

    public Cuenta(String nombre, String numeroCuenta, String telefono, String email, String login, String password, double saldo, String foto, String tipo) {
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

    public boolean validarCuenta(String usuario, String clave) {
        return login.equals(usuario) && password.equals(clave);
    }

    public boolean depositar(double cantidad) {
        if (cantidad <= 0) {
            return false;
        }
        setSaldo(saldo + cantidad);
        return true;
    }

    public boolean retirar(double cantidad) {
        if (cantidad <= 0 || cantidad > saldo) {
            return false;
        }
        setSaldo(saldo - cantidad);
        return true;
    }

    public String getNombre() {
        return nombre;
    }

    public String getNumeroCuenta() {
        return numeroCuenta;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getEmail() {
        return email;
    }

    public String getLogin() {
        return login;
    }

    public String getPassword() {
        return password;
    }

    public double getSaldo() {
        return saldo;
    }

    public String getFoto() {
        return foto;
    }

    /**
     * @return the tipo
     */
    public String getTipo() {
        return tipo;
    }

    /**
     * @param tipo the tipo to set
     */
    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    /**
     * @param nombre the nombre to set
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /**
     * @param numeroCuenta the numeroCuenta to set
     */
    public void setNumeroCuenta(String numeroCuenta) {
        this.numeroCuenta = numeroCuenta;
    }

    /**
     * @param telefono the telefono to set
     */
    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    /**
     * @param email the email to set
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * @param login the login to set
     */
    public void setLogin(String login) {
        this.login = login;
    }

    /**
     * @param password the password to set
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * @param saldo the saldo to set
     */
    public void setSaldo(double saldo) {
        this.saldo = saldo;
    }

    /**
     * @param foto the foto to set
     */
    public void setFoto(String foto) {
        this.foto = foto;
    }
    
    
}
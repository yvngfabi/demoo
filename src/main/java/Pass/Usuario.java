package Pass; // Cambia esto a tu paquete real

public class Usuario {
    private int idUsuario;
    private String nombreCompleto;
    private String nombreUsuario;
    private String contrasena; // Se almacenará encriptada/hashed
    private String rol;
    private boolean estadoActivo;
    private String genero;

    // Constructor vacío
    public Usuario() {
    }

    // Constructor completo
    public Usuario(int idUsuario, String nombreCompleto, String nombreUsuario, String contrasena, String rol, boolean estadoActivo, String genero) {
        this.idUsuario = idUsuario;
        this.nombreCompleto = nombreCompleto;
        this.nombreUsuario = nombreUsuario;
        this.contrasena = contrasena;
        this.rol = rol;
        this.estadoActivo = estadoActivo;
        this.genero = genero;
    }

    // Constructor sin id (para nuevos usuarios)
    public Usuario(String nombreCompleto, String nombreUsuario, String contrasena, String rol, boolean estadoActivo, String genero) {
        this.nombreCompleto = nombreCompleto;
        this.nombreUsuario = nombreUsuario;
        this.contrasena = contrasena;
        this.rol = rol;
        this.estadoActivo = estadoActivo;
        this.genero = genero;
    }

    // --- Getters y Setters ---
    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public void setNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public boolean isEstadoActivo() {
        return estadoActivo;
    }

    public void setEstadoActivo(boolean estadoActivo) {
        this.estadoActivo = estadoActivo;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    @Override
    public String toString() {
        return "Usuario{" +
                "idUsuario=" + idUsuario +
                ", nombreCompleto='" + nombreCompleto + '\'' +
                ", nombreUsuario='" + nombreUsuario + '\'' +
                ", contrasena='" + "[ENCRYPTED]" + '\'' + // No mostrar la contraseña real
                ", rol='" + rol + '\'' +
                ", estadoActivo=" + estadoActivo +
                ", genero='" + genero + '\'' +
                '}';
    }
}
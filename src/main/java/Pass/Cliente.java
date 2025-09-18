package Pass; // Cambia esto a tu paquete real

import java.time.LocalDate;

public class Cliente {
    private int idCliente;
    private String nombre;
    private String direccion;
    private String telefono;
    private String correo;
    private LocalDate fechaRegistro;
    private boolean activo;
    private String genero;

    // Constructor vacío (útil para ciertas operaciones o cuando se construyen objetos por partes)
    public Cliente() {
    }

    // Constructor completo
    public Cliente(int idCliente, String nombre, String direccion, String telefono, String correo, LocalDate fechaRegistro, boolean activo, String genero) {
        this.idCliente = idCliente;
        this.nombre = nombre;
        this.direccion = direccion;
        this.telefono = telefono;
        this.correo = correo;
        this.fechaRegistro = fechaRegistro;
        this.activo = activo;
        this.genero = genero;
    }

    // Constructor sin id (para nuevos clientes que aún no tienen un ID de la DB)
    public Cliente(String nombre, String direccion, String telefono, String correo, LocalDate fechaRegistro, boolean activo, String genero) {
        this.nombre = nombre;
        this.direccion = direccion;
        this.telefono = telefono;
        this.correo = correo;
        this.fechaRegistro = fechaRegistro;
        this.activo = activo;
        this.genero = genero;
    }

    // --- Getters y Setters ---
    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public LocalDate getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDate fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    @Override
    public String toString() {
        return "Cliente{" +
                "idCliente=" + idCliente +
                ", nombre='" + nombre + '\'' +
                ", direccion='" + direccion + '\'' +
                ", telefono='" + telefono + '\'' +
                ", correo='" + correo + '\'' +
                ", fechaRegistro=" + fechaRegistro +
                ", activo=" + activo +
                ", genero='" + genero + '\'' +
                '}';
    }
}
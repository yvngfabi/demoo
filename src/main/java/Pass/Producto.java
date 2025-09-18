package Pass; // Cambia esto a tu paquete real

public class Producto {
    private int idProducto;
    private String nombre;
    private String categoria;
    private double precio;
    private int stock;
    private String paisOrigen;
    private String proveedor;
    private boolean activo; // Para mostrar solo productos activos

    // Constructor vacío
    public Producto() {
    }

    // Constructor completo
    public Producto(int idProducto, String nombre, String categoria, double precio, int stock, String paisOrigen, String proveedor, boolean activo) {
        this.idProducto = idProducto;
        this.nombre = nombre;
        this.categoria = categoria;
        this.precio = precio;
        this.stock = stock;
        this.paisOrigen = paisOrigen;
        this.proveedor = proveedor;
        this.activo = activo;
    }

    // Constructor sin ID (para nuevos productos si se implementara un CIAE)
    public Producto(String nombre, String categoria, double precio, int stock, String paisOrigen, String proveedor, boolean activo) {
        this.nombre = nombre;
        this.categoria = categoria;
        this.precio = precio;
        this.stock = stock;
        this.paisOrigen = paisOrigen;
        this.proveedor = proveedor;
        this.activo = activo;
    }

    // --- Getters y Setters ---
    public int getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(int idProducto) {
        this.idProducto = idProducto;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public String getPaisOrigen() {
        return paisOrigen;
    }

    public void setPaisOrigen(String paisOrigen) {
        this.paisOrigen = paisOrigen;
    }

    public String getProveedor() {
        return proveedor;
    }

    public void setProveedor(String proveedor) {
        this.proveedor = proveedor;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    @Override
    public String toString() {
        return "Producto{" +
                "idProducto=" + idProducto +
                ", nombre='" + nombre + '\'' +
                ", categoria='" + categoria + '\'' +
                ", precio=" + precio +
                ", stock=" + stock +
                ", paisOrigen='" + paisOrigen + '\'' +
                ", proveedor='" + proveedor + '\'' +
                ", activo=" + activo +
                '}';
    }
}
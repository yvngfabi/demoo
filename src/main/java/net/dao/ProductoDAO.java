package net.dao; // Cambia esto a tu paquete real

import Database.ConexionSQL;
import Pass.Producto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAO {

    public boolean insertarProducto(Producto producto) {
        String sql = "INSERT INTO Productos (Nombre, Categoria, Precio, Stock, PaisOrigen, Proveedor, Activo) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConexionSQL.conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, producto.getNombre());
            pstmt.setString(2, producto.getCategoria());
            pstmt.setDouble(3, producto.getPrecio());
            pstmt.setInt(4, producto.getStock());
            pstmt.setString(5, producto.getPaisOrigen());
            pstmt.setString(6, producto.getProveedor());
            pstmt.setBoolean(7, producto.isActivo());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean actualizarProducto(Producto producto) {
        String sql = "UPDATE Productos SET Nombre = ?, Categoria = ?, Precio = ?, Stock = ?, PaisOrigen = ?, Proveedor = ?, Activo = ? WHERE IdProducto = ?";
        try (Connection conn = ConexionSQL.conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, producto.getNombre());
            pstmt.setString(2, producto.getCategoria());
            pstmt.setDouble(3, producto.getPrecio());
            pstmt.setInt(4, producto.getStock());
            pstmt.setString(5, producto.getPaisOrigen());
            pstmt.setString(6, producto.getProveedor());
            pstmt.setBoolean(7, producto.isActivo());
            pstmt.setInt(8, producto.getIdProducto());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean eliminarProducto(int idProducto) {
        String sql = "DELETE FROM Productos WHERE IdProducto = ?";
        try (Connection conn = ConexionSQL.conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idProducto);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Producto> obtenerTodosLosProductos() {
        String sql = "SELECT * FROM Productos";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Producto> productos = new ArrayList<>();
        try {
            conn = ConexionSQL.conectar();
            if (conn == null) return productos;

            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Producto producto = new Producto(
                        rs.getInt("IdProducto"),
                        rs.getString("Nombre"),
                        rs.getString("Categoria"),
                        rs.getDouble("Precio"),
                        rs.getInt("Stock"),
                        rs.getString("PaisOrigen"),
                        rs.getString("Proveedor"),
                        rs.getBoolean("Activo")
                );
                productos.add(producto);
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener todos los productos: " + e.getMessage());
            e.printStackTrace();
        } finally {
            ConexionSQL.cerrarConexion(conn);
            if (rs != null) { try { rs.close(); } catch (SQLException e) { /* ignore */ } }
            if (pstmt != null) { try { pstmt.close(); } catch (SQLException e) { /* ignore */ } }
        }
        return productos;
    }

    public List<String> obtenerTodasLasCategorias() {
        String sql = "SELECT DISTINCT Categoria FROM Productos ORDER BY Categoria";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<String> categorias = new ArrayList<>();
        try {
            conn = ConexionSQL.conectar();
            if (conn == null) return categorias;

            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                categorias.add(rs.getString("Categoria"));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener categorías: " + e.getMessage());
            e.printStackTrace();
        } finally {
            ConexionSQL.cerrarConexion(conn);
            if (rs != null) { try { rs.close(); } catch (SQLException e) { /* ignore */ } }
            if (pstmt != null) { try { pstmt.close(); } catch (SQLException e) { /* ignore */ } }
        }
        return categorias;
    }

    public List<String> obtenerTodosLosProveedores() {
        String sql = "SELECT DISTINCT Proveedor FROM Productos ORDER BY Proveedor";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<String> proveedores = new ArrayList<>();
        try {
            conn = ConexionSQL.conectar();
            if (conn == null) return proveedores;

            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                proveedores.add(rs.getString("Proveedor"));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener proveedores: " + e.getMessage());
            e.printStackTrace();
        } finally {
            ConexionSQL.cerrarConexion(conn);
            if (rs != null) { try { rs.close(); } catch (SQLException e) { /* ignore */ } }
            if (pstmt != null) { try { pstmt.close(); } catch (SQLException e) { /* ignore */ } }
        }
        return proveedores;
    }

    public List<String> obtenerTodosLosPaisesOrigen() {
        String sql = "SELECT DISTINCT PaisOrigen FROM Productos ORDER BY PaisOrigen";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<String> paises = new ArrayList<>();
        try {
            conn = ConexionSQL.conectar();
            if (conn == null) return paises;

            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                paises.add(rs.getString("PaisOrigen"));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener países de origen: " + e.getMessage());
            e.printStackTrace();
        } finally {
            ConexionSQL.cerrarConexion(conn);
            if (rs != null) { try { rs.close(); } catch (SQLException e) { /* ignore */ } }
            if (pstmt != null) { try { pstmt.close(); } catch (SQLException e) { /* ignore */ } }
        }
        return paises;
    }
    public boolean actualizarStockProducto(int idProducto, int nuevoStock) {
        String sql = "UPDATE Productos SET Stock = ? WHERE IdProducto = ?";
        try (Connection conn = ConexionSQL.conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            if (nuevoStock < 0) { // No permitir stock negativo
                return false;
            }

            pstmt.setInt(1, nuevoStock);
            pstmt.setInt(2, idProducto);
            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error al actualizar el stock del producto: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}

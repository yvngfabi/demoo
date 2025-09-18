package net.dao;

import Database.ConexionSQL;
import Pass.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO {

    public boolean insertarCliente(Cliente cliente) {
        String sql = "INSERT INTO Clientes (Nombre, Direccion, Telefono, Correo, FechaRegistro, Activo, Genero) VALUES (?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = ConexionSQL.conectar();
            if (conn == null) return false;

            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, cliente.getNombre());
            pstmt.setString(2, cliente.getDireccion());
            pstmt.setString(3, cliente.getTelefono());
            pstmt.setString(4, cliente.getCorreo());
            pstmt.setDate(5, Date.valueOf(cliente.getFechaRegistro()));
            pstmt.setBoolean(6, cliente.isActivo());
            pstmt.setString(7, cliente.getGenero());

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error al insertar cliente: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            ConexionSQL.cerrarConexion(conn);
            if (pstmt != null) {
                try {
                    pstmt.close();
                } catch (SQLException e) {
                    System.err.println("Error al cerrar PreparedStatement: " + e.getMessage());
                }
            }
        }
    }

    public boolean actualizarCliente(Cliente cliente) {
        // ✅ CORRECCIÓN: Se quitó el acento de "Teléfono" para que coincida con la base de datos.
        String sql = "UPDATE Clientes SET Nombre = ?, Direccion = ?, Telefono = ?, Correo = ?, FechaRegistro = ?, Activo = ?, Genero = ? WHERE IdCliente = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = ConexionSQL.conectar();
            if (conn == null) return false;

            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, cliente.getNombre());
            pstmt.setString(2, cliente.getDireccion());
            pstmt.setString(3, cliente.getTelefono());
            pstmt.setString(4, cliente.getCorreo());
            pstmt.setDate(5, Date.valueOf(cliente.getFechaRegistro()));
            pstmt.setBoolean(6, cliente.isActivo());
            pstmt.setString(7, cliente.getGenero());
            pstmt.setInt(8, cliente.getIdCliente());

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar cliente: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            ConexionSQL.cerrarConexion(conn);
            if (pstmt != null) {
                try {
                    pstmt.close();
                } catch (SQLException e) {
                    System.err.println("Error al cerrar PreparedStatement: " + e.getMessage());
                }
            }
        }
    }

    public boolean eliminarCliente(int idCliente) {
        String sql = "DELETE FROM Clientes WHERE IdCliente = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = ConexionSQL.conectar();
            if (conn == null) return false;

            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, idCliente);

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error al eliminar cliente: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            ConexionSQL.cerrarConexion(conn);
            if (pstmt != null) {
                try {
                    pstmt.close();
                } catch (SQLException e) {
                    System.err.println("Error al cerrar PreparedStatement: " + e.getMessage());
                }
            }
        }
    }

    public Cliente obtenerClientePorId(int idCliente) {
        String sql = "SELECT * FROM Clientes WHERE IdCliente = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Cliente cliente = null;
        try {
            conn = ConexionSQL.conectar();
            if (conn == null) return null;

            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, idCliente);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                cliente = new Cliente(
                        rs.getInt("IdCliente"),
                        rs.getString("Nombre"),
                        rs.getString("Direccion"),
                        rs.getString("Telefono"),
                        rs.getString("Correo"),
                        rs.getDate("FechaRegistro").toLocalDate(),
                        rs.getBoolean("Activo"),
                        rs.getString("Genero")
                );
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener cliente por ID: " + e.getMessage());
            e.printStackTrace();
        } finally {
            ConexionSQL.cerrarConexion(conn);
            if (rs != null) { try { rs.close(); } catch (SQLException e) { /* ignore */ } }
            if (pstmt != null) { try { pstmt.close(); } catch (SQLException e) { /* ignore */ } }
        }
        return cliente;
    }

    public List<Cliente> obtenerTodosLosClientes() {
        String sql = "SELECT * FROM Clientes";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Cliente> clientes = new ArrayList<>();
        try {
            conn = ConexionSQL.conectar();
            if (conn == null) return clientes;

            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Cliente cliente = new Cliente(
                        rs.getInt("IdCliente"),
                        rs.getString("Nombre"),
                        rs.getString("Direccion"),
                        rs.getString("Telefono"),
                        rs.getString("Correo"),
                        rs.getDate("FechaRegistro").toLocalDate(),
                        rs.getBoolean("Activo"),
                        rs.getString("Genero")
                );
                clientes.add(cliente);
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener todos los clientes: " + e.getMessage());
            e.printStackTrace();
        } finally {
            ConexionSQL.cerrarConexion(conn);
            if (rs != null) { try { rs.close(); } catch (SQLException e) { /* ignore */ } }
            if (pstmt != null) { try { pstmt.close(); } catch (SQLException e) { /* ignore */ } }
        }
        return clientes;
    }

    public List<Cliente> buscarClientesPorNombre(String nombre) {
        String sql = "SELECT * FROM Clientes WHERE Nombre LIKE ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Cliente> clientes = new ArrayList<>();
        try {
            conn = ConexionSQL.conectar();
            if (conn == null) return clientes;

            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, "%" + nombre + "%");
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Cliente cliente = new Cliente(
                        rs.getInt("IdCliente"),
                        rs.getString("Nombre"),
                        rs.getString("Direccion"),
                        rs.getString("Telefono"),
                        rs.getString("Correo"),
                        rs.getDate("FechaRegistro").toLocalDate(),
                        rs.getBoolean("Activo"),
                        rs.getString("Genero")
                );
                clientes.add(cliente);
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar clientes por nombre: " + e.getMessage());
            e.printStackTrace();
        } finally {
            ConexionSQL.cerrarConexion(conn);
            if (rs != null) { try { rs.close(); } catch (SQLException e) { /* ignore */ } }
            if (pstmt != null) { try { pstmt.close(); } catch (SQLException e) { /* ignore */ } }
        }
        return clientes;
    }
}

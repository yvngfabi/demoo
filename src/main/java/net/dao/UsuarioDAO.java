package net.dao; // Cambia esto a tu paquete real

import Database.ConexionSQL;
import Pass.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {


    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encodedhash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(encodedhash);
        } catch (NoSuchAlgorithmException e) {
            System.err.println("Error al hashear la contraseña: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    public boolean insertarUsuario(Usuario usuario) {
        // Primero, verificar si el nombre de usuario ya existe
        if (existeNombreUsuario(usuario.getNombreUsuario())) {
            System.err.println("ERROR DAO: El nombre de usuario '" + usuario.getNombreUsuario() + "' ya existe o hubo un problema de conexión al verificarlo.");
            return false;
        }

        String sql = "INSERT INTO Usuarios (NombreCompleto, NombreUsuario, Contrasena, Rol, EstadoActivo, Genero) VALUES (?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = ConexionSQL.conectar();
            if (conn == null) {
                System.err.println("ERROR DAO: No se pudo establecer conexión para insertar usuario.");
                return false;
            }

            String hashedPassword = hashPassword(usuario.getContrasena());
            if (hashedPassword == null) {
                System.err.println("ERROR DAO: Fallo al hashear la contraseña para insertar usuario.");
                return false;
            }

            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, usuario.getNombreCompleto());
            pstmt.setString(2, usuario.getNombreUsuario());
            pstmt.setString(3, hashedPassword);
            pstmt.setString(4, usuario.getRol());
            pstmt.setBoolean(5, usuario.isEstadoActivo());
            pstmt.setString(6, usuario.getGenero());

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error SQL al insertar usuario: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            ConexionSQL.cerrarConexion(conn);
            if (pstmt != null) {
                try {
                    pstmt.close();
                } catch (SQLException e) {
                    System.err.println("Error al cerrar PreparedStatement después de insertar: " + e.getMessage());
                }
            }
        }
    }



    public boolean actualizarUsuario(Usuario usuario) {


        String sql = "UPDATE Usuarios SET NombreCompleto = ?, NombreUsuario = ?, Contrasena = ?, Rol = ?, EstadoActivo = ?, Genero = ? WHERE IdUsuario = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = ConexionSQL.conectar();
            if (conn == null) {
                System.err.println("ERROR DAO: No se pudo establecer conexión para actualizar usuario.");
                return false;
            }

            String hashedPassword = hashPassword(usuario.getContrasena());
            if (hashedPassword == null) {
                System.err.println("ERROR DAO: Fallo al hashear la contraseña para actualizar usuario.");
                return false;
            }

            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, usuario.getNombreCompleto());
            pstmt.setString(2, usuario.getNombreUsuario());
            pstmt.setString(3, hashedPassword);
            pstmt.setString(4, usuario.getRol());
            pstmt.setBoolean(5, usuario.isEstadoActivo());
            pstmt.setString(6, usuario.getGenero());
            pstmt.setInt(7, usuario.getIdUsuario());

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error SQL al actualizar usuario: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            ConexionSQL.cerrarConexion(conn);
            if (pstmt != null) {
                try {
                    pstmt.close();
                } catch (SQLException e) {
                    System.err.println("Error al cerrar PreparedStatement después de actualizar: " + e.getMessage());
                }
            }
        }
    }

    public boolean eliminarUsuario(int idUsuario) {
        String sql = "DELETE FROM Usuarios WHERE IdUsuario = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = ConexionSQL.conectar();
            if (conn == null) {
                System.err.println("ERROR DAO: No se pudo establecer conexión para eliminar usuario.");
                return false;
            }

            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, idUsuario);

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error SQL al eliminar usuario: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            ConexionSQL.cerrarConexion(conn);
            if (pstmt != null) {
                try {
                    pstmt.close();
                } catch (SQLException e) {
                    System.err.println("Error al cerrar PreparedStatement después de eliminar: " + e.getMessage());
                }
            }
        }
    }

    public Usuario obtenerUsuarioPorId(int idUsuario) {
        String sql = "SELECT * FROM Usuarios WHERE IdUsuario = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Usuario usuario = null;
        try {
            conn = ConexionSQL.conectar();
            if (conn == null) {
                System.err.println("ERROR DAO: No se pudo establecer conexión para obtener usuario por ID.");
                return null;
            }

            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, idUsuario);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                usuario = new Usuario(
                        rs.getInt("IdUsuario"),
                        rs.getString("NombreCompleto"),
                        rs.getString("NombreUsuario"),
                        rs.getString("Contrasena"),
                        rs.getString("Rol"),              // CORRECCIÓN: Rol es String
                        rs.getBoolean("EstadoActivo"),    // CORRECCIÓN: EstadoActivo es boolean
                        rs.getString("Genero")
                );
            }
        } catch (SQLException e) {
            System.err.println("Error SQL al obtener usuario por ID: " + e.getMessage());
            e.printStackTrace();
        } finally {
            ConexionSQL.cerrarConexion(conn);
            if (rs != null) { try { rs.close(); } catch (SQLException e) { /* ignore */ } }
            if (pstmt != null) { try { pstmt.close(); } catch (SQLException e) { /* ignore */ } }
        }
        return usuario;
    }

    public List<Usuario> obtenerTodosLosUsuarios() {
        String sql = "SELECT * FROM Usuarios";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Usuario> usuarios = new ArrayList<>();
        try {
            conn = ConexionSQL.conectar();
            if (conn == null) {
                System.err.println("ERROR DAO: No se pudo establecer conexión para obtener todos los usuarios.");
                return usuarios;
            }

            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Usuario usuario = new Usuario(
                        rs.getInt("IdUsuario"),
                        rs.getString("NombreCompleto"),
                        rs.getString("NombreUsuario"),
                        rs.getString("Contrasena"),
                        rs.getString("Rol"),
                        rs.getBoolean("EstadoActivo"),
                        rs.getString("Genero")
                );
                usuarios.add(usuario);
            }
        } catch (SQLException e) {
            System.err.println("Error SQL al obtener todos los usuarios: " + e.getMessage());
            e.printStackTrace();
        } finally {
            ConexionSQL.cerrarConexion(conn);
            if (rs != null) { try { rs.close(); } catch (SQLException e) { /* ignore */ } }
            if (pstmt != null) { try { pstmt.close(); } catch (SQLException e) { /* ignore */ } }
        }
        return usuarios;
    }

    /**
     * Verifica si un nombre de usuario ya existe en la base de datos.
     * Retorna true si existe o si hay un error (para seguridad).
     * @param nombreUsuario El nombre de usuario a verificar.
     * @return true si el nombre de usuario existe o si hubo un error, false en caso contrario.
     */
    public boolean existeNombreUsuario(String nombreUsuario) {
        String sql = "SELECT COUNT(*) FROM Usuarios WHERE NombreUsuario = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = ConexionSQL.conectar();
            if (conn == null) {
                System.err.println("ERROR DAO: No se pudo establecer conexión para verificar existencia de usuario.");
                return true; // Si no hay conexión, asumimos que existe para evitar inconsistencias
            }

            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, nombreUsuario);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                boolean exists = rs.getInt(1) > 0;
                if(exists) {
                    System.out.println("DEBUG: El nombre de usuario '" + nombreUsuario + "' YA existe en la DB.");
                } else {
                    System.out.println("DEBUG: El nombre de usuario '" + nombreUsuario + "' NO existe en la DB.");
                }
                return exists;
            }
            return false;
        } catch (SQLException e) {
            System.err.println("Error SQL al verificar existencia de nombre de usuario: " + e.getMessage());
            e.printStackTrace();
            return true; // En caso de error, asumimos que existe para prevenir problemas de seguridad/duplicados
        } finally {
            ConexionSQL.cerrarConexion(conn);
            if (rs != null) { try { rs.close(); } catch (SQLException e) { /* ignore */ } }
            if (pstmt != null) { try { pstmt.close(); } catch (SQLException e) { /* ignore */ } }
        }
    }

    public Usuario autenticarUsuario(String nombreUsuario, String contrasenaPlana) {
        String sql = "SELECT * FROM Usuarios WHERE NombreUsuario = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Usuario usuario = null;
        try {
            conn = ConexionSQL.conectar();
            if (conn == null) {
                System.err.println("ERROR DAO: No se pudo establecer conexión para autenticar usuario.");
                return null;
            }

            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, nombreUsuario);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                String storedHashedPassword = rs.getString("Contrasena");
                String providedHashedPassword = hashPassword(contrasenaPlana);

                if (providedHashedPassword != null && providedHashedPassword.equals(storedHashedPassword)) {
                    usuario = new Usuario(
                            rs.getInt("IdUsuario"),
                            rs.getString("NombreCompleto"),
                            rs.getString("NombreUsuario"),
                            rs.getString("Contrasena"),
                            rs.getString("Rol"),
                            rs.getBoolean("EstadoActivo"),
                            rs.getString("Genero")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error SQL al autenticar usuario: " + e.getMessage());
            e.printStackTrace();
        } finally {
            ConexionSQL.cerrarConexion(conn);
            if (rs != null) { try { rs.close(); } catch (SQLException e) { /* ignore */ } }
            if (pstmt != null) { try { pstmt.close(); } catch (SQLException e) { /* ignore */ } }
        }
        return usuario;
    }

    public List<Usuario> buscarUsuariosPorNombreCompleto(String nombreCompleto) {
        String sql = "SELECT * FROM Usuarios WHERE NombreCompleto LIKE ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Usuario> usuarios = new ArrayList<>();
        try {
            conn = ConexionSQL.conectar();
            if (conn == null) {
                System.err.println("ERROR DAO: No se pudo establecer conexión para buscar usuarios por nombre.");
                return usuarios;
            }

            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, "%" + nombreCompleto + "%");
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Usuario usuario = new Usuario(
                        rs.getInt("IdUsuario"),
                        rs.getString("NombreCompleto"),
                        rs.getString("NombreUsuario"),
                        rs.getString("Contrasena"),
                        rs.getString("Rol"),
                        rs.getBoolean("EstadoActivo"),
                        rs.getString("Genero")
                );
                usuarios.add(usuario);
            }
        } catch (SQLException e) {
            System.err.println("Error SQL al buscar usuarios por nombre completo: " + e.getMessage());
            e.printStackTrace();
        } finally {
            ConexionSQL.cerrarConexion(conn);
            if (rs != null) { try { rs.close(); } catch (SQLException e) { /* ignore */ } }
            if (pstmt != null) { try { pstmt.close(); } catch (SQLException e) { /* ignore */ } }
        }
        return usuarios;
    }

    public List<Usuario> obtenerUsuariosPorRol(String rol) {
        String sql = "SELECT * FROM Usuarios WHERE Rol = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Usuario> usuarios = new ArrayList<>();
        try {
            conn = ConexionSQL.conectar();
            if (conn == null) {
                System.err.println("ERROR DAO: No se pudo establecer conexión para obtener usuarios por rol.");
                return usuarios;
            }

            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, rol);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Usuario usuario = new Usuario(
                        rs.getInt("IdUsuario"),
                        rs.getString("NombreCompleto"),
                        rs.getString("NombreUsuario"),
                        rs.getString("Contrasena"),
                        rs.getString("Rol"),
                        rs.getBoolean("EstadoActivo"),
                        rs.getString("Genero")
                );
                usuarios.add(usuario);
            }
        } catch (SQLException e) {
            System.err.println("Error SQL al obtener usuarios por rol: " + e.getMessage());
            e.printStackTrace();
        } finally {
            ConexionSQL.cerrarConexion(conn);
            if (rs != null) { try { rs.close(); } catch (SQLException e) { /* ignore */ } }
            if (pstmt != null) { try { pstmt.close(); } catch (SQLException e) { /* ignore */ } }
        }
        return usuarios;
    }
}
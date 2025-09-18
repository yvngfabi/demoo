package net.util;

import Pass.Cliente;
import Pass.Producto;
import Pass.Usuario;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;

public class CSVExporter {

    private static String getFilePath(String baseName) {
        String homeDir = System.getProperty("user.home");
        String fileName = baseName + "_" + LocalDate.now() + ".csv";
        Path path = Paths.get(homeDir, fileName);
        return path.toString();
    }

    private static String escapeCsv(String data) {
        if (data == null) return "";
        // Si el dato contiene comas, comillas dobles o saltos de línea, lo encerramos en comillas.
        if (data.contains(",") || data.contains("\"") || data.contains("\n")) {
            return "\"" + data.replace("\"", "\"\"") + "\"";
        }
        return data;
    }

    public static String exportarProductos(List<Producto> productos) {
        String filePath = getFilePath("reporte_productos");
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            // Escribir la cabecera
            writer.println("ID,Nombre,Categoria,Precio,Stock,PaisOrigen,Proveedor,Activo");

            // Escribir los datos
            for (Producto p : productos) {
                writer.printf("%d,%s,%s,%.2f,%d,%s,%s,%b\n",
                        p.getIdProducto(),
                        escapeCsv(p.getNombre()),
                        escapeCsv(p.getCategoria()),
                        p.getPrecio(),
                        p.getStock(),
                        escapeCsv(p.getPaisOrigen()),
                        escapeCsv(p.getProveedor()),
                        p.isActivo());
            }
            return filePath;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static String exportarClientes(List<Cliente> clientes) {
        String filePath = getFilePath("reporte_clientes");
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            writer.println("ID,Nombre,Direccion,Telefono,Correo,FechaRegistro,Activo,Genero");
            for (Cliente c : clientes) {
                writer.printf("%d,%s,%s,%s,%s,%s,%b,%s\n",
                        c.getIdCliente(),
                        escapeCsv(c.getNombre()),
                        escapeCsv(c.getDireccion()),
                        escapeCsv(c.getTelefono()),
                        escapeCsv(c.getCorreo()),
                        c.getFechaRegistro().toString(),
                        c.isActivo(),
                        escapeCsv(c.getGenero()));
            }
            return filePath;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static String exportarUsuarios(List<Usuario> usuarios) {
        String filePath = getFilePath("reporte_usuarios");
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            writer.println("ID,NombreCompleto,NombreUsuario,Rol,EstadoActivo,Genero");
            for (Usuario u : usuarios) {
                writer.printf("%d,%s,%s,%s,%b,%s\n",
                        u.getIdUsuario(),
                        escapeCsv(u.getNombreCompleto()),
                        escapeCsv(u.getNombreUsuario()),
                        escapeCsv(u.getRol()),
                        u.isEstadoActivo(),
                        escapeCsv(u.getGenero()));
            }
            return filePath;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
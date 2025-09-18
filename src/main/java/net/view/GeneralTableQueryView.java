package net.view; // Cambia esto a tu paquete real

import net.dao.ClienteDAO;
import net.dao.ProductoDAO;
import net.dao.UsuarioDAO;
import Pass.Cliente;
import Pass.Producto;
import Pass.Usuario;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class GeneralTableQueryView extends VBox {

    private TabPane tabPane;
    private ClienteDAO clienteDAO;
    private UsuarioDAO usuarioDAO;
    private ProductoDAO productoDAO;

    public GeneralTableQueryView() {
        clienteDAO = new ClienteDAO();
        usuarioDAO = new UsuarioDAO();
        productoDAO = new ProductoDAO();

        initUI();
    }

    private void initUI() {
        Label title = new Label("Consulta General de Tablas");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE); // Las pestañas no se pueden cerrar

        // Pestaña de Clientes
        Tab clientesTab = new Tab("Clientes");
        clientesTab.setContent(createClientesQueryTab());
        tabPane.getTabs().add(clientesTab);

        // Pestaña de Usuarios
        Tab usuariosTab = new Tab("Usuarios");
        usuariosTab.setContent(createUsuariosQueryTab());
        tabPane.getTabs().add(usuariosTab);

        // Pestaña de Productos
        Tab productosTab = new Tab("Productos");
        productosTab.setContent(createProductosQueryTab());
        tabPane.getTabs().add(productosTab);

        this.setSpacing(10);
        this.setPadding(new Insets(20));
        this.getChildren().addAll(title, tabPane);
    }

    // --- Métodos para crear el contenido de cada pestaña ---

    private VBox createClientesQueryTab() {
        VBox content = new VBox(10);
        content.setPadding(new Insets(10));

        TextField txtSearchCliente = new TextField();
        txtSearchCliente.setPromptText("Buscar cliente por nombre o correo");
        Button btnSearchCliente = new Button("Buscar");
        Label lblClienteStatus = new Label("");
        lblClienteStatus.setTextFill(Color.BLUE);

        TableView<Cliente> tvClientes = new TableView<>();
        tvClientes.setPlaceholder(new Label("No se encontraron clientes."));

        TableColumn<Cliente, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(cellData -> new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getIdCliente()).asObject());
        TableColumn<Cliente, String> colNombre = new TableColumn<>("Nombre");
        colNombre.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getNombre()));
        TableColumn<Cliente, String> colCorreo = new TableColumn<>("Correo");
        colCorreo.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getCorreo()));
        TableColumn<Cliente, LocalDate> colFechaReg = new TableColumn<>("Fecha Reg.");
        colFechaReg.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(cellData.getValue().getFechaRegistro()));

        tvClientes.getColumns().addAll(colId, colNombre, colCorreo, colFechaReg);
        tvClientes.setPrefHeight(250); // Altura fija para la tabla dentro de la pestaña

        ObservableList<Cliente> listaClientesTab = FXCollections.observableArrayList();
        tvClientes.setItems(listaClientesTab);

        // Lógica de búsqueda para esta pestaña
        btnSearchCliente.setOnAction(e -> {
            String searchText = txtSearchCliente.getText().trim();
            List<Cliente> filtered = clienteDAO.obtenerTodosLosClientes().stream()
                    .filter(c -> searchText.isEmpty() ||
                            c.getNombre().toLowerCase().contains(searchText.toLowerCase()) ||
                            (c.getCorreo() != null && c.getCorreo().toLowerCase().contains(searchText.toLowerCase())))
                    .collect(Collectors.toList());
            listaClientesTab.setAll(filtered);
            lblClienteStatus.setText("Clientes encontrados: " + filtered.size());
        });

        // Carga inicial
        btnSearchCliente.fire(); // Dispara la búsqueda al inicio

        HBox searchBox = new HBox(10, txtSearchCliente, btnSearchCliente);
        content.getChildren().addAll(searchBox, lblClienteStatus, tvClientes);
        return content;
    }

    private VBox createUsuariosQueryTab() {
        VBox content = new VBox(10);
        content.setPadding(new Insets(10));

        TextField txtSearchUsuario = new TextField();
        txtSearchUsuario.setPromptText("Buscar usuario por nombre completo o nombre de usuario");
        Button btnSearchUsuario = new Button("Buscar");
        Label lblUsuarioStatus = new Label("");
        lblUsuarioStatus.setTextFill(Color.BLUE);

        TableView<Usuario> tvUsuarios = new TableView<>();
        tvUsuarios.setPlaceholder(new Label("No se encontraron usuarios."));

        TableColumn<Usuario, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(cellData -> new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getIdUsuario()).asObject());
        TableColumn<Usuario, String> colNombreCompleto = new TableColumn<>("Nombre Completo");
        colNombreCompleto.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getNombreCompleto()));
        TableColumn<Usuario, String> colNombreUsuario = new TableColumn<>("Usuario");
        colNombreUsuario.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getNombreUsuario()));
        TableColumn<Usuario, String> colRol = new TableColumn<>("Rol");
        colRol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getRol()));
        TableColumn<Usuario, Boolean> colActivo = new TableColumn<>("Activo");
        colActivo.setCellValueFactory(cellData -> new javafx.beans.property.SimpleBooleanProperty(cellData.getValue().isEstadoActivo()).asObject());

        tvUsuarios.getColumns().addAll(colId, colNombreCompleto, colNombreUsuario, colRol, colActivo);
        tvUsuarios.setPrefHeight(250);

        ObservableList<Usuario> listaUsuariosTab = FXCollections.observableArrayList();
        tvUsuarios.setItems(listaUsuariosTab);

        // Lógica de búsqueda para esta pestaña
        btnSearchUsuario.setOnAction(e -> {
            String searchText = txtSearchUsuario.getText().trim();
            List<Usuario> filtered = usuarioDAO.obtenerTodosLosUsuarios().stream()
                    .filter(u -> searchText.isEmpty() ||
                            u.getNombreCompleto().toLowerCase().contains(searchText.toLowerCase()) ||
                            u.getNombreUsuario().toLowerCase().contains(searchText.toLowerCase()))
                    .collect(Collectors.toList());
            listaUsuariosTab.setAll(filtered);
            lblUsuarioStatus.setText("Usuarios encontrados: " + filtered.size());
        });

        // Carga inicial
        btnSearchUsuario.fire();

        HBox searchBox = new HBox(10, txtSearchUsuario, btnSearchUsuario);
        content.getChildren().addAll(searchBox, lblUsuarioStatus, tvUsuarios);
        return content;
    }

    private VBox createProductosQueryTab() {
        VBox content = new VBox(10);
        content.setPadding(new Insets(10));

        TextField txtSearchProducto = new TextField();
        txtSearchProducto.setPromptText("Buscar producto por nombre o categoría");
        Button btnSearchProducto = new Button("Buscar");
        Label lblProductoStatus = new Label("");
        lblProductoStatus.setTextFill(Color.BLUE);

        TableView<Producto> tvProductos = new TableView<>();
        tvProductos.setPlaceholder(new Label("No se encontraron productos."));

        TableColumn<Producto, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(cellData -> new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getIdProducto()).asObject());
        TableColumn<Producto, String> colNombre = new TableColumn<>("Nombre");
        colNombre.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getNombre()));
        TableColumn<Producto, String> colCategoria = new TableColumn<>("Categoría");
        colCategoria.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getCategoria()));
        TableColumn<Producto, Double> colPrecio = new TableColumn<>("Precio");
        colPrecio.setCellValueFactory(cellData -> new javafx.beans.property.SimpleDoubleProperty(cellData.getValue().getPrecio()).asObject());
        TableColumn<Producto, Integer> colStock = new TableColumn<>("Stock");
        colStock.setCellValueFactory(cellData -> new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getStock()).asObject());

        tvProductos.getColumns().addAll(colId, colNombre, colCategoria, colPrecio, colStock);
        tvProductos.setPrefHeight(250);

        ObservableList<Producto> listaProductosTab = FXCollections.observableArrayList();
        tvProductos.setItems(listaProductosTab);

        // Lógica de búsqueda para esta pestaña
        btnSearchProducto.setOnAction(e -> {
            String searchText = txtSearchProducto.getText().trim();
            List<Producto> filtered = productoDAO.obtenerTodosLosProductos().stream()
                    .filter(p -> searchText.isEmpty() ||
                            p.getNombre().toLowerCase().contains(searchText.toLowerCase()) ||
                            (p.getCategoria() != null && p.getCategoria().toLowerCase().contains(searchText.toLowerCase())))
                    .collect(Collectors.toList());
            listaProductosTab.setAll(filtered);
            lblProductoStatus.setText("Productos encontrados: " + filtered.size());
        });

        // Carga inicial
        btnSearchProducto.fire();

        HBox searchBox = new HBox(10, txtSearchProducto, btnSearchProducto);
        content.getChildren().addAll(searchBox, lblProductoStatus, tvProductos);
        return content;
    }
}
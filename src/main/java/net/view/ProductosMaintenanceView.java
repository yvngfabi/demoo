package net.view;

import net.dao.ProductoDAO;
import Pass.Producto;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.util.List;

public class ProductosMaintenanceView extends VBox {

    private TextField txtIdProducto;
    private TextField txtNombre;
    private TextField txtCategoria;
    private TextField txtPrecio;
    private TextField txtStock;
    private TextField txtPaisOrigen;
    private TextField txtProveedor;
    private CheckBox chkActivo;

    private Button btnInsertar;
    private Button btnModificar;
    private Button btnEliminar;
    private Button btnLimpiar;

    private TableView<Producto> tvProductos;
    private ObservableList<Producto> listaProductos;
    private ProductoDAO productoDAO;

    private Label lblStatusMessage;

    public ProductosMaintenanceView() {
        productoDAO = new ProductoDAO();
        listaProductos = FXCollections.observableArrayList();

        initUI();
        loadProductos();
        setupEventHandlers();
    }

    private void initUI() {
        Label title = new Label("Mantenimiento de Productos");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        GridPane formGrid = new GridPane();
        formGrid.setHgap(10);
        formGrid.setVgap(10);
        formGrid.setPadding(new Insets(10));
        formGrid.setStyle("-fx-border-color: lightgray; -fx-border-width: 1; -fx-border-radius: 5;");

        txtIdProducto = new TextField();
        txtIdProducto.setPromptText("ID Producto");
        txtIdProducto.setEditable(false);
        txtIdProducto.setDisable(true);

        txtNombre = new TextField();
        txtNombre.setPromptText("Nombre");

        txtCategoria = new TextField();
        txtCategoria.setPromptText("Categoría");

        txtPrecio = new TextField();
        txtPrecio.setPromptText("Precio");

        txtStock = new TextField();
        txtStock.setPromptText("Stock");

        txtPaisOrigen = new TextField();
        txtPaisOrigen.setPromptText("País de Origen");

        txtProveedor = new TextField();
        txtProveedor.setPromptText("Proveedor");

        chkActivo = new CheckBox("Activo");
        chkActivo.setSelected(true);

        formGrid.add(new Label("ID Producto:"), 0, 0); formGrid.add(txtIdProducto, 1, 0);
        formGrid.add(new Label("Nombre:"), 0, 1); formGrid.add(txtNombre, 1, 1);
        formGrid.add(new Label("Categoría:"), 0, 2); formGrid.add(txtCategoria, 1, 2);
        formGrid.add(new Label("Precio:"), 0, 3); formGrid.add(txtPrecio, 1, 3);
        formGrid.add(new Label("Stock:"), 0, 4); formGrid.add(txtStock, 1, 4);
        formGrid.add(new Label("País Origen:"), 0, 5); formGrid.add(txtPaisOrigen, 1, 5);
        formGrid.add(new Label("Proveedor:"), 0, 6); formGrid.add(txtProveedor, 1, 6);
        formGrid.add(chkActivo, 1, 7);

        btnInsertar = new Button("Insertar");
        btnModificar = new Button("Modificar");
        btnEliminar = new Button("Eliminar");
        btnLimpiar = new Button("Limpiar");
        HBox buttonBox = new HBox(10, btnInsertar, btnModificar, btnEliminar, btnLimpiar);

        lblStatusMessage = new Label();

        tvProductos = new TableView<>();
        setupTable();

        this.setSpacing(10);
        this.setPadding(new Insets(20));
        this.getChildren().addAll(title, formGrid, buttonBox, lblStatusMessage, tvProductos);
    }

    private void setupTable() {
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

        TableColumn<Producto, String> colPaisOrigen = new TableColumn<>("País Origen");
        colPaisOrigen.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getPaisOrigen()));

        TableColumn<Producto, String> colProveedor = new TableColumn<>("Proveedor");
        colProveedor.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getProveedor()));

        TableColumn<Producto, Boolean> colActivo = new TableColumn<>("Activo");
        colActivo.setCellValueFactory(cellData -> new javafx.beans.property.SimpleBooleanProperty(cellData.getValue().isActivo()).asObject());

        tvProductos.getColumns().addAll(colId, colNombre, colCategoria, colPrecio, colStock, colPaisOrigen, colProveedor, colActivo);
        tvProductos.setItems(listaProductos);
    }

    private void setupEventHandlers() {
        tvProductos.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                Producto selectedProducto = tvProductos.getSelectionModel().getSelectedItem();
                if (selectedProducto != null) {
                    fillFormWithProducto(selectedProducto);
                }
            }
        });

        btnInsertar.setOnAction(event -> handleInsertar());
        btnModificar.setOnAction(event -> handleModificar());
        btnEliminar.setOnAction(event -> handleEliminar());
        btnLimpiar.setOnAction(event -> handleLimpiar());
    }

    private void loadProductos() {
        listaProductos.clear();
        List<Producto> productos = productoDAO.obtenerTodosLosProductos();
        if (productos != null) {
            listaProductos.addAll(productos);
            lblStatusMessage.setTextFill(Color.GREEN);
            lblStatusMessage.setText("Productos cargados: " + productos.size());
        } else {
            lblStatusMessage.setTextFill(Color.RED);
            lblStatusMessage.setText("Error al cargar productos.");
        }
    }

    private void fillFormWithProducto(Producto producto) {
        txtIdProducto.setText(String.valueOf(producto.getIdProducto()));
        txtNombre.setText(producto.getNombre());
        txtCategoria.setText(producto.getCategoria());
        txtPrecio.setText(String.valueOf(producto.getPrecio()));
        txtStock.setText(String.valueOf(producto.getStock()));
        txtPaisOrigen.setText(producto.getPaisOrigen());
        txtProveedor.setText(producto.getProveedor());
        chkActivo.setSelected(producto.isActivo());
    }

    private void handleInsertar() {
        if (!validateFields()) return;

        Producto nuevoProducto = new Producto(
                txtNombre.getText(),
                txtCategoria.getText(),
                Double.parseDouble(txtPrecio.getText()),
                Integer.parseInt(txtStock.getText()),
                txtPaisOrigen.getText(),
                txtProveedor.getText(),
                chkActivo.isSelected()
        );

        if (productoDAO.insertarProducto(nuevoProducto)) {
            lblStatusMessage.setTextFill(Color.GREEN);
            lblStatusMessage.setText("Producto insertado exitosamente.");
            loadProductos();
            handleLimpiar();
        } else {
            lblStatusMessage.setTextFill(Color.RED);
            lblStatusMessage.setText("Error al insertar producto.");
        }
    }

    private void handleModificar() {
        if (txtIdProducto.getText().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Selección Requerida", "Debe seleccionar un producto para modificar.");
            return;
        }
        if (!validateFields()) return;

        Producto productoModificado = new Producto(
                Integer.parseInt(txtIdProducto.getText()),
                txtNombre.getText(),
                txtCategoria.getText(),
                Double.parseDouble(txtPrecio.getText()),
                Integer.parseInt(txtStock.getText()),
                txtPaisOrigen.getText(),
                txtProveedor.getText(),
                chkActivo.isSelected()
        );

        if (productoDAO.actualizarProducto(productoModificado)) {
            lblStatusMessage.setTextFill(Color.GREEN);
            lblStatusMessage.setText("Producto modificado exitosamente.");
            loadProductos();
            handleLimpiar();
        } else {
            lblStatusMessage.setTextFill(Color.RED);
            lblStatusMessage.setText("Error al modificar producto.");
        }
    }

    private void handleEliminar() {
        if (txtIdProducto.getText().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Selección Requerida", "Debe seleccionar un producto para eliminar.");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "¿Está seguro de que desea eliminar este producto?", ButtonType.YES, ButtonType.NO);
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                if (productoDAO.eliminarProducto(Integer.parseInt(txtIdProducto.getText()))) {
                    lblStatusMessage.setTextFill(Color.GREEN);
                    lblStatusMessage.setText("Producto eliminado exitosamente.");
                    loadProductos();
                    handleLimpiar();
                } else {
                    lblStatusMessage.setTextFill(Color.RED);
                    lblStatusMessage.setText("Error al eliminar producto.");
                }
            }
        });
    }

    private void handleLimpiar() {
        txtIdProducto.clear();
        txtNombre.clear();
        txtCategoria.clear();
        txtPrecio.clear();
        txtStock.clear();
        txtPaisOrigen.clear();
        txtProveedor.clear();
        chkActivo.setSelected(true);
        tvProductos.getSelectionModel().clearSelection();
        lblStatusMessage.setText("");
    }

    private boolean validateFields() {
        if (txtNombre.getText().isEmpty() || txtCategoria.getText().isEmpty() || txtPrecio.getText().isEmpty() || txtStock.getText().isEmpty() || txtPaisOrigen.getText().isEmpty() || txtProveedor.getText().isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Error de Validación", "Todos los campos son obligatorios.");
            return false;
        }
        try {
            Double.parseDouble(txtPrecio.getText());
            Integer.parseInt(txtStock.getText());
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Error de Validación", "Precio y Stock deben ser números válidos.");
            return false;
        }
        return true;
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
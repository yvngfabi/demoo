package net.view;

import net.dao.ProductoDAO;
import Pass.Producto;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.util.Optional;

public class CompraProductosView extends VBox {

    private TableView<Producto> tvProductos;
    private ObservableList<Producto> listaProductos;
    private ProductoDAO productoDAO;
    private Button btnComprar;
    private TextField txtBuscar;

    public CompraProductosView() {
        this.productoDAO = new ProductoDAO();
        this.listaProductos = FXCollections.observableArrayList();
        initUI();
        loadProductos("");
    }

    private void initUI() {
        this.setPadding(new Insets(20));
        this.setSpacing(15);
        this.setAlignment(Pos.CENTER);

        Label title = new Label("Productos Disponibles");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        txtBuscar = new TextField();
        txtBuscar.setPromptText("Buscar producto por nombre...");
        txtBuscar.setOnKeyReleased(e -> loadProductos(txtBuscar.getText()));

        tvProductos = new TableView<>();
        setupTable();

        btnComprar = new Button("Comprar Producto Seleccionado");
        btnComprar.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; -fx-font-size: 14px;");
        btnComprar.setOnAction(e -> handleCompra());

        this.getChildren().addAll(title, txtBuscar, tvProductos, btnComprar);
    }

    private void setupTable() {
        TableColumn<Producto, String> colNombre = new TableColumn<>("Nombre");
        colNombre.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getNombre()));
        colNombre.setPrefWidth(200);

        TableColumn<Producto, String> colCategoria = new TableColumn<>("Categoría");
        colCategoria.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getCategoria()));
        colCategoria.setPrefWidth(150);

        TableColumn<Producto, Double> colPrecio = new TableColumn<>("Precio ($)");
        colPrecio.setCellValueFactory(cellData -> new javafx.beans.property.SimpleDoubleProperty(cellData.getValue().getPrecio()).asObject());
        colPrecio.setCellFactory(tc -> new TableCell<>() {
            @Override
            protected void updateItem(Double price, boolean empty) {
                super.updateItem(price, empty);
                setText(empty ? null : String.format("%.2f", price));
            }
        });

        // --- NUEVA COLUMNA DE STOCK ---
        TableColumn<Producto, Integer> colStock = new TableColumn<>("Disponibles (Stock)");
        colStock.setCellValueFactory(cellData -> new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getStock()).asObject());
        colStock.setPrefWidth(120);

        tvProductos.getColumns().addAll(colNombre, colCategoria, colPrecio, colStock);
        tvProductos.setItems(listaProductos);
    }

    private void loadProductos(String filtro) {
        listaProductos.clear();
        productoDAO.obtenerTodosLosProductos().stream()
                .filter(Producto::isActivo)
                .filter(p -> filtro.isEmpty() || p.getNombre().toLowerCase().contains(filtro.toLowerCase()))
                .forEach(listaProductos::add);
    }

    // --- LÓGICA DE COMPRA MEJORADA ---
    private void handleCompra() {
        Producto selectedProducto = tvProductos.getSelectionModel().getSelectedItem();
        if (selectedProducto == null) {
            showAlert(Alert.AlertType.WARNING, "Selección Requerida", "Por favor, selecciona un producto de la tabla para comprar.");
            return;
        }

        if (selectedProducto.getStock() <= 0) {
            showAlert(Alert.AlertType.ERROR, "Sin Stock", "Lo sentimos, el producto '" + selectedProducto.getNombre() + "' no tiene stock disponible.");
            return;
        }

        // 1. Mostrar diálogo para ingresar cantidad
        TextInputDialog dialog = new TextInputDialog("1");
        dialog.setTitle("Cantidad de Compra");
        dialog.setHeaderText("Producto: " + selectedProducto.getNombre());
        dialog.setContentText("¿Cuántas unidades deseas comprar?");
        Optional<String> result = dialog.showAndWait();

        if (result.isPresent()) {
            try {
                // 2. Validar la cantidad ingresada
                int cantidadComprar = Integer.parseInt(result.get());

                if (cantidadComprar <= 0) {
                    showAlert(Alert.AlertType.ERROR, "Cantidad Inválida", "La cantidad a comprar debe ser mayor que cero.");
                    return;
                }

                if (cantidadComprar > selectedProducto.getStock()) {
                    showAlert(Alert.AlertType.ERROR, "Stock Insuficiente", "No puedes comprar " + cantidadComprar + " unidades. Solo hay " + selectedProducto.getStock() + " disponibles.");
                    return;
                }

                // 3. Proceder con la compra si la validación es exitosa
                int nuevoStock = selectedProducto.getStock() - cantidadComprar;
                boolean exito = productoDAO.actualizarStockProducto(selectedProducto.getIdProducto(), nuevoStock);

                if (exito) {
                    showAlert(Alert.AlertType.INFORMATION, "Compra Exitosa", "¡Gracias por tu compra! Has adquirido " + cantidadComprar + " unidad(es) de " + selectedProducto.getNombre() + ".");
                    loadProductos(txtBuscar.getText()); // Recargar la tabla
                    tvProductos.getSelectionModel().clearSelection();
                } else {
                    showAlert(Alert.AlertType.ERROR, "Error en la Compra", "No se pudo actualizar la base de datos. Inténtalo de nuevo.");
                }

            } catch (NumberFormatException e) {
                showAlert(Alert.AlertType.ERROR, "Entrada Inválida", "Por favor, ingresa un número válido para la cantidad.");
            }
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
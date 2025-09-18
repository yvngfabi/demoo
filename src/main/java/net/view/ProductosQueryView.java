package net.view; // Cambia esto a tu paquete real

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
import java.util.stream.Collectors;

public class ProductosQueryView extends VBox {

    private TextField txtSearchName;
    private ComboBox<String> cmbCategoryFilter;
    private CheckBox chkActiveProducts;
    private ListView<String> lvSuppliers; // Para seleccionar múltiples proveedores
    private Slider sliderPriceRange; // Opcional, para filtrar por rango de precio

    private Button btnSearch;
    private Button btnClearFilters;

    private TableView<Producto> tvProductos;
    private ObservableList<Producto> listaProductos;
    private ProductoDAO productoDAO;

    private Label lblStatusMessage;

    public ProductosQueryView() {
        productoDAO = new ProductoDAO();
        listaProductos = FXCollections.observableArrayList();

        // --- NECESITAS CREAR LA TABLA PRODUCTOS EN TU BASE DE DATOS SQL SERVER ---
        // Este código asume que ya existe una tabla 'Productos' con columnas
        // IdProducto, Nombre, Categoria, Precio, Stock, PaisOrigen, Proveedor, Activo.
        // Si no la tienes, ejecuta el script SQL que te daré al final de esta respuesta.

        initUI();
        setupFilterOptions();
        setupEventHandlers();
        performSearch(); // Realiza una búsqueda inicial al cargar la vista
    }

    private void initUI() {
        Label title = new Label("Consulta de Productos Disponibles");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        // --- Sección de Filtros (GridPane) ---
        GridPane filterGrid = new GridPane();
        filterGrid.setHgap(10);
        filterGrid.setVgap(10);
        filterGrid.setPadding(new Insets(10));
        filterGrid.setStyle("-fx-border-color: lightgray; -fx-border-width: 1; -fx-border-radius: 5;");

        // Filtro por Nombre
        txtSearchName = new TextField();
        txtSearchName.setPromptText("Buscar por Nombre de Producto");

        // Filtro por Categoría (ComboBox)
        cmbCategoryFilter = new ComboBox<>();
        cmbCategoryFilter.setPromptText("Filtrar por Categoría");

        // CheckBox para mostrar solo productos activos
        chkActiveProducts = new CheckBox("Mostrar solo productos activos");
        chkActiveProducts.setSelected(true); // Por defecto, solo activos

        // ListView para seleccionar múltiples proveedores
        lvSuppliers = new ListView<>();
        lvSuppliers.setPrefHeight(80); // Altura fija para mostrar varios elementos
        lvSuppliers.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE); // Permite selección múltiple

        // Slider para filtrar por rango de precio (Opcional)
        sliderPriceRange = new Slider(0, 1000, 0); // Min, Max, Valor inicial
        sliderPriceRange.setShowTickLabels(true);
        sliderPriceRange.setShowTickMarks(true);
        sliderPriceRange.setMajorTickUnit(200);
        sliderPriceRange.setMinorTickCount(5);
        sliderPriceRange.setBlockIncrement(50);
        // Label para mostrar el valor del slider
        Label lblPriceRange = new Label("Precio Max: ");
        Label lblCurrentPrice = new Label(String.format("%.2f", sliderPriceRange.getValue()));
        sliderPriceRange.valueProperty().addListener((obs, oldVal, newVal) ->
                lblCurrentPrice.setText(String.format("%.2f", newVal.doubleValue()))
        );
        HBox hboxPriceSlider = new HBox(5, lblPriceRange, lblCurrentPrice, sliderPriceRange);
        hboxPriceSlider.setAlignment(javafx.geometry.Pos.CENTER_LEFT);


        // Botones de búsqueda y limpiar
        btnSearch = new Button("Buscar");
        btnClearFilters = new Button("Limpiar Filtros");
        HBox buttonBox = new HBox(10, btnSearch, btnClearFilters);

        // Añadir componentes al GridPane de filtros
        filterGrid.add(new Label("Nombre:"), 0, 0); filterGrid.add(txtSearchName, 1, 0, 2, 1);
        filterGrid.add(new Label("Categoría:"), 0, 1); filterGrid.add(cmbCategoryFilter, 1, 1);
        filterGrid.add(chkActiveProducts, 0, 2, 2, 1);
        filterGrid.add(new Label("Proveedores:"), 0, 3); filterGrid.add(lvSuppliers, 1, 3, 2, 1);
        filterGrid.add(new Label("Precio Máximo:"), 0, 4); filterGrid.add(hboxPriceSlider, 1, 4, 2, 1);

        lblStatusMessage = new Label("");

        // --- TableView para resultados ---
        tvProductos = new TableView<>();
        tvProductos.setPlaceholder(new Label("No se encontraron productos con los filtros aplicados."));

        TableColumn<Producto, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(cellData -> new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getIdProducto()).asObject());
        colId.setPrefWidth(50);

        TableColumn<Producto, String> colNombre = new TableColumn<>("Nombre");
        colNombre.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getNombre()));
        colNombre.setPrefWidth(150);

        TableColumn<Producto, String> colCategoria = new TableColumn<>("Categoría");
        colCategoria.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getCategoria()));
        colCategoria.setPrefWidth(100);

        TableColumn<Producto, Double> colPrecio = new TableColumn<>("Precio");
        colPrecio.setCellValueFactory(cellData -> new javafx.beans.property.SimpleDoubleProperty(cellData.getValue().getPrecio()).asObject());
        colPrecio.setPrefWidth(80);

        TableColumn<Producto, Integer> colStock = new TableColumn<>("Stock");
        colStock.setCellValueFactory(cellData -> new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getStock()).asObject());
        colStock.setPrefWidth(60);

        TableColumn<Producto, String> colPaisOrigen = new TableColumn<>("País Origen");
        colPaisOrigen.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getPaisOrigen()));
        colPaisOrigen.setPrefWidth(100);

        TableColumn<Producto, String> colProveedor = new TableColumn<>("Proveedor");
        colProveedor.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getProveedor()));
        colProveedor.setPrefWidth(120);

        TableColumn<Producto, Boolean> colActivo = new TableColumn<>("Activo");
        colActivo.setCellValueFactory(cellData -> new javafx.beans.property.SimpleBooleanProperty(cellData.getValue().isActivo()).asObject());
        colActivo.setPrefWidth(60);


        tvProductos.getColumns().addAll(colId, colNombre, colCategoria, colPrecio, colStock, colPaisOrigen, colProveedor, colActivo);
        tvProductos.setItems(listaProductos);

        filterGrid.add(buttonBox, 0, 5, 3, 1); // Posicionar los botones al final del grid

        this.setSpacing(10);
        this.setPadding(new Insets(20));
        this.getChildren().addAll(title, filterGrid, lblStatusMessage, tvProductos);
    }

    private void setupFilterOptions() {
        // Llenar ComboBox de Categorías
        List<String> categorias = productoDAO.obtenerTodasLasCategorias();
        cmbCategoryFilter.setItems(FXCollections.observableArrayList("Todas las Categorías", "---")
                .addAll(categorias) ? FXCollections.observableArrayList(categorias) : FXCollections.observableArrayList(categorias)); // Asegurar que "Todas las Categorías" y el separador se añaden
        cmbCategoryFilter.getItems().add(0, "Todas las Categorías");
        cmbCategoryFilter.getSelectionModel().selectFirst();

        // Llenar ListView de Proveedores
        List<String> proveedores = productoDAO.obtenerTodosLosProveedores();
        lvSuppliers.setItems(FXCollections.observableArrayList(proveedores));
    }

    private void setupEventHandlers() {
        btnSearch.setOnAction(event -> performSearch());
        btnClearFilters.setOnAction(event -> clearFilters());
    }

    private void performSearch() {
        lblStatusMessage.setText(""); // Limpiar mensaje anterior
        String searchText = txtSearchName.getText().trim();
        String selectedCategory = cmbCategoryFilter.getSelectionModel().getSelectedItem();
        boolean onlyActive = chkActiveProducts.isSelected();
        ObservableList<String> selectedSuppliers = lvSuppliers.getSelectionModel().getSelectedItems();
        double maxPrice = sliderPriceRange.getValue(); // Obtener valor del slider

        List<Producto> allProductos = productoDAO.obtenerTodosLosProductos();

        if (allProductos == null) {
            lblStatusMessage.setTextFill(Color.RED);
            lblStatusMessage.setText("Error: No se pudo cargar productos de la base de datos.");
            return;
        }

        // Aplicar filtros en memoria
        List<Producto> filteredProductos = allProductos.stream()
                // Filtro por Nombre
                .filter(p -> {
                    if (searchText.isEmpty()) return true;
                    return p.getNombre().toLowerCase().contains(searchText.toLowerCase());
                })
                // Filtro por Categoría
                .filter(p -> {
                    if (selectedCategory == null || selectedCategory.equals("Todas las Categorías")) return true;
                    return p.getCategoria().equalsIgnoreCase(selectedCategory);
                })
                // Filtro por Activo
                .filter(p -> !onlyActive || p.isActivo()) // Si solo activos está marcado, el producto debe estar activo
                // Filtro por Proveedores (selección múltiple)
                .filter(p -> {
                    if (selectedSuppliers.isEmpty()) return true; // Si no hay proveedores seleccionados, no filtrar por proveedor
                    return selectedSuppliers.contains(p.getProveedor());
                })
                // Filtro por Precio Máximo
                .filter(p -> p.getPrecio() <= maxPrice)
                .collect(Collectors.toList());

        listaProductos.setAll(filteredProductos);
        lblStatusMessage.setTextFill(Color.BLUE);
        lblStatusMessage.setText("Resultados encontrados: " + filteredProductos.size());
    }

    private void clearFilters() {
        txtSearchName.clear();
        cmbCategoryFilter.getSelectionModel().selectFirst();
        chkActiveProducts.setSelected(true);
        lvSuppliers.getSelectionModel().clearSelection(); // Deseleccionar todos
        sliderPriceRange.setValue(sliderPriceRange.getMax()); // Resetear slider al máximo
        performSearch(); // Volver a cargar con filtros limpios
    }
}
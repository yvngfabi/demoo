package net.view; // Cambia esto a tu paquete real

import net.dao.ClienteDAO;
import Pass.Cliente;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.time.LocalDate;
import java.time.Month;
import java.util.List;
import java.util.stream.Collectors; // Para facilitar el mapeo de meses

public class ClientesQueryView extends VBox {

    private TextField txtSearchNameEmail;
    private ComboBox<String> cmbMonthFilter;
    private RadioButton rbActive;
    private RadioButton rbInactive;
    private RadioButton rbAllStatus;
    private ToggleGroup tgStatus;
    private CheckBox chkGenderMasculino;
    private CheckBox chkGenderFemenino;

    private Button btnSearch;
    private Button btnClearFilters; // Botón para limpiar filtros

    private TableView<Cliente> tvClientes;
    private ObservableList<Cliente> listaClientes;
    private ClienteDAO clienteDAO;

    private Label lblStatusMessage;

    public ClientesQueryView() {
        clienteDAO = new ClienteDAO();
        listaClientes = FXCollections.observableArrayList();

        initUI();
        setupFilterOptions(); // Configura los ComboBox y RadioButtons
        setupEventHandlers();
        performSearch(); // Realiza una búsqueda inicial al cargar la vista
    }

    private void initUI() {
        Label title = new Label("Consulta de Clientes Registrados");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        // --- Sección de Filtros (GridPane) ---
        GridPane filterGrid = new GridPane();
        filterGrid.setHgap(10);
        filterGrid.setVgap(10);
        filterGrid.setPadding(new Insets(10));
        filterGrid.setStyle("-fx-border-color: lightgray; -fx-border-width: 1; -fx-border-radius: 5;");

        // Filtro por Nombre/Correo
        txtSearchNameEmail = new TextField();
        txtSearchNameEmail.setPromptText("Buscar por Nombre o Correo");

        // Filtro por Mes de Registro (ComboBox)
        cmbMonthFilter = new ComboBox<>();
        cmbMonthFilter.setPromptText("Filtrar por Mes");

        // Filtro por Estado Activo/Inactivo (RadioButtons)
        tgStatus = new ToggleGroup();
        rbAllStatus = new RadioButton("Todos");
        rbAllStatus.setToggleGroup(tgStatus);
        rbActive = new RadioButton("Activos");
        rbActive.setToggleGroup(tgStatus);
        rbInactive = new RadioButton("Inactivos");
        rbInactive.setToggleGroup(tgStatus);
        rbAllStatus.setSelected(true); // Seleccionado por defecto

        HBox hboxStatus = new HBox(10, new Label("Estado:"), rbAllStatus, rbActive, rbInactive);

        // Filtro por Género (CheckBoxes)
        chkGenderMasculino = new CheckBox("Masculino");
        chkGenderFemenino = new CheckBox("Femenino");
        HBox hboxGender = new HBox(10, new Label("Género:"), chkGenderMasculino, chkGenderFemenino);

        // Botones de búsqueda y limpiar
        btnSearch = new Button("Buscar");
        btnClearFilters = new Button("Limpiar Filtros");
        HBox buttonBox = new HBox(10, btnSearch, btnClearFilters);

        // Añadir componentes al GridPane de filtros
        filterGrid.add(new Label("Nombre/Correo:"), 0, 0); filterGrid.add(txtSearchNameEmail, 1, 0, 2, 1); // Abarca 2 columnas
        filterGrid.add(new Label("Mes de Registro:"), 0, 1); filterGrid.add(cmbMonthFilter, 1, 1);
        filterGrid.add(hboxStatus, 0, 2, 3, 1); // Estado abarca 3 columnas
        filterGrid.add(hboxGender, 0, 3, 3, 1); // Género abarca 3 columnas
        filterGrid.add(buttonBox, 0, 4, 3, 1); // Botones abarcan 3 columnas

        lblStatusMessage = new Label("");

        // --- TableView para resultados ---
        tvClientes = new TableView<>();
        tvClientes.setPlaceholder(new Label("No se encontraron clientes con los filtros aplicados."));

        TableColumn<Cliente, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(cellData -> new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getIdCliente()).asObject());
        colId.setPrefWidth(50);

        TableColumn<Cliente, String> colNombre = new TableColumn<>("Nombre");
        colNombre.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getNombre()));
        colNombre.setPrefWidth(150);

        TableColumn<Cliente, String> colDireccion = new TableColumn<>("Dirección");
        colDireccion.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getDireccion()));
        colDireccion.setPrefWidth(180);

        TableColumn<Cliente, String> colTelefono = new TableColumn<>("Teléfono");
        colTelefono.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getTelefono()));
        colTelefono.setPrefWidth(100);

        TableColumn<Cliente, String> colCorreo = new TableColumn<>("Correo");
        colCorreo.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getCorreo()));
        colCorreo.setPrefWidth(180);

        TableColumn<Cliente, LocalDate> colFechaReg = new TableColumn<>("Fecha Reg.");
        colFechaReg.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(cellData.getValue().getFechaRegistro()));
        colFechaReg.setPrefWidth(100);

        TableColumn<Cliente, Boolean> colActivo = new TableColumn<>("Activo");
        colActivo.setCellValueFactory(cellData -> new javafx.beans.property.SimpleBooleanProperty(cellData.getValue().isActivo()).asObject());
        colActivo.setPrefWidth(60);

        TableColumn<Cliente, String> colGenero = new TableColumn<>("Género");
        colGenero.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getGenero()));
        colGenero.setPrefWidth(80);

        tvClientes.getColumns().addAll(colId, colNombre, colDireccion, colTelefono, colCorreo, colFechaReg, colActivo, colGenero);
        tvClientes.setItems(listaClientes);

        this.setSpacing(10);
        this.setPadding(new Insets(20));
        this.getChildren().addAll(title, filterGrid, lblStatusMessage, tvClientes);
    }

    private void setupFilterOptions() {
        // Llenar ComboBox de meses
        ObservableList<String> months = FXCollections.observableArrayList("Todos los Meses");
        for (Month month : Month.values()) {
            months.add(month.toString()); // Añade los nombres de los meses (ENERO, FEBRERO, etc.)
        }
        cmbMonthFilter.setItems(months);
        cmbMonthFilter.getSelectionModel().selectFirst(); // Selecciona "Todos los Meses" por defecto
    }

    private void setupEventHandlers() {
        btnSearch.setOnAction(event -> performSearch());
        btnClearFilters.setOnAction(event -> clearFilters());
    }

    private void performSearch() {
        lblStatusMessage.setText(""); // Limpiar mensaje anterior
        String searchText = txtSearchNameEmail.getText().trim();
        String selectedMonth = cmbMonthFilter.getSelectionModel().getSelectedItem();
        boolean filterByActiveStatus = rbActive.isSelected();
        boolean filterByInactiveStatus = rbInactive.isSelected();
        boolean filterByAllStatus = rbAllStatus.isSelected();
        boolean filterByMale = chkGenderMasculino.isSelected();
        boolean filterByFemale = chkGenderFemenino.isSelected();

        List<Cliente> allClientes = clienteDAO.obtenerTodosLosClientes(); // Obtener todos los clientes

        if (allClientes == null) {
            lblStatusMessage.setTextFill(Color.RED);
            lblStatusMessage.setText("Error: No se pudo cargar clientes de la base de datos.");
            return;
        }

        // Aplicar filtros en memoria (se podría hacer en la DB con más métodos DAO)
        List<Cliente> filteredClientes = allClientes.stream()
                // Filtro por Nombre o Correo
                .filter(c -> {
                    if (searchText.isEmpty()) return true;
                    return c.getNombre().toLowerCase().contains(searchText.toLowerCase()) ||
                            (c.getCorreo() != null && c.getCorreo().toLowerCase().contains(searchText.toLowerCase()));
                })
                // Filtro por Mes de Registro
                .filter(c -> {
                    if (selectedMonth == null || selectedMonth.equals("Todos los Meses")) return true;
                    return c.getFechaRegistro().getMonth().toString().equalsIgnoreCase(selectedMonth);
                })
                // Filtro por Estado Activo/Inactivo
                .filter(c -> {
                    if (filterByAllStatus) return true;
                    if (filterByActiveStatus && c.isActivo()) return true;
                    if (filterByInactiveStatus && !c.isActivo()) return true;
                    return false; // No cumple con ningún filtro de estado
                })
                // Filtro por Género (si al menos uno está seleccionado)
                .filter(c -> {
                    if (!filterByMale && !filterByFemale) return true; // Si ninguno está marcado, no filtrar por género
                    boolean isMale = "Masculino".equalsIgnoreCase(c.getGenero());
                    boolean isFemale = "Femenino".equalsIgnoreCase(c.getGenero());

                    if (filterByMale && isMale) return true;
                    if (filterByFemale && isFemale) return true;
                    return false; // Cliente no coincide con los géneros seleccionados
                })
                .collect(Collectors.toList());

        listaClientes.setAll(filteredClientes); // Actualiza la lista observable de la tabla
        lblStatusMessage.setTextFill(Color.BLUE);
        lblStatusMessage.setText("Resultados encontrados: " + filteredClientes.size());
    }

    private void clearFilters() {
        txtSearchNameEmail.clear();
        cmbMonthFilter.getSelectionModel().selectFirst(); // "Todos los Meses"
        rbAllStatus.setSelected(true); // "Todos"
        chkGenderMasculino.setSelected(false);
        chkGenderFemenino.setSelected(false);
        performSearch(); // Volver a cargar todos los clientes
    }
}
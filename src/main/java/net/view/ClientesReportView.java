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
import java.util.List;
import java.util.stream.Collectors;

public class ClientesReportView extends VBox {

    private DatePicker dpStartDate;
    private DatePicker dpEndDate;
    private TextField txtSearchNameEmail;
    private Button btnGenerateReport;
    private Button btnClearFilters; // Para limpiar filtros del reporte

    private Label lblTotalRecords; // Para mostrar el total de registros
    private TableView<Cliente> tvClientesReport;
    private ObservableList<Cliente> listaClientes;
    private ClienteDAO clienteDAO;

    private Label lblStatusMessage;

    public ClientesReportView() {
        clienteDAO = new ClienteDAO();
        listaClientes = FXCollections.observableArrayList();

        initUI();
        setupEventHandlers();
        generateReport(); // Generar el informe inicial al cargar la vista
    }

    private void initUI() {
        Label title = new Label("Informe: Listado Filtrado de Clientes por Fecha de Registro");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        // --- Sección de Filtros (GridPane) ---
        GridPane filterGrid = new GridPane();
        filterGrid.setHgap(10);
        filterGrid.setVgap(10);
        filterGrid.setPadding(new Insets(10));
        filterGrid.setStyle("-fx-border-color: lightgray; -fx-border-width: 1; -fx-border-radius: 5;");

        // DatePickers para rango de fechas
        dpStartDate = new DatePicker();
        dpStartDate.setPromptText("Fecha Inicio");
        dpEndDate = new DatePicker(LocalDate.now()); // Fecha actual por defecto
        dpEndDate.setPromptText("Fecha Fin");

        // Filtro por Nombre/Correo
        txtSearchNameEmail = new TextField();
        txtSearchNameEmail.setPromptText("Buscar por Nombre o Correo");

        // Botones
        btnGenerateReport = new Button("Generar Informe");
        btnClearFilters = new Button("Limpiar Filtros");
        HBox buttonBox = new HBox(10, btnGenerateReport, btnClearFilters);

        // Añadir componentes al GridPane de filtros
        filterGrid.add(new Label("Fecha Inicio:"), 0, 0); filterGrid.add(dpStartDate, 1, 0);
        filterGrid.add(new Label("Fecha Fin:"), 0, 1); filterGrid.add(dpEndDate, 1, 1);        filterGrid.add(new Label("Nombre/Correo:"), 0, 2); filterGrid.add(txtSearchNameEmail, 1, 2);
        filterGrid.add(buttonBox, 0, 3, 2, 1); // Botones abarcan 2 columnas

        lblStatusMessage = new Label(""); // Mensajes de carga/error
        lblTotalRecords = new Label("Total de Registros: 0"); // Indicador de conteo
        lblTotalRecords.setStyle("-fx-font-weight: bold;");


        // --- TableView para resultados (solo lectura) ---
        tvClientesReport = new TableView<>();
        tvClientesReport.setPlaceholder(new Label("No se encontraron clientes para este informe."));
        tvClientesReport.setEditable(false); // IMPORTANTE: Solo lectura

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

        tvClientesReport.getColumns().addAll(colId, colNombre, colDireccion, colTelefono, colCorreo, colFechaReg, colActivo, colGenero);
        tvClientesReport.setItems(listaClientes);

        this.setSpacing(10);
        this.setPadding(new Insets(20));
        this.getChildren().addAll(title, filterGrid, lblStatusMessage, lblTotalRecords, tvClientesReport);
    }

    private void setupEventHandlers() {
        btnGenerateReport.setOnAction(event -> generateReport());
        btnClearFilters.setOnAction(event -> clearFilters());
    }

    private void generateReport() {
        lblStatusMessage.setText("");
        LocalDate startDate = dpStartDate.getValue();
        LocalDate endDate = dpEndDate.getValue();
        String searchText = txtSearchNameEmail.getText().trim();

        List<Cliente> allClientes = clienteDAO.obtenerTodosLosClientes();

        if (allClientes == null) {
            lblStatusMessage.setTextFill(Color.RED);
            lblStatusMessage.setText("Error: No se pudo cargar clientes de la base de datos.");
            lblTotalRecords.setText("Total de Registros: 0");
            listaClientes.clear();
            return;
        }

        // Aplicar filtros
        List<Cliente> filteredClientes = allClientes.stream()
                // Filtro por rango de fecha
                .filter(c -> {
                    if (startDate != null && c.getFechaRegistro().isBefore(startDate)) return false;
                    if (endDate != null && c.getFechaRegistro().isAfter(endDate)) return false;
                    return true;
                })
                // Filtro por Nombre o Correo
                .filter(c -> {
                    if (searchText.isEmpty()) return true;
                    return c.getNombre().toLowerCase().contains(searchText.toLowerCase()) ||
                            (c.getCorreo() != null && c.getCorreo().toLowerCase().contains(searchText.toLowerCase()));
                })
                .collect(Collectors.toList());

        listaClientes.setAll(filteredClientes);
        lblTotalRecords.setText("Total de Registros: " + filteredClientes.size());
        lblStatusMessage.setTextFill(Color.BLUE);
        lblStatusMessage.setText("Informe generado.");
    }

    private void clearFilters() {
        dpStartDate.setValue(null); // Limpiar fecha de inicio
        dpEndDate.setValue(LocalDate.now()); // Resetear fecha fin a hoy
        txtSearchNameEmail.clear();
        generateReport(); // Regenerar el informe con filtros limpios
    }
}
package net.view;

import net.dao.ClienteDAO;
import Pass.Cliente;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color; // Para mensajes de estado

import java.time.LocalDate;
import java.util.List;

public class ClientesMaintenanceView extends VBox {

    private TextField txtIdCliente;
    private TextField txtNombre;
    private TextField txtDireccion;
    private TextField txtTelefono;
    private TextField txtCorreo;
    private DatePicker dpFechaRegistro;
    private CheckBox chkActivo;
    private RadioButton rbMasculino;
    private RadioButton rbFemenino;
    private ToggleGroup tgGenero;

    private Button btnInsertar;
    private Button btnModificar;
    private Button btnEliminar;
    private Button btnLimpiar;

    private TableView<Cliente> tvClientes;
    private TableColumn<Cliente, Integer> colIdCliente;
    private TableColumn<Cliente, String> colNombre;
    private TableColumn<Cliente, String> colDireccion;
    private TableColumn<Cliente, String> colTelefono;
    private TableColumn<Cliente, String> colCorreo;
    private TableColumn<Cliente, LocalDate> colFechaRegistro;
    private TableColumn<Cliente, Boolean> colActivo;
    private TableColumn<Cliente, String> colGenero;

    private ObservableList<Cliente> listaClientes;
    private ClienteDAO clienteDAO;

    private Label lblStatusMessage; // Para mensajes de éxito/error

    public ClientesMaintenanceView() {
        clienteDAO = new ClienteDAO(); // Instancia del DAO
        listaClientes = FXCollections.observableArrayList(); // Lista observable para la TableView

        initUI(); // Inicializa la interfaz de usuario
        loadClientes(); // Carga los clientes al iniciar la vista
        setupEventHandlers(); // Configura los manejadores de eventos
    }

    private void initUI() {
        // Título de la sección
        Label title = new Label("Mantenimiento de Clientes");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        // Formulario de entrada de datos (GridPane para organización)
        GridPane formGrid = new GridPane();
        formGrid.setHgap(10); // Espacio horizontal entre columnas
        formGrid.setVgap(10); // Espacio vertical entre filas
        formGrid.setPadding(new Insets(10)); // Relleno alrededor del grid
        formGrid.setStyle("-fx-border-color: lightgray; -fx-border-width: 1; -fx-border-radius: 5;");

        // Componentes del formulario
        txtIdCliente = new TextField();
        txtIdCliente.setPromptText("ID Cliente");
        txtIdCliente.setEditable(false); // El ID se genera automáticamente
        txtIdCliente.setDisable(true);   // Deshabilitado para evitar edición manual

        txtNombre = new TextField();
        txtNombre.setPromptText("Nombre");

        txtDireccion = new TextField();
        txtDireccion.setPromptText("Dirección");

        txtTelefono = new TextField();
        txtTelefono.setPromptText("Teléfono");

        txtCorreo = new TextField();
        txtCorreo.setPromptText("Correo Electrónico");

        dpFechaRegistro = new DatePicker(LocalDate.now()); // Fecha actual por defecto
        dpFechaRegistro.setPromptText("Fecha de Registro");

        chkActivo = new CheckBox("Activo");
        chkActivo.setSelected(true); // Por defecto, nuevo cliente está activo

        tgGenero = new ToggleGroup();
        rbMasculino = new RadioButton("Masculino");
        rbMasculino.setToggleGroup(tgGenero);
        rbFemenino = new RadioButton("Femenino");
        rbFemenino.setToggleGroup(tgGenero);
        // Seleccionar uno por defecto
        rbMasculino.setSelected(true);
        HBox hboxGenero = new HBox(10, new Label("Género:"), rbMasculino, rbFemenino);

        // Añadir componentes al GridPane
        formGrid.add(new Label("ID Cliente:"), 0, 0); formGrid.add(txtIdCliente, 1, 0);
        formGrid.add(new Label("Nombre:"), 0, 1); formGrid.add(txtNombre, 1, 1);
        formGrid.add(new Label("Dirección:"), 0, 2); formGrid.add(txtDireccion, 1, 2);
        formGrid.add(new Label("Teléfono:"), 0, 3); formGrid.add(txtTelefono, 1, 3);
        formGrid.add(new Label("Correo:"), 0, 4); formGrid.add(txtCorreo, 1, 4);
        formGrid.add(new Label("Fecha Reg.:"), 0, 5); formGrid.add(dpFechaRegistro, 1, 5);
        formGrid.add(chkActivo, 1, 6); // Checkbox no necesita Label en la primera columna
        formGrid.add(hboxGenero, 0, 7, 2, 1); // Género abarca dos columnas

        // Botones de acción
        btnInsertar = new Button("Insertar");
        btnModificar = new Button("Modificar");
        btnEliminar = new Button("Eliminar");
        btnLimpiar = new Button("Limpiar");
        HBox buttonBox = new HBox(10, btnInsertar, btnModificar, btnEliminar, btnLimpiar);
        buttonBox.setPadding(new Insets(10, 0, 10, 0)); // Relleno para los botones

        lblStatusMessage = new Label(""); // Label para mostrar mensajes de estado

        // TableView para mostrar los clientes
        tvClientes = new TableView<>();
        tvClientes.setPlaceholder(new Label("No hay clientes para mostrar.")); // Mensaje cuando la tabla está vacía

        colIdCliente = new TableColumn<>("ID");
        colIdCliente.setCellValueFactory(cellData -> new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getIdCliente()).asObject());
        colIdCliente.setPrefWidth(50); // Ajustar ancho de columna

        colNombre = new TableColumn<>("Nombre");
        colNombre.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getNombre()));
        colNombre.setPrefWidth(150);

        colDireccion = new TableColumn<>("Dirección");
        colDireccion.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getDireccion()));
        colDireccion.setPrefWidth(200);

        colTelefono = new TableColumn<>("Teléfono");
        colTelefono.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getTelefono()));
        colTelefono.setPrefWidth(100);

        colCorreo = new TableColumn<>("Correo");
        colCorreo.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getCorreo()));
        colCorreo.setPrefWidth(180);

        colFechaRegistro = new TableColumn<>("Fecha Reg.");
        colFechaRegistro.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(cellData.getValue().getFechaRegistro()));
        colFechaRegistro.setPrefWidth(100);

        colActivo = new TableColumn<>("Activo");
        colActivo.setCellValueFactory(cellData -> new javafx.beans.property.SimpleBooleanProperty(cellData.getValue().isActivo()).asObject());
        colActivo.setPrefWidth(60);

        colGenero = new TableColumn<>("Género");
        colGenero.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getGenero()));
        colGenero.setPrefWidth(80);

        tvClientes.getColumns().addAll(colIdCliente, colNombre, colDireccion, colTelefono, colCorreo, colFechaRegistro, colActivo, colGenero);
        tvClientes.setItems(listaClientes); // Vincula la lista observable a la tabla

        // Configuración de la vista principal VBox
        this.setSpacing(10); // Espacio entre elementos del VBox
        this.setPadding(new Insets(20)); // Relleno general de la vista
        this.getChildren().addAll(title, formGrid, buttonBox, lblStatusMessage, tvClientes);
    }

    private void setupEventHandlers() {
        // Listener para la selección en la tabla (doble clic)
        tvClientes.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) { // Detectar doble clic
                Cliente selectedCliente = tvClientes.getSelectionModel().getSelectedItem();
                if (selectedCliente != null) {
                    fillFormWithCliente(selectedCliente);
                }
            }
        });

        // Eventos de los botones
        btnInsertar.setOnAction(event -> handleInsertar());
        btnModificar.setOnAction(event -> handleModificar());
        btnEliminar.setOnAction(event -> handleEliminar());
        btnLimpiar.setOnAction(event -> handleLimpiar());
    }

    private void loadClientes() {
        listaClientes.clear(); // Limpia la lista existente
        List<Cliente> clientes = clienteDAO.obtenerTodosLosClientes(); // Obtiene todos de la DB
        if (clientes != null) {
            listaClientes.addAll(clientes); // Añade a la lista observable
            lblStatusMessage.setTextFill(Color.GREEN);
            lblStatusMessage.setText("Clientes cargados: " + clientes.size());
        } else {
            lblStatusMessage.setTextFill(Color.RED);
            lblStatusMessage.setText("Error al cargar clientes desde la base de datos.");
        }
    }

    private void fillFormWithCliente(Cliente cliente) {
        txtIdCliente.setText(String.valueOf(cliente.getIdCliente()));
        txtNombre.setText(cliente.getNombre());
        txtDireccion.setText(cliente.getDireccion());
        txtTelefono.setText(cliente.getTelefono());
        txtCorreo.setText(cliente.getCorreo());
        dpFechaRegistro.setValue(cliente.getFechaRegistro());
        chkActivo.setSelected(cliente.isActivo());
        if ("Masculino".equalsIgnoreCase(cliente.getGenero())) {
            rbMasculino.setSelected(true);
        } else if ("Femenino".equalsIgnoreCase(cliente.getGenero())) {
            rbFemenino.setSelected(true);
        } else {
            tgGenero.selectToggle(null); // Deseleccionar si no coincide
        }
    }

    private void handleInsertar() {
        if (!validateFields()) {
            return;
        }

        Cliente nuevoCliente = new Cliente(
                txtNombre.getText(),
                txtDireccion.getText(),
                txtTelefono.getText(),
                txtCorreo.getText(),
                dpFechaRegistro.getValue(),
                chkActivo.isSelected(),
                ((RadioButton) tgGenero.getSelectedToggle()).getText() // Obtener texto del RadioButton seleccionado
        );

        if (clienteDAO.insertarCliente(nuevoCliente)) {
            lblStatusMessage.setTextFill(Color.GREEN);
            lblStatusMessage.setText("Cliente insertado exitosamente.");
            loadClientes(); // Recargar la tabla para ver el nuevo cliente
            handleLimpiar(); // Limpiar el formulario después de la inserción
        } else {
            lblStatusMessage.setTextFill(Color.RED);
            lblStatusMessage.setText("Error al insertar cliente.");
        }
    }

    private void handleModificar() {
        if (txtIdCliente.getText().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Selección Requerida", "Debe seleccionar un cliente de la tabla para modificar.");
            return;
        }
        if (!validateFields()) {
            return;
        }

        int id = Integer.parseInt(txtIdCliente.getText());
        Cliente clienteModificado = new Cliente(
                id,
                txtNombre.getText(),
                txtDireccion.getText(),
                txtTelefono.getText(),
                txtCorreo.getText(),
                dpFechaRegistro.getValue(),
                chkActivo.isSelected(),
                ((RadioButton) tgGenero.getSelectedToggle()).getText()
        );

        if (clienteDAO.actualizarCliente(clienteModificado)) {
            lblStatusMessage.setTextFill(Color.GREEN);
            lblStatusMessage.setText("Cliente modificado exitosamente.");
            loadClientes();
            handleLimpiar();
        } else {
            lblStatusMessage.setTextFill(Color.RED);
            lblStatusMessage.setText("Error al modificar cliente.");
        }
    }

    private void handleEliminar() {
        if (txtIdCliente.getText().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Selección Requerida", "Debe seleccionar un cliente de la tabla para eliminar.");
            return;
        }

        int id = Integer.parseInt(txtIdCliente.getText());

        // Confirmación con Alert
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmar Eliminación");
        alert.setHeaderText("Está a punto de eliminar el cliente ID: " + id);
        alert.setContentText("¿Está seguro de que desea eliminar este cliente?");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (clienteDAO.eliminarCliente(id)) {
                    lblStatusMessage.setTextFill(Color.GREEN);
                    lblStatusMessage.setText("Cliente eliminado exitosamente.");
                    loadClientes();
                    handleLimpiar();
                } else {
                    lblStatusMessage.setTextFill(Color.RED);
                    lblStatusMessage.setText("Error al eliminar cliente.");
                }
            }
        });
    }

    private void handleLimpiar() {
        txtIdCliente.clear();
        txtNombre.clear();
        txtDireccion.clear();
        txtTelefono.clear();
        txtCorreo.clear();
        dpFechaRegistro.setValue(LocalDate.now()); // Resetear a la fecha actual
        chkActivo.setSelected(true);
        rbMasculino.setSelected(true); // Seleccionar por defecto
        tvClientes.getSelectionModel().clearSelection(); // Deseleccionar de la tabla
        lblStatusMessage.setText(""); // Limpiar mensaje de estado
    }

    private boolean validateFields() {
        String nombre = txtNombre.getText();
        String telefono = txtTelefono.getText();
        String correo = txtCorreo.getText();
        LocalDate fechaRegistro = dpFechaRegistro.getValue();
        RadioButton selectedGenero = (RadioButton) tgGenero.getSelectedToggle();

        if (nombre.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Validación Fallida", "El campo Nombre no puede estar vacío.");
            return false;
        }
        if (telefono.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Validación Fallida", "El campo Teléfono no puede estar vacío.");
            return false;
        }
        if (correo.isEmpty() || !correo.matches("^[\\w!#$%&'*+/=?`{|}~^-]+(?:\\.[\\w!#$%&'*+/=?`{|}~^-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,6}$")) {
            showAlert(Alert.AlertType.ERROR, "Validación Fallida", "Ingrese un Correo Electrónico válido.");
            return false;
        }
        if (fechaRegistro == null) {
            showAlert(Alert.AlertType.ERROR, "Validación Fallida", "Debe seleccionar una Fecha de Registro.");
            return false;
        }
        if (selectedGenero == null) {
            showAlert(Alert.AlertType.ERROR, "Validación Fallida", "Debe seleccionar un Género.");
            return false;
        }
        return true;
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null); // No header text
        alert.setContentText(message);
        alert.showAndWait();
    }
}
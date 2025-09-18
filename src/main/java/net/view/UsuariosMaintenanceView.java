package net.view; // Cambia esto a tu paquete real

import net.dao.UsuarioDAO;
import Pass.Usuario;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color; // Para mensajes de estado

import java.util.List;

public class UsuariosMaintenanceView extends VBox {

    private TextField txtIdUsuario;
    private TextField txtNombreCompleto;
    private TextField txtNombreUsuario;
    private PasswordField pfContrasena; // Para la contraseña
    private ComboBox<String> cmbRol;    // Para el rol (Administrador, Supervisor, Operador)
    private CheckBox chkEstadoActivo;   // Para el estado activo/inactivo
    private RadioButton rbMasculino;
    private RadioButton rbFemenino;
    private ToggleGroup tgGenero;

    private Button btnInsertar;
    private Button btnModificar;
    private Button btnEliminar;
    private Button btnLimpiar;

    private TableView<Usuario> tvUsuarios;
    private TableColumn<Usuario, Integer> colIdUsuario;
    private TableColumn<Usuario, String> colNombreCompleto;
    private TableColumn<Usuario, String> colNombreUsuario;
    private TableColumn<Usuario, String> colRol;
    private TableColumn<Usuario, Boolean> colEstadoActivo;
    private TableColumn<Usuario, String> colGenero;
    // La columna de contraseña NO se muestra en la tabla por seguridad.

    private ObservableList<Usuario> listaUsuarios;
    private UsuarioDAO usuarioDAO;

    private Label lblStatusMessage; // Para mensajes de éxito/error

    public UsuariosMaintenanceView() {
        usuarioDAO = new UsuarioDAO(); // Instancia del DAO
        listaUsuarios = FXCollections.observableArrayList(); // Lista observable para la TableView

        initUI(); // Inicializa la interfaz de usuario
        loadUsuarios(); // Carga los usuarios al iniciar la vista
        setupEventHandlers(); // Configura los manejadores de eventos
    }

    private void initUI() {
        // Título de la sección
        Label title = new Label("Mantenimiento de Usuarios");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        // Formulario de entrada de datos (GridPane para organización)
        GridPane formGrid = new GridPane();
        formGrid.setHgap(10);
        formGrid.setVgap(10);
        formGrid.setPadding(new Insets(10));
        formGrid.setStyle("-fx-border-color: lightgray; -fx-border-width: 1; -fx-border-radius: 5;");

        // Componentes del formulario
        txtIdUsuario = new TextField();
        txtIdUsuario.setPromptText("ID Usuario");
        txtIdUsuario.setEditable(false);
        txtIdUsuario.setDisable(true);

        txtNombreCompleto = new TextField();
        txtNombreCompleto.setPromptText("Nombre Completo");

        txtNombreUsuario = new TextField();
        txtNombreUsuario.setPromptText("Nombre de Usuario");

        pfContrasena = new PasswordField();
        pfContrasena.setPromptText("Contraseña");

        cmbRol = new ComboBox<>(FXCollections.observableArrayList("Administrador", "Supervisor", "Operador")); // Roles definidos
        cmbRol.setPromptText("Seleccionar Rol");
        cmbRol.getSelectionModel().selectFirst(); // Seleccionar "Administrador" por defecto

        chkEstadoActivo = new CheckBox("Activo");
        chkEstadoActivo.setSelected(true); // Por defecto, nuevo usuario está activo

        tgGenero = new ToggleGroup();
        rbMasculino = new RadioButton("Masculino");
        rbMasculino.setToggleGroup(tgGenero);
        rbFemenino = new RadioButton("Femenino");
        rbFemenino.setToggleGroup(tgGenero);
        rbMasculino.setSelected(true); // Seleccionar por defecto
        HBox hboxGenero = new HBox(10, new Label("Género:"), rbMasculino, rbFemenino);

        // Añadir componentes al GridPane
        formGrid.add(new Label("ID Usuario:"), 0, 0); formGrid.add(txtIdUsuario, 1, 0);
        formGrid.add(new Label("Nombre Completo:"), 0, 1); formGrid.add(txtNombreCompleto, 1, 1);
        formGrid.add(new Label("Nombre de Usuario:"), 0, 2); formGrid.add(txtNombreUsuario, 1, 2);
        formGrid.add(new Label("Contraseña:"), 0, 3); formGrid.add(pfContrasena, 1, 3);
        formGrid.add(new Label("Rol:"), 0, 4); formGrid.add(cmbRol, 1, 4);
        formGrid.add(chkEstadoActivo, 1, 5);
        formGrid.add(hboxGenero, 0, 6, 2, 1); // Género abarca dos columnas [cite: 2]

        // Botones de acción
        btnInsertar = new Button("Insertar");
        btnModificar = new Button("Modificar");
        btnEliminar = new Button("Eliminar");
        btnLimpiar = new Button("Limpiar");
        HBox buttonBox = new HBox(10, btnInsertar, btnModificar, btnEliminar, btnLimpiar);
        buttonBox.setPadding(new Insets(10, 0, 10, 0));

        lblStatusMessage = new Label(""); // Label para mostrar mensajes de estado [cite: 2]

        // TableView para mostrar los usuarios
        tvUsuarios = new TableView<>();
        tvUsuarios.setPlaceholder(new Label("No hay usuarios para mostrar."));

        colIdUsuario = new TableColumn<>("ID");
        colIdUsuario.setCellValueFactory(cellData -> new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getIdUsuario()).asObject());
        colIdUsuario.setPrefWidth(50);

        colNombreCompleto = new TableColumn<>("Nombre Completo");
        colNombreCompleto.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getNombreCompleto()));
        colNombreCompleto.setPrefWidth(180);

        colNombreUsuario = new TableColumn<>("Usuario");
        colNombreUsuario.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getNombreUsuario()));
        colNombreUsuario.setPrefWidth(120);

        colRol = new TableColumn<>("Rol");
        colRol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getRol()));
        colRol.setPrefWidth(100);

        colEstadoActivo = new TableColumn<>("Activo");
        colEstadoActivo.setCellValueFactory(cellData -> new javafx.beans.property.SimpleBooleanProperty(cellData.getValue().isEstadoActivo()).asObject());
        colEstadoActivo.setPrefWidth(70);

        colGenero = new TableColumn<>("Género");
        colGenero.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getGenero()));
        colGenero.setPrefWidth(80);

        tvUsuarios.getColumns().addAll(colIdUsuario, colNombreCompleto, colNombreUsuario, colRol, colEstadoActivo, colGenero);
        tvUsuarios.setItems(listaUsuarios);

        this.setSpacing(10);
        this.setPadding(new Insets(20));
        this.getChildren().addAll(title, formGrid, buttonBox, lblStatusMessage, tvUsuarios);
    }

    private void setupEventHandlers() {
        tvUsuarios.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                Usuario selectedUsuario = tvUsuarios.getSelectionModel().getSelectedItem();
                if (selectedUsuario != null) {
                    fillFormWithUsuario(selectedUsuario);
                }
            }
        });

        btnInsertar.setOnAction(event -> handleInsertar());
        btnModificar.setOnAction(event -> handleModificar());
        btnEliminar.setOnAction(event -> handleEliminar());
        btnLimpiar.setOnAction(event -> handleLimpiar());
    }

    private void loadUsuarios() {
        listaUsuarios.clear();
        List<Usuario> usuarios = usuarioDAO.obtenerTodosLosUsuarios();
        if (usuarios != null) {
            listaUsuarios.addAll(usuarios);
            lblStatusMessage.setTextFill(Color.GREEN);
            lblStatusMessage.setText("Usuarios cargados: " + usuarios.size());
        } else {
            lblStatusMessage.setTextFill(Color.RED);
            lblStatusMessage.setText("Error al cargar usuarios desde la base de datos.");
        }
    }

    private void fillFormWithUsuario(Usuario usuario) {
        txtIdUsuario.setText(String.valueOf(usuario.getIdUsuario()));
        txtNombreCompleto.setText(usuario.getNombreCompleto());
        txtNombreUsuario.setText(usuario.getNombreUsuario());
        // NO cargamos la contraseña hasheada aquí por seguridad
        pfContrasena.clear(); // Limpiar el campo de contraseña
        cmbRol.getSelectionModel().select(usuario.getRol());
        chkEstadoActivo.setSelected(usuario.isEstadoActivo());
        if ("Masculino".equalsIgnoreCase(usuario.getGenero())) {
            rbMasculino.setSelected(true);
        } else if ("Femenino".equalsIgnoreCase(usuario.getGenero())) {
            rbFemenino.setSelected(true);
        } else {
            tgGenero.selectToggle(null);
        }
    }

    private void handleInsertar() {
        if (!validateFields()) {
            return;
        }

        // Antes de crear el objeto Usuario, obtenemos el rol seleccionado
        String selectedRol = cmbRol.getSelectionModel().getSelectedItem();
        if (selectedRol == null || selectedRol.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Validación Fallida", "Debe seleccionar un Rol para el usuario.");
            return;
        }

        Usuario nuevoUsuario = new Usuario(
                txtNombreCompleto.getText(),
                txtNombreUsuario.getText(),
                pfContrasena.getText(), // La contraseña se hashea en el DAO
                selectedRol,
                chkEstadoActivo.isSelected(),
                ((RadioButton) tgGenero.getSelectedToggle()).getText()
        );

        if (usuarioDAO.insertarUsuario(nuevoUsuario)) {
            lblStatusMessage.setTextFill(Color.GREEN);
            lblStatusMessage.setText("Usuario insertado exitosamente.");
            loadUsuarios();
            handleLimpiar();
        } else {
            lblStatusMessage.setTextFill(Color.RED);
            lblStatusMessage.setText("Error al insertar usuario. Posiblemente el nombre de usuario ya existe."); // Mensaje más específico
        }
    }

    private void handleModificar() {
        if (txtIdUsuario.getText().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Selección Requerida", "Debe seleccionar un usuario de la tabla para modificar.");
            return;
        }
        if (!validateFields()) {
            return;
        }

        int id = Integer.parseInt(txtIdUsuario.getText());
        String selectedRol = cmbRol.getSelectionModel().getSelectedItem();
        if (selectedRol == null || selectedRol.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Validación Fallida", "Debe seleccionar un Rol para el usuario.");
            return;
        }

        // Al modificar, si la contraseña se deja vacía, no se actualiza.
        // Si se ingresa una nueva, se hashea.
        // Esta lógica puede ser más compleja, pero por ahora asumimos que
        // si el campo de contraseña NO está vacío, se actualiza.
        String contrasenaAActualizar = pfContrasena.getText();
        if (contrasenaAActualizar.isEmpty()) {
            // Si la contraseña está vacía, obtenemos la contraseña hasheada actual del usuario
            // para no borrarla al actualizar. Esto requiere una consulta adicional.
            // Para simplificar aquí, vamos a requerir que la contraseña se reingrese al modificar,
            // o pasar el hash existente si no se modifica el campo.
            // POR AHORA: Si el campo está vacío, usamos un placeholder o forzamos reingreso.
            // El UsuarioDAO actual no maneja esto inteligentemente (si le pasas un hash vacío, lo guarda así).
            // Una mejora futura: tener un método actualizarContrasena() aparte o un campo nulo.
            // Por el momento, si se modifica, el campo de contraseña NO debe estar vacío.
            showAlert(Alert.AlertType.ERROR, "Validación Fallida", "La contraseña no puede estar vacía al modificar.");
            return;
        }

        Usuario usuarioModificado = new Usuario(
                id,
                txtNombreCompleto.getText(),
                txtNombreUsuario.getText(),
                pfContrasena.getText(), // Se hashea en el DAO
                selectedRol,
                chkEstadoActivo.isSelected(),
                ((RadioButton) tgGenero.getSelectedToggle()).getText()
        );

        if (usuarioDAO.actualizarUsuario(usuarioModificado)) {
            lblStatusMessage.setTextFill(Color.GREEN);
            lblStatusMessage.setText("Usuario modificado exitosamente.");
            loadUsuarios();
            handleLimpiar();
        } else {
            lblStatusMessage.setTextFill(Color.RED);
            lblStatusMessage.setText("Error al modificar usuario.");
        }
    }

    private void handleEliminar() {
        if (txtIdUsuario.getText().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Selección Requerida", "Debe seleccionar un usuario de la tabla para eliminar.");
            return;
        }

        int id = Integer.parseInt(txtIdUsuario.getText());

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmar Eliminación");
        alert.setHeaderText("Está a punto de eliminar el usuario ID: " + id);
        alert.setContentText("¿Está seguro de que desea eliminar este usuario?");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (usuarioDAO.eliminarUsuario(id)) {
                    lblStatusMessage.setTextFill(Color.GREEN);
                    lblStatusMessage.setText("Usuario eliminado exitosamente.");
                    loadUsuarios();
                    handleLimpiar();
                } else {
                    lblStatusMessage.setTextFill(Color.RED);
                    lblStatusMessage.setText("Error al eliminar usuario.");
                }
            }
        });
    }

    private void handleLimpiar() {
        txtIdUsuario.clear();
        txtNombreCompleto.clear();
        txtNombreUsuario.clear();
        pfContrasena.clear();
        cmbRol.getSelectionModel().selectFirst(); // Resetear a "Administrador"
        chkEstadoActivo.setSelected(true);
        rbMasculino.setSelected(true);
        tvUsuarios.getSelectionModel().clearSelection();
        lblStatusMessage.setText("");
    }

    private boolean validateFields() {
        String nombreCompleto = txtNombreCompleto.getText();
        String nombreUsuario = txtNombreUsuario.getText();
        String contrasena = pfContrasena.getText();
        String rol = cmbRol.getSelectionModel().getSelectedItem();
        RadioButton selectedGenero = (RadioButton) tgGenero.getSelectedToggle();


        if (nombreCompleto.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Validación Fallida", "El campo Nombre Completo no puede estar vacío.");
            return false;
        }
        if (nombreUsuario.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Validación Fallida", "El campo Nombre de Usuario no puede estar vacío.");
            return false;
        }
        // Solo requerir contraseña si estamos insertando (ID vacío) o si se está modificando y el campo no está vacío
        // La lógica actual de modificar requiere que se reingrese la contraseña
        if (txtIdUsuario.getText().isEmpty() && contrasena.isEmpty()) { // Si es insertar y contraseña está vacía
            showAlert(Alert.AlertType.ERROR, "Validación Fallida", "La contraseña no puede estar vacía para un nuevo usuario.");
            return false;
        }
        if (txtIdUsuario.getText().isEmpty() && usuarioDAO.existeNombreUsuario(nombreUsuario)) {
            showAlert(Alert.AlertType.ERROR, "Validación Fallida", "El nombre de usuario ya existe. Por favor, elija otro.");
            return false;
        }
        if (rol == null || rol.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Validación Fallida", "Debe seleccionar un Rol.");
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
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

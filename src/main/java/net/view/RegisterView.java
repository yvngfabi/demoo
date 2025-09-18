package net.view; // Cambia esto a tu paquete real

import Demo.Main;         // Para volver a la pantalla de login
import net.dao.UsuarioDAO; // Para insertar el nuevo usuario
import Pass.Usuario;  // Para el objeto Usuario

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

public class RegisterView extends VBox {

    private TextField txtNombreCompleto;
    private TextField txtNombreUsuario;
    private PasswordField pfContrasena;
    private PasswordField pfConfirmarContrasena; // Para confirmar la contraseña
    private RadioButton rbMasculino;
    private RadioButton rbFemenino;
    private ToggleGroup tgGenero;

    private Button btnRegisterAccount;
    private Button btnBackToLogin; // Para volver a la pantalla de login

    private Label lblStatusMessage;
    private UsuarioDAO usuarioDAO;

    public RegisterView() {
        this.usuarioDAO = new UsuarioDAO();
        initUI();
        setupEventHandlers();
    }

    private void initUI() {
        this.setAlignment(Pos.CENTER);
        this.setSpacing(20);
        this.setPadding(new Insets(50));
        this.setStyle("-fx-background-color: #f0f2f5;");

        Label title = new Label("Crear Nueva Cuenta");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #333;");

        GridPane formGrid = new GridPane();
        formGrid.setHgap(10);
        formGrid.setVgap(10);
        formGrid.setPadding(new Insets(25));
        formGrid.setStyle("-fx-background-color: white; -fx-border-color: #ddd; -fx-border-width: 1; -fx-border-radius: 8; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 0);");

        txtNombreCompleto = new TextField();
        txtNombreCompleto.setPromptText("Nombre Completo");

        txtNombreUsuario = new TextField();
        txtNombreUsuario.setPromptText("Nombre de Usuario (único)");

        pfContrasena = new PasswordField();
        pfContrasena.setPromptText("Contraseña");

        pfConfirmarContrasena = new PasswordField();
        pfConfirmarContrasena.setPromptText("Confirmar Contraseña");

        tgGenero = new ToggleGroup();
        rbMasculino = new RadioButton("Masculino");
        rbMasculino.setToggleGroup(tgGenero);
        rbFemenino = new RadioButton("Femenino");
        rbFemenino.setToggleGroup(tgGenero);
        rbMasculino.setSelected(true); // Por defecto
        HBox hboxGenero = new HBox(10, new Label("Género:"), rbMasculino, rbFemenino);

        formGrid.add(new Label("Nombre Completo:"), 0, 0); formGrid.add(txtNombreCompleto, 1, 0);
        formGrid.add(new Label("Usuario:"), 0, 1); formGrid.add(txtNombreUsuario, 1, 1);
        formGrid.add(new Label("Contraseña:"), 0, 2); formGrid.add(pfContrasena, 1, 2);
        formGrid.add(new Label("Confirmar Cont.:"), 0, 3); formGrid.add(pfConfirmarContrasena, 1, 3);
        formGrid.add(hboxGenero, 0, 4, 2, 1);

        btnRegisterAccount = new Button("Crear Cuenta");
        btnRegisterAccount.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 8 20; -fx-border-radius: 5;");
        btnRegisterAccount.setOnMouseEntered(e -> btnRegisterAccount.setStyle("-fx-background-color: #218838; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 8 20; -fx-border-radius: 5;"));
        btnRegisterAccount.setOnMouseExited(e -> btnRegisterAccount.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 8 20; -fx-border-radius: 5;"));

        btnBackToLogin = new Button("Volver al Login");
        btnBackToLogin.setStyle("-fx-background-color: #6c757d; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 8 20; -fx-border-radius: 5;");
        btnBackToLogin.setOnMouseEntered(e -> btnBackToLogin.setStyle("-fx-background-color: #5a6268; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 8 20; -fx-border-radius: 5;"));
        btnBackToLogin.setOnMouseExited(e -> btnBackToLogin.setStyle("-fx-background-color: #6c757d; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 8 20; -fx-border-radius: 5;"));


        HBox buttonBox = new HBox(10, btnRegisterAccount, btnBackToLogin);
        buttonBox.setAlignment(Pos.CENTER);
        formGrid.add(buttonBox, 0, 5, 2, 1); // Abarca dos columnas

        lblStatusMessage = new Label("");
        lblStatusMessage.setStyle("-fx-font-weight: bold;");

        this.getChildren().addAll(title, formGrid, lblStatusMessage);
    }

    private void setupEventHandlers() {
        btnRegisterAccount.setOnAction(event -> handleRegister());
        btnBackToLogin.setOnAction(event -> Main.showLoginView()); // Volver a la pantalla de login
    }

    private void handleRegister() {
        String nombreCompleto = txtNombreCompleto.getText().trim();
        String nombreUsuario = txtNombreUsuario.getText().trim();
        String contrasena = pfContrasena.getText().trim();
        String confirmarContrasena = pfConfirmarContrasena.getText().trim();
        RadioButton selectedGenero = (RadioButton) tgGenero.getSelectedToggle();

        if (nombreCompleto.isEmpty() || nombreUsuario.isEmpty() || contrasena.isEmpty() || confirmarContrasena.isEmpty() || selectedGenero == null) {
            lblStatusMessage.setTextFill(Color.RED);
            lblStatusMessage.setText("Todos los campos son obligatorios.");
            return;
        }

        if (!contrasena.equals(confirmarContrasena)) {
            lblStatusMessage.setTextFill(Color.RED);
            lblStatusMessage.setText("Las contraseñas no coinciden.");
            return;
        }
        if (contrasena.length() < 6) { // Validación de contraseña mínima
            lblStatusMessage.setTextFill(Color.RED);
            lblStatusMessage.setText("La contraseña debe tener al menos 6 caracteres.");
            return;
        }


        // Intentar registrar con rol "Operador" por defecto y activo
        // El documento pide "Lista abierta (Rol: Administrador, Supervisor, Operador)"
        // Para registro, lo más común es un rol predefinido para nuevos usuarios,
        // y luego un administrador puede cambiarlo si es necesario.
        Usuario nuevoUsuario = new Usuario(
                nombreCompleto,
                nombreUsuario,
                contrasena, // Se hashea en el DAO
                "Cliente", // Rol por defecto para registros
                true,       // Estado activo por defecto
                selectedGenero.getText()
        );

        if (usuarioDAO.insertarUsuario(nuevoUsuario)) {
            lblStatusMessage.setTextFill(Color.GREEN);
            lblStatusMessage.setText("¡Cuenta creada exitosamente! Regresando al login...");
            // Retraso breve para que el usuario vea el mensaje y luego volver al login
            javafx.animation.PauseTransition pause = new javafx.animation.PauseTransition(javafx.util.Duration.seconds(2));
            pause.setOnFinished(e -> Main.showLoginView()); // Vuelve a la pantalla de login
            pause.play();
        } else {
            lblStatusMessage.setTextFill(Color.RED);
            lblStatusMessage.setText("Error al crear cuenta. El nombre de usuario podría ya existir.");
        }
    }
}

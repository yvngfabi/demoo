package net.view;

import Demo.Main;
import net.dao.UsuarioDAO;
import Pass.Usuario;

import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.util.Duration;

public class LoginView extends VBox {

    private TextField txtUsuario;
    private PasswordField pfContrasena;
    private Button btnLogin;
    private Button btnRegister; // ¡NUEVO BOTÓN DE REGISTRO!
    private Label lblStatusMessage;
    private UsuarioDAO usuarioDAO;

    public LoginView() {
        this.usuarioDAO = new UsuarioDAO();
        initUI();
        setupEventHandlers();
    }

    private void initUI() {
        this.setAlignment(Pos.CENTER);
        this.setSpacing(20);
        this.setPadding(new Insets(50));
        this.setStyle("-fx-background-color: #f0f2f5;");

        Label title = new Label("Inicio de Sesión");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #333;");

        GridPane formGrid = new GridPane();
        formGrid.setHgap(10);
        formGrid.setVgap(10);
        formGrid.setPadding(new Insets(25));
        formGrid.setStyle("-fx-background-color: white; -fx-border-color: #ddd; -fx-border-width: 1; -fx-border-radius: 8; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 0);");

        Label lblUsuario = new Label("Usuario:");
        txtUsuario = new TextField();
        txtUsuario.setPromptText("Ingrese su usuario");
        txtUsuario.setPrefWidth(200);

        Label lblContrasena = new Label("Contraseña:");
        pfContrasena = new PasswordField();
        pfContrasena.setPromptText("Ingrese su contraseña");
        pfContrasena.setPrefWidth(200);

        formGrid.add(lblUsuario, 0, 0);
        formGrid.add(txtUsuario, 1, 0);
        formGrid.add(lblContrasena, 0, 1);
        formGrid.add(pfContrasena, 1, 1);

        // Botón de Login
        btnLogin = new Button("Iniciar Sesión");
        btnLogin.setStyle("-fx-background-color: #347caf; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 8 20; -fx-border-radius: 5;");
        btnLogin.setOnMouseEntered(e -> btnLogin.setStyle("-fx-background-color: #347caf; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 8 20; -fx-border-radius: 5;"));
        btnLogin.setOnMouseExited(e -> btnLogin.setStyle("-fx-background-color: #347caf; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 8 20; -fx-border-radius: 5;"));

        // ¡NUEVO! Botón de Registro
        btnRegister = new Button("Registrarse");
        btnRegister.setStyle("-fx-background-color: #6c757d; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 8 20; -fx-border-radius: 5;");
        btnRegister.setOnMouseEntered(e -> btnRegister.setStyle("-fx-background-color: #5a6268; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 8 20; -fx-border-radius: 5;"));
        btnRegister.setOnMouseExited(e -> btnRegister.setStyle("-fx-background-color: #6c757d; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 8 20; -fx-border-radius: 5;"));


        HBox buttonBox = new HBox(10, btnLogin, btnRegister); // Alinear ambos botones
        buttonBox.setAlignment(Pos.CENTER); // Centrar los botones
        formGrid.add(buttonBox, 0, 2, 2, 1); // Colocar en la tercera fila, abarcando 2 columnas

        lblStatusMessage = new Label("");
        lblStatusMessage.setStyle("-fx-font-weight: bold;");

        this.getChildren().addAll(title, formGrid, lblStatusMessage);
    }

    private void setupEventHandlers() {
        btnLogin.setOnAction(event -> handleLogin());
        txtUsuario.setOnAction(event -> handleLogin());
        pfContrasena.setOnAction(event -> handleLogin());
        btnRegister.setOnAction(event -> Main.showRegisterView()); // ¡NUEVO! Cargar la vista de registro
    }

    // ... dentro de la clase LoginView ...
    private void handleLogin() {
        String username = txtUsuario.getText().trim();
        String password = pfContrasena.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            lblStatusMessage.setTextFill(Color.RED);
            lblStatusMessage.setText("Usuario y contraseña no pueden estar vacíos.");
            return;
        }

        Usuario authenticatedUser = usuarioDAO.autenticarUsuario(username, password);

        if (authenticatedUser != null) {
            if (!authenticatedUser.isEstadoActivo()) {
                lblStatusMessage.setTextFill(Color.RED);
                lblStatusMessage.setText("Este usuario está inactivo. Contacte al administrador.");
                return;
            }

            lblStatusMessage.setTextFill(Color.GREEN);
            lblStatusMessage.setText("¡Bienvenido, " + authenticatedUser.getNombreCompleto() + "!");

            PauseTransition pause = new PauseTransition(Duration.seconds(1.5));
            pause.setOnFinished(e -> {
                try {
                    // Le pasamos el usuario a la lógica principal
                    Main.showViewForUser(authenticatedUser);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            });
            pause.play();

        } else {
            lblStatusMessage.setTextFill(Color.RED);
            lblStatusMessage.setText("Usuario o contraseña incorrectos.");
        }
    }
}
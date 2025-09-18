package Demo;
//SI
import Pass.Cliente;
import Pass.Producto;
import Pass.Usuario;
import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import javafx.util.Duration;
import net.dao.ClienteDAO;
import net.dao.ProductoDAO;
import net.dao.UsuarioDAO;
import net.util.CSVExporter;
import net.view.*;

import java.io.IOException;
import java.util.List;

public class Main extends Application {

    private static Stage primaryStage;
    private static BorderPane mainLayout;
    private static Usuario currentUser;

    @Override
    public void start(Stage stage) throws IOException {
        primaryStage = stage;
        showWelcomeView();
    }

    public static void showWelcomeView() {
        WelcomeView welcomeView = new WelcomeView();
        Scene scene = new Scene(welcomeView, 600, 400);
        primaryStage.setScene(scene);
        primaryStage.setTitle("NexusWare");
        primaryStage.show();
        PauseTransition delay = new PauseTransition(Duration.seconds(3));
        delay.setOnFinished(event -> showLoginView());
        delay.play();
    }

    public static void showLoginView() {
        LoginView loginView = new LoginView();
        Scene scene = new Scene(loginView, 450, 350);
        primaryStage.setScene(scene);
        primaryStage.setTitle("NexusWare - Inicio de Sesión");
    }

    public static void showViewForUser(Usuario user) {
        currentUser = user;
        String userRole = user.getRol();
        if ("Cliente".equals(userRole)) {
            showClientView();
        } else {
            showAdminView();
        }
    }

    private static void showAdminView() {
        mainLayout = new BorderPane();
        MenuBar menuBar = new MenuBar();

        // --- MENÚS EXISTENTES ---
        Menu maControlMenu = new Menu("Ma-Control");
        MenuItem logoutItem = new MenuItem("Cerrar Sesión");
        logoutItem.setOnAction(e -> showLoginView());
        MenuItem exitItem = new MenuItem("Salir");
        exitItem.setOnAction(e -> primaryStage.close());
        maControlMenu.getItems().addAll(logoutItem, exitItem);

        Menu mantenimientoMenu = new Menu("Mantenimiento");
        mantenimientoMenu.getItems().addAll(
                createMenuItem("Clientes (CIAE)", () -> setCenter(new ClientesMaintenanceView())),
                createMenuItem("Productos (CIAE)", () -> setCenter(new ProductosMaintenanceView())),
                createMenuItem("Usuarios (CIAE)", () -> setCenter(new UsuariosMaintenanceView()))
        );

        Menu consultasMenu = new Menu("Consultas");
        consultasMenu.getItems().addAll(
                createMenuItem("Clientes Registrados", () -> setCenter(new ClientesQueryView())),
                createMenuItem("Productos Disponibles", () -> setCenter(new ProductosQueryView())),
                createMenuItem("General de Tablas (TabPane)", () -> setCenter(new GeneralTableQueryView()))
        );

        Menu informesMenu = new Menu("Informes");
        informesMenu.getItems().addAll(
                createMenuItem("Clientes por Fecha", () -> setCenter(new ClientesReportView())),
                createMenuItem("Distribución de Productos", () -> setCenter(new ProductosReportView()))
        );

        // --- NUEVO MENÚ DE EXPORTACIÓN ---
        Menu exportarMenu = new Menu("Exportar a CSV");
        exportarMenu.getItems().addAll(
                createMenuItem("Generar informe de productos", Main::exportarProductosCSV),
                createMenuItem("Generar informe de clientes", Main::exportarClientesCSV),
                createMenuItem("Generar informe de usuarios", Main::exportarUsuariosCSV)
        );

        menuBar.getMenus().addAll(maControlMenu, mantenimientoMenu, consultasMenu, informesMenu, exportarMenu);
        mainLayout.setTop(menuBar);

        Label welcomeLabel = new Label("Bienvenido, " + currentUser.getNombreCompleto() + " (" + currentUser.getRol() + ")");
        welcomeLabel.setStyle("-fx-font-size: 16px; -fx-padding: 10;");
        mainLayout.setCenter(welcomeLabel);

        Scene scene = new Scene(mainLayout, 1024, 768);
        primaryStage.setScene(scene);
        primaryStage.setTitle("NexusWare - Panel de Administración");
    }

    private static void showClientView() {
        mainLayout = new BorderPane();
        MenuBar menuBar = new MenuBar();
        Menu archivoMenu = new Menu("Archivo");
        MenuItem logoutItem = new MenuItem("Cerrar Sesión");
        logoutItem.setOnAction(e -> showLoginView());
        MenuItem exitItem = new MenuItem("Salir");
        exitItem.setOnAction(e -> primaryStage.close());
        archivoMenu.getItems().addAll(logoutItem, exitItem);
        menuBar.getMenus().add(archivoMenu);
        mainLayout.setTop(menuBar);
        mainLayout.setCenter(new CompraProductosView());
        Scene scene = new Scene(mainLayout, 800, 600);
        primaryStage.setScene(scene);
        primaryStage.setTitle("NexusWare - Tienda");
    }

    // --- MÉTODOS DE EXPORTACIÓN ---
    private static void exportarProductosCSV() {
        List<Producto> productos = new ProductoDAO().obtenerTodosLosProductos();
        String filePath = CSVExporter.exportarProductos(productos);
        showExportAlert(filePath);
    }

    private static void exportarClientesCSV() {
        List<Cliente> clientes = new ClienteDAO().obtenerTodosLosClientes();
        String filePath = CSVExporter.exportarClientes(clientes);
        showExportAlert(filePath);
    }

    private static void exportarUsuariosCSV() {
        List<Usuario> usuarios = new UsuarioDAO().obtenerTodosLosUsuarios();
        String filePath = CSVExporter.exportarUsuarios(usuarios);
        showExportAlert(filePath);
    }

    // --- MÉTODOS UTILITARIOS ---
    private static MenuItem createMenuItem(String title, Runnable action) {
        MenuItem item = new MenuItem(title);
        item.setOnAction(e -> action.run());
        return item;
    }

    private static void showExportAlert(String filePath) {
        Alert alert;
        if (filePath != null) {
            alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Exportación Exitosa");
            alert.setHeaderText("Informe CSV generado correctamente.");
            alert.setContentText("El archivo se guardó en:\n" + filePath);
        } else {
            alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error de Exportación");
            alert.setHeaderText("No se pudo generar el informe CSV.");
            alert.setContentText("Revisa la consola para más detalles del error.");
        }
        alert.showAndWait();
    }

    public static void showRegisterView() {
        RegisterView registerView = new RegisterView();
        Scene scene = new Scene(registerView, 500, 450);
        primaryStage.setScene(scene);
        primaryStage.setTitle("NexusWare - Registrar Usuario");
        primaryStage.show();
    }

    public static void setCenter(javafx.scene.Node node) {
        if (mainLayout != null) {
            mainLayout.setCenter(node);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
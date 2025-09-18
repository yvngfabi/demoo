package net.view;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class WelcomeView extends VBox {

    public WelcomeView() {
        initUI();
    }

    private void initUI() {
        this.setAlignment(Pos.CENTER);
        this.setSpacing(30);
        this.setStyle("-fx-background-color: #2c3e50;"); // Un fondo oscuro para resaltar

        // --- APARTADO PARA EL LOGO (1:1) ---
        // Reemplaza esto con tu propio logo. Debe ser una imagen cuadrada (ej: 200x200 px).
        // Coloca tu imagen (ej: "logo.png") en la carpeta 'src/main/resources/'.
        ImageView logoView = new ImageView();
        try {
            // Intenta cargar tu logo. Si no existe, mostrará un cuadro gris.
            Image logo = new Image(getClass().getResourceAsStream("/logo.png"));
            logoView.setImage(logo);
        } catch (Exception e) {
            // Si no encuentra 'logo.png', crea un placeholder 1:1
            System.out.println("No se encontró 'logo.png'. Usando placeholder.");
            Rectangle placeholder = new Rectangle(150, 150);
            placeholder.setFill(Color.web("#555"));
            placeholder.setArcWidth(20);
            placeholder.setArcHeight(20);
            // Simplemente usaremos el placeholder directamente si la imagen falla
            this.getChildren().add(placeholder);
        }

        // Si la imagen cargó, la añadimos.
        if (logoView.getImage() != null) {
            logoView.setFitWidth(150);
            logoView.setFitHeight(150);
            this.getChildren().add(logoView);
        }


        // --- TÍTULO DE BIENVENIDA ---
        Label welcomeLabel = new Label("Bienvenido a NexusWare");
        welcomeLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        welcomeLabel.setTextFill(Color.WHITE);

        // --- INDICADOR DE CARGA ---
        ProgressIndicator progressIndicator = new ProgressIndicator();
        progressIndicator.setStyle("-fx-progress-color: #3498db;");

        // Añadir los componentes a la vista
        this.getChildren().addAll(welcomeLabel, progressIndicator);
    }
}
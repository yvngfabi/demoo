package net.view; // Cambia esto a tu paquete real

import net.dao.ProductoDAO;
import Pass.Producto;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.control.Separator;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ProductosReportView extends VBox {

    private ProductoDAO productoDAO;
    private ComboBox<String> cmbGroupingCriteria;
    private Label lblReportTitle;
    private Label lblTotalProducts;
    private Label lblStatusMessage;

    private VBox chartContainer; // Contenedor para el gráfico (permitirá cambiar entre Pie y Bar si se desea)

    public ProductosReportView() {
        productoDAO = new ProductoDAO();
        initUI();
        setupEventHandlers();
        updateReport(); // Generar el informe inicial al cargar la vista
    }

    private void initUI() {
        Label title = new Label("Informe: Distribución Gráfica de Productos");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        // Controles de filtro y título/total
        HBox topControls = new HBox(15);
        topControls.setPadding(new Insets(10, 0, 10, 0));
        topControls.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        Label lblGroup = new Label("Agrupar por:");
        cmbGroupingCriteria = new ComboBox<>();
        cmbGroupingCriteria.setItems(FXCollections.observableArrayList("Categoría", "Proveedor", "País de Origen"));
        cmbGroupingCriteria.getSelectionModel().selectFirst(); // Por defecto: Categoría

        lblTotalProducts = new Label("Total de Productos: 0");
        lblTotalProducts.setStyle("-fx-font-weight: bold;");

        topControls.getChildren().addAll(lblGroup, cmbGroupingCriteria, new Separator(), lblTotalProducts); // Separador para mejor visualización

        lblReportTitle = new Label("Distribución de Productos por Categoría"); // Título dinámico
        lblReportTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #333;");

        lblStatusMessage = new Label("");
        lblStatusMessage.setTextFill(Color.RED);

        chartContainer = new VBox(); // VBox para contener el gráfico
        VBox.setVgrow(chartContainer, Priority.ALWAYS); // Hacer que el contenedor del gráfico crezca

        this.setSpacing(10);
        this.setPadding(new Insets(20));
        this.getChildren().addAll(title, topControls, lblReportTitle, lblStatusMessage, chartContainer);
    }

    private void setupEventHandlers() {
        // Actualizar el gráfico cada vez que cambia la selección del ComboBox
        cmbGroupingCriteria.setOnAction(event -> updateReport());
    }

    private void updateReport() {
        lblStatusMessage.setText(""); // Limpiar mensajes de estado
        List<Producto> allProductos = productoDAO.obtenerTodosLosProductos();

        if (allProductos == null || allProductos.isEmpty()) {
            lblStatusMessage.setText("No hay productos disponibles para generar el informe.");
            lblTotalProducts.setText("Total de Productos: 0");
            chartContainer.getChildren().clear(); // Limpiar el contenedor del gráfico
            return;
        }

        lblTotalProducts.setText("Total de Productos: " + allProductos.size());

        String selectedCriteria = cmbGroupingCriteria.getSelectionModel().getSelectedItem();
        Map<String, Long> data = null;
        String chartTitle = "";

        switch (selectedCriteria) {
            case "Categoría":
                data = allProductos.stream()
                        .collect(Collectors.groupingBy(Producto::getCategoria, Collectors.counting()));
                chartTitle = "Distribución de Productos por Categoría";
                break;
            case "Proveedor":
                data = allProductos.stream()
                        .collect(Collectors.groupingBy(Producto::getProveedor, Collectors.counting()));
                chartTitle = "Distribución de Productos por Proveedor";
                break;
            case "País de Origen":
                data = allProductos.stream()
                        .collect(Collectors.groupingBy(Producto::getPaisOrigen, Collectors.counting()));
                chartTitle = "Distribución de Productos por País de Origen";
                break;
            default:
                lblStatusMessage.setText("Criterio de agrupación no reconocido.");
                return;
        }

        lblReportTitle.setText(chartTitle); // Actualizar el título del reporte

        // Crear los datos para el gráfico
        ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();
        ObservableList<XYChart.Series<String, Number>> barChartData = FXCollections.observableArrayList();
        XYChart.Series<String, Number> series = new XYChart.Series<>();

        data.forEach((key, value) -> {
            pieChartData.add(new PieChart.Data(key + " (" + value + ")", value));
            series.getData().add(new XYChart.Data<>(key, value));
        });
        barChartData.add(series);

        // Limpiar el contenedor antes de añadir un nuevo gráfico
        chartContainer.getChildren().clear();

        // Puedes elegir entre PieChart y BarChart.
        // Aquí usaremos BarChart por defecto, pero puedes cambiarlo fácilmente.
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
        barChart.setTitle("Conteo"); // Título para el eje Y o el gráfico en sí
        xAxis.setLabel(selectedCriteria);
        yAxis.setLabel("Cantidad");
        barChart.getData().addAll(barChartData);
        barChart.setLegendVisible(false); // La leyenda ya está en los ejes si el título del gráfico es claro.

        chartContainer.getChildren().add(barChart);
        VBox.setVgrow(barChart, Priority.ALWAYS); // Asegurar que el gráfico crece
    }
}
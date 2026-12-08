package supermercado.controller;

import javafx.event.Event;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TabPane;
import supermercado.dataAccess.ConnectionDB;

public class PrincipalController {

    @FXML
    private TabPane tabPane;
    @FXML
    private Label lblConexion;

    @FXML
    private ProductosController productosController;
    @FXML
    private ClientesController clientesController;
    @FXML
    private ComprasController comprasController;
    @FXML
    private ConsultasController consultasController;

    /**
     * Se ejecuta al abrir la ventana
     */
    @FXML
    public void initialize() {
        if (ConnectionDB.getConnection() == null) {
            lblConexion.setText("Sin conexión con la base de datos. Revisa el archivo connection.xml");
            lblConexion.getStyleClass().add("error-conexion");
        } else {
            lblConexion.setText("Conectado a la base de datos MySQL");
        }
    }

    /**
     * Se ejecuta al cambiar de pestaña y recarga sus datos
     * @param event Se le pasa el evento de cambio de pestaña
     */
    @FXML
    public void cambiarPestana(Event event) {
        if (tabPane == null || productosController == null) {
            return;
        }
        int pestana = tabPane.getSelectionModel().getSelectedIndex();
        if (pestana == 0) {
            productosController.cargarProductos();
        } else if (pestana == 1) {
            clientesController.cargarClientes();
        } else if (pestana == 2) {
            comprasController.cargarCompras();
        } else if (pestana == 3) {
            consultasController.cargarConsulta();
        }
    }
}

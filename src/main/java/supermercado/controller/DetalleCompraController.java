package supermercado.controller;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import supermercado.dao.CompraDAO;
import supermercado.model.Compra;
import supermercado.model.LineaCompra;
import supermercado.utils.Utils;

import java.sql.SQLException;

public class DetalleCompraController {

    @FXML
    private Label lblCabecera;
    @FXML
    private TableView<LineaCompra> tablaLineas;
    @FXML
    private TableColumn<LineaCompra, String> colProducto;
    @FXML
    private TableColumn<LineaCompra, Integer> colCantidad;
    @FXML
    private TableColumn<LineaCompra, Double> colPrecioUnidad;
    @FXML
    private TableColumn<LineaCompra, Double> colSubtotal;
    @FXML
    private Label lblTotal;

    /**
     * Se inicia la interfaz con los productos de la compra
     * @param idCompra Id de la compra
     */
    public void inicializar(int idCompra) {
        colProducto.setCellValueFactory(new PropertyValueFactory<>("nombreProducto"));
        colCantidad.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        colPrecioUnidad.setCellValueFactory(new PropertyValueFactory<>("precioUnidad"));
        colSubtotal.setCellValueFactory(new PropertyValueFactory<>("subtotal"));
        try {
            CompraDAO compraDAO = new CompraDAO();
            Compra compra = compraDAO.getByIDEager(idCompra);
            lblCabecera.setText("Cliente: " + compra.getNombreCliente() + "   Caja: " + compra.getNumeroCaja()
                    + "   Empleado: " + compra.getEmpleado() + "   Fecha: " + compra.getFecha());
            tablaLineas.setItems(FXCollections.observableArrayList(compra.getLineas()));
            lblTotal.setText("Total: " + compra.getPrecio() + " €");
        } catch (SQLException e) {
            Utils.mostrarDialogo("Error", "Error al cargar", e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    /**
     * Cierra la ventana
     * @param actionEvent Se le pasa la accion del boton
     */
    @FXML
    public void cerrarVentana(ActionEvent actionEvent) {
        Stage stage = (Stage) lblTotal.getScene().getWindow();
        stage.close();
    }
}

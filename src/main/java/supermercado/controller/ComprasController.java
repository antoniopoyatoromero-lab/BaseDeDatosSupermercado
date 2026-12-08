package supermercado.controller;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import supermercado.PrincipalApplication;
import supermercado.dao.CompraDAO;
import supermercado.model.Compra;
import supermercado.utils.Utils;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class ComprasController {

    @FXML
    private TableView<Compra> tablaCompras;
    @FXML
    private TableColumn<Compra, Integer> colId;
    @FXML
    private TableColumn<Compra, String> colCliente;
    @FXML
    private TableColumn<Compra, Integer> colCaja;
    @FXML
    private TableColumn<Compra, String> colEmpleado;
    @FXML
    private TableColumn<Compra, LocalDate> colFecha;
    @FXML
    private TableColumn<Compra, Double> colPrecio;
    @FXML
    private DatePicker dateDesde;
    @FXML
    private DatePicker dateHasta;
    @FXML
    private TextField txtEmpleado;
    @FXML
    private TextField txtImporteMin;

    private CompraDAO compraDAO = new CompraDAO();

    /**
     * Se ejecuta al abrir la vista: configura la tabla y carga las compras
     */
    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colCliente.setCellValueFactory(new PropertyValueFactory<>("nombreCliente"));
        colCaja.setCellValueFactory(new PropertyValueFactory<>("numeroCaja"));
        colEmpleado.setCellValueFactory(new PropertyValueFactory<>("empleado"));
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        cargarCompras();
    }

    /**
     * Carga todas las compras en la tabla
     */
    public void cargarCompras() {
        try {
            List<Compra> compras = compraDAO.getAll();
            tablaCompras.setItems(FXCollections.observableArrayList(compras));
        } catch (SQLException e) {
            Utils.mostrarDialogo("Error", "Error al cargar", "No se han podido obtener las compras", Alert.AlertType.ERROR);
        }
    }

    /**
     * Busca compras con los filtros escritos
     * @param actionEvent Se le pasa la accion del boton
     */
    @FXML
    public void buscar(ActionEvent actionEvent) {
        LocalDate desde = LocalDate.of(2000, 1, 1);
        LocalDate hasta = LocalDate.of(2100, 12, 31);
        if (dateDesde.getValue() != null) {
            desde = dateDesde.getValue();
        }
        if (dateHasta.getValue() != null) {
            hasta = dateHasta.getValue();
        }
        double importeMin = 0;
        if (!txtImporteMin.getText().isEmpty()) {
            importeMin = Utils.pideNumeroDecimal(txtImporteMin.getText());
        }
        if (importeMin < 0) {
            Utils.mostrarDialogo("Error", "Dato incorrecto", "El importe mínimo tiene que ser un número", Alert.AlertType.WARNING);
            return;
        }
        try {
            List<Compra> compras = compraDAO.getByFiltro(desde, hasta, txtEmpleado.getText(), importeMin);
            tablaCompras.setItems(FXCollections.observableArrayList(compras));
        } catch (SQLException e) {
            Utils.mostrarDialogo("Error", "Error en la búsqueda", e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    /**
     * Borra los filtros y vuelve a mostrar todas las compras
     * @param actionEvent Se le pasa la accion del boton
     */
    @FXML
    public void limpiarFiltros(ActionEvent actionEvent) {
        dateDesde.setValue(null);
        dateHasta.setValue(null);
        txtEmpleado.clear();
        txtImporteMin.clear();
        cargarCompras();
    }

    /**
     * Abre la ventana para hacer una compra nueva
     * @param actionEvent Se le pasa la accion del boton
     */
    @FXML
    public void nuevaCompra(ActionEvent actionEvent) {
        abrirFormulario(null);
    }

    /**
     * Abre la ventana para cambiar los datos de la compra seleccionada
     * @param actionEvent Se le pasa la accion del boton
     */
    @FXML
    public void editarCompra(ActionEvent actionEvent) {
        Compra compra = tablaCompras.getSelectionModel().getSelectedItem();
        if (compra != null) {
            abrirFormulario(compra);
        } else {
            Utils.mostrarDialogo("Aviso", "Ninguna compra seleccionada", "Selecciona una compra de la tabla", Alert.AlertType.WARNING);
        }
    }

    /**
     * Muestra los productos de la compra seleccionada
     * @param actionEvent Se le pasa la accion del boton
     */
    @FXML
    public void verDetalle(ActionEvent actionEvent) {
        Compra compra = tablaCompras.getSelectionModel().getSelectedItem();
        if (compra == null) {
            Utils.mostrarDialogo("Aviso", "Ninguna compra seleccionada", "Selecciona una compra de la tabla", Alert.AlertType.WARNING);
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(PrincipalApplication.class.getResource("detalle_compra.fxml"));
            Parent root = loader.load();
            DetalleCompraController controller = loader.getController();
            controller.inicializar(compra.getId());

            Stage stage = new Stage();
            stage.setTitle("Detalle de la compra");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
        } catch (IOException e) {
            Utils.mostrarDialogo("Error", "Error", "No se ha podido abrir la ventana", Alert.AlertType.ERROR);
        }
    }

    /**
     * Borra la compra seleccionada y devuelve el stock
     * @param actionEvent Se le pasa la accion del boton
     */
    @FXML
    public void borrarCompra(ActionEvent actionEvent) {
        Compra compra = tablaCompras.getSelectionModel().getSelectedItem();
        if (compra == null) {
            Utils.mostrarDialogo("Aviso", "Ninguna compra seleccionada", "Selecciona una compra de la tabla", Alert.AlertType.WARNING);
        } else if (Utils.confirmar("Se borrará la compra " + compra.getId() + " y se devolverá el stock")) {
            try {
                compraDAO.delete(compra);
                cargarCompras();
            } catch (SQLException e) {
                Utils.mostrarDialogo("Error", "No se ha podido borrar", e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }

    /**
     * Abre la ventana del formulario de compra
     * @param compra Compra a editar o null si es nueva
     */
    private void abrirFormulario(Compra compra) {
        try {
            FXMLLoader loader = new FXMLLoader(PrincipalApplication.class.getResource("compra_form.fxml"));
            Parent root = loader.load();
            CompraFormController controller = loader.getController();
            controller.inicializar(compra);

            Stage stage = new Stage();
            stage.setTitle("Compra");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

            cargarCompras();
        } catch (IOException e) {
            Utils.mostrarDialogo("Error", "Error", "No se ha podido abrir la ventana", Alert.AlertType.ERROR);
        }
    }
}

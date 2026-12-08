package supermercado.controller;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import supermercado.dao.ClienteDAO;
import supermercado.dao.ProductoDAO;
import supermercado.model.Cliente;
import supermercado.model.Estadistica;
import supermercado.model.Producto;
import supermercado.utils.Utils;

import java.sql.SQLException;
import java.util.List;

public class ConsultasController {

    @FXML
    private ComboBox<String> boxConsulta;
    @FXML
    private TableView<Estadistica> tablaEstadisticas;
    @FXML
    private TableColumn<Estadistica, String> colDescripcion;
    @FXML
    private TableColumn<Estadistica, Integer> colCantidad;
    @FXML
    private TableColumn<Estadistica, Double> colTotal;
    @FXML
    private ComboBox<Producto> boxProducto;
    @FXML
    private ListView<Cliente> listaClientes;

    private ProductoDAO productoDAO = new ProductoDAO();
    private ClienteDAO clienteDAO = new ClienteDAO();

    /**
     * Se ejecuta al abrir la vista
     */
    @FXML
    public void initialize() {
        colDescripcion.setCellValueFactory(new PropertyValueFactory<>("descripcion"));
        colCantidad.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("total"));
        boxConsulta.setItems(FXCollections.observableArrayList("Productos más vendidos", "Ventas por categoría", "Gasto por cliente"));
        boxConsulta.setValue("Productos más vendidos");
        cargarConsulta();
    }

    /**
     * Se ejecuta al elegir otra consulta en el desplegable
     * @param actionEvent Se le pasa la accion del desplegable
     */
    @FXML
    public void cambiarConsulta(ActionEvent actionEvent) {
        cargarConsulta();
    }

    /**
     * Ejecuta la consulta elegida y carga la lista de productos
     */
    public void cargarConsulta() {
        try {
            List<Estadistica> datos;
            String consulta = boxConsulta.getValue();
            if (consulta.equals("Ventas por categoría")) {
                datos = productoDAO.getVentasPorCategoria();
                colDescripcion.setText("Categoría");
                colCantidad.setText("Unidades vendidas");
            } else if (consulta.equals("Gasto por cliente")) {
                datos = clienteDAO.getGastoPorCliente();
                colDescripcion.setText("Cliente");
                colCantidad.setText("Nº de compras");
            } else {
                datos = productoDAO.getMasVendidos();
                colDescripcion.setText("Producto");
                colCantidad.setText("Unidades vendidas");
            }
            tablaEstadisticas.setItems(FXCollections.observableArrayList(datos));
            boxProducto.setItems(FXCollections.observableArrayList(productoDAO.getAll()));
        } catch (SQLException e) {
            Utils.mostrarDialogo("Error", "Error en la consulta", e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    /**
     * Muestra los clientes que han comprado el producto elegido
     * @param actionEvent Se le pasa la accion del boton
     */
    @FXML
    public void buscarClientes(ActionEvent actionEvent) {
        Producto producto = boxProducto.getValue();
        if (producto == null) {
            Utils.mostrarDialogo("Aviso", "Producto vacío", "Selecciona un producto", Alert.AlertType.WARNING);
            return;
        }
        try {
            List<Cliente> clientes = clienteDAO.getByProductoComprado(producto.getCodBarras());
            listaClientes.setItems(FXCollections.observableArrayList(clientes));
            if (clientes.isEmpty()) {
                Utils.mostrarDialogo("Información", "Sin resultados", "Nadie ha comprado este producto", Alert.AlertType.INFORMATION);
            }
        } catch (SQLException e) {
            Utils.mostrarDialogo("Error", "Error en la consulta", e.getMessage(), Alert.AlertType.ERROR);
        }
    }
}

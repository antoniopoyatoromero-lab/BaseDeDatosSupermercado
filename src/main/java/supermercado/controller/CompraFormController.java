package supermercado.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import supermercado.dao.ClienteDAO;
import supermercado.dao.CompraDAO;
import supermercado.dao.ProductoDAO;
import supermercado.model.Cliente;
import supermercado.model.Compra;
import supermercado.model.LineaCompra;
import supermercado.model.Producto;
import supermercado.utils.Utils;

import java.sql.SQLException;
import java.time.LocalDate;

public class CompraFormController {

    @FXML
    private ComboBox<Cliente> boxCliente;
    @FXML
    private TextField txtCaja;
    @FXML
    private TextField txtEmpleado;
    @FXML
    private DatePicker dateFecha;
    @FXML
    private VBox panelProductos;
    @FXML
    private ComboBox<Producto> boxProducto;
    @FXML
    private TextField txtCantidad;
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

    private ObservableList<LineaCompra> lineas = FXCollections.observableArrayList();
    private CompraDAO compraDAO = new CompraDAO();
    private Compra compraEditada = null;

    /**
     * Se inicia la interfaz
     * @param compra Compra a editar o null si es una compra nueva
     */
    public void inicializar(Compra compra) {
        compraEditada = compra;
        colProducto.setCellValueFactory(new PropertyValueFactory<>("nombreProducto"));
        colCantidad.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        colPrecioUnidad.setCellValueFactory(new PropertyValueFactory<>("precioUnidad"));
        colSubtotal.setCellValueFactory(new PropertyValueFactory<>("subtotal"));
        tablaLineas.setItems(lineas);

        try {
            ClienteDAO clienteDAO = new ClienteDAO();
            ProductoDAO productoDAO = new ProductoDAO();
            boxCliente.setItems(FXCollections.observableArrayList(clienteDAO.getAll()));
            boxProducto.setItems(FXCollections.observableArrayList(productoDAO.getAll()));
        } catch (SQLException e) {
            Utils.mostrarDialogo("Error", "Error al cargar", e.getMessage(), Alert.AlertType.ERROR);
        }

        if (compra == null) {
            dateFecha.setValue(LocalDate.now());
        } else {
            boxCliente.setValue(compra.getCliente());
            txtCaja.setText(String.valueOf(compra.getNumeroCaja()));
            txtEmpleado.setText(compra.getEmpleado());
            dateFecha.setValue(compra.getFecha());
            panelProductos.setDisable(true);
            lblTotal.setText("Total: " + compra.getPrecio() + " €");
        }
    }

    /**
     * Añade el producto elegido a la compra
     * @param actionEvent Se le pasa la accion del boton
     */
    @FXML
    public void anadirProducto(ActionEvent actionEvent) {
        Producto producto = boxProducto.getValue();
        int cantidad = Utils.pideNumero(txtCantidad.getText());

        if (producto == null) {
            Utils.mostrarDialogo("Aviso", "Producto vacío", "Selecciona un producto", Alert.AlertType.WARNING);
            return;
        }
        for (LineaCompra linea : lineas) {
            if (linea.getProducto().getCodBarras().equals(producto.getCodBarras())) {
                Utils.mostrarDialogo("Aviso", "Producto repetido", "Ese producto ya está en la compra", Alert.AlertType.WARNING);
                return;
            }
        }
        if (cantidad <= 0) {
            Utils.mostrarDialogo("Aviso", "Cantidad incorrecta", "La cantidad tiene que ser un número mayor que 0", Alert.AlertType.WARNING);
        } else if (cantidad > producto.getCantidad()) {
            Utils.mostrarDialogo("Aviso", "Stock insuficiente", "Solo quedan " + producto.getCantidad() + " unidades", Alert.AlertType.WARNING);
        } else {
            lineas.add(new LineaCompra(producto, cantidad));
            txtCantidad.clear();
            actualizarTotal();
        }
    }

    /**
     * Quita de la compra el producto seleccionado en la tabla
     * @param actionEvent Se le pasa la accion del boton
     */
    @FXML
    public void quitarProducto(ActionEvent actionEvent) {
        LineaCompra linea = tablaLineas.getSelectionModel().getSelectedItem();
        if (linea != null) {
            lineas.remove(linea);
            actualizarTotal();
        }
    }

    /**
     * Suma los subtotales y muestra el total de la compra
     */
    private void actualizarTotal() {
        double total = 0;
        for (LineaCompra linea : lineas) {
            total = total + linea.getSubtotal();
        }
        total = Math.round(total * 100) / 100.0;
        lblTotal.setText("Total: " + total + " €");
    }

    /**
     * Guarda la compra (si es nueva se guarda con una transaccion)
     * @param actionEvent Se le pasa la accion del boton
     */
    @FXML
    public void guardar(ActionEvent actionEvent) {
        int caja = Utils.pideNumero(txtCaja.getText());

        if (boxCliente.getValue() == null || txtEmpleado.getText().isEmpty() || dateFecha.getValue() == null) {
            Utils.mostrarDialogo("Error", "Campos vacíos", "Rellena cliente, empleado y fecha", Alert.AlertType.WARNING);
            return;
        }
        if (caja <= 0) {
            Utils.mostrarDialogo("Error", "Caja incorrecta", "El número de caja tiene que ser un número mayor que 0", Alert.AlertType.WARNING);
            return;
        }
        try {
            if (compraEditada == null) {
                if (lineas.isEmpty()) {
                    Utils.mostrarDialogo("Error", "Compra vacía", "Añade al menos un producto", Alert.AlertType.WARNING);
                    return;
                }
                Compra compra = new Compra(boxCliente.getValue(), caja, txtEmpleado.getText(), dateFecha.getValue());
                compra.setLineas(lineas);
                compraDAO.save(compra);
                Utils.mostrarDialogo("Correcto", "Compra guardada", "Total de la compra: " + compra.getPrecio() + " €", Alert.AlertType.INFORMATION);
            } else {
                compraEditada.setCliente(boxCliente.getValue());
                compraEditada.setNumeroCaja(caja);
                compraEditada.setEmpleado(txtEmpleado.getText());
                compraEditada.setFecha(dateFecha.getValue());
                compraDAO.update(compraEditada);
                Utils.mostrarDialogo("Correcto", "Compra modificada", "Los datos se han guardado", Alert.AlertType.INFORMATION);
            }
            cerrarVentana(actionEvent);
        } catch (SQLException e) {
            Utils.mostrarDialogo("Error", "No se ha podido guardar", "No se ha guardado nada. " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    /**
     * Cierra la ventana
     * @param actionEvent Se le pasa la accion del boton
     */
    @FXML
    public void cerrarVentana(ActionEvent actionEvent) {
        Stage stage = (Stage) txtCaja.getScene().getWindow();
        stage.close();
    }
}

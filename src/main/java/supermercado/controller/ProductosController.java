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
import supermercado.dao.ProductoDAO;
import supermercado.model.Producto;
import supermercado.utils.Utils;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class ProductosController {

    @FXML
    private TableView<Producto> tablaProductos;
    @FXML
    private TableColumn<Producto, String> colCodigo;
    @FXML
    private TableColumn<Producto, String> colNombre;
    @FXML
    private TableColumn<Producto, String> colCategoria;
    @FXML
    private TableColumn<Producto, Integer> colCantidad;
    @FXML
    private TableColumn<Producto, Double> colPeso;
    @FXML
    private TableColumn<Producto, Double> colDescuento;
    @FXML
    private TableColumn<Producto, Double> colPrecio;
    @FXML
    private TableColumn<Producto, Double> colPrecioFinal;
    @FXML
    private TextField txtNombre;
    @FXML
    private ComboBox<String> boxCategoria;
    @FXML
    private TextField txtPrecioMax;
    @FXML
    private TextField txtStockMin;

    private ProductoDAO productoDAO = new ProductoDAO();

    /**
     * Se ejecuta al abrir la vista: configura la tabla y carga los productos
     */
    @FXML
    public void initialize() {
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codBarras"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colCategoria.setCellValueFactory(new PropertyValueFactory<>("categoria"));
        colCantidad.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        colPeso.setCellValueFactory(new PropertyValueFactory<>("peso"));
        colDescuento.setCellValueFactory(new PropertyValueFactory<>("descuento"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        colPrecioFinal.setCellValueFactory(new PropertyValueFactory<>("precioFinal"));
        cargarProductos();
    }

    /**
     * Carga todos los productos en la tabla y las categorias en el desplegable
     */
    public void cargarProductos() {
        try {
            List<Producto> productos = productoDAO.getAll();
            tablaProductos.setItems(FXCollections.observableArrayList(productos));
            List<String> categorias = productoDAO.getCategorias();
            boxCategoria.setItems(FXCollections.observableArrayList(categorias));
        } catch (SQLException e) {
            Utils.mostrarDialogo("Error", "Error al cargar", "No se han podido obtener los productos", Alert.AlertType.ERROR);
        }
    }

    /**
     * Busca productos con los filtros escritos
     * @param actionEvent Se le pasa la accion del boton
     */
    @FXML
    public void buscar(ActionEvent actionEvent) {
        String nombre = txtNombre.getText();
        String categoria = boxCategoria.getValue();
        double precioMax = 999999;
        int stockMin = 0;
        if (!txtPrecioMax.getText().isEmpty()) {
            precioMax = Utils.pideNumeroDecimal(txtPrecioMax.getText());
        }
        if (!txtStockMin.getText().isEmpty()) {
            stockMin = Utils.pideNumero(txtStockMin.getText());
        }
        if (precioMax < 0 || stockMin < 0) {
            Utils.mostrarDialogo("Error", "Dato incorrecto", "El precio y el stock tienen que ser números", Alert.AlertType.WARNING);
            return;
        }
        try {
            List<Producto> productos = productoDAO.getByFiltro(nombre, categoria, precioMax, stockMin);
            tablaProductos.setItems(FXCollections.observableArrayList(productos));
        } catch (SQLException e) {
            Utils.mostrarDialogo("Error", "Error en la búsqueda", e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    /**
     * Borra los filtros y vuelve a mostrar todos los productos
     * @param actionEvent Se le pasa la accion del boton
     */
    @FXML
    public void limpiarFiltros(ActionEvent actionEvent) {
        txtNombre.clear();
        txtPrecioMax.clear();
        txtStockMin.clear();
        boxCategoria.setValue(null);
        cargarProductos();
    }

    /**
     * Abre el formulario para crear un producto nuevo
     * @param actionEvent Se le pasa la accion del boton
     */
    @FXML
    public void nuevoProducto(ActionEvent actionEvent) {
        abrirFormulario(null);
    }

    /**
     * Abre el formulario para editar el producto seleccionado
     * @param actionEvent Se le pasa la accion del boton
     */
    @FXML
    public void editarProducto(ActionEvent actionEvent) {
        Producto producto = tablaProductos.getSelectionModel().getSelectedItem();
        if (producto != null) {
            abrirFormulario(producto);
        } else {
            Utils.mostrarDialogo("Aviso", "Ningún producto seleccionado", "Selecciona un producto de la tabla", Alert.AlertType.WARNING);
        }
    }

    /**
     * Borra el producto seleccionado
     * @param actionEvent Se le pasa la accion del boton
     */
    @FXML
    public void borrarProducto(ActionEvent actionEvent) {
        Producto producto = tablaProductos.getSelectionModel().getSelectedItem();
        if (producto == null) {
            Utils.mostrarDialogo("Aviso", "Ningún producto seleccionado", "Selecciona un producto de la tabla", Alert.AlertType.WARNING);
        } else if (Utils.confirmar("Se borrará el producto " + producto.getNombre())) {
            try {
                productoDAO.delete(producto);
                cargarProductos();
            } catch (SQLException e) {
                Utils.mostrarDialogo("Error", "No se puede borrar", e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }

    /**
     * Abre la ventana del formulario de producto
     * @param producto Producto a editar o null si es nuevo
     */
    private void abrirFormulario(Producto producto) {
        try {
            FXMLLoader loader = new FXMLLoader(PrincipalApplication.class.getResource("producto_form.fxml"));
            Parent root = loader.load();
            ProductoFormController controller = loader.getController();
            controller.inicializar(producto);

            Stage stage = new Stage();
            stage.setTitle("Producto");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

            cargarProductos();
        } catch (IOException e) {
            Utils.mostrarDialogo("Error", "Error", "No se ha podido abrir la ventana", Alert.AlertType.ERROR);
        }
    }
}

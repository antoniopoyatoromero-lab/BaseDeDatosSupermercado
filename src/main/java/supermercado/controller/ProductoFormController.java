package supermercado.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import supermercado.dao.ProductoDAO;
import supermercado.model.Producto;
import supermercado.utils.Utils;

import java.sql.SQLException;

public class ProductoFormController {

    @FXML
    private TextField txtCodigo;
    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtCategoria;
    @FXML
    private TextField txtCantidad;
    @FXML
    private TextField txtPeso;
    @FXML
    private TextField txtDescuento;
    @FXML
    private TextField txtPrecio;

    private Producto productoEditado = null;
    private ProductoDAO productoDAO = new ProductoDAO();

    /**
     * Se inicia la interfaz
     * @param producto Producto a editar o null si es uno nuevo
     */
    public void inicializar(Producto producto) {
        productoEditado = producto;
        if (producto != null) {
            txtCodigo.setText(producto.getCodBarras());
            txtCodigo.setDisable(true);
            txtNombre.setText(producto.getNombre());
            txtCategoria.setText(producto.getCategoria());
            txtCantidad.setText(String.valueOf(producto.getCantidad()));
            txtPeso.setText(String.valueOf(producto.getPeso()));
            txtDescuento.setText(String.valueOf(producto.getDescuento()));
            txtPrecio.setText(String.valueOf(producto.getPrecio()));
        } else {
            txtDescuento.setText("0");
        }
    }

    /**
     * Comprueba los datos y guarda el producto
     * @param actionEvent Se le pasa la accion del boton
     */
    @FXML
    public void guardar(ActionEvent actionEvent) {
        String codigo = txtCodigo.getText();
        String nombre = txtNombre.getText();
        String categoria = txtCategoria.getText();
        int cantidad = Utils.pideNumero(txtCantidad.getText());
        double peso = Utils.pideNumeroDecimal(txtPeso.getText());
        double descuento = Utils.pideNumeroDecimal(txtDescuento.getText());
        double precio = Utils.pideNumeroDecimal(txtPrecio.getText());

        if (codigo.isEmpty() || nombre.isEmpty() || categoria.isEmpty()) {
            Utils.mostrarDialogo("Error", "Campos vacíos", "Rellena código, nombre y categoría", Alert.AlertType.WARNING);
        } else if (codigo.length() < 8 || codigo.length() > 13) {
            Utils.mostrarDialogo("Error", "Código incorrecto", "El código de barras debe tener entre 8 y 13 números", Alert.AlertType.WARNING);
        } else if (cantidad < 0 || peso <= 0 || precio < 0 || descuento < 0 || descuento > 100) {
            Utils.mostrarDialogo("Error", "Datos incorrectos",
                    "Cantidad, peso, descuento y precio tienen que ser números positivos y el descuento entre 0 y 100",
                    Alert.AlertType.WARNING);
        } else {
            Producto producto = new Producto(codigo, nombre, categoria, cantidad, peso, descuento, precio);
            try {
                if (productoEditado == null) {
                    productoDAO.save(producto);
                } else {
                    productoDAO.update(producto);
                }
                Utils.mostrarDialogo("Correcto", "Producto guardado", "El producto se ha guardado correctamente", Alert.AlertType.INFORMATION);
                cerrarVentana(actionEvent);
            } catch (SQLException e) {
                Utils.mostrarDialogo("Error", "No se ha podido guardar", e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }

    /**
     * Cierra la ventana
     * @param actionEvent Se le pasa la accion del boton
     */
    @FXML
    public void cerrarVentana(ActionEvent actionEvent) {
        Stage stage = (Stage) txtCodigo.getScene().getWindow();
        stage.close();
    }
}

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
import supermercado.dao.ClienteDAO;
import supermercado.model.Cliente;
import supermercado.model.Compra;
import supermercado.utils.Utils;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class ClientesController {

    @FXML
    private TableView<Cliente> tablaClientes;
    @FXML
    private TableColumn<Cliente, Integer> colId;
    @FXML
    private TableColumn<Cliente, String> colNombre;
    @FXML
    private TableColumn<Cliente, Integer> colEdad;
    @FXML
    private TableColumn<Cliente, LocalDate> colFechaAcceso;
    @FXML
    private TextField txtBuscar;

    private ClienteDAO clienteDAO = new ClienteDAO();

    /**
     * Se ejecuta al abrir la vista: configura la tabla y carga los clientes
     */
    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colEdad.setCellValueFactory(new PropertyValueFactory<>("edad"));
        colFechaAcceso.setCellValueFactory(new PropertyValueFactory<>("fechaAcceso"));
        cargarClientes();
    }

    /**
     * Carga todos los clientes en la tabla
     */
    public void cargarClientes() {
        try {
            List<Cliente> clientes = clienteDAO.getAll();
            tablaClientes.setItems(FXCollections.observableArrayList(clientes));
        } catch (SQLException e) {
            Utils.mostrarDialogo("Error", "Error al cargar", "No se han podido obtener los clientes", Alert.AlertType.ERROR);
        }
    }

    /**
     * Busca clientes por nombre
     * @param actionEvent Se le pasa la accion del boton
     */
    @FXML
    public void buscar(ActionEvent actionEvent) {
        try {
            List<Cliente> clientes = clienteDAO.getByNombre(txtBuscar.getText());
            tablaClientes.setItems(FXCollections.observableArrayList(clientes));
        } catch (SQLException e) {
            Utils.mostrarDialogo("Error", "Error en la búsqueda", e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    /**
     * Abre el formulario para crear un cliente
     * @param actionEvent Se le pasa la accion del boton
     */
    @FXML
    public void nuevoCliente(ActionEvent actionEvent) {
        abrirFormulario(null);
    }

    /**
     * Abre el formulario para editar el cliente seleccionado
     * @param actionEvent Se le pasa la accion del boton
     */
    @FXML
    public void editarCliente(ActionEvent actionEvent) {
        Cliente cliente = tablaClientes.getSelectionModel().getSelectedItem();
        if (cliente != null) {
            abrirFormulario(cliente);
        } else {
            Utils.mostrarDialogo("Aviso", "Ningún cliente seleccionado", "Selecciona un cliente de la tabla", Alert.AlertType.WARNING);
        }
    }

    /**
     * Borra el cliente seleccionado
     * @param actionEvent Se le pasa la accion del boton
     */
    @FXML
    public void borrarCliente(ActionEvent actionEvent) {
        Cliente cliente = tablaClientes.getSelectionModel().getSelectedItem();
        if (cliente == null) {
            Utils.mostrarDialogo("Aviso", "Ningún cliente seleccionado", "Selecciona un cliente de la tabla", Alert.AlertType.WARNING);
        } else if (Utils.confirmar("Se borrará el cliente " + cliente.getNombre())) {
            try {
                clienteDAO.delete(cliente);
                cargarClientes();
            } catch (SQLException e) {
                Utils.mostrarDialogo("Error", "No se puede borrar", e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }

    /**
     * Muestra las compras del cliente seleccionado
     * @param actionEvent Se le pasa la accion del boton
     */
    @FXML
    public void verCompras(ActionEvent actionEvent) {
        Cliente seleccionado = tablaClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            Utils.mostrarDialogo("Aviso", "Ningún cliente seleccionado", "Selecciona un cliente de la tabla", Alert.AlertType.WARNING);
            return;
        }
        try {
            Cliente cliente = clienteDAO.getByIDEager(seleccionado.getId());
            String texto = "";
            double total = 0;
            for (Compra compra : cliente.getCompras()) {
                texto = texto + "Compra " + compra.getId() + " - " + compra.getFecha() + " - " + compra.getPrecio() + " €\n";
                total = total + compra.getPrecio();
            }
            if (texto.isEmpty()) {
                texto = "Este cliente todavía no ha realizado compras";
            } else {
                texto = texto + "\nTotal gastado: " + Math.round(total * 100) / 100.0 + " €";
            }
            Utils.mostrarDialogo("Compras", "Compras de " + cliente.getNombre(), texto, Alert.AlertType.INFORMATION);
        } catch (SQLException e) {
            Utils.mostrarDialogo("Error", "Error al cargar", e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    /**
     * Abre la ventana del formulario de cliente
     * @param cliente Cliente a editar o null si es nuevo
     */
    private void abrirFormulario(Cliente cliente) {
        try {
            FXMLLoader loader = new FXMLLoader(PrincipalApplication.class.getResource("cliente_form.fxml"));
            Parent root = loader.load();
            ClienteFormController controller = loader.getController();
            controller.inicializar(cliente);

            Stage stage = new Stage();
            stage.setTitle("Cliente");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

            cargarClientes();
        } catch (IOException e) {
            Utils.mostrarDialogo("Error", "Error", "No se ha podido abrir la ventana", Alert.AlertType.ERROR);
        }
    }
}

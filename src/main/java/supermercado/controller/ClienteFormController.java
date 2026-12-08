package supermercado.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import supermercado.dao.ClienteDAO;
import supermercado.model.Cliente;
import supermercado.utils.Utils;

import java.sql.SQLException;
import java.time.LocalDate;

public class ClienteFormController {

    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtEdad;
    @FXML
    private DatePicker dateAcceso;

    private Cliente clienteEditado = null;
    private ClienteDAO clienteDAO = new ClienteDAO();

    /**
     * Se inicia la interfaz
     * @param cliente Cliente a editar o null si es nuevo
     */
    public void inicializar(Cliente cliente) {
        clienteEditado = cliente;
        if (cliente != null) {
            txtNombre.setText(cliente.getNombre());
            txtEdad.setText(String.valueOf(cliente.getEdad()));
            dateAcceso.setValue(cliente.getFechaAcceso());
        } else {
            dateAcceso.setValue(LocalDate.now());
        }
    }

    /**
     * Comprueba los datos y guarda el cliente
     * @param actionEvent Se le pasa la accion del boton
     */
    @FXML
    public void guardar(ActionEvent actionEvent) {
        String nombre = txtNombre.getText();
        int edad = Utils.pideNumero(txtEdad.getText());

        if (nombre.isEmpty() || dateAcceso.getValue() == null) {
            Utils.mostrarDialogo("Error", "Campos vacíos", "Rellena el nombre y la fecha de acceso", Alert.AlertType.WARNING);
        } else if (edad <= 0 || edad > 120) {
            Utils.mostrarDialogo("Error", "Edad incorrecta", "La edad tiene que ser un número entre 1 y 120", Alert.AlertType.WARNING);
        } else {
            try {
                if (clienteEditado == null) {
                    Cliente cliente = new Cliente(nombre, edad, dateAcceso.getValue());
                    clienteDAO.save(cliente);
                } else {
                    Cliente cliente = new Cliente(clienteEditado.getId(), nombre, edad, dateAcceso.getValue());
                    clienteDAO.update(cliente);
                }
                Utils.mostrarDialogo("Correcto", "Cliente guardado", "El cliente se ha guardado correctamente", Alert.AlertType.INFORMATION);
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
        Stage stage = (Stage) txtNombre.getScene().getWindow();
        stage.close();
    }
}

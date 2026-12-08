package supermercado.utils;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.util.Optional;

public class Utils {

    /**
     * Muestra un dialogo de aviso
     * @param titulo Titulo de la ventana
     * @param cabecera Texto de cabecera
     * @param mensaje Mensaje a mostrar
     * @param tipo Tipo de alerta
     * @return El boton pulsado
     */
    public static Optional<ButtonType> mostrarDialogo(String titulo, String cabecera, String mensaje, Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(cabecera);
        alert.setContentText(mensaje);
        return alert.showAndWait();
    }

    /**
     * Pide confirmacion al usuario
     * @param mensaje Pregunta a mostrar
     * @return true si el usuario pulsa Aceptar
     */
    public static boolean confirmar(String mensaje) {
        Optional<ButtonType> respuesta = mostrarDialogo("Confirmar", "¿Estás seguro?", mensaje, Alert.AlertType.CONFIRMATION);
        if (respuesta.get() == ButtonType.OK) {
            return true;
        }
        return false;
    }

    /**
     * Convierte un texto en un numero entero
     * @param texto Texto escrito por el usuario
     * @return Devuelve el numero introducido o -1 si no es un numero
     */
    public static int pideNumero(String texto) {
        int numero = -1;
        try {
            numero = Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            numero = -1;
        }
        return numero;
    }

    /**
     * Convierte un texto en un numero decimal
     * @param texto Texto escrito por el usuario
     * @return Devuelve el numero introducido o -1 si no es un numero
     */
    public static double pideNumeroDecimal(String texto) {
        double numero = -1;
        try {
            numero = Double.parseDouble(texto);
        } catch (NumberFormatException e) {
            numero = -1;
        }
        return numero;
    }
}

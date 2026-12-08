package supermercado.model;

/**
 * Guarda el resultado de las consultas agrupadas (GROUP BY)
 */
public class Estadistica {
    private String descripcion;
    private int cantidad;
    private double total;

    public Estadistica(String descripcion, int cantidad, double total) {
        this.descripcion = descripcion;
        this.cantidad = cantidad;
        this.total = total;
    }

    public String getDescripcion() { return descripcion; }

    public int getCantidad() { return cantidad; }

    public double getTotal() { return total; }
}

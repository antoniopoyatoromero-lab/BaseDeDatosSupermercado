package supermercado.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Compra {
    private int id;
    private Cliente cliente;
    private int numeroCaja;
    private String empleado;
    private LocalDate fecha;
    private double precio;
    private List<LineaCompra> lineas = new ArrayList<>();

    public Compra() {
    }

    public Compra(Cliente cliente, int numeroCaja, String empleado, LocalDate fecha) {
        this.cliente = cliente;
        this.numeroCaja = numeroCaja;
        this.empleado = empleado;
        this.fecha = fecha;
    }

    public Compra(int id, Cliente cliente, int numeroCaja, String empleado, LocalDate fecha, double precio) {
        this.id = id;
        this.cliente = cliente;
        this.numeroCaja = numeroCaja;
        this.empleado = empleado;
        this.fecha = fecha;
        this.precio = precio;
    }

    public int getId() { return id; }

    public void setId(int id) { this.id = id; }

    public Cliente getCliente() { return cliente; }

    public void setCliente(Cliente cliente) { this.cliente = cliente; }

    /**
     * Nombre del cliente para mostrarlo en la tabla
     * @return nombre del cliente
     */
    public String getNombreCliente() {
        return cliente.getNombre();
    }

    public int getNumeroCaja() { return numeroCaja; }

    public void setNumeroCaja(int numeroCaja) { this.numeroCaja = numeroCaja; }

    public String getEmpleado() { return empleado; }

    public void setEmpleado(String empleado) { this.empleado = empleado; }

    public LocalDate getFecha() { return fecha; }

    public void setFecha(LocalDate fecha) { this.fecha = fecha; }

    public double getPrecio() { return precio; }

    public void setPrecio(double precio) { this.precio = precio; }

    public List<LineaCompra> getLineas() { return lineas; }

    public void setLineas(List<LineaCompra> lineas) { this.lineas = lineas; }

    /**
     * Suma el importe de todas las lineas de la compra
     * @return precio total redondeado a 2 decimales
     */
    public double calcularTotal() {
        double total = 0;
        for (LineaCompra linea : lineas) {
            total += linea.getSubtotal();
        }
        return Math.round(total * 100) / 100.0;
    }

    @Override
    public String toString() {
        return "Compra " + id + " - " + getNombreCliente() + " - " + fecha;
    }
}

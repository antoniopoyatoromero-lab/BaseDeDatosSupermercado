package supermercado.model;

import java.time.LocalDate;
import java.util.List;

public class Cliente {
    private int id;
    private String nombre;
    private int edad;
    private LocalDate fechaAcceso;
    private List<Compra> compras;

    public Cliente() {
    }

    public Cliente(String nombre, int edad, LocalDate fechaAcceso) {
        this.nombre = nombre;
        this.edad = edad;
        this.fechaAcceso = fechaAcceso;
    }

    public Cliente(int id, String nombre, int edad, LocalDate fechaAcceso) {
        this.id = id;
        this.nombre = nombre;
        this.edad = edad;
        this.fechaAcceso = fechaAcceso;
    }

    public int getId() { return id; }

    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }

    public void setNombre(String nombre) { this.nombre = nombre; }

    public int getEdad() { return edad; }

    public void setEdad(int edad) { this.edad = edad; }

    public LocalDate getFechaAcceso() { return fechaAcceso; }

    public void setFechaAcceso(LocalDate fechaAcceso) { this.fechaAcceso = fechaAcceso; }

    public List<Compra> getCompras() { return compras; }

    public void setCompras(List<Compra> compras) { this.compras = compras; }

    @Override
    public String toString() {
        return id + " - " + nombre;
    }
}

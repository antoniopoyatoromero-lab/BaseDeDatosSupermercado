package supermercado.model;


public class Producto {
    private String codBarras;
    private String nombre;
    private String categoria;
    private int cantidad;
    private double peso;
    private double descuento;
    private double precio;

    public Producto() {
    }

    public Producto(String codBarras, String nombre, String categoria, int cantidad, double peso, double descuento, double precio) {
        this.codBarras = codBarras;
        this.nombre = nombre;
        this.categoria = categoria;
        this.cantidad = cantidad;
        this.peso = peso;
        this.descuento = descuento;
        this.precio = precio;
    }

    public String getCodBarras() { return codBarras; }

    public void setCodBarras(String codBarras) { this.codBarras = codBarras; }

    public String getNombre() { return nombre; }

    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCategoria() { return categoria; }

    public void setCategoria(String categoria) { this.categoria = categoria; }

    public int getCantidad() { return cantidad; }

    public void setCantidad(int cantidad) { this.cantidad = cantidad; }

    public double getPeso() { return peso; }

    public void setPeso(double peso) { this.peso = peso; }

    public double getDescuento() { return descuento; }

    public void setDescuento(double descuento) { this.descuento = descuento; }

    public double getPrecio() { return precio; }

    public void setPrecio(double precio) { this.precio = precio; }

    /**
     * Calcula el precio aplicando el descuento
     * @return precio final de una unidad
     */
    public double getPrecioFinal() {
        return Math.round(precio * (1 - descuento / 100) * 100) / 100.0;
    }

    @Override
    public String toString() {
        return nombre + " (" + codBarras + ")";
    }
}

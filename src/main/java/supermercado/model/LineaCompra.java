package supermercado.model;

/**
 * Representa la tabla intermedia "contiene" de la relacion N:M entre Producto y Compra
 */
public class LineaCompra {
    private int id;
    private Producto producto;
    private int idCompra;
    private int cantidad;

    public LineaCompra() {
    }

    public LineaCompra(Producto producto, int cantidad) {
        this.producto = producto;
        this.cantidad = cantidad;
    }

    public LineaCompra(int id, Producto producto, int idCompra, int cantidad) {
        this.id = id;
        this.producto = producto;
        this.idCompra = idCompra;
        this.cantidad = cantidad;
    }

    public int getId() { return id; }

    public void setId(int id) { this.id = id; }

    public Producto getProducto() { return producto; }

    public void setProducto(Producto producto) { this.producto = producto; }

    public int getIdCompra() { return idCompra; }

    public void setIdCompra(int idCompra) { this.idCompra = idCompra; }

    public int getCantidad() { return cantidad; }

    public void setCantidad(int cantidad) { this.cantidad = cantidad; }

    public String getNombreProducto() {
        return producto.getNombre();
    }

    public double getPrecioUnidad() {
        return producto.getPrecioFinal();
    }

    /**
     * Calcula el importe de la linea
     * @return precio final por unidad multiplicado por la cantidad
     */
    public double getSubtotal() {
        return Math.round(getPrecioUnidad() * cantidad * 100) / 100.0;
    }
}

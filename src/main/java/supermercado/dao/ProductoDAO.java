package supermercado.dao;

import supermercado.dataAccess.ConnectionDB;
import supermercado.model.Estadistica;
import supermercado.model.Producto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAO {
    private static final String SQL_GET_ALL = "SELECT * FROM producto ORDER BY nombre";
    private static final String SQL_GET_BY_ID = "SELECT * FROM producto WHERE cod_barras = ?";
    private static final String SQL_SAVE = "INSERT INTO producto (cod_barras, nombre, categoria, cantidad, peso, descuento, precio) VALUES (?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_UPDATE = "UPDATE producto SET nombre = ?, categoria = ?, cantidad = ?, peso = ?, descuento = ?, precio = ? WHERE cod_barras = ?";
    private static final String SQL_DELETE = "DELETE FROM producto WHERE cod_barras = ?";
    private static final String SQL_CATEGORIAS = "SELECT DISTINCT categoria FROM producto ORDER BY categoria";
    private static final String SQL_EN_COMPRAS = "SELECT * FROM contiene WHERE cod_barras = ?";
    private static final String SQL_FILTRO = "SELECT * FROM producto WHERE nombre LIKE ? AND precio <= ? AND cantidad >= ? ORDER BY nombre";
    private static final String SQL_FILTRO_CATEGORIA = "SELECT * FROM producto WHERE nombre LIKE ? AND precio <= ? AND cantidad >= ? AND categoria = ? ORDER BY nombre";
    private static final String SQL_MAS_VENDIDOS = "SELECT p.nombre, SUM(c.cantidad) AS unidades, " +
                                                   "ROUND(SUM(c.cantidad * p.precio * (1 - p.descuento / 100)), 2) AS total " +
                                                   "FROM producto p JOIN contiene c ON c.cod_barras = p.cod_barras " +
                                                   "GROUP BY p.nombre ORDER BY unidades DESC";
    private static final String SQL_VENTAS_CATEGORIA = "SELECT p.categoria, SUM(c.cantidad) AS unidades, " +
                                                       "ROUND(SUM(c.cantidad * p.precio * (1 - p.descuento / 100)), 2) AS total " +
                                                       "FROM producto p JOIN contiene c ON c.cod_barras = p.cod_barras " +
                                                       "GROUP BY p.categoria ORDER BY total DESC";

    /**
     * Devuelve todos los productos
     * @return lista de productos
     */
    public List<Producto> getAll() throws SQLException {
        List<Producto> resultado = new ArrayList<>();
        Connection conn = ConnectionDB.getConnection();
        if (conn == null) {
            return resultado;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_GET_ALL)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Producto producto = new Producto(
                        rs.getString("cod_barras"),
                        rs.getString("nombre"),
                        rs.getString("categoria"),
                        rs.getInt("cantidad"),
                        rs.getDouble("peso"),
                        rs.getDouble("descuento"),
                        rs.getDouble("precio"));
                resultado.add(producto);
            }
        }
        return resultado;
    }

    /**
     * Busca un producto por su codigo de barras
     * @param codBarras Codigo de barras
     * @return el producto o null si no existe
     */
    public Producto getByID(String codBarras) throws SQLException {
        Producto resultado = null;
        Connection conn = ConnectionDB.getConnection();
        if (conn == null) {
            return resultado;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_GET_BY_ID)) {
            ps.setString(1, codBarras);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                resultado = new Producto(
                        rs.getString("cod_barras"),
                        rs.getString("nombre"),
                        rs.getString("categoria"),
                        rs.getInt("cantidad"),
                        rs.getDouble("peso"),
                        rs.getDouble("descuento"),
                        rs.getDouble("precio"));
            }
        }
        return resultado;
    }

    /**
     * Busca productos por nombre, precio maximo, stock minimo y categoria
     * @param nombre Texto que contiene el nombre
     * @param categoria Categoria o null para todas
     * @param precioMax Precio maximo
     * @param stockMin Stock minimo
     * @return lista de productos encontrados
     */
    public List<Producto> getByFiltro(String nombre, String categoria, double precioMax, int stockMin) throws SQLException {
        List<Producto> resultado = new ArrayList<>();
        Connection conn = ConnectionDB.getConnection();
        if (conn == null) {
            return resultado;
        }
        String sql = SQL_FILTRO;
        if (categoria != null) {
            sql = SQL_FILTRO_CATEGORIA;
        }
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + nombre + "%");
            ps.setDouble(2, precioMax);
            ps.setInt(3, stockMin);
            if (categoria != null) {
                ps.setString(4, categoria);
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Producto producto = new Producto(
                        rs.getString("cod_barras"),
                        rs.getString("nombre"),
                        rs.getString("categoria"),
                        rs.getInt("cantidad"),
                        rs.getDouble("peso"),
                        rs.getDouble("descuento"),
                        rs.getDouble("precio"));
                resultado.add(producto);
            }
        }
        return resultado;
    }

    /**
     * Devuelve las categorias que existen
     * @return lista de categorias
     */
    public List<String> getCategorias() throws SQLException {
        List<String> resultado = new ArrayList<>();
        Connection conn = ConnectionDB.getConnection();
        if (conn == null) {
            return resultado;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_CATEGORIAS)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                resultado.add(rs.getString("categoria"));
            }
        }
        return resultado;
    }

    /**
     * Unidades vendidas y dinero recaudado por cada producto (JOIN + GROUP BY)
     * @return lista de estadisticas
     */
    public List<Estadistica> getMasVendidos() throws SQLException {
        List<Estadistica> resultado = new ArrayList<>();
        Connection conn = ConnectionDB.getConnection();
        if (conn == null) {
            return resultado;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_MAS_VENDIDOS)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                resultado.add(new Estadistica(rs.getString("nombre"), rs.getInt("unidades"), rs.getDouble("total")));
            }
        }
        return resultado;
    }

    /**
     * Unidades vendidas y dinero recaudado por cada categoria (JOIN + GROUP BY)
     * @return lista de estadisticas
     */
    public List<Estadistica> getVentasPorCategoria() throws SQLException {
        List<Estadistica> resultado = new ArrayList<>();
        Connection conn = ConnectionDB.getConnection();
        if (conn == null) {
            return resultado;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_VENTAS_CATEGORIA)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                resultado.add(new Estadistica(rs.getString("categoria"), rs.getInt("unidades"), rs.getDouble("total")));
            }
        }
        return resultado;
    }

    /**
     * Inserta un producto nuevo
     * @param p Producto a guardar
     * @return true si se ha guardado
     */
    public boolean save(Producto p) throws SQLException {
        Connection conn = ConnectionDB.getConnection();
        if (conn == null) {
            return false;
        }
        if (getByID(p.getCodBarras()) != null) {
            throw new SQLException("Ya existe un producto con ese código de barras");
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_SAVE)) {
            ps.setString(1, p.getCodBarras());
            ps.setString(2, p.getNombre());
            ps.setString(3, p.getCategoria());
            ps.setInt(4, p.getCantidad());
            ps.setDouble(5, p.getPeso());
            ps.setDouble(6, p.getDescuento());
            ps.setDouble(7, p.getPrecio());
            if (ps.executeUpdate() == 0) {
                return false;
            }
        }
        return true;
    }

    /**
     * Modifica un producto
     * @param p Producto con los datos nuevos
     * @return true si se ha modificado
     */
    public boolean update(Producto p) throws SQLException {
        Connection conn = ConnectionDB.getConnection();
        if (conn == null) {
            return false;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getCategoria());
            ps.setInt(3, p.getCantidad());
            ps.setDouble(4, p.getPeso());
            ps.setDouble(5, p.getDescuento());
            ps.setDouble(6, p.getPrecio());
            ps.setString(7, p.getCodBarras());
            if (ps.executeUpdate() == 0) {
                return false;
            }
        }
        return true;
    }

    /**
     * Borra un producto si no aparece en ninguna compra
     * @param p Producto a borrar
     * @return true si se ha borrado
     */
    public boolean delete(Producto p) throws SQLException {
        Connection conn = ConnectionDB.getConnection();
        if (conn == null) {
            return false;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_EN_COMPRAS)) {
            ps.setString(1, p.getCodBarras());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                throw new SQLException("El producto aparece en alguna compra y no se puede borrar");
            }
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {
            ps.setString(1, p.getCodBarras());
            if (ps.executeUpdate() == 0) {
                return false;
            }
        }
        return true;
    }
}

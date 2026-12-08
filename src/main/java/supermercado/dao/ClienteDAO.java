package supermercado.dao;

import supermercado.dataAccess.ConnectionDB;
import supermercado.model.Cliente;
import supermercado.model.Estadistica;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO {
    private static final String SQL_GET_ALL = "SELECT * FROM cliente ORDER BY id";
    private static final String SQL_GET_BY_ID = "SELECT * FROM cliente WHERE id = ?";
    private static final String SQL_GET_BY_NOMBRE = "SELECT * FROM cliente WHERE nombre LIKE ? ORDER BY nombre";
    private static final String SQL_SAVE = "INSERT INTO cliente (nombre, edad, fecha_acceso) VALUES (?, ?, ?)";
    private static final String SQL_UPDATE = "UPDATE cliente SET nombre = ?, edad = ?, fecha_acceso = ? WHERE id = ?";
    private static final String SQL_DELETE = "DELETE FROM cliente WHERE id = ?";
    private static final String SQL_TIENE_COMPRAS = "SELECT * FROM compra WHERE id_cliente = ?";
    private static final String SQL_GET_BY_PRODUCTO = "SELECT DISTINCT cl.* FROM cliente cl " +
                                                      "JOIN compra co ON co.id_cliente = cl.id " +
                                                      "JOIN contiene c ON c.id_compra = co.id " +
                                                      "WHERE c.cod_barras = ? ORDER BY cl.nombre";
    private static final String SQL_GASTO_CLIENTES = "SELECT cl.nombre, COUNT(co.id) AS compras, COALESCE(SUM(co.precio), 0) AS total " +
                                                     "FROM cliente cl LEFT JOIN compra co ON co.id_cliente = cl.id " +
                                                     "GROUP BY cl.id, cl.nombre ORDER BY total DESC";

    /**
     * Devuelve todos los clientes
     * @return lista de clientes
     */
    public List<Cliente> getAll() throws SQLException {
        List<Cliente> resultado = new ArrayList<>();
        Connection conn = ConnectionDB.getConnection();
        if (conn == null) {
            return resultado;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_GET_ALL)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Cliente cliente = new Cliente(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getInt("edad"),
                        rs.getDate("fecha_acceso").toLocalDate());
                resultado.add(cliente);
            }
        }
        return resultado;
    }

    /**
     * Busca clientes cuyo nombre contiene el texto
     * @param nombre Texto a buscar
     * @return lista de clientes
     */
    public List<Cliente> getByNombre(String nombre) throws SQLException {
        List<Cliente> resultado = new ArrayList<>();
        Connection conn = ConnectionDB.getConnection();
        if (conn == null) {
            return resultado;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_GET_BY_NOMBRE)) {
            ps.setString(1, "%" + nombre + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Cliente cliente = new Cliente(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getInt("edad"),
                        rs.getDate("fecha_acceso").toLocalDate());
                resultado.add(cliente);
            }
        }
        return resultado;
    }

    /**
     * Clientes que han comprado un producto
     * @param codBarras Codigo de barras del producto
     * @return lista de clientes
     */
    public List<Cliente> getByProductoComprado(String codBarras) throws SQLException {
        List<Cliente> resultado = new ArrayList<>();
        Connection conn = ConnectionDB.getConnection();
        if (conn == null) {
            return resultado;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_GET_BY_PRODUCTO)) {
            ps.setString(1, codBarras);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Cliente cliente = new Cliente(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getInt("edad"),
                        rs.getDate("fecha_acceso").toLocalDate());
                resultado.add(cliente);
            }
        }
        return resultado;
    }

    /**
     * Busca un cliente por su id
     * @param id Id del cliente
     * @return el cliente o null si no existe
     */
    public Cliente getByID(int id) throws SQLException {
        Cliente resultado = null;
        Connection conn = ConnectionDB.getConnection();
        if (conn == null) {
            return resultado;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_GET_BY_ID)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                resultado = new Cliente(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getInt("edad"),
                        rs.getDate("fecha_acceso").toLocalDate());
            }
        }
        return resultado;
    }

    /**
     * Busca un cliente y carga tambien sus compras
     * @param id Id del cliente
     * @return el cliente con sus compras o null si no existe
     */
    public Cliente getByIDEager(int id) throws SQLException {
        Cliente resultado = getByID(id);
        if (resultado != null) {
            CompraDAO compraDAO = new CompraDAO();
            resultado.setCompras(compraDAO.getByCliente(id));
        }
        return resultado;
    }

    /**
     * Numero de compras y dinero gastado por cada cliente
     * @return lista de estadisticas
     */
    public List<Estadistica> getGastoPorCliente() throws SQLException {
        List<Estadistica> resultado = new ArrayList<>();
        Connection conn = ConnectionDB.getConnection();
        if (conn == null) {
            return resultado;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_GASTO_CLIENTES)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                resultado.add(new Estadistica(rs.getString("nombre"), rs.getInt("compras"), rs.getDouble("total")));
            }
        }
        return resultado;
    }

    /**
     * Inserta un cliente nuevo
     * @param c Cliente a guardar
     * @return true si se ha guardado
     */
    public boolean save(Cliente c) throws SQLException {
        Connection conn = ConnectionDB.getConnection();
        if (conn == null) {
            return false;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_SAVE)) {
            ps.setString(1, c.getNombre());
            ps.setInt(2, c.getEdad());
            ps.setDate(3, Date.valueOf(c.getFechaAcceso()));
            if (ps.executeUpdate() == 0) {
                return false;
            }
        }
        return true;
    }

    /**
     * Modifica un cliente
     * @param c Cliente con los datos nuevos
     * @return true si se ha modificado
     */
    public boolean update(Cliente c) throws SQLException {
        Connection conn = ConnectionDB.getConnection();
        if (conn == null) {
            return false;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {
            ps.setString(1, c.getNombre());
            ps.setInt(2, c.getEdad());
            ps.setDate(3, Date.valueOf(c.getFechaAcceso()));
            ps.setInt(4, c.getId());
            if (ps.executeUpdate() == 0) {
                return false;
            }
        }
        return true;
    }

    /**
     * Borra un cliente si no tiene compras
     * @param c Cliente a borrar
     * @return true si se ha borrado
     */
    public boolean delete(Cliente c) throws SQLException {
        Connection conn = ConnectionDB.getConnection();
        if (conn == null) {
            return false;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_TIENE_COMPRAS)) {
            ps.setInt(1, c.getId());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                throw new SQLException("El cliente tiene compras. Borra antes sus compras");
            }
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {
            ps.setInt(1, c.getId());
            if (ps.executeUpdate() == 0) {
                return false;
            }
        }
        return true;
    }
}

package supermercado.dao;

import supermercado.dataAccess.ConnectionDB;
import supermercado.model.Cliente;
import supermercado.model.Compra;
import supermercado.model.LineaCompra;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CompraDAO {
    private static final String SQL_GET_ALL = "SELECT co.*, cl.nombre, cl.edad, cl.fecha_acceso FROM compra co " +
                                              "JOIN cliente cl ON cl.id = co.id_cliente ORDER BY co.fecha DESC";
    private static final String SQL_GET_BY_ID = "SELECT co.*, cl.nombre, cl.edad, cl.fecha_acceso FROM compra co " +
                                                "JOIN cliente cl ON cl.id = co.id_cliente WHERE co.id = ?";
    private static final String SQL_GET_BY_CLIENTE = "SELECT co.*, cl.nombre, cl.edad, cl.fecha_acceso FROM compra co " +
                                                     "JOIN cliente cl ON cl.id = co.id_cliente WHERE co.id_cliente = ? ORDER BY co.fecha DESC";
    private static final String SQL_GET_BY_FILTRO = "SELECT co.*, cl.nombre, cl.edad, cl.fecha_acceso FROM compra co " +
                                                    "JOIN cliente cl ON cl.id = co.id_cliente " +
                                                    "WHERE co.fecha BETWEEN ? AND ? AND co.empleado LIKE ? AND co.precio >= ? " +
                                                    "ORDER BY co.fecha DESC";
    private static final String SQL_SAVE = "INSERT INTO compra (id_cliente, numero_caja, empleado, fecha, precio) VALUES (?, ?, ?, ?, ?)";
    private static final String SQL_SAVE_LINEA = "INSERT INTO contiene (cod_barras, id_compra, cantidad) VALUES (?, ?, ?)";
    private static final String SQL_RESTAR_STOCK = "UPDATE producto SET cantidad = cantidad - ? WHERE cod_barras = ? AND cantidad >= ?";
    private static final String SQL_SUMAR_STOCK = "UPDATE producto SET cantidad = cantidad + ? WHERE cod_barras = ?";
    private static final String SQL_UPDATE = "UPDATE compra SET id_cliente = ?, numero_caja = ?, empleado = ?, fecha = ? WHERE id = ?";
    private static final String SQL_DELETE = "DELETE FROM compra WHERE id = ?";

    /**
     * Devuelve todas las compras con su cliente
     * @return lista de compras
     */
    public List<Compra> getAll() throws SQLException {
        List<Compra> resultado = new ArrayList<>();
        Connection conn = ConnectionDB.getConnection();
        if (conn == null) {
            return resultado;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_GET_ALL)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Cliente cliente = new Cliente(rs.getInt("id_cliente"), rs.getString("nombre"),
                        rs.getInt("edad"), rs.getDate("fecha_acceso").toLocalDate());
                Compra compra = new Compra(rs.getInt("id"), cliente, rs.getInt("numero_caja"),
                        rs.getString("empleado"), rs.getDate("fecha").toLocalDate(), rs.getDouble("precio"));
                resultado.add(compra);
            }
        }
        return resultado;
    }

    /**
     * Devuelve las compras de un cliente
     * @param idCliente Id del cliente
     * @return lista de compras del cliente
     */
    public List<Compra> getByCliente(int idCliente) throws SQLException {
        List<Compra> resultado = new ArrayList<>();
        Connection conn = ConnectionDB.getConnection();
        if (conn == null) {
            return resultado;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_GET_BY_CLIENTE)) {
            ps.setInt(1, idCliente);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Cliente cliente = new Cliente(rs.getInt("id_cliente"), rs.getString("nombre"),
                        rs.getInt("edad"), rs.getDate("fecha_acceso").toLocalDate());
                Compra compra = new Compra(rs.getInt("id"), cliente, rs.getInt("numero_caja"),
                        rs.getString("empleado"), rs.getDate("fecha").toLocalDate(), rs.getDouble("precio"));
                resultado.add(compra);
            }
        }
        return resultado;
    }

    /**
     * Busca compras entre dos fechas, por empleado y con un importe minimo
     * @param desde Fecha inicial
     * @param hasta Fecha final
     * @param empleado Texto que contiene el nombre del empleado
     * @param importeMin Importe minimo
     * @return lista de compras encontradas
     */
    public List<Compra> getByFiltro(LocalDate desde, LocalDate hasta, String empleado, double importeMin) throws SQLException {
        List<Compra> resultado = new ArrayList<>();
        Connection conn = ConnectionDB.getConnection();
        if (conn == null) {
            return resultado;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_GET_BY_FILTRO)) {
            ps.setDate(1, Date.valueOf(desde));
            ps.setDate(2, Date.valueOf(hasta));
            ps.setString(3, "%" + empleado + "%");
            ps.setDouble(4, importeMin);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Cliente cliente = new Cliente(rs.getInt("id_cliente"), rs.getString("nombre"),
                        rs.getInt("edad"), rs.getDate("fecha_acceso").toLocalDate());
                Compra compra = new Compra(rs.getInt("id"), cliente, rs.getInt("numero_caja"),
                        rs.getString("empleado"), rs.getDate("fecha").toLocalDate(), rs.getDouble("precio"));
                resultado.add(compra);
            }
        }
        return resultado;
    }

    /**
     * Busca una compra por su id
     * @param id Id de la compra
     * @return la compra o null si no existe
     */
    public Compra getByID(int id) throws SQLException {
        Compra resultado = null;
        Connection conn = ConnectionDB.getConnection();
        if (conn == null) {
            return resultado;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_GET_BY_ID)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Cliente cliente = new Cliente(rs.getInt("id_cliente"), rs.getString("nombre"),
                        rs.getInt("edad"), rs.getDate("fecha_acceso").toLocalDate());
                resultado = new Compra(rs.getInt("id"), cliente, rs.getInt("numero_caja"),
                        rs.getString("empleado"), rs.getDate("fecha").toLocalDate(), rs.getDouble("precio"));
            }
        }
        return resultado;
    }

    /**
     * Busca una compra y carga tambien sus productos
     * @param id Id de la compra
     * @return la compra con sus lineas o null si no existe
     */
    public Compra getByIDEager(int id) throws SQLException {
        Compra resultado = getByID(id);
        if (resultado != null) {
            LineaCompraDAO lineaDAO = new LineaCompraDAO();
            resultado.setLineas(lineaDAO.getByCompra(id));
        }
        return resultado;
    }

    /**
     * Guarda la compra, los productos y resta el stock y si falla algo se deshace el cambio
     * @param compra Compra con su cliente y sus productos
     * @return true si se ha guardado
     */
    public boolean save(Compra compra) throws SQLException {
        Connection conn = ConnectionDB.getConnection();
        if (conn == null) {
            return false;
        }
        compra.setPrecio(compra.calcularTotal());
        try {
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(SQL_SAVE, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, compra.getCliente().getId());
                ps.setInt(2, compra.getNumeroCaja());
                ps.setString(3, compra.getEmpleado());
                ps.setDate(4, Date.valueOf(compra.getFecha()));
                ps.setDouble(5, compra.getPrecio());
                ps.executeUpdate();
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    compra.setId(rs.getInt(1));
                }
            }

            for (LineaCompra linea : compra.getLineas()) {
                try (PreparedStatement ps = conn.prepareStatement(SQL_RESTAR_STOCK)) {
                    ps.setInt(1, linea.getCantidad());
                    ps.setString(2, linea.getProducto().getCodBarras());
                    ps.setInt(3, linea.getCantidad());
                    if (ps.executeUpdate() == 0) {
                        throw new SQLException("No hay stock suficiente de " + linea.getNombreProducto());
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(SQL_SAVE_LINEA)) {
                    ps.setString(1, linea.getProducto().getCodBarras());
                    ps.setInt(2, compra.getId());
                    ps.setInt(3, linea.getCantidad());
                    ps.executeUpdate();
                }
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    /**
     * Modifica los datos de una compra
     * @param compra Compra con los datos nuevos
     * @return true si se ha modificado
     */
    public boolean update(Compra compra) throws SQLException {
        Connection conn = ConnectionDB.getConnection();
        if (conn == null) {
            return false;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {
            ps.setInt(1, compra.getCliente().getId());
            ps.setInt(2, compra.getNumeroCaja());
            ps.setString(3, compra.getEmpleado());
            ps.setDate(4, Date.valueOf(compra.getFecha()));
            ps.setInt(5, compra.getId());
            if (ps.executeUpdate() == 0) {
                return false;
            }
        }
        return true;
    }

    /**
     * Devuelve el stock de los productos y borra la compra
     * @param compra Compra a borrar
     * @return true si se ha borrado
     */
    public boolean delete(Compra compra) throws SQLException {
        Connection conn = ConnectionDB.getConnection();
        if (conn == null) {
            return false;
        }
        LineaCompraDAO lineaDAO = new LineaCompraDAO();
        List<LineaCompra> lineas = lineaDAO.getByCompra(compra.getId());
        try {
            conn.setAutoCommit(false);

            for (LineaCompra linea : lineas) {
                try (PreparedStatement ps = conn.prepareStatement(SQL_SUMAR_STOCK)) {
                    ps.setInt(1, linea.getCantidad());
                    ps.setString(2, linea.getProducto().getCodBarras());
                    ps.executeUpdate();
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {
                ps.setInt(1, compra.getId());
                ps.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }
}

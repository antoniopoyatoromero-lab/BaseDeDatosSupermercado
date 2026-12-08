package supermercado.dao;

import supermercado.dataAccess.ConnectionDB;
import supermercado.model.LineaCompra;
import supermercado.model.Producto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LineaCompraDAO {
    private static final String SQL_GET_BY_COMPRA = "SELECT c.id, c.id_compra, c.cantidad AS unidades, p.* " +
                                                    "FROM contiene c JOIN producto p ON p.cod_barras = c.cod_barras " +
                                                    "WHERE c.id_compra = ? ORDER BY p.nombre";

    /**
     * Devuelve los productos de una compra
     * @param idCompra Id de la compra
     * @return lista de lineas de la compra
     */
    public List<LineaCompra> getByCompra(int idCompra) throws SQLException {
        List<LineaCompra> resultado = new ArrayList<>();
        Connection conn = ConnectionDB.getConnection();
        if (conn == null) {
            return resultado;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_GET_BY_COMPRA)) {
            ps.setInt(1, idCompra);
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
                LineaCompra linea = new LineaCompra(
                        rs.getInt("id"),
                        producto,
                        rs.getInt("id_compra"),
                        rs.getInt("unidades"));
                resultado.add(linea);
            }
        }
        return resultado;
    }
}

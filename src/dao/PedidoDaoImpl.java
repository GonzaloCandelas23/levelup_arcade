package dao;

import model.DetallePedido;
import model.Pedido;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class PedidoDaoImpl implements PedidoDAOInterface {

    @Override
    public Pedido obtenerPorId(int idPedido) {
        String sql = "SELECT * FROM pedidos WHERE id_pedido = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, idPedido);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapearPedido(resultSet);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener pedido: " + e.getMessage());
        }

        return null;
    }

    @Override
    public List<Pedido> obtenerTodos() {
        List<Pedido> pedidos = new ArrayList<>();
        String sql = "SELECT * FROM pedidos ORDER BY fecha_pedido DESC, id_pedido DESC";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                pedidos.add(mapearPedido(resultSet));
            }
        } catch (SQLException e) {
            System.err.println("Error al listar pedidos: " + e.getMessage());
        }

        return pedidos;
    }

    @Override
    public List<DetallePedido> obtenerDetallesPorPedido(int idPedido) {
        List<DetallePedido> detalles = new ArrayList<>();
        String sql = "SELECT * FROM detalle_pedido WHERE id_pedido = ? ORDER BY id_detalle ASC";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, idPedido);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    detalles.add(mapearDetalle(resultSet));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al listar detalles del pedido: " + e.getMessage());
        }

        return detalles;
    }

    private Pedido mapearPedido(ResultSet resultSet) throws SQLException {
        Pedido pedido = new Pedido();
        pedido.setIdPedido(resultSet.getInt("id_pedido"));

        Timestamp fechaPedido = resultSet.getTimestamp("fecha_pedido");
        if (fechaPedido != null) {
            pedido.setFechaPedido(fechaPedido.toLocalDateTime());
        }

        pedido.setEstado(resultSet.getString("estado"));

        BigDecimal total = resultSet.getBigDecimal("total");
        if (total != null) {
            pedido.setTotal(total);
        }

        pedido.setIdUsuario(resultSet.getInt("id_usuario"));

        int idCliente = resultSet.getInt("id_cliente");
        pedido.setIdCliente(resultSet.wasNull() ? null : idCliente);

        int idEmpleado = resultSet.getInt("id_empleado");
        pedido.setIdEmpleado(resultSet.wasNull() ? null : idEmpleado);
        return pedido;
    }

    private DetallePedido mapearDetalle(ResultSet resultSet) throws SQLException {
        DetallePedido detalle = new DetallePedido();
        detalle.setIdDetalle(resultSet.getInt("id_detalle"));
        detalle.setIdPedido(resultSet.getInt("id_pedido"));
        detalle.setIdProducto(resultSet.getInt("id_producto"));
        detalle.setCantidad(resultSet.getInt("cantidad"));
        detalle.setPrecioUnitario(resultSet.getBigDecimal("precio_unitario"));
        detalle.setSubtotal(resultSet.getBigDecimal("subtotal"));
        return detalle;
    }
}

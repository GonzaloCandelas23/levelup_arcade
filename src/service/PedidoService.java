package service;

import dao.DatabaseConnection;
import model.LineaPedidoInput;
import model.Pedido;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public class PedidoService {

    public String crearPedido(int idUsuario, Integer idCliente, List<LineaPedidoInput> lineas) {
        if (lineas == null || lineas.isEmpty()) {
            return "Debes indicar al menos una línea de pedido.";
        }

        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);

            try {
                int idPedido = insertarPedido(connection, idUsuario, idCliente);
                BigDecimal total = BigDecimal.ZERO;

                for (LineaPedidoInput linea : lineas) {
                    if (linea.getCantidad() <= 0) {
                        throw new IllegalArgumentException("La cantidad debe ser mayor que 0 para el producto " + linea.getIdProducto() + ".");
                    }

                    ProductoStock producto = obtenerProductoParaPedido(connection, linea.getIdProducto());
                    if (producto == null) {
                        throw new IllegalArgumentException("No existe el producto con ID " + linea.getIdProducto() + ".");
                    }

                    if (producto.stock < linea.getCantidad()) {
                        throw new IllegalArgumentException(
                                "Stock insuficiente para '" + producto.nombre + "'. Disponible: " + producto.stock + ", solicitado: " + linea.getCantidad() + "."
                        );
                    }

                    insertarDetalle(connection, idPedido, linea.getIdProducto(), linea.getCantidad(), producto.precio);
                    actualizarStock(connection, linea.getIdProducto(), producto.stock - linea.getCantidad());

                    BigDecimal subtotal = producto.precio.multiply(BigDecimal.valueOf(linea.getCantidad()));
                    total = total.add(subtotal);
                }

                actualizarTotal(connection, idPedido, total);
                connection.commit();
                return "Pedido creado correctamente con ID " + idPedido + " y total " + total.setScale(2, RoundingMode.HALF_UP) + " €.";
            } catch (Exception e) {
                connection.rollback();
                return "No se pudo crear el pedido: " + e.getMessage();
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException e) {
            return "Error de base de datos al crear el pedido: " + e.getMessage();
        }
    }

    private int insertarPedido(Connection connection, int idUsuario, Integer idCliente) throws SQLException {
        String sql = "INSERT INTO pedidos (estado, total, id_usuario, id_cliente, id_empleado) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, "PENDIENTE");
            statement.setBigDecimal(2, BigDecimal.ZERO);
            statement.setInt(3, idUsuario);

            if (idCliente == null || idCliente <= 0) {
                statement.setNull(4, java.sql.Types.INTEGER);
            } else {
                statement.setInt(4, idCliente);
            }

            statement.setNull(5, java.sql.Types.INTEGER);
            statement.executeUpdate();

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
            }
        }

        throw new SQLException("No se pudo obtener el ID del pedido creado.");
    }

    private ProductoStock obtenerProductoParaPedido(Connection connection, int idProducto) throws SQLException {
        String sql = "SELECT nombre, precio, stock FROM productos WHERE id_producto = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idProducto);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    ProductoStock producto = new ProductoStock();
                    producto.nombre = resultSet.getString("nombre");
                    producto.precio = resultSet.getBigDecimal("precio");
                    producto.stock = resultSet.getInt("stock");
                    return producto;
                }
            }
        }

        return null;
    }

    private void insertarDetalle(Connection connection, int idPedido, int idProducto, int cantidad, BigDecimal precioUnitario) throws SQLException {
        String sql = "INSERT INTO detalle_pedido (id_pedido, id_producto, cantidad, precio_unitario) VALUES (?, ?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idPedido);
            statement.setInt(2, idProducto);
            statement.setInt(3, cantidad);
            statement.setBigDecimal(4, precioUnitario);
            statement.executeUpdate();
        }
    }

    private void actualizarStock(Connection connection, int idProducto, int nuevoStock) throws SQLException {
        String sql = "UPDATE productos SET stock = ? WHERE id_producto = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, nuevoStock);
            statement.setInt(2, idProducto);
            statement.executeUpdate();
        }
    }

    private void actualizarTotal(Connection connection, int idPedido, BigDecimal total) throws SQLException {
        String sql = "UPDATE pedidos SET total = ? WHERE id_pedido = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBigDecimal(1, total.setScale(2, RoundingMode.HALF_UP));
            statement.setInt(2, idPedido);
            statement.executeUpdate();
        }
    }

    public Pedido construirPedidoVisual(int idPedido) {
        Pedido pedido = new Pedido();
        pedido.setIdPedido(idPedido);
        pedido.setEstado("PENDIENTE");
        pedido.setTotal(BigDecimal.ZERO);
        return pedido;
    }

    private static class ProductoStock {
        private String nombre;
        private BigDecimal precio;
        private int stock;
    }
}

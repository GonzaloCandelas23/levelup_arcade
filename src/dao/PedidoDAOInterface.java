package dao;

import model.DetallePedido;
import model.Pedido;

import java.util.List;

public interface PedidoDAOInterface {
    Pedido obtenerPorId(int idPedido);
    List<Pedido> obtenerTodos();
    List<DetallePedido> obtenerDetallesPorPedido(int idPedido);
}

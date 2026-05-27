package dao;

import model.Producto;

import java.util.List;

public interface ProductoDAOInterface {
    boolean crear(Producto producto);
    Producto obtenerPorId(int idProducto);
    List<Producto> obtenerTodos();
    boolean eliminar(int idProducto);
}

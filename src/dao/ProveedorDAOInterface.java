package dao;

import model.Proveedor;

import java.util.List;

public interface ProveedorDAOInterface {
    boolean crear(Proveedor proveedor);
    Proveedor obtenerPorId(int idProveedor);
    List<Proveedor> obtenerTodos();
    boolean eliminar(int idProveedor);
}

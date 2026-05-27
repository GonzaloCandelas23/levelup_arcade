package dao;

import model.Cliente;

import java.util.List;

public interface ClienteDAOInterface {
    boolean crear(Cliente cliente);
    Cliente obtenerPorId(int idCliente);
    List<Cliente> obtenerTodos();
    boolean actualizar(Cliente cliente);
    boolean eliminar(int idCliente);
}

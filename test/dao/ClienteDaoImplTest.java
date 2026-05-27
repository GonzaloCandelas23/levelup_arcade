package test.dao;

import dao.ClienteDaoImpl;
import model.Cliente;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ClienteDaoImplTest {

    private final ClienteDaoImpl clienteDao = new ClienteDaoImpl();
    private final List<Integer> idsParaBorrar = new ArrayList<>();

    @AfterEach
    void limpiar() throws SQLException {
        for (Integer id : idsParaBorrar) {
            test.support.TestDataHelper.deleteById("clientes", "id_cliente", id);
        }
        idsParaBorrar.clear();
    }

    @Test
    void crearYObtenerCliente() {
        String token = UUID.randomUUID().toString().substring(0, 8);
        Cliente cliente = new Cliente("Cliente " + token, "cliente_" + token + "@test.com", "600123123");

        boolean creado = clienteDao.crear(cliente);
        Assertions.assertTrue(creado);

        Cliente recuperado = clienteDao.obtenerTodos().stream()
                .filter(c -> ("cliente_" + token + "@test.com").equals(c.getEmail()))
                .findFirst()
                .orElse(null);

        Assertions.assertNotNull(recuperado);
        idsParaBorrar.add(recuperado.getIdCliente());
        Assertions.assertEquals("Cliente " + token, recuperado.getNombre());
    }

    @Test
    void eliminarClienteExistente() {
        String token = UUID.randomUUID().toString().substring(0, 8);
        Cliente cliente = new Cliente("Cliente " + token, "borrar_" + token + "@test.com", "600999999");
        Assertions.assertTrue(clienteDao.crear(cliente));

        Cliente recuperado = clienteDao.obtenerTodos().stream()
                .filter(c -> ("borrar_" + token + "@test.com").equals(c.getEmail()))
                .findFirst()
                .orElse(null);

        Assertions.assertNotNull(recuperado);
        boolean eliminado = clienteDao.eliminar(recuperado.getIdCliente());
        Assertions.assertTrue(eliminado);
        Assertions.assertNull(clienteDao.obtenerPorId(recuperado.getIdCliente()));
    }
}

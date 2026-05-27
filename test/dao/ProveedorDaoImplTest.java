package test.dao;

import dao.ProveedorDaoImpl;
import model.Proveedor;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.UUID;

public class ProveedorDaoImplTest {

    private final ProveedorDaoImpl proveedorDao = new ProveedorDaoImpl();

    @Test
    void crearProveedorYListarlo() throws SQLException {
        String token = UUID.randomUUID().toString().substring(0, 8);
        Proveedor proveedor = new Proveedor("Proveedor " + token, "prov_" + token + "@test.com", "Calle Test", "600111222");

        Assertions.assertTrue(proveedorDao.crear(proveedor));

        Proveedor recuperado = proveedorDao.obtenerTodos().stream()
                .filter(p -> ("prov_" + token + "@test.com").equals(p.getEmail()))
                .findFirst()
                .orElse(null);

        Assertions.assertNotNull(recuperado);
        Assertions.assertTrue(proveedorDao.eliminar(recuperado.getIdProveedor()));
    }
}

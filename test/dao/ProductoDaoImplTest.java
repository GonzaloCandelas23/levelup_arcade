package test.dao;

import dao.ProductoDaoImpl;
import model.Producto;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import test.support.TestDataHelper;

import java.math.BigDecimal;
import java.sql.SQLException;

public class ProductoDaoImplTest {

    private final ProductoDaoImpl productoDao = new ProductoDaoImpl();

    @Test
    void crearProductoYRecuperarlo() throws SQLException {
        int idCategoria = TestDataHelper.ensureCategoriaTest();
        int idProveedor = TestDataHelper.ensureProveedorTest();

        Producto producto = new Producto("Producto Test", "Descripción test", new BigDecimal("19.99"), 8, idCategoria, idProveedor);
        Assertions.assertTrue(productoDao.crear(producto));

        Producto recuperado = productoDao.obtenerTodos().stream()
                .filter(p -> "Producto Test".equals(p.getNombre()) && p.getIdProveedor() == idProveedor)
                .reduce((first, second) -> second)
                .orElse(null);

        Assertions.assertNotNull(recuperado);
        Assertions.assertEquals(new BigDecimal("19.99"), recuperado.getPrecio());

        Assertions.assertTrue(productoDao.eliminar(recuperado.getIdProducto()));
        TestDataHelper.deleteById("proveedores", "id_proveedor", idProveedor);
        TestDataHelper.deleteById("categorias", "id_categoria", idCategoria);
    }
}

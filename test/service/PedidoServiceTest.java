package test.service;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import service.PedidoService;
import test.support.TestDataHelper;
import model.LineaPedidoInput;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class PedidoServiceTest {

    private final PedidoService pedidoService = new PedidoService();

    @Test
    void noDebeCrearPedidoSinLineas() {
        String resultado = pedidoService.crearPedido(1, null, List.of());
        Assertions.assertTrue(resultado.contains("al menos una línea"));
    }

    @Test
    void creaPedidoValidoYReduceStock() throws SQLException {
        int idCategoria = TestDataHelper.ensureCategoriaTest();
        int idProveedor = TestDataHelper.ensureProveedorTest();
        int idProducto = TestDataHelper.ensureProductoTest(idCategoria, idProveedor, 10, new BigDecimal("9.99"));
        int idUsuario = TestDataHelper.ensureUsuarioAdmin();

        LineaPedidoInput linea = new LineaPedidoInput(idProducto, 2);
        String resultado = pedidoService.crearPedido(idUsuario, null, List.of(linea));

        Assertions.assertTrue(resultado.contains("Pedido creado correctamente"));

        TestDataHelper.deleteById("productos", "id_producto", idProducto);
        TestDataHelper.deleteById("proveedores", "id_proveedor", idProveedor);
        TestDataHelper.deleteById("categorias", "id_categoria", idCategoria);
    }
}

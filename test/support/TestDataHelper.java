package test.support;

import dao.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

public class TestDataHelper {

    private TestDataHelper() {
    }

    public static String uniqueText(String prefix) {
        return prefix + "_" + UUID.randomUUID().toString().replace("-", "").substring(0, 8);
    }

    public static int ensureCategoriaTest() throws SQLException {
        String nombre = uniqueText("categoria_test");
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO categorias (nombre, descripcion) VALUES (?, ?)",
                     PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nombre);
            ps.setString(2, "Categoría de prueba automática");
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public static int ensureProveedorTest() throws SQLException {
        String token = uniqueText("proveedor");
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO proveedores (nombre, email, direccion, telefono) VALUES (?, ?, ?, ?)",
                     PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, token);
            ps.setString(2, token + "@test.com");
            ps.setString(3, "Dirección test");
            ps.setString(4, "600111222");
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public static int ensureUsuarioAdmin() throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT id_usuario FROM usuarios WHERE username = 'admin' LIMIT 1");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        throw new SQLException("No existe el usuario admin para las pruebas.");
    }

    public static int ensureClienteTest() throws SQLException {
        String token = uniqueText("cliente");
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO clientes (nombre, email, telefono) VALUES (?, ?, ?)",
                     PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, token);
            ps.setString(2, token + "@test.com");
            ps.setString(3, "611222333");
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public static int ensureProductoTest(int idCategoria, int idProveedor, int stock, BigDecimal precio) throws SQLException {
        String token = uniqueText("producto");
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO productos (nombre, descripcion, precio, stock, id_categoria, id_proveedor) VALUES (?, ?, ?, ?, ?, ?)",
                     PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, token);
            ps.setString(2, "Producto de prueba automática");
            ps.setBigDecimal(3, precio);
            ps.setInt(4, stock);
            ps.setInt(5, idCategoria);
            ps.setInt(6, idProveedor);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public static void deleteById(String table, String idColumn, int id) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM " + table + " WHERE " + idColumn + " = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}

package dao;

import model.Proveedor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProveedorDaoImpl implements ProveedorDAOInterface {

    @Override
    public boolean crear(Proveedor proveedor) {
        String sql = "INSERT INTO proveedores (nombre, email, direccion, telefono) VALUES (?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, proveedor.getNombre());
            statement.setString(2, proveedor.getEmail());
            statement.setString(3, proveedor.getDireccion());
            statement.setString(4, proveedor.getTelefono());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al crear proveedor: " + e.getMessage());
            return false;
        }
    }

    @Override
    public Proveedor obtenerPorId(int idProveedor) {
        String sql = "SELECT * FROM proveedores WHERE id_proveedor = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, idProveedor);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapRow(resultSet);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar proveedor: " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<Proveedor> obtenerTodos() {
        String sql = "SELECT * FROM proveedores ORDER BY id_proveedor";
        List<Proveedor> proveedores = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                proveedores.add(mapRow(resultSet));
            }
        } catch (SQLException e) {
            System.err.println("Error al listar proveedores: " + e.getMessage());
        }
        return proveedores;
    }

    @Override
    public boolean eliminar(int idProveedor) {
        String sql = "DELETE FROM proveedores WHERE id_proveedor = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, idProveedor);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al eliminar proveedor: " + e.getMessage());
            return false;
        }
    }

    private Proveedor mapRow(ResultSet resultSet) throws SQLException {
        return new Proveedor(
                resultSet.getInt("id_proveedor"),
                resultSet.getString("nombre"),
                resultSet.getString("email"),
                resultSet.getString("direccion"),
                resultSet.getString("telefono")
        );
    }
}

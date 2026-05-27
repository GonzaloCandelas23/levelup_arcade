package util;

import dao.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class SetupDatos {

	private SetupDatos() {
	}

	public static void inicializarDatos() {
		insertarRolesSiNoExisten();
		insertarAdminSiNoExiste();
		insertarCategoriasBase();
		insertarProveedorDemo();
	}

	private static void insertarRolesSiNoExisten() {
		String sql = "INSERT INTO roles (nombre_rol) SELECT ? WHERE NOT EXISTS (SELECT 1 FROM roles WHERE nombre_rol = ?)";

		try (Connection connection = DatabaseConnection.getConnection()) {
			insertarRol(connection, sql, "ADMINISTRADOR");
			insertarRol(connection, sql, "EMPLEADO");
		} catch (SQLException e) {
			System.err.println("Error inicializando roles: " + e.getMessage());
		}
	}

	private static void insertarRol(Connection connection, String sql, String rol) throws SQLException {
		try (PreparedStatement statement = connection.prepareStatement(sql)) {
			statement.setString(1, rol);
			statement.setString(2, rol);
			statement.executeUpdate();
		}
	}

	private static void insertarAdminSiNoExiste() {
		String comprobarRol = "SELECT id_rol FROM roles WHERE nombre_rol = 'ADMINISTRADOR' LIMIT 1";
		String insertarUsuario = "INSERT INTO usuarios (username, password, id_rol) SELECT ?, ?, ? WHERE NOT EXISTS (SELECT 1 FROM usuarios WHERE username = ?)";

		try (Connection connection = DatabaseConnection.getConnection();
				PreparedStatement rolStatement = connection.prepareStatement(comprobarRol);
				ResultSet resultSet = rolStatement.executeQuery()) {

			if (resultSet.next()) {
				int idRolAdmin = resultSet.getInt("id_rol");
				try (PreparedStatement insertStatement = connection.prepareStatement(insertarUsuario)) {
					insertStatement.setString(1, "admin");
					insertStatement.setString(2, "admin123");
					insertStatement.setInt(3, idRolAdmin);
					insertStatement.setString(4, "admin");
					insertStatement.executeUpdate();
				}
			}
		} catch (SQLException e) {
			System.err.println("Error inicializando usuario administrador: " + e.getMessage());
		}
	}

	private static void insertarCategoriasBase() {
		String sql = "INSERT INTO categorias (nombre, descripcion) SELECT ?, ? WHERE NOT EXISTS (SELECT 1 FROM categorias WHERE nombre = ?)";

		try (Connection connection = DatabaseConnection.getConnection()) {
			insertarCategoria(connection, sql, "Videojuegos", "Categoría por defecto para juegos");
			insertarCategoria(connection, sql, "Merchandising", "Categoría por defecto para merchandising");
		} catch (SQLException e) {
			System.err.println("Error inicializando categorías: " + e.getMessage());
		}
	}

	private static void insertarCategoria(Connection connection, String sql, String nombre, String descripcion)
			throws SQLException {
		try (PreparedStatement statement = connection.prepareStatement(sql)) {
			statement.setString(1, nombre);
			statement.setString(2, descripcion);
			statement.setString(3, nombre);
			statement.executeUpdate();
		}
	}

	private static void insertarProveedorDemo() {
		String sql = "INSERT INTO proveedores (nombre, email, direccion, telefono) SELECT ?, ?, ?, ? WHERE NOT EXISTS (SELECT 1 FROM proveedores WHERE email = ?)";

		try (Connection connection = DatabaseConnection.getConnection();
				PreparedStatement statement = connection.prepareStatement(sql)) {
			statement.setString(1, "Proveedor Demo");
			statement.setString(2, "demo@proveedor.com");
			statement.setString(3, "Madrid");
			statement.setString(4, "600000000");
			statement.setString(5, "demo@proveedor.com");
			statement.executeUpdate();
		} catch (SQLException e) {
			System.err.println("Error inicializando proveedor demo: " + e.getMessage());
		}
	}
}

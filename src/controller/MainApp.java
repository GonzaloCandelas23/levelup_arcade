package controller;

import config.ConfigLoader;
import dao.ClienteDAOInterface;
import dao.ClienteDaoImpl;
import dao.PedidoDAOInterface;
import dao.PedidoDaoImpl;
import dao.ProductoDAOInterface;
import dao.ProductoDaoImpl;
import dao.ProveedorDAOInterface;
import dao.ProveedorDaoImpl;
import dao.UsuarioDAOInterface;
import dao.UsuarioDaoImpl;
import model.Cliente;
import model.DetallePedido;
import model.LineaPedidoInput;
import model.Pedido;
import model.Producto;
import model.Proveedor;
import model.Usuario;
import service.LlmService;
import service.PedidoService;
import util.SetupDatos;
import view.InterfazConsola;

import java.util.List;

public class MainApp {

	public static void main(String[] args) {
		ConfigLoader.load();
		SetupDatos.inicializarDatos();

		InterfazConsola vista = new InterfazConsola();
		UsuarioDAOInterface usuarioDAO = new UsuarioDaoImpl();
		ClienteDAOInterface clienteDAO = new ClienteDaoImpl();
		ProveedorDAOInterface proveedorDAO = new ProveedorDaoImpl();
		ProductoDAOInterface productoDAO = new ProductoDaoImpl();
		PedidoDAOInterface pedidoDAO = new PedidoDaoImpl();
		PedidoService pedidoService = new PedidoService();
		LlmService llmService = new LlmService();

		String appName = ConfigLoader.get("app.name", "LevelUp Arcade");
		String version = ConfigLoader.get("app.version", "1.0.0");

		vista.mostrarBienvenida(appName, version);

		while (true) {
			String[] credenciales = vista.solicitarLogin();
			if ("salir".equalsIgnoreCase(credenciales[0])) {
				vista.mostrarMensaje("Cerrando aplicación...");
				break;
			}

			Usuario usuario = usuarioDAO.login(credenciales[0], credenciales[1]);
			if (usuario == null) {
				vista.mostrarMensaje("Credenciales incorrectas.");
				continue;
			}

			vista.mostrarMensaje("Bienvenido, " + usuario.getUsername() + ".");
			boolean sesionActiva = true;

			while (sesionActiva) {
				int opcion = vista.mostrarMenuPrincipal();
				switch (opcion) {
				case 1:
					gestionarInventario(vista, productoDAO);
					break;
				case 2:
					gestionarClientes(vista, clienteDAO);
					break;
				case 3:
					gestionarProveedores(vista, proveedorDAO);
					break;
				case 4:
					gestionarPedidos(vista, pedidoDAO, productoDAO, pedidoService, usuario);
					break;
				case 5:
					gestionarIA(vista, llmService);
					break;
				case 6:
					vista.mostrarMensaje("Sesión cerrada.");
					sesionActiva = false;
					break;
				default:
					vista.mostrarMensaje("Opción no válida.");
				}
			}
		}
	}

	private static void gestionarInventario(InterfazConsola vista, ProductoDAOInterface productoDAO) {
		int opcion;
		do {
			opcion = vista.mostrarSubmenu("Inventario");
			switch (opcion) {
			case 1:
				Producto producto = vista.solicitarDatosProducto();
				boolean creado = productoDAO.crear(producto);
				vista.mostrarMensaje(creado ? "Producto añadido correctamente." : "No se pudo añadir el producto.");
				break;
			case 2:
				int idEliminar = vista.solicitarId("Introduce el ID del producto a eliminar: ");
				boolean eliminado = productoDAO.eliminar(idEliminar);
				vista.mostrarMensaje(
						eliminado ? "Producto eliminado correctamente." : "No se pudo eliminar el producto.");
				break;
			case 3:
				List<Producto> productos = productoDAO.obtenerTodos();
				vista.mostrarProductos(productos);
				break;
			case 0:
				break;
			default:
				vista.mostrarMensaje("Opción no válida.");
			}
		} while (opcion != 0);
	}

	private static void gestionarClientes(InterfazConsola vista, ClienteDAOInterface clienteDAO) {
		int opcion;
		do {
			opcion = vista.mostrarSubmenu("Clientes");
			switch (opcion) {
			case 1:
				Cliente cliente = vista.solicitarDatosCliente();
				boolean creado = clienteDAO.crear(cliente);
				vista.mostrarMensaje(creado ? "Cliente añadido correctamente." : "No se pudo añadir el cliente.");
				break;
			case 2:
				int idEliminar = vista.solicitarId("Introduce el ID del cliente a eliminar: ");
				boolean eliminado = clienteDAO.eliminar(idEliminar);
				vista.mostrarMensaje(
						eliminado ? "Cliente eliminado correctamente." : "No se pudo eliminar el cliente.");
				break;
			case 3:
				List<Cliente> clientes = clienteDAO.obtenerTodos();
				vista.mostrarClientes(clientes);
				break;
			case 0:
				break;
			default:
				vista.mostrarMensaje("Opción no válida.");
			}
		} while (opcion != 0);
	}

	private static void gestionarProveedores(InterfazConsola vista, ProveedorDAOInterface proveedorDAO) {
		int opcion;
		do {
			opcion = vista.mostrarSubmenu("Proveedores");
			switch (opcion) {
			case 1:
				Proveedor proveedor = vista.solicitarDatosProveedor();
				boolean creado = proveedorDAO.crear(proveedor);
				vista.mostrarMensaje(creado ? "Proveedor añadido correctamente." : "No se pudo añadir el proveedor.");
				break;
			case 2:
				int idEliminar = vista.solicitarId("Introduce el ID del proveedor a eliminar: ");
				boolean eliminado = proveedorDAO.eliminar(idEliminar);
				vista.mostrarMensaje(
						eliminado ? "Proveedor eliminado correctamente." : "No se pudo eliminar el proveedor.");
				break;
			case 3:
				List<Proveedor> proveedores = proveedorDAO.obtenerTodos();
				vista.mostrarProveedores(proveedores);
				break;
			case 0:
				break;
			default:
				vista.mostrarMensaje("Opción no válida.");
			}
		} while (opcion != 0);
	}

	private static void gestionarPedidos(InterfazConsola vista, PedidoDAOInterface pedidoDAO,
			ProductoDAOInterface productoDAO, PedidoService pedidoService, Usuario usuario) {
		int opcion;
		do {
			opcion = vista.mostrarMenuPedidos();
			switch (opcion) {
			case 1:
				vista.mostrarMensaje("Productos disponibles para el pedido:");
				vista.mostrarProductos(productoDAO.obtenerTodos());
				Integer idCliente = vista.solicitarIdClienteOpcional();
				List<LineaPedidoInput> lineas = vista.solicitarLineasPedido();
				String resultado = pedidoService.crearPedido(usuario.getIdUsuario(), idCliente, lineas);
				vista.mostrarMensaje(resultado);
				break;
			case 2:
				List<Pedido> pedidos = pedidoDAO.obtenerTodos();
				vista.mostrarPedidos(pedidos);
				break;
			case 3:
				int idPedido = vista.solicitarId("Introduce el ID del pedido: ");
				Pedido pedido = pedidoDAO.obtenerPorId(idPedido);
				if (pedido == null) {
					vista.mostrarMensaje("No existe ningún pedido con ese ID.");
					break;
				}
				vista.mostrarMensaje(pedido.toString());
				List<DetallePedido> detalles = pedidoDAO.obtenerDetallesPorPedido(idPedido);
				vista.mostrarDetallesPedido(detalles);
				break;
			case 0:
				break;
			default:
				vista.mostrarMensaje("Opción no válida.");
			}
		} while (opcion != 0);
	}

	private static void gestionarIA(InterfazConsola vista, LlmService llmService) {
		int opcion;
		do {
			opcion = vista.mostrarMenuIA();
			switch (opcion) {
			case 1:
				String[] datosDescripcion = vista.solicitarDatosIAProducto();
				String descripcion = llmService.generarDescripcionProducto(datosDescripcion[0], datosDescripcion[1]);
				vista.mostrarMensaje("\nDescripción generada:\n" + descripcion);
				break;
			case 2:
				String[] datosCategoria = vista.solicitarDatosIAProducto();
				String categoria = llmService.sugerirCategoria(datosCategoria[0], datosCategoria[1]);
				vista.mostrarMensaje("\nCategoría sugerida:\n" + categoria);
				break;
			case 0:
				break;
			default:
				vista.mostrarMensaje("Opción no válida.");
			}
		} while (opcion != 0);
	}
}

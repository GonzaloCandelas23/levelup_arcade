package view;

import model.Cliente;
import model.DetallePedido;
import model.LineaPedidoInput;
import model.Pedido;
import model.Producto;
import model.Proveedor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class InterfazConsola {
    private final Scanner scanner;

    public InterfazConsola() {
        this.scanner = new Scanner(System.in);
    }

    public void mostrarBienvenida(String appName, String version) {
        System.out.println("==============================");
        System.out.println(appName + " - v" + version);
        System.out.println("==============================");
    }

    public String[] solicitarLogin() {
        System.out.println("\n--- LOGIN ---");
        System.out.println("Escribe 'salir' como usuario para cerrar la aplicación.");
        System.out.print("Usuario: ");
        String username = scanner.nextLine().trim();

        if ("salir".equalsIgnoreCase(username)) {
            return new String[]{"salir", ""};
        }

        System.out.print("Contraseña: ");
        String password = scanner.nextLine().trim();
        return new String[]{username, password};
    }

    public int mostrarMenuPrincipal() {
        System.out.println("\n--- MENÚ PRINCIPAL ---");
        System.out.println("1. Inventario");
        System.out.println("2. Clientes");
        System.out.println("3. Proveedores");
        System.out.println("4. Pedidos");
        System.out.println("5. IA");
        System.out.println("6. Cerrar sesión");
        System.out.print("Selecciona una opción: ");
        return leerEnteroSeguro();
    }

    public int mostrarSubmenu(String titulo) {
        System.out.println("\n--- " + titulo.toUpperCase() + " ---");
        System.out.println("1. Agregar");
        System.out.println("2. Eliminar");
        System.out.println("3. Ver todos");
        System.out.println("0. Volver");
        System.out.print("Selecciona una opción: ");
        return leerEnteroSeguro();
    }

    public int mostrarMenuPedidos() {
        System.out.println("\n--- MENÚ PEDIDOS ---");
        System.out.println("1. Crear pedido");
        System.out.println("2. Ver todos los pedidos");
        System.out.println("3. Ver detalle de un pedido");
        System.out.println("0. Volver");
        System.out.print("Selecciona una opción: ");
        return leerEnteroSeguro();
    }

    public int mostrarMenuIA() {
        System.out.println("\n--- MENÚ IA ---");
        System.out.println("1. Generar descripción de producto");
        System.out.println("2. Sugerir categoría para producto");
        System.out.println("0. Volver");
        System.out.print("Selecciona una opción: ");
        return leerEnteroSeguro();
    }

    public String[] solicitarDatosIAProducto() {
        System.out.print("Nombre del producto: ");
        String nombre = scanner.nextLine().trim();
        System.out.print("Descripción base o datos del producto: ");
        String descripcion = scanner.nextLine().trim();
        return new String[]{nombre, descripcion};
    }

    public Cliente solicitarDatosCliente() {
        System.out.print("Nombre: ");
        String nombre = scanner.nextLine().trim();
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();
        System.out.print("Teléfono: ");
        String telefono = scanner.nextLine().trim();
        return new Cliente(nombre, email, telefono);
    }

    public Proveedor solicitarDatosProveedor() {
        System.out.print("Nombre: ");
        String nombre = scanner.nextLine().trim();
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();
        System.out.print("Dirección: ");
        String direccion = scanner.nextLine().trim();
        System.out.print("Teléfono: ");
        String telefono = scanner.nextLine().trim();
        return new Proveedor(nombre, email, direccion, telefono);
    }

    public Producto solicitarDatosProducto() {
        System.out.println("Categorías disponibles por defecto: 1 = Videojuegos, 2 = Merchandising");
        System.out.print("Nombre: ");
        String nombre = scanner.nextLine().trim();
        System.out.print("Descripción: ");
        String descripcion = scanner.nextLine().trim();
        System.out.print("Precio: ");
        BigDecimal precio = leerBigDecimalSeguro();
        System.out.print("Stock: ");
        int stock = leerEnteroSeguro();
        System.out.print("ID de categoría: ");
        int idCategoria = leerEnteroSeguro();
        System.out.print("ID de proveedor: ");
        int idProveedor = leerEnteroSeguro();
        return new Producto(nombre, descripcion, precio, stock, idCategoria, idProveedor);
    }

    public Integer solicitarIdClienteOpcional() {
        System.out.print("ID del cliente (Enter si no aplica): ");
        String valor = scanner.nextLine().trim();
        if (valor.isBlank()) {
            return null;
        }
        try {
            int id = Integer.parseInt(valor);
            return id > 0 ? id : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public List<LineaPedidoInput> solicitarLineasPedido() {
        List<LineaPedidoInput> lineas = new ArrayList<>();
        System.out.println("Añade líneas al pedido. Usa 0 como ID de producto para terminar.");

        while (true) {
            System.out.print("ID de producto: ");
            int idProducto = leerEnteroSeguro();

            if (idProducto == 0) {
                break;
            }

            if (idProducto < 0) {
                System.out.println("ID no válido. Inténtalo de nuevo.");
                continue;
            }

            System.out.print("Cantidad: ");
            int cantidad = leerEnteroSeguro();
            if (cantidad <= 0) {
                System.out.println("La cantidad debe ser mayor que 0.");
                continue;
            }

            lineas.add(new LineaPedidoInput(idProducto, cantidad));
        }

        return lineas;
    }

    public int solicitarId(String texto) {
        System.out.print(texto);
        return leerEnteroSeguro();
    }

    public void mostrarClientes(List<Cliente> clientes) {
        if (clientes.isEmpty()) {
            System.out.println("No hay clientes registrados.");
            return;
        }
        clientes.forEach(System.out::println);
    }

    public void mostrarProveedores(List<Proveedor> proveedores) {
        if (proveedores.isEmpty()) {
            System.out.println("No hay proveedores registrados.");
            return;
        }
        proveedores.forEach(System.out::println);
    }

    public void mostrarProductos(List<Producto> productos) {
        if (productos.isEmpty()) {
            System.out.println("No hay productos en inventario.");
            return;
        }
        productos.forEach(System.out::println);
    }

    public void mostrarPedidos(List<Pedido> pedidos) {
        if (pedidos.isEmpty()) {
            System.out.println("No hay pedidos registrados.");
            return;
        }
        pedidos.forEach(System.out::println);
    }

    public void mostrarDetallesPedido(List<DetallePedido> detalles) {
        if (detalles.isEmpty()) {
            System.out.println("Ese pedido no tiene líneas registradas.");
            return;
        }
        detalles.forEach(System.out::println);
    }

    public void mostrarMensaje(String mensaje) {
        System.out.println(mensaje);
    }

    private int leerEnteroSeguro() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private BigDecimal leerBigDecimalSeguro() {
        try {
            return new BigDecimal(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }
}

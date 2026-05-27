# Fase 6 - Casos de prueba y calidad

## Objetivo
Garantizar que la aplicación funciona correctamente, detectar errores y documentar evidencias de calidad.

## Casos de prueba funcionales

### Clientes
1. Alta de cliente con datos válidos → se inserta correctamente.
2. Alta de cliente con email duplicado → la base de datos rechaza la operación.
3. Consulta de clientes → se muestra el listado.
4. Eliminación de cliente existente → desaparece del listado.
5. Eliminación de cliente inexistente → el sistema informa de que no se pudo eliminar.

### Proveedores
1. Alta de proveedor válido.
2. Consulta de proveedores.
3. Eliminación de proveedor sin productos asociados.
4. Intento de eliminar proveedor con productos asociados → error controlado por clave foránea.

### Inventario / Productos
1. Alta de producto válido con categoría y proveedor existentes.
2. Alta de producto con stock negativo → debe corregirse o rechazarse en validación.
3. Consulta del inventario.
4. Eliminación de producto sin líneas de pedido asociadas.

### Pedidos
1. Crear pedido con una línea válida.
2. Crear pedido con varias líneas válidas.
3. Crear pedido con cantidad 0 → error.
4. Crear pedido con producto inexistente → error.
5. Crear pedido con stock insuficiente → error.
6. Ver listado de pedidos.
7. Ver detalle de pedido.

### IA
1. Generar descripción de producto con clave OpenRouter válida.
2. Sugerir categoría con clave OpenRouter válida.
3. Intentar usar IA sin API key configurada → mensaje de error controlado.

## Casos límite
- ID inexistentes en clientes, proveedores y productos.
- Precio igual a 0.
- Stock igual a 0.
- Pedido sin líneas.
- Pedido con producto repetido en varias líneas.

## Incidencias a depurar
- Revisar mensajes cuando falla una clave foránea.
- Comprobar que el menú no se rompe ante letras en lugar de números.
- Verificar que el stock se descuenta correctamente al crear pedidos.

## Entregables de la fase 6
- Casos de prueba documentados.
- Pruebas unitarias JUnit.
- Evidencias de depuración.
- Script de backup.
- Ejemplo de tarea cron.

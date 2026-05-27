# Relación entre JavaDoc y Fase 6

Se mantiene la estructura actual del proyecto y se toma como referencia la organización existente del código fuente y su documentación.

## Clases especialmente relevantes para documentar
- `dao.ClienteDaoImpl`
- `dao.ProductoDaoImpl`
- `dao.ProveedorDaoImpl`
- `dao.PedidoDaoImpl`
- `service.PedidoService`
- `service.LlmService`
- `view.InterfazConsola`
- `controller.MainApp`

## Qué conviene reflejar en JavaDoc durante la Fase 6
- objetivo del método
- parámetros de entrada
- valor de retorno
- posibles errores o comportamientos esperados
- reglas de negocio, especialmente en `PedidoService`

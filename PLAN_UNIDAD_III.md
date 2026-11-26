# Plan de trabajo — Proyecto Unidad III

## Objetivo

Transformar el sistema de supermercado de la Unidad II en una aplicación de escritorio Java Swing. Se conserva el modelo y el controlador existentes; la interfaz nueva los utiliza mediante un servicio de adaptación. Las correcciones de U2 identificadas durante la revisión quedan fuera del alcance salvo que una integración de U3 las haga imprescindibles.

## Alcance del primer avance

Presentar una aplicación ejecutable, navegable y conectada con datos reales:

1. Ventana principal Swing con identidad visual, navegación lateral y cuatro vistas: resumen, productos, compradores y ventas.
2. Tabla de productos con `JTable` y `DefaultTableModel`, con búsqueda por nombre o ID.
3. Tabla de compradores y formulario para registrar clientes.
4. Flujo de venta: selección de comprador, producto, cantidad y oferta; confirmación con `JOptionPane`; boleta, stock e historial actualizados.
5. Persistencia automática a través del `GuardadoSeguro` existente al registrar cambios y al cerrar.
6. Rankings de productos y compradores en Swing, con gráficos de barras generados con JFreeChart.
7. Mantener el menú de consola de U2 disponible con el argumento `--consola`.

## Criterios de aceptación para la demostración

- La aplicación inicia en Swing y permite navegar entre las cuatro vistas.
- Productos, compradores y boletas que aparecen en pantalla provienen del backend compartido.
- Se puede agregar un comprador desde un formulario; los datos sobreviven al reinicio.
- Una venta confirmada genera una boleta y descuenta el stock; una cantidad mayor al stock muestra un mensaje comprensible.
- La tabla de productos permite buscar por nombre o ID.
- La vista Rankings ordena productos y compradores según el criterio de ranking del backend y muestra los datos en tablas y gráficos.
- Quedan pendientes la eliminación de productos seleccionados y el alta de productos desde la vista Productos.
- Los formularios y tablas se construyen en código Java, sin el editor visual de NetBeans.
- El proyecto compila con Ant/NetBeans incluyendo la biblioteca desde `lib/`.

## Etapas hasta la entrega

| Etapa | Meta | Evidencia |
|---|---|---|
| Primer avance — 19/11 | Interfaz base y un flujo real completo; navegación y vistas conectadas | Demostración en vivo, capturas de las vistas y compilación limpia |
| Segundo avance — 26/11 | Completar desde Swing las funciones restantes de U2 (perfil de comprador, rankings y ordenamientos), y pulir validaciones y estados vacíos | Recorrido funcional completo de inventario, compradores, rankings y ventas |
| Presentación previa — 27/11 | Ensayar el flujo, repartir exposición y revisar preguntas técnicas | Guion breve y roles de los integrantes |
| Entrega — 04/12 | Cerrar código, informe, diagramas/mockups, integración de biblioteca y empaquetado | Proyecto compilable, informe y demostración |

## Próximos pasos después del primer avance

- Completar, si se decide, la eliminación de productos, el alta desde la vista Productos, perfiles de compradores y ordenamientos desde GUI.
- Registrar en el informe la integración de JFreeChart y justificar su uso en los gráficos de ranking.
- Completar diagramas simplificados y mockups basados en la interfaz implementada.
- Preparar el informe: propósito y usuarios, arquitectura, vistas/componentes, decisiones de diseño, integración de JFreeChart y contribución individual de cada integrante.
- Ensayar la presentación con una venta completa y preguntas individuales sobre las clases desarrolladas.

## Biblioteca externa del avance

JFreeChart genera los gráficos de los rankings a partir de los valores que entrega el backend. Se eligió porque se integra con Swing mediante `ChartPanel` y evita implementar manualmente ejes, escalas y barras. El `.jar` se incluye en `lib/` y se referencia con una ruta relativa para que el proyecto funcione en otros computadores.

## Decisiones para proteger el trabajo de U2

- No cambiar `Producto`, `Boleta`, `Comprador`, `Inventario`, `ControladorSupermercado` ni `GuardadoSeguro` para corregir observaciones previas.
- La nueva capa `ServicioSupermercadoUI` usa los getters, constructores, generación de IDs y persistencia ya públicos.
- `Main` selecciona Swing por defecto y conserva el menú anterior con `--consola`; esta adaptación es necesaria para iniciar la nueva interfaz.
- La interfaz crea componentes Swing a mano y centraliza sus estilos en la capa nueva `ui`.

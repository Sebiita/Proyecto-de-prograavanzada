# Laboratorio 11 — Avance 2 del proyecto

## Tareas implementadas

- **Vista con JTable:** Productos carga desde el backend el inventario en un `DefaultTableModel` dentro de un `JScrollPane`. La vista carga la tabla al abrirse y se accede desde Inicio.
- **Tarea 2 pendiente:** la vista Productos es de consulta; no incluye eliminación de filas ni un formulario para agregar productos.
- **Rankings:** una vista accesible desde Inicio presenta productos y compradores ordenados por sus criterios de ranking. Cada pestaña incluye una tabla y un gráfico de barras.
- **Librería externa:** JFreeChart 1.5.6 está en `lib/` y configurado con una ruta relativa en NetBeans. `ChartPanel` muestra los gráficos de los rankings.

## Librerías externas

- **JFreeChart 1.5.6** — gráficos de los rankings de productos y compradores. El `.jar` está en `lib/jfreechart-1.5.6.jar`. Proyecto: [github.com/jfree/jfreechart](https://github.com/jfree/jfreechart).

## Justificación de diseño

Elegimos **JFreeChart** porque el proyecto ya utiliza Swing y su componente `ChartPanel` permite poner gráficos dentro de esa interfaz. El backend entrega los productos, compradores y sus criterios de ranking; la librería se encarga de representar esos valores con barras, ejes y etiquetas. Así evitamos dibujar cada elemento manualmente y mantenemos el cálculo del ranking en las clases del proyecto.

Para mantener el mismo criterio que ya utiliza el sistema, los productos se ordenan por unidades vendidas multiplicadas por su precio actual. Los compradores se ordenan por la suma de sus boletas. Las tablas y los gráficos muestran esos mismos valores para que se pueda comparar el ranking de ambas formas.

La dependencia se guarda en `lib/` y se referencia con una ruta relativa para que NetBeans pueda encontrarla al abrir el proyecto en otro computador. El costo es incluir un `.jar` adicional, pero los gráficos funcionan localmente y no dependen de conexión a internet.

## Verificación

El proyecto compila con Java 21 y se comprobó la creación de un gráfico de barras con JFreeChart.

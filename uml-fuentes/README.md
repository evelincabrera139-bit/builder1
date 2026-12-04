# Fuentes editables de los diagramas UML · Patrón Builder

Por requisito de la actividad, **`docs/uml/` contiene únicamente los diagramas en formato SVG**:

| Diagrama | Tipo UML | Entregable (SVG) | Fuente editable |
|----------|----------|------------------|-----------------|
| Roles del patrón Builder | **Clases** | [`docs/uml/diagrama-clases.svg`](../docs/uml/diagrama-clases.svg) | [`diagrama-clases.puml`](diagrama-clases.puml) |
| CU-04 Preparar comandas de sándwiches | **Secuencia** | [`docs/uml/diagrama-secuencia.svg`](../docs/uml/diagrama-secuencia.svg) | [`diagrama-secuencia.puml`](diagrama-secuencia.puml) |

Las fuentes viven aquí, en `uml-fuentes/`, para que los diagramas se puedan **editar** sin mezclar otros
formatos con los entregables.

## Cómo editar y regenerar

```bash
./scripts/generar-diagramas.sh        # escribe solo los .svg en docs/uml/
```

- **Con PlantUML instalado** (comando `plantuml`, o `PLANTUML_JAR=/ruta/plantuml.jar`), el script exporta a SVG
  directamente desde los `.puml`.
- **Sin PlantUML**, usa las fuentes equivalentes de [`exportacion/`](exportacion/): Graphviz (`.dot`) para el
  diagrama de clases y un script de Python para el de secuencia. Así se generaron los SVG incluidos, porque en
  el entorno donde se construyó el proyecto no se pudo ejecutar PlantUML. El contenido (clases, roles,
  relaciones y mensajes) es el mismo que el de los `.puml`.
- En **VS Code**, con la extensión *PlantUML* (jebbs.plantuml): abrir el `.puml` → `Alt+D` para la vista
  previa → *Export Current Diagram* → **SVG**, y guardarlo en `docs/uml/`.

## Roles del patrón en el diagrama de clases

| Estereotipo | Elemento | Rol |
|-------------|----------|-----|
| `«Builder»` | `ConstructorSandwich` | Un método por paso (los obligatorios marcados `«obligatorio»`), `validar()` y `construir()` |
| `«Producto inmutable»` | `Sandwich` | Objeto final; su constructor es de paquete: solo lo crea el Builder |
| `«Director»` | `ChefDirector` | Recetas de la casa: dirige la secuencia de pasos |
| `«Rechazo explícito»` | `SandwichInvalidoException` | Hereda de `IllegalStateException` y lista los problemas |
| `«Cliente»` | `CasoUsoComandaCocina` | Usa el director o arma pedidos paso a paso |

La nota del diagrama resume los campos **obligatorios** (nombre, pan, proteína) y **opcionales** (doble
proteína, quesos máx. 3, vegetales máx. 6, salsas, tostado, sin gluten).

## Diagrama de secuencia

Muestra las dos configuraciones válidas —la receta completa armada por el director y el pedido mínimo sin
gluten armado paso a paso— y después el manejo de las inválidas: `construir()` ejecuta `validar()`, encuentra
dos problemas y lanza `SandwichInvalidoException`; un ingrediente vacío se rechaza en el propio paso con
`IllegalArgumentException`. En ningún caso inválido se crea un `Sandwich`.

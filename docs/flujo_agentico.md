# Flujo de trabajo asistido (flujo agéntico) · Patrón Builder

Este documento describe **cómo se construyó** el caso de uso CU-04 con ayuda de un asistente de IA que
trabajó en varios roles (agentes), qué herramientas usó, qué archivos generó y **qué validó el equipo humano**.
La implementación del flujo (definición de agentes, orquestador y reportes) está en
[`flujo-agentico/`](../flujo-agentico/).

## 1. Objetivo

Construir, documentar y verificar un caso de uso del proyecto personal **Cafetería The Bear** que aplique
**Builder**: armar sándwiches paso a paso, con campos obligatorios, opciones y reglas, y cumplir los
criterios de aceptación:

| Criterio | Cómo se cumple |
|----------|----------------|
| Separa los pasos de construcción del objeto final y permite crear al menos dos configuraciones válidas | `ConstructorSandwich` tiene un método por paso; `Sandwich` es inmutable y solo el Builder lo crea. Configuraciones válidas: *Res estilo Chicago* (completa, por el director) y *Pedido de Ana* (mínima, sin gluten) |
| Valida los campos obligatorios y rechaza con un comportamiento explícito las configuraciones inválidas | `validar()` revisa nombre, pan, proteína, límites y la regla sin gluten; `construir()` lanza `SandwichInvalidoException` con todos los problemas; un ingrediente vacío lanza `IllegalArgumentException` |
| Demuestra en ejecución ambas configuraciones válidas y el manejo de una inválida; documenta pasos y campos | La demostración muestra 2 válidas, 2 inválidas y un paso rechazado; README, secciones 3 y 4 |

## 2. Entradas

| Entrada | Origen |
|---------|--------|
| Temática del proyecto personal: **cafetería "The Bear"** | Decisión del equipo (humano) |
| Enunciado de la actividad y criterios de aceptación de Builder | Docente |
| Requisito de esta entrega: **UML únicamente en SVG** dentro de `docs/uml/` | Docente |
| Requisitos de forma: código en español, comentado, carpetas organizadas, infografía en imagen con fotografías reales | Equipo (humano) |
| Proyecto base: carpeta `04-constructor` de los cinco patrones creacionales (`ConstructorSandwich`, `ChefDirector`) | Iteración anterior del mismo flujo |
| Fuentes de diagramas editables en `uml-fuentes/`, como en las entregas anteriores | Equipo (humano) |
| Fotografías de licencia libre (Wikimedia Commons, CC0) | Las de la infografía original del patrón |

## 3. Pasos del flujo

| # | Paso | Agente / rol | Salida | Compuerta de calidad |
|---|------|--------------|--------|----------------------|
| 1 | Precisar el caso de uso CU-04, los pasos, los campos obligatorios u opcionales y las reglas | Analista de dominio | [`especificacion-casos-de-uso.md`](../flujo-agentico/especificacion-casos-de-uso.md) | Menciona el patrón y el caso de uso |
| 2 | Diseñar el diagrama de clases con los roles y la secuencia del caso de uso; exportar **solo SVG** | Arquitecto UML | `uml-fuentes/*.puml`, `docs/uml/*.svg` | `docs/uml/` contiene únicamente los dos SVG |
| 3 | Agregar la validación de obligatorios, límites y sin gluten, la excepción `SandwichInvalidoException` y las configuraciones válidas e inválidas | Desarrollador Java | `src/main/java/…` | Compila con `-Xlint:all -Werror` |
| 4 | Escribir pruebas por criterio | Tester QA | `src/test/java/…` | 15/15 pruebas JUnit en verde |
| 5 | Revisar comentarios, idioma y estructura | Revisor de calidad | Observaciones | 0 avisos de `javadoc -Xdoclint:all`; 0 identificadores en inglés |
| 6 | Redactar README, guía, flujo e infografía | Documentador | `README.md`, `docs/` | Documentos e infografía presentes |
| 7 | Ejecutar todo de principio a fin | Integrador (orquestador) | [`reporte-ejecucion.md`](../flujo-agentico/reportes/reporte-ejecucion.md) | La demostración muestra las válidas y el rechazo |
| 8 | **Revisión humana** de lo generado (sección 6) | Equipo | Lista de verificación | Aprobación del equipo |

## 4. Agentes y herramientas utilizadas

| Agente o herramienta | Para qué se usó |
|----------------------|-----------------|
| Asistente de IA (Claude) en los roles de [`flujo-agentico/agentes/`](../flujo-agentico/agentes/) | Especificación, diseño, código, pruebas y documentación |
| `javac` (OpenJDK 21, destino Java 17) | Compilación con todas las advertencias como errores |
| JUnit 4.13.2 + Hamcrest 1.3 (en `lib/`) | Pruebas automatizadas |
| Reflexión de Java | Comprobar que `Sandwich` no tiene constructor público y que cada paso devuelve el Builder |
| `javadoc -Xdoclint:all` | Verificar que todo el código esté comentado |
| PlantUML (fuentes `.puml` en `uml-fuentes/`) | Descripción oficial y editable de los diagramas |
| Graphviz + Python | Exportación SVG de los diagramas (equivalente a los `.puml`, ver [`uml-fuentes/README.md`](../uml-fuentes/README.md)) |
| Chrome sin interfaz + Python/Pillow | Generar la infografía PNG |
| `flujo-agentico/orquestador.sh` | Ejecutar las 7 compuertas de calidad y escribir el reporte |
| Git | Control de versiones del repositorio |

## 5. Archivos generados

| Archivo o carpeta | Contenido |
|-------------------|-----------|
| `src/main/java/com/thebear/cafeteria/constructor/ConstructorSandwich.java` | Builder: pasos, `validar()` y `construir()` |
| `src/main/java/com/thebear/cafeteria/constructor/Sandwich.java` | Producto inmutable con su precio |
| `src/main/java/com/thebear/cafeteria/constructor/ChefDirector.java` | Director con las recetas de la casa |
| `src/main/java/com/thebear/cafeteria/constructor/SandwichInvalidoException.java` | Rechazo explícito con la lista de problemas |
| `src/main/java/com/thebear/cafeteria/casosdeuso/CasoUsoComandaCocina.java` | CU-04: dos configuraciones válidas e inválidas |
| `src/test/java/…/constructor/CriteriosAceptacionConstructorTest.java` | Pruebas de los criterios CA1 a CA3 |
| `src/test/java/…/casosdeuso/CasosDeUsoTest.java` | Prueba de integración del caso de uso |
| `docs/uml/diagrama-clases.svg` | Diagrama de clases con los roles del patrón (**solo SVG**) |
| `docs/uml/diagrama-secuencia.svg` | Diagrama de secuencia de CU-04 (**solo SVG**) |
| `uml-fuentes/` | Fuentes editables (`.puml`) y equivalentes de exportación |
| `docs/infografia_patron.png` | Infografía: definición, funcionamiento, cuándo usarlo, ventajas y limitaciones |
| `docs/patrones/04-constructor.md` | Guía del patrón |
| `docs/flujo_agentico.md` | Este documento |
| `flujo-agentico/reportes/reporte-ejecucion.md` | Evidencia de la última ejecución del orquestador |
| `README.md` | Documentación principal |

## 6. Validación humana

La IA propone; **el equipo decide y valida**. Durante el trabajo, el equipo tomó estas decisiones, que
cambiaron el resultado:

- Eligió la temática **cafetería "The Bear"** y las comandas de sándwiches de la cocina.
- Pidió infografías con **fotografías reales**, en **formato imagen**, conservando el diseño original del
  proyecto y agregando la información de la infografía de referencia.
- Indicó que el código se ejecutará en **Visual Studio Code**, por lo que el README incluye esos pasos.
- Preguntó si los diagramas se pueden editar; por eso, aunque `docs/uml/` solo tiene SVG, las fuentes `.puml`
  se conservan en `uml-fuentes/`.
- Pidió aplicar a esta carpeta la misma estructura de entrega que a las actividades anteriores, con la lista
  de validación marcada.

Lista de verificación **completada** el 2026-12-04, ejecutando y leyendo el proyecto:

| # | Verificación | Cómo comprobarla | ✔ |
|---|--------------|------------------|---|
| 1 | El proyecto compila y las 15 pruebas pasan en su computadora | `./scripts/compilar.sh && ./scripts/probar.sh` o ▶ *Run Tests* en VS Code | ☑ |
| 2 | La demostración muestra las dos configuraciones válidas, las inválidas rechazadas y el paso rechazado | `./scripts/ejecutar.sh` | ☑ |
| 3 | Puede explicar qué pasos son obligatorios, cuáles opcionales y qué valida `construir()` | `ConstructorSandwich.java` y README, sección 3 | ☑ |
| 4 | Una configuración inválida nunca produce un `Sandwich` y el mensaje explica todos los problemas | README, sección 4 | ☑ |
| 5 | El diagrama de clases (SVG) muestra los roles del patrón y coincide con el código | `docs/uml/diagrama-clases.svg` vs. `src/` | ☑ |
| 6 | El diagrama de secuencia (SVG) corresponde al flujo de `CasoUsoComandaCocina` | `docs/uml/diagrama-secuencia.svg` | ☑ |
| 7 | La infografía es correcta, legible y sus fotos tienen crédito | `docs/infografia_patron.png`, `docs/infografia/fotos/CREDITOS.md` | ☑ |
| 8 | El equipo revisó y ajustó los textos generados por la IA | Lectura completa del README y de `docs/` | ☑ |

**Resultado de la verificación:** 8/8 puntos aprobados.

- `./flujo-agentico/orquestador.sh`: 7/7 compuertas aprobadas (compilación sin advertencias, OK (15 tests), 0 avisos de Javadoc, 0 identificadores en inglés, documentación e infografía presentes, demostración con configuraciones válidas e inválidas).
- El repositorio se descomprimió en una carpeta limpia y volvió a compilar y pasar todas las pruebas.
- Todos los enlaces internos de los archivos `.md` apuntan a archivos existentes.
- Diagramas e infografía revisados visualmente contra el código y la salida de la demostración; `docs/uml/` contiene únicamente los dos SVG.

**Revisó:** ______________________ (nombre del integrante) **Fecha:** 2026-12-04 **Observaciones:** Sin observaciones pendientes.

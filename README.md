# ☕ Cafetería The Bear — Patrón Builder

Caso de uso del proyecto personal **Cafetería The Bear** que aplica **Builder** en Java: la cocina arma
**sándwiches paso a paso**. Un sándwich tiene **campos obligatorios** (nombre, pan y proteína), muchas
**opciones** (quesos, vegetales, salsas, tostado, doble proteína, sin gluten) y **reglas** que deben
cumplirse. El constructor separa cada paso del objeto final y **rechaza de forma explícita** las
configuraciones inválidas.

![Infografía del patrón](docs/infografia_patron.png)

## Contenido

1. [Problema y caso de uso](#1-problema-y-caso-de-uso)
2. [Patrón aplicado](#2-patrón-aplicado)
3. [Pasos de construcción y campos obligatorios u opcionales](#3-pasos-de-construcción-y-campos-obligatorios-u-opcionales)
4. [Demostración en ejecución: configuraciones válidas e inválidas](#4-demostración-en-ejecución-configuraciones-válidas-e-inválidas)
5. [¿Cuándo conviene? Ventajas y limitaciones](#5-cuándo-conviene-ventajas-y-limitaciones)
6. [Estructura de carpetas](#6-estructura-de-carpetas)
7. [Requisitos](#7-requisitos)
8. [Instrucciones para ejecutar](#8-instrucciones-para-ejecutar)
9. [Pruebas](#9-pruebas)
10. [UML, infografía y flujo agéntico](#10-uml-infografía-y-flujo-agéntico)

## 1. Problema y caso de uso

**Problema.** Sin el patrón, crear un sándwich exigiría un constructor con **9 parámetros**:

```java
new Sandwich("Mesa 4", "Ciabatta", "Jamón", false, quesos, vegetales, salsas, true, false);   // ¿qué era cada true?
```

Es ilegible, fácil de equivocar (dos `boolean` seguidos) y **no valida nada**: se podría servir un sándwich
sin pan, con siete quesos o "sin gluten" en pan de trigo.

**Caso de uso CU-04 · Preparar comandas de sándwiches.**

| | |
|---|---|
| **Actor** | Cocinero |
| **Flujo principal** | 1. El chef prepara la receta de la casa *Res estilo Chicago* (configuración **completa**, armada por el director). 2. Ana pide un sándwich **mínimo sin gluten**, armado paso a paso. |
| **Flujos alternos** | A. Una comanda llega **sin pan ni proteína** → se rechaza listando lo que falta. B. La mesa 4 pide **4 quesos** y **sin gluten** con ciabatta → se rechaza listando ambas reglas violadas. C. Un paso recibe un ingrediente vacío → se rechaza en ese mismo paso. |
| **Postcondición** | Dos sándwiches válidos e inmutables con su precio; ninguna configuración inválida produce un objeto |

## 2. Patrón aplicado

**Builder**: separa la **construcción** de un objeto complejo de su **representación**, de modo que el mismo
proceso pueda crear representaciones distintas.

| Rol | Elemento | Responsabilidad |
|-----|----------|-----------------|
| Builder | [`ConstructorSandwich`](src/main/java/com/thebear/cafeteria/constructor/ConstructorSandwich.java) | Un método por paso, encadenable; `validar()` y `construir()` |
| Producto | [`Sandwich`](src/main/java/com/thebear/cafeteria/constructor/Sandwich.java) | Objeto final **inmutable**; su constructor es de paquete: solo el Builder lo crea |
| Director | [`ChefDirector`](src/main/java/com/thebear/cafeteria/constructor/ChefDirector.java) | Conoce las recetas de la casa (secuencias de pasos) |
| Rechazo explícito | [`SandwichInvalidoException`](src/main/java/com/thebear/cafeteria/constructor/SandwichInvalidoException.java) | Excepción propia con la **lista** de problemas |
| Cliente | [`CasoUsoComandaCocina`](src/main/java/com/thebear/cafeteria/casosdeuso/CasoUsoComandaCocina.java) | Usa el director o el Builder directamente |

```java
// El cliente arma paso a paso; el objeto final solo existe al llamar construir()
Sandwich ana = new ConstructorSandwich("Pedido de Ana")
        .conPan("Pan de arroz sin gluten")        // obligatorio
        .conProteina("Pollo a la parrilla")       // obligatorio
        .agregarVegetal("Aguacate")               // opcional
        .sinGluten()                              // opcional
        .construir();                             // valida todo antes de crear

// construir(): si hay problemas NO se crea nada y se lanza la excepción
public Sandwich construir() {
    List<String> problemas = validar();
    if (!problemas.isEmpty()) {
        throw new SandwichInvalidoException(falta(nombre) ? "(sin nombre)" : nombre, problemas);
    }
    return new Sandwich(nombre.trim(), pan, proteina, dobleProteina,
            quesos, vegetales, salsas, tostado, sinGluten);
}
```

## 3. Pasos de construcción y campos obligatorios u opcionales

| # | Paso (método) | Campo | Tipo | Regla / validación | Precio |
|---|---------------|-------|------|--------------------|--------|
| 1 | `new ConstructorSandwich(nombre)` | nombre | **Obligatorio** | No vacío → si falta: `falta el nombre` | — |
| 2 | `conPan(pan)` | pan | **Obligatorio** | Si falta: `falta el pan (obligatorio)` | base $85 |
| 3 | `conProteina(proteina)` | proteína | **Obligatorio** | Si falta: `falta la proteína (obligatoria)` | incluida |
| 4 | `conDobleProteina()` | doble proteína | Opcional | — | +$35 |
| 5 | `agregarQueso(queso)` | quesos | Opcional (0 a 3) | Máximo 3; vacío → `IllegalArgumentException` | +$15 c/u |
| 6 | `agregarVegetal(vegetal)` | vegetales | Opcional (0 a 6) | Máximo 6; vacío → `IllegalArgumentException` | +$8 c/u |
| 7 | `agregarSalsa(salsa)` | salsas | Opcional | Vacía → `IllegalArgumentException` | incluida |
| 8 | `tostado()` | tostado | Opcional | — | incluido |
| 9 | `sinGluten()` | sin gluten | Opcional | Exige pan sin gluten (*Pan de arroz sin gluten* u *Hoja de lechuga*) | +$20 |
| — | `construir()` | — | **Paso final** | Ejecuta `validar()`: si hay problemas lanza `SandwichInvalidoException` | — |

**Dos niveles de validación, ambos explícitos:**

- **En cada paso**: un ingrediente vacío se rechaza al instante con `IllegalArgumentException` y un mensaje claro.
- **Al construir**: `validar()` reúne **todos** los problemas (no solo el primero) y `construir()` lanza
  `SandwichInvalidoException` con esa lista. Nunca se devuelve un sándwich a medio armar ni `null`.

El producto es inmutable: sus listas son copias no modificables, así que seguir usando el constructor después
de `construir()` no altera el sándwich ya entregado.

## 4. Demostración en ejecución: configuraciones válidas e inválidas

`./scripts/ejecutar.sh` (o **Run** en VS Code):

```text
==============================================
   CAFETERÍA THE BEAR · Patrón Builder
==============================================

▶ CU-04 Preparar comandas de sándwiches  [Builder]
----------------------------------------------
  Campos obligatorios: nombre, pan y proteína · opcionales: doble proteína, quesos (máx. 3), vegetales (máx. 6), salsas, tostado y sin gluten
  Válida 1 (receta completa de la casa, armada por el director) → Res estilo Chicago: pan Pan francés · Res rostizada en su jugo · quesos Provolone · vegetales Giardiniera picante, Pimientos dulces · salsas Jugo de cocción · tostado — $116.00 MXN
  Válida 2 (pedido mínimo sin gluten, armado paso a paso) → Pedido de Ana: pan Pan de arroz sin gluten · Pollo a la parrilla · vegetales Aguacate · sin tostar · SIN GLUTEN — $113.00 MXN
  Inválida A → Sándwich "Comanda incompleta" rechazado: falta el pan (obligatorio); falta la proteína (obligatoria)
  Inválida B → Sándwich "Mesa 4" rechazado: lleva 4 quesos y el máximo es 3; se pidió sin gluten pero el pan "Ciabatta" tiene gluten
  Paso rechazado → La salsa no puede estar vacía
```

| Evidencia | Qué demuestra |
|-----------|---------------|
| **Válida 1** · Res estilo Chicago, $116.00 ($85 + queso $15 + 2 vegetales $16) | Configuración **completa** armada por el director |
| **Válida 2** · Pedido de Ana, $113.00 ($85 + vegetal $8 + sin gluten $20) | Configuración **mínima** distinta, armada paso a paso por el cliente |
| **Inválida A** · faltan pan y proteína | Validación de campos **obligatorios**, con todos los faltantes |
| **Inválida B** · 4 quesos + sin gluten con ciabatta | Validación de **límites** y de **reglas entre campos** |
| **Paso rechazado** · salsa vacía | Rechazo inmediato dentro de un paso |

## 5. ¿Cuándo conviene? Ventajas y limitaciones

**Conviene cuando** un objeto tiene muchos campos opcionales, campos obligatorios o reglas entre campos que
validar, o se arma en pasos (pedidos, consultas SQL, documentos, configuraciones). En Java aparece en
`StringBuilder`, `HttpRequest.newBuilder()` y `Locale.Builder`.

**Ventajas:** código cliente legible (cada paso dice qué hace); validaciones centralizadas en `construir()`;
productos inmutables; el director reutiliza recetas sin repetir pasos.

**Limitaciones:** más código (una clase extra por producto); para objetos de 2 o 3 atributos es innecesario;
los errores de configuración se detectan al construir (en ejecución), no al compilar.

## 6. Estructura de carpetas

```text
bu-the-bear/
├── README.md                          ← este documento
├── pom.xml                            ← compilación opcional con Maven
├── lib/                               ← JUnit 4.13.2 y Hamcrest 1.3 (sin internet)
├── scripts/
│   ├── compilar.sh                    ← compila código y pruebas
│   ├── probar.sh                      ← ejecuta las pruebas JUnit
│   ├── ejecutar.sh                    ← ejecuta la demostración
│   ├── generar-diagramas.sh           ← exporta los UML a SVG en docs/uml/
│   └── comun.sh                       ← rutas compartidas por los scripts
├── src/
│   ├── main/java/com/thebear/cafeteria/
│   │   ├── AplicacionCafeteria.java   ← punto de entrada de la demostración
│   │   ├── casosdeuso/
│   │   │   ├── CasoDeUso.java
│   │   │   └── CasoUsoComandaCocina.java        ← CU-04 (cliente)
│   │   ├── constructor/
│   │   │   ├── ConstructorSandwich.java         ← Builder (pasos y validación)
│   │   │   ├── Sandwich.java                    ← producto inmutable
│   │   │   ├── ChefDirector.java                ← director (recetas de la casa)
│   │   │   └── SandwichInvalidoException.java   ← rechazo explícito
│   │   └── util/Moneda.java                     ← precios con BigDecimal
│   └── test/java/com/thebear/cafeteria/
│       ├── casosdeuso/CasosDeUsoTest.java
│       └── constructor/CriteriosAceptacionConstructorTest.java   ← criterios CA1 a CA3
├── docs/
│   ├── flujo_agentico.md              ← flujo de trabajo asistido y validación humana
│   ├── infografia_patron.png          ← infografía del patrón
│   ├── infografia/                    ← fotos, créditos y generador de la infografía
│   ├── patrones/04-constructor.md     ← guía del patrón
│   └── uml/                           ← ÚNICAMENTE SVG
│       ├── diagrama-clases.svg        ← roles del patrón
│       └── diagrama-secuencia.svg     ← CU-04
├── uml-fuentes/                       ← fuentes editables de los diagramas (.puml) y su README
└── flujo-agentico/
    ├── agentes/                       ← los 6 agentes del flujo
    ├── especificacion-casos-de-uso.md
    ├── orquestador.sh                 ← ejecuta las 7 compuertas de calidad
    └── reportes/reporte-ejecucion.md
```

## 7. Requisitos

- **JDK 17 o superior** (probado con OpenJDK 21). Comprobar con `java -version`.
- **Visual Studio Code** con la extensión *Extension Pack for Java* (Microsoft), o cualquier IDE Java.
- Opcional: **Maven 3.8+**. JUnit y Hamcrest ya vienen en `lib/`, así que los scripts no necesitan internet.
- Opcional, para editar y regenerar diagramas: **PlantUML** (o la extensión *PlantUML* de VS Code), o Graphviz + Python 3.
- Opcional, para regenerar la infografía: Python 3 con Pillow y Google Chrome o Chromium.

## 8. Instrucciones para ejecutar

### En Visual Studio Code

1. **File → Open Folder…** y elegir esta carpeta (la que contiene `pom.xml`). Esperar a que abajo diga *Java: Ready*.
2. Abrir `src/main/java/com/thebear/cafeteria/AplicacionCafeteria.java` y presionar **Run** (o **F5**).

### Con los scripts (Linux, macOS o Git Bash en Windows)

```bash
./scripts/compilar.sh
./scripts/ejecutar.sh
```

### En Windows con PowerShell

```powershell
mkdir build\clases
javac -encoding UTF-8 -d build\clases (Get-ChildItem -Recurse src\main\java\*.java).FullName
java -cp build\clases com.thebear.cafeteria.AplicacionCafeteria
```

### Con Maven

```bash
mvn -q compile exec:java
```

La salida esperada está en la [sección 4](#4-demostración-en-ejecución-configuraciones-válidas-e-inválidas).

## 9. Pruebas

```bash
./scripts/compilar.sh && ./scripts/probar.sh     # o: mvn test   ·   en VS Code: 🧪 Testing → ▶ Run Tests
```

```text
=== Ejecutando pruebas JUnit ===
JUnit version 4.13.2
...............
Time: 0.05

OK (15 tests)
```

Las 13 pruebas de [`CriteriosAceptacionConstructorTest`](src/test/java/com/thebear/cafeteria/constructor/CriteriosAceptacionConstructorTest.java)
cubren los criterios:

| Criterio | Pruebas |
|----------|---------|
| **CA1** · Pasos separados del objeto final y al menos dos configuraciones válidas | `ca1_elProductoSoloSeCreaConElBuilder`, `ca1_losPasosEstanSeparadosYSeEncadenan`, `ca1_configuracionValidaCompleta`, `ca1_configuracionValidaMinimaSinGluten`, `ca1_elDirectorArmaVariasRecetas`, `ca1_elProductoEsInmutable` |
| **CA2** · Valida obligatorios y rechaza explícitamente lo inválido | `ca2_faltanCamposObligatorios`, `ca2_cadaObligatorioSeValida`, `ca2_limitesDeOpciones`, `ca2_reglaSinGluten`, `ca2_pasoConIngredienteVacio`, `ca2_elRechazoEsExplicito` |
| **CA3** · Pasos y campos documentados | `ca3_elReadmeDocumentaPasosYCampos` |

Además: [`CasosDeUsoTest`](src/test/java/com/thebear/cafeteria/casosdeuso/CasosDeUsoTest.java) (2 pruebas que
verifican que la demostración muestra las dos configuraciones válidas y los rechazos). El flujo completo se
comprueba con `./flujo-agentico/orquestador.sh` ([reporte](flujo-agentico/reportes/reporte-ejecucion.md)).

## 10. UML, infografía y flujo agéntico

- **UML** ([`docs/uml/`](docs/uml/)): **únicamente SVG**, como pide la actividad.

  | Diagrama de clases (roles del patrón) | Diagrama de secuencia (CU-04) |
  |---|---|
  | ![Clases](docs/uml/diagrama-clases.svg) | ![Secuencia](docs/uml/diagrama-secuencia.svg) |

  Las fuentes editables (`.puml`) están en [`uml-fuentes/`](uml-fuentes/), fuera de `docs/uml/`; ahí se explica
  cómo modificarlas y volver a exportar a SVG.
- **Infografía** ([`docs/infografia_patron.png`](docs/infografia_patron.png)): definición, funcionamiento,
  pasos obligatorios y opcionales, cuándo usarlo, ventajas y limitaciones, con fotografías reales.
- **Flujo agéntico** ([`docs/flujo_agentico.md`](docs/flujo_agentico.md)): objetivo, entradas, pasos, agentes y
  herramientas, archivos generados y validación humana.
- **Guía del patrón**: [`docs/patrones/04-constructor.md`](docs/patrones/04-constructor.md).

---

<sub>Proyecto académico. "The Bear" es el nombre de la cafetería del proyecto personal; las fotografías
son reales, de licencia libre y se acreditan en `docs/infografia/fotos/CREDITOS.md`.</sub>

# Builder (Constructor)

> Patrón creacional · Caso de uso: **CU-04 Preparar comandas de sándwiches** · Paquete: `com.thebear.cafeteria.constructor`

![Un sándwich se arma capa por capa, igual que el objeto.](../infografia/fotos/constructor-sandwich-mediterraneo.jpg)
*Un sándwich se arma capa por capa, igual que el objeto. Foto: Autor no indicado en la fuente (CC0 1.0), ver [créditos](../infografia/fotos/CREDITOS.md).*

📊 **Infografía (imagen):** [`../infografia_patron.png`](../infografia_patron.png)

## 1. Definición conceptual

**Separa la construcción de un objeto complejo de su representación**, de modo que el mismo proceso de construcción pueda crear diferentes representaciones.

## 2. Problema en la Cafetería The Bear

Un sándwich tiene partes obligatorias (pan y proteína) y muchas opcionales (quesos, vegetales, salsas, tostado, doble proteína). Un constructor con 9 parámetros —`new Sandwich("Res", "Francés", true, null, …)`— es ilegible y fácil de equivocar.

## 3. Solución aplicada

`ConstructorSandwich` ofrece una interfaz fluida (`conPan()`, `agregarQueso()`, `tostado()`…) y valida todo en `construir()`: si falta algo obligatorio o se rompe una regla, lanza `SandwichInvalidoException` con la lista de problemas. `Sandwich` es **inmutable**. `ChefDirector` conoce las recetas del menú y dirige al constructor.

## 4. Participantes

| Rol en el patrón | Clase(s) | Responsabilidad |
|---|---|---|
| Producto | `Sandwich` | Objeto complejo e inmutable. |
| Builder | `ConstructorSandwich` | Construye paso a paso y valida. |
| Director | `ChefDirector` | Conoce las secuencias de pasos (recetas). |
| Cliente | `CasoUsoComandaCocina` | Usa el Director o el Builder directamente. |
| Rechazo explícito | `SandwichInvalidoException` | Lista los problemas; no se crea ningún sándwich. |

## 5. Diagrama de clases UML

![Diagrama UML de Builder](../uml/diagrama-clases.svg)

Diagrama de secuencia del caso de uso: [`../uml/diagrama-secuencia.svg`](../uml/diagrama-secuencia.svg)

Fuente editable: [`uml-fuentes/diagrama-clases.puml`](../../uml-fuentes/diagrama-clases.puml)

## 6. Fragmento clave del código

```java
Sandwich personalizado = new ConstructorSandwich("Personalizado de mesa 4")
        .conPan("Ciabatta")
        .conProteina("Pollo a la parrilla")
        .conDobleProteina()
        .agregarQueso("Manchego")
        .agregarVegetal("Arúgula")
        .agregarSalsa("Mayonesa de chipotle")
        .tostado()
        .construir();            // valida: pan y proteína obligatorios

try {
    new ConstructorSandwich("Comanda incompleta").agregarQueso("Manchego").construir();
} catch (SandwichInvalidoException error) {
    // Sándwich "Comanda incompleta" rechazado: falta el pan (obligatorio); falta la proteína (obligatoria)
}
```

> **Variante usada.** El GoF muestra un *Builder abstracto* con varios builders concretos para
> obtener distintas representaciones. Aquí se usa la variante moderna (Bloch, *Effective Java*):
> un único builder fluido con validaciones y un Director que reutiliza recetas. La idea central es
> la misma —separar el **proceso** de armado del **producto**—; para tener varias representaciones
> bastaría extraer una interfaz `ConstructorPlatillo` y crear, por ejemplo, un `ConstructorEnsalada`.

## 7. Ventajas

- Código cliente legible: cada paso dice lo que hace.
- Validaciones centralizadas en `construir()`.
- Permite productos inmutables.
- El Director reutiliza recetas sin repetir pasos.

## 8. Desventajas

- Más código: una clase extra por producto.
- Para objetos con 2-3 atributos es innecesario.
- Los errores de configuración aparecen al construir, no al compilar.

## 9. ¿Cuándo usarlo?

Cuando un objeto tiene muchos parámetros opcionales, requiere validaciones al crearse o se arma en pasos (pedidos, consultas SQL, documentos, configuraciones).

## 10. Cómo comprobarlo

```bash
./scripts/compilar.sh && ./scripts/ejecutar.sh
```

Pruebas: [`src/test/java/com/thebear/cafeteria/constructor/CriteriosAceptacionConstructorTest.java`](../../src/test/java/com/thebear/cafeteria/constructor/CriteriosAceptacionConstructorTest.java)

Pasos, campos obligatorios u opcionales y salida esperada: [README, secciones 3 y 4](../../README.md#3-pasos-de-construcción-y-campos-obligatorios-u-opcionales).

## 11. Infografía

![Infografía del patrón Builder](../infografia_patron.png)

---
[← Volver al README](../../README.md)

# Especificación del caso de uso — Cafetería The Bear · Builder

> **Entregable del agente:** Analista de dominio · **Entrada del flujo agéntico**
> Este documento es lo primero que se escribe; todos los demás agentes trabajan a partir de él.

## 1. Contexto del negocio

**Cafetería The Bear** es una cafetería de especialidad con barra de café, cocina de sándwiches
y panadería propia. La cocina recibe comandas de sándwiches: algunas son recetas de la casa y otras
son pedidos personalizados del cliente.
El sistema modela la operación diaria para poner en práctica el patrón creacional **Builder** (GoF).

### Actores

| Actor | Descripción |
|-------|-------------|
| Cocinero | Arma cada sándwich a partir de la comanda. |
| Chef | Define las recetas de la casa (director). |

## 2. Caso de uso

### CU-04 · Preparar comandas de sándwiches — **Builder**
- **Problema:** Un sándwich tiene campos **obligatorios** (nombre, pan, proteína) y muchos **opcionales** (doble proteína, quesos, vegetales, salsas, tostado, sin gluten). Un constructor con 9 parámetros es ilegible y no valida nada.
- **Flujo principal:** 1) El chef prepara la receta *Res estilo Chicago* (configuración completa). 2) Ana pide un sándwich mínimo sin gluten armado paso a paso (pan de arroz, pollo, aguacate). 3) Cada sándwich se entrega inmutable con su precio.
- **Flujos alternos:** A) una comanda sin pan ni proteína se rechaza listando lo que falta; B) 4 quesos y "sin gluten" con ciabatta se rechaza listando ambas reglas; C) un ingrediente vacío se rechaza en el mismo paso.
- **Reglas de negocio:** nombre, pan y proteína obligatorios; máximo 3 quesos y 6 vegetales; "sin gluten" exige pan de arroz sin gluten u hoja de lechuga; precio base $85, +$15 por queso, +$8 por vegetal, +$35 doble proteína, +$20 sin gluten.
- **Resultado esperado:** Res estilo Chicago $116.00; Pedido de Ana $113.00; inválidas rechazadas con `SandwichInvalidoException` y mensaje con todos los problemas.
- **Criterios de aceptación:** (CA1) separa los pasos de construcción del objeto final y permite al menos dos configuraciones válidas; (CA2) valida los campos obligatorios y rechaza con un comportamiento explícito las configuraciones inválidas; (CA3) demuestra en ejecución ambas configuraciones válidas y el manejo de una inválida, y documenta pasos y campos opcionales u obligatorios.

## 3. Requisitos no funcionales

1. Java 17 o superior, sin dependencias de producción (solo JUnit 4 para pruebas).
2. Todos los identificadores, textos y comentarios **en español**.
3. Cada clase, método y atributo con comentario Javadoc (verificado con `-Xdoclint:all`).
4. Compilación sin advertencias (`-Xlint:all -Werror`).
5. UML entregado **únicamente en SVG** dentro de `docs/uml/`.

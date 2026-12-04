package com.thebear.cafeteria.constructor;

/**
 * <b>Director</b> del patrón Builder: el chef de la cocina.
 *
 * <p>Conoce las <i>recetas de la casa</i>, es decir, el orden exacto de pasos
 * para producir los sándwiches del menú. Así los cocineros no tienen que
 * recordar cada receta: le piden al chef que dirija el armado.</p>
 *
 * <p>El cliente también puede usar {@link ConstructorSandwich} directamente
 * para pedidos personalizados.</p>
 */
public class ChefDirector {

    /**
     * Crea una instancia de {@code ChefDirector}.
     */
    public ChefDirector() {
        // Sin estado inicial que configurar.
    }

    /**
     * Receta estrella: sándwich de res estilo Chicago (italian beef).
     *
     * @return sándwich de la casa
     */
    public Sandwich prepararResEstiloChicago() {
        return new ConstructorSandwich("Res estilo Chicago")
                .conPan("Pan francés")
                .conProteina("Res rostizada en su jugo")
                .agregarQueso("Provolone")
                .agregarVegetal("Giardiniera picante")
                .agregarVegetal("Pimientos dulces")
                .agregarSalsa("Jugo de cocción")
                .tostado()
                .construir();
    }

    /**
     * Receta vegetariana del menú.
     *
     * @return sándwich vegetariano
     */
    public Sandwich prepararVegetariano() {
        return new ConstructorSandwich("Huerto vegetariano")
                .conPan("Pan de masa madre")
                .conProteina("Setas a la plancha")
                .agregarQueso("Queso de cabra")
                .agregarVegetal("Espinaca")
                .agregarVegetal("Jitomate")
                .agregarVegetal("Aguacate")
                .agregarSalsa("Pesto")
                .tostado()
                .construir();
    }

    /**
     * Receta de desayuno.
     *
     * @return sándwich de desayuno
     */
    public Sandwich prepararDesayuno() {
        return new ConstructorSandwich("Desayuno del turno temprano")
                .conPan("Brioche")
                .conProteina("Huevo revuelto")
                .agregarQueso("Cheddar")
                .agregarSalsa("Chipotle")
                .construir();
    }
}

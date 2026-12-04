package com.thebear.cafeteria.constructor;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * <h2>Patrón Builder — Constructor de sándwiches de la cocina</h2>
 *
 * <p>Un sándwich de The Bear tiene <b>campos obligatorios</b> (nombre, pan y proteína) y
 * muchas <b>opciones</b> (doble proteína, quesos, vegetales, salsas, tostado, sin gluten).
 * Un constructor de {@link Sandwich} con diez parámetros sería ilegible y fácil de
 * equivocar. El Builder separa la construcción en <b>pasos con nombre</b> y valida todo al
 * final, en {@link #construir()}.</p>
 *
 * <table>
 *   <caption>Pasos de construcción</caption>
 *   <tr><th>Paso</th><th>Campo</th><th>¿Obligatorio?</th></tr>
 *   <tr><td>{@code new ConstructorSandwich(nombre)}</td><td>nombre</td><td>Sí</td></tr>
 *   <tr><td>{@link #conPan(String)}</td><td>pan</td><td>Sí</td></tr>
 *   <tr><td>{@link #conProteina(String)}</td><td>proteína</td><td>Sí</td></tr>
 *   <tr><td>{@link #conDobleProteina()}</td><td>doble proteína</td><td>No</td></tr>
 *   <tr><td>{@link #agregarQueso(String)}</td><td>quesos (0 a 3)</td><td>No</td></tr>
 *   <tr><td>{@link #agregarVegetal(String)}</td><td>vegetales (0 a 6)</td><td>No</td></tr>
 *   <tr><td>{@link #agregarSalsa(String)}</td><td>salsas</td><td>No</td></tr>
 *   <tr><td>{@link #tostado()}</td><td>tostado</td><td>No</td></tr>
 *   <tr><td>{@link #sinGluten()}</td><td>sin gluten</td><td>No (exige un pan sin gluten)</td></tr>
 *   <tr><td>{@link #construir()}</td><td colspan="2">valida y crea el sándwich inmutable</td></tr>
 * </table>
 *
 * <p>Cada paso devuelve {@code this}, así que se encadenan. Un ingrediente vacío se rechaza
 * en el paso mismo ({@link IllegalArgumentException}); las reglas que dependen de varios
 * campos se revisan en {@link #construir()}, que lanza {@link SandwichInvalidoException}
 * con <b>todos</b> los problemas y no crea nada.</p>
 */
public class ConstructorSandwich {

    /** Máximo de quesos por sándwich. */
    public static final int MAXIMO_QUESOS = 3;

    /** Máximo de vegetales por sándwich. */
    public static final int MAXIMO_VEGETALES = 6;

    /** Panes que la cocina puede servir sin gluten. */
    public static final Set<String> PANES_SIN_GLUTEN = Set.of("Pan de arroz sin gluten", "Hoja de lechuga");

    /** Nombre del sándwich (obligatorio). */
    private final String nombre;

    /** Pan (obligatorio). */
    private String pan;

    /** Proteína principal (obligatoria). */
    private String proteina;

    /** Indica si lleva doble porción de proteína. */
    private boolean dobleProteina;

    /** Quesos elegidos. */
    private final List<String> quesos = new ArrayList<>();

    /** Vegetales elegidos. */
    private final List<String> vegetales = new ArrayList<>();

    /** Salsas elegidas. */
    private final List<String> salsas = new ArrayList<>();

    /** Indica si el sándwich se tuesta. */
    private boolean tostado;

    /** Indica si el cliente lo pidió sin gluten. */
    private boolean sinGluten;

    /**
     * Inicia la construcción de un sándwich (paso 1: nombre obligatorio).
     *
     * @param nombre nombre del sándwich o del pedido
     */
    public ConstructorSandwich(String nombre) {
        this.nombre = nombre;
    }

    /**
     * Paso obligatorio: elige el pan.
     *
     * @param pan tipo de pan
     * @return este mismo constructor
     */
    public ConstructorSandwich conPan(String pan) {
        this.pan = pan;
        return this;
    }

    /**
     * Paso obligatorio: elige la proteína principal.
     *
     * @param proteina proteína principal
     * @return este mismo constructor
     */
    public ConstructorSandwich conProteina(String proteina) {
        this.proteina = proteina;
        return this;
    }

    /**
     * Opción: doble porción de proteína.
     *
     * @return este mismo constructor
     */
    public ConstructorSandwich conDobleProteina() {
        this.dobleProteina = true;
        return this;
    }

    /**
     * Opción: agrega un queso (máximo {@value #MAXIMO_QUESOS}).
     *
     * @param queso nombre del queso
     * @return este mismo constructor
     * @throws IllegalArgumentException si el queso está vacío
     */
    public ConstructorSandwich agregarQueso(String queso) {
        quesos.add(validarIngrediente(queso, "El queso no puede estar vacío"));
        return this;
    }

    /**
     * Opción: agrega un vegetal (máximo {@value #MAXIMO_VEGETALES}).
     *
     * @param vegetal nombre del vegetal
     * @return este mismo constructor
     * @throws IllegalArgumentException si el vegetal está vacío
     */
    public ConstructorSandwich agregarVegetal(String vegetal) {
        vegetales.add(validarIngrediente(vegetal, "El vegetal no puede estar vacío"));
        return this;
    }

    /**
     * Opción: agrega una salsa.
     *
     * @param salsa nombre de la salsa
     * @return este mismo constructor
     * @throws IllegalArgumentException si la salsa está vacía
     */
    public ConstructorSandwich agregarSalsa(String salsa) {
        salsas.add(validarIngrediente(salsa, "La salsa no puede estar vacía"));
        return this;
    }

    /**
     * Opción: tostar el sándwich.
     *
     * @return este mismo constructor
     */
    public ConstructorSandwich tostado() {
        this.tostado = true;
        return this;
    }

    /**
     * Opción: preparación sin gluten. Exige uno de los {@link #PANES_SIN_GLUTEN}.
     *
     * @return este mismo constructor
     */
    public ConstructorSandwich sinGluten() {
        this.sinGluten = true;
        return this;
    }

    /**
     * Valida un ingrediente en el momento en que se agrega.
     *
     * @param ingrediente nombre del ingrediente
     * @param mensaje     mensaje de error si está vacío
     * @return el ingrediente sin espacios sobrantes
     * @throws IllegalArgumentException si está vacío
     */
    private static String validarIngrediente(String ingrediente, String mensaje) {
        if (ingrediente == null || ingrediente.isBlank()) {
            throw new IllegalArgumentException(mensaje);
        }
        return ingrediente.trim();
    }

    /**
     * Indica si un texto falta o está vacío.
     *
     * @param texto texto a revisar
     * @return {@code true} si falta
     */
    private static boolean falta(String texto) {
        return texto == null || texto.isBlank();
    }

    /**
     * Revisa la configuración completa sin construir nada.
     *
     * @return lista de problemas (vacía si la configuración es válida)
     */
    public List<String> validar() {
        List<String> problemas = new ArrayList<>();
        if (falta(nombre)) {
            problemas.add("falta el nombre");
        }
        if (falta(pan)) {
            problemas.add("falta el pan (obligatorio)");
        }
        if (falta(proteina)) {
            problemas.add("falta la proteína (obligatoria)");
        }
        if (quesos.size() > MAXIMO_QUESOS) {
            problemas.add("lleva " + quesos.size() + " quesos y el máximo es " + MAXIMO_QUESOS);
        }
        if (vegetales.size() > MAXIMO_VEGETALES) {
            problemas.add("lleva " + vegetales.size() + " vegetales y el máximo es " + MAXIMO_VEGETALES);
        }
        if (sinGluten && !falta(pan) && !PANES_SIN_GLUTEN.contains(pan)) {
            problemas.add("se pidió sin gluten pero el pan \"" + pan + "\" tiene gluten");
        }
        return problemas;
    }

    /**
     * <b>Último paso.</b> Valida la configuración y crea el sándwich inmutable.
     *
     * @return el sándwich listo
     * @throws SandwichInvalidoException si la configuración es inválida (con todos los problemas)
     */
    public Sandwich construir() {
        List<String> problemas = validar();
        if (!problemas.isEmpty()) {
            throw new SandwichInvalidoException(falta(nombre) ? "(sin nombre)" : nombre, problemas);
        }
        return new Sandwich(nombre.trim(), pan, proteina, dobleProteina,
                quesos, vegetales, salsas, tostado, sinGluten);
    }
}

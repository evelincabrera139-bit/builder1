package com.thebear.cafeteria.constructor;

import com.thebear.cafeteria.util.Moneda;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * <b>Producto</b> del patrón Builder: un sándwich de la cocina de The Bear.
 *
 * <p>Es <b>inmutable</b> y su constructor tiene visibilidad de paquete: solo
 * {@link ConstructorSandwich#construir()} puede crearlo, y solo después de validar la
 * configuración. Por eso no existe un sándwich sin pan o con cuatro quesos.</p>
 */
public final class Sandwich {

    /** Precio base de un sándwich. */
    public static final BigDecimal PRECIO_BASE = Moneda.de("85.00");

    /** Precio de cada queso. */
    public static final BigDecimal PRECIO_QUESO = Moneda.de("15.00");

    /** Precio de cada vegetal. */
    public static final BigDecimal PRECIO_VEGETAL = Moneda.de("8.00");

    /** Cargo por doble proteína. */
    public static final BigDecimal PRECIO_DOBLE_PROTEINA = Moneda.de("35.00");

    /** Cargo por preparación sin gluten. */
    public static final BigDecimal PRECIO_SIN_GLUTEN = Moneda.de("20.00");

    /** Nombre del sándwich. */
    private final String nombre;

    /** Pan. */
    private final String pan;

    /** Proteína principal. */
    private final String proteina;

    /** Doble porción de proteína. */
    private final boolean dobleProteina;

    /** Quesos (lista inmutable). */
    private final List<String> quesos;

    /** Vegetales (lista inmutable). */
    private final List<String> vegetales;

    /** Salsas (lista inmutable). */
    private final List<String> salsas;

    /** Si se sirve tostado. */
    private final boolean tostado;

    /** Si se preparó sin gluten. */
    private final boolean sinGluten;

    /**
     * Constructor de paquete: solo lo usa {@link ConstructorSandwich} tras validar.
     *
     * @param nombre        nombre
     * @param pan           pan
     * @param proteina      proteína
     * @param dobleProteina doble porción
     * @param quesos        quesos
     * @param vegetales     vegetales
     * @param salsas        salsas
     * @param tostado       si se tuesta
     * @param sinGluten     si es sin gluten
     */
    Sandwich(String nombre, String pan, String proteina, boolean dobleProteina, List<String> quesos,
             List<String> vegetales, List<String> salsas, boolean tostado, boolean sinGluten) {
        this.nombre = nombre;
        this.pan = pan;
        this.proteina = proteina;
        this.dobleProteina = dobleProteina;
        // List.copyOf crea copias inmutables: cambiar el constructor después no altera el sándwich.
        this.quesos = List.copyOf(quesos);
        this.vegetales = List.copyOf(vegetales);
        this.salsas = List.copyOf(salsas);
        this.tostado = tostado;
        this.sinGluten = sinGluten;
    }

    /**
     * Calcula el precio según los ingredientes elegidos.
     *
     * @return precio total redondeado
     */
    public BigDecimal calcularPrecio() {
        BigDecimal total = PRECIO_BASE
                .add(PRECIO_QUESO.multiply(BigDecimal.valueOf(quesos.size())))
                .add(PRECIO_VEGETAL.multiply(BigDecimal.valueOf(vegetales.size())));
        if (dobleProteina) {
            total = total.add(PRECIO_DOBLE_PROTEINA);
        }
        if (sinGluten) {
            total = total.add(PRECIO_SIN_GLUTEN);
        }
        return Moneda.redondear(total);
    }

    /**
     * Nombre del sándwich.
     *
     * @return nombre
     */
    public String obtenerNombre() {
        return nombre;
    }

    /**
     * Pan del sándwich.
     *
     * @return pan
     */
    public String obtenerPan() {
        return pan;
    }

    /**
     * Proteína principal.
     *
     * @return proteína
     */
    public String obtenerProteina() {
        return proteina;
    }

    /**
     * Indica si lleva doble proteína.
     *
     * @return {@code true} si es doble
     */
    public boolean tieneDobleProteina() {
        return dobleProteina;
    }

    /**
     * Quesos del sándwich.
     *
     * @return lista inmutable
     */
    public List<String> obtenerQuesos() {
        return quesos;
    }

    /**
     * Vegetales del sándwich.
     *
     * @return lista inmutable
     */
    public List<String> obtenerVegetales() {
        return vegetales;
    }

    /**
     * Salsas del sándwich.
     *
     * @return lista inmutable
     */
    public List<String> obtenerSalsas() {
        return salsas;
    }

    /**
     * Indica si se sirve tostado.
     *
     * @return {@code true} si está tostado
     */
    public boolean estaTostado() {
        return tostado;
    }

    /**
     * Indica si se preparó sin gluten.
     *
     * @return {@code true} si es sin gluten
     */
    public boolean esSinGluten() {
        return sinGluten;
    }

    /**
     * Comanda legible: solo muestra las opciones que se eligieron.
     *
     * @return por ejemplo "Res estilo Chicago: pan francés · res rostizada · …"
     */
    @Override
    public String toString() {
        List<String> partes = new ArrayList<>();
        partes.add("pan " + pan);
        partes.add(proteina + (dobleProteina ? " (doble)" : ""));
        if (!quesos.isEmpty()) {
            partes.add("quesos " + String.join(", ", quesos));
        }
        if (!vegetales.isEmpty()) {
            partes.add("vegetales " + String.join(", ", vegetales));
        }
        if (!salsas.isEmpty()) {
            partes.add("salsas " + String.join(", ", salsas));
        }
        partes.add(tostado ? "tostado" : "sin tostar");
        if (sinGluten) {
            partes.add("SIN GLUTEN");
        }
        return nombre + ": " + String.join(" · ", partes) + " — " + Moneda.formatear(calcularPrecio());
    }
}

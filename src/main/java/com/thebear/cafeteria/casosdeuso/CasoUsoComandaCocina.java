package com.thebear.cafeteria.casosdeuso;

import com.thebear.cafeteria.constructor.ChefDirector;
import com.thebear.cafeteria.constructor.ConstructorSandwich;
import com.thebear.cafeteria.constructor.Sandwich;
import com.thebear.cafeteria.constructor.SandwichInvalidoException;

import java.util.ArrayList;
import java.util.List;

/**
 * <b>CU-04 · Preparar comandas de sándwiches</b> (Builder).
 *
 * <p>Demuestra en ejecución dos configuraciones válidas muy distintas (una receta completa de
 * la casa armada por el director y un pedido mínimo sin gluten armado paso a paso), y el
 * rechazo explícito de configuraciones inválidas.</p>
 */
public class CasoUsoComandaCocina implements CasoDeUso {

    /**
     * Crea una instancia de {@code CasoUsoComandaCocina}.
     */
    public CasoUsoComandaCocina() {
        // Sin estado inicial que configurar.
    }

    /** {@inheritDoc} */
    @Override
    public String obtenerNombre() {
        return "CU-04 Preparar comandas de sándwiches";
    }

    /** {@inheritDoc} */
    @Override
    public String obtenerPatron() {
        return "Builder";
    }

    /** {@inheritDoc} */
    @Override
    public List<String> ejecutar() {
        List<String> bitacora = new ArrayList<>();
        bitacora.add("Campos obligatorios: nombre, pan y proteína · opcionales: doble proteína, quesos (máx. "
                + ConstructorSandwich.MAXIMO_QUESOS + "), vegetales (máx. " + ConstructorSandwich.MAXIMO_VEGETALES
                + "), salsas, tostado y sin gluten");

        // Configuración válida 1: receta completa de la casa, armada por el director.
        Sandwich chicago = new ChefDirector().prepararResEstiloChicago();
        bitacora.add("Válida 1 (receta completa de la casa, armada por el director) → " + chicago);

        // Configuración válida 2: pedido mínimo sin gluten, armado paso a paso por el cliente.
        Sandwich ana = new ConstructorSandwich("Pedido de Ana")
                .conPan("Pan de arroz sin gluten")
                .conProteina("Pollo a la parrilla")
                .agregarVegetal("Aguacate")
                .sinGluten()
                .construir();
        bitacora.add("Válida 2 (pedido mínimo sin gluten, armado paso a paso) → " + ana);

        // Configuración inválida A: faltan los campos obligatorios.
        try {
            new ConstructorSandwich("Comanda incompleta").agregarQueso("Manchego").construir();
        } catch (SandwichInvalidoException error) {
            bitacora.add("Inválida A → " + error.getMessage());
        }

        // Configuración inválida B: reglas entre campos (sin gluten con ciabatta y 4 quesos).
        try {
            new ConstructorSandwich("Mesa 4")
                    .conPan("Ciabatta").conProteina("Jamón serrano")
                    .agregarQueso("Manchego").agregarQueso("Oaxaca").agregarQueso("Cheddar").agregarQueso("Brie")
                    .sinGluten()
                    .construir();
        } catch (SandwichInvalidoException error) {
            bitacora.add("Inválida B → " + error.getMessage());
        }

        // Paso inválido: un ingrediente vacío se rechaza en el paso mismo.
        try {
            new ConstructorSandwich("Mesa 2").agregarSalsa("  ");
        } catch (IllegalArgumentException error) {
            bitacora.add("Paso rechazado → " + error.getMessage());
        }
        return bitacora;
    }
}

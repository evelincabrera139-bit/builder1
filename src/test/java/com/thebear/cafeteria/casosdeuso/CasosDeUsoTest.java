package com.thebear.cafeteria.casosdeuso;

import com.thebear.cafeteria.AplicacionCafeteria;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Pruebas de integración del caso de uso CU-04 (Builder): se ejecuta de principio a fin.
 */
public class CasosDeUsoTest {

    /**
     * Crea una instancia de {@code CasosDeUsoTest}.
     */
    public CasosDeUsoTest() {
        // Sin estado inicial que configurar.
    }

    /** El catálogo contiene el caso de uso del patrón y produce bitácora. */
    @Test
    public void elCasoDeUsoSeEjecuta() {
        List<CasoDeUso> casos = AplicacionCafeteria.catalogoCasosDeUso();
        assertEquals(1, casos.size());
        assertEquals("Builder", casos.get(0).obtenerPatron());
        assertFalse(casos.get(0).ejecutar().isEmpty());
    }

    /** La demostración muestra dos configuraciones válidas y los rechazos explícitos. */
    @Test
    public void muestraConfiguracionesValidasEInvalidas() {
        String bitacora = String.join("\n", new CasoUsoComandaCocina().ejecutar());
        assertTrue(bitacora.contains("Válida 1 (receta completa de la casa, armada por el director) → Res estilo Chicago"));
        assertTrue(bitacora.contains("— $116.00 MXN"));
        assertTrue(bitacora.contains("Válida 2 (pedido mínimo sin gluten, armado paso a paso) → Pedido de Ana"));
        assertTrue(bitacora.contains("SIN GLUTEN — $113.00 MXN"));
        assertTrue(bitacora.contains("Inválida A → Sándwich \"Comanda incompleta\" rechazado: falta el pan (obligatorio); falta la proteína (obligatoria)"));
        assertTrue(bitacora.contains("Inválida B → Sándwich \"Mesa 4\" rechazado: lleva 4 quesos y el máximo es 3"));
        assertTrue(bitacora.contains("Paso rechazado → La salsa no puede estar vacía"));
    }
}

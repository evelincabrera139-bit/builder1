package com.thebear.cafeteria.constructor;

import com.thebear.cafeteria.util.Moneda;
import org.junit.Test;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

/**
 * Pruebas de los <b>criterios de aceptación</b> del patrón Builder.
 *
 * <ul>
 *   <li><b>CA1</b>: los pasos de construcción están separados del objeto final y se pueden crear
 *       al menos dos configuraciones válidas.</li>
 *   <li><b>CA2</b>: se validan los campos obligatorios y las configuraciones inválidas se rechazan
 *       con un comportamiento explícito.</li>
 *   <li><b>CA3</b>: se demuestran en ejecución las configuraciones válidas y el manejo de una
 *       inválida, y el README documenta los pasos y los campos obligatorios u opcionales.</li>
 * </ul>
 */
public class CriteriosAceptacionConstructorTest {

    /**
     * Crea una instancia de la clase de pruebas.
     */
    public CriteriosAceptacionConstructorTest() {
        // Sin estado inicial que configurar.
    }

    /**
     * Constructor con los campos obligatorios ya cubiertos.
     *
     * @return constructor válido mínimo
     */
    private static ConstructorSandwich minimo() {
        return new ConstructorSandwich("Mínimo").conPan("Pan blanco").conProteina("Jamón");
    }

    // ---------------------------------------------------------------- CA1

    /** CA1: el producto no tiene constructor público; solo se crea mediante el Builder. */
    @Test
    public void ca1_elProductoSoloSeCreaConElBuilder() {
        for (Constructor<?> constructor : Sandwich.class.getDeclaredConstructors()) {
            assertFalse("Sandwich no debe tener constructor público", Modifier.isPublic(constructor.getModifiers()));
        }
        assertTrue(Modifier.isFinal(Sandwich.class.getModifiers()));
    }

    /** CA1: cada paso es un método con nombre que devuelve el mismo constructor (encadenable). */
    @Test
    public void ca1_losPasosEstanSeparadosYSeEncadenan() {
        List<String> pasos = List.of("conPan", "conProteina", "conDobleProteina", "agregarQueso",
                "agregarVegetal", "agregarSalsa", "tostado", "sinGluten");
        int encontrados = 0;
        for (Method metodo : ConstructorSandwich.class.getDeclaredMethods()) {
            if (pasos.contains(metodo.getName())) {
                assertEquals(metodo.getName(), ConstructorSandwich.class, metodo.getReturnType());
                encontrados++;
            }
        }
        assertEquals(pasos.size(), encontrados);
        ConstructorSandwich constructor = new ConstructorSandwich("Encadenado");
        assertSame(constructor, constructor.conPan("Ciabatta").conProteina("Pollo").tostado());
    }

    /** CA1: configuración válida 1, receta completa de la casa armada por el director. */
    @Test
    public void ca1_configuracionValidaCompleta() {
        Sandwich chicago = new ChefDirector().prepararResEstiloChicago();
        assertEquals("Pan francés", chicago.obtenerPan());
        assertEquals("Res rostizada en su jugo", chicago.obtenerProteina());
        assertEquals(List.of("Provolone"), chicago.obtenerQuesos());
        assertEquals(2, chicago.obtenerVegetales().size());
        assertTrue(chicago.estaTostado());
        assertEquals(Moneda.de("116.00"), chicago.calcularPrecio());
    }

    /** CA1: configuración válida 2, pedido mínimo sin gluten armado paso a paso. */
    @Test
    public void ca1_configuracionValidaMinimaSinGluten() {
        Sandwich ana = new ConstructorSandwich("Pedido de Ana")
                .conPan("Pan de arroz sin gluten").conProteina("Pollo a la parrilla")
                .agregarVegetal("Aguacate").sinGluten().construir();
        assertTrue(ana.esSinGluten());
        assertFalse(ana.estaTostado());
        assertTrue(ana.obtenerQuesos().isEmpty());
        assertEquals(Moneda.de("113.00"), ana.calcularPrecio());
    }

    /** CA1: el director ofrece varias recetas válidas y cada construcción es un objeto nuevo. */
    @Test
    public void ca1_elDirectorArmaVariasRecetas() {
        ChefDirector chef = new ChefDirector();
        assertEquals("Huerto vegetariano", chef.prepararVegetariano().obtenerNombre());
        assertEquals("Brioche", chef.prepararDesayuno().obtenerPan());
        assertNotSame(chef.prepararDesayuno(), chef.prepararDesayuno());
    }

    /** CA1: el producto es inmutable y no cambia si el constructor se sigue usando. */
    @Test
    public void ca1_elProductoEsInmutable() {
        ConstructorSandwich constructor = minimo().agregarQueso("Oaxaca");
        Sandwich sandwich = constructor.construir();
        constructor.agregarQueso("Cheddar");
        assertEquals(List.of("Oaxaca"), sandwich.obtenerQuesos());
        assertThrows(UnsupportedOperationException.class, () -> sandwich.obtenerQuesos().add("Brie"));
    }

    // ---------------------------------------------------------------- CA2

    /** CA2: sin campos obligatorios no se construye y se informan todos los faltantes. */
    @Test
    public void ca2_faltanCamposObligatorios() {
        SandwichInvalidoException error = assertThrows(SandwichInvalidoException.class,
                () -> new ConstructorSandwich("Comanda incompleta").agregarQueso("Manchego").construir());
        assertEquals(List.of("falta el pan (obligatorio)", "falta la proteína (obligatoria)"), error.obtenerProblemas());
        assertTrue(error.getMessage().startsWith("Sándwich \"Comanda incompleta\" rechazado"));
    }

    /** CA2: cada campo obligatorio se valida por separado, incluido el nombre. */
    @Test
    public void ca2_cadaObligatorioSeValida() {
        assertEquals(List.of("falta el pan (obligatorio)"),
                new ConstructorSandwich("Sin pan").conProteina("Pollo").validar());
        assertEquals(List.of("falta la proteína (obligatoria)"),
                new ConstructorSandwich("Sin proteína").conPan("Ciabatta").validar());
        assertEquals(List.of("falta el nombre"),
                new ConstructorSandwich("  ").conPan("Ciabatta").conProteina("Pollo").validar());
        assertTrue(minimo().validar().isEmpty());
    }

    /** CA2: se respetan los límites de quesos y vegetales. */
    @Test
    public void ca2_limitesDeOpciones() {
        ConstructorSandwich muchosQuesos = minimo();
        for (int i = 0; i <= ConstructorSandwich.MAXIMO_QUESOS; i++) {
            muchosQuesos.agregarQueso("Queso " + i);
        }
        assertEquals(List.of("lleva 4 quesos y el máximo es 3"),
                assertThrows(SandwichInvalidoException.class, muchosQuesos::construir).obtenerProblemas());
        ConstructorSandwich muchosVegetales = minimo();
        for (int i = 0; i <= ConstructorSandwich.MAXIMO_VEGETALES; i++) {
            muchosVegetales.agregarVegetal("Vegetal " + i);
        }
        assertThrows(SandwichInvalidoException.class, muchosVegetales::construir);
    }

    /** CA2: regla entre campos: sin gluten exige un pan sin gluten. */
    @Test
    public void ca2_reglaSinGluten() {
        SandwichInvalidoException error = assertThrows(SandwichInvalidoException.class,
                () -> new ConstructorSandwich("Mesa 4").conPan("Ciabatta").conProteina("Jamón").sinGluten().construir());
        assertEquals(List.of("se pidió sin gluten pero el pan \"Ciabatta\" tiene gluten"), error.obtenerProblemas());
        assertTrue(new ConstructorSandwich("Lechuga").conPan("Hoja de lechuga").conProteina("Atún")
                .sinGluten().construir().esSinGluten());
    }

    /** CA2: un ingrediente vacío se rechaza en el paso mismo con un mensaje claro. */
    @Test
    public void ca2_pasoConIngredienteVacio() {
        ConstructorSandwich constructor = minimo();
        assertEquals("El queso no puede estar vacío",
                assertThrows(IllegalArgumentException.class, () -> constructor.agregarQueso(null)).getMessage());
        assertEquals("El vegetal no puede estar vacío",
                assertThrows(IllegalArgumentException.class, () -> constructor.agregarVegetal(" ")).getMessage());
        assertEquals("La salsa no puede estar vacía",
                assertThrows(IllegalArgumentException.class, () -> constructor.agregarSalsa("")).getMessage());
    }

    /** CA2: el rechazo es explícito: excepción propia con la lista inmutable de problemas. */
    @Test
    public void ca2_elRechazoEsExplicito() {
        SandwichInvalidoException error = assertThrows(SandwichInvalidoException.class,
                () -> new ConstructorSandwich(null).construir());
        assertTrue(error instanceof IllegalStateException);
        assertEquals(3, error.obtenerProblemas().size());
        assertTrue(error.getMessage().contains("(sin nombre)"));
        assertThrows(UnsupportedOperationException.class, () -> error.obtenerProblemas().add("otro"));
    }

    // ---------------------------------------------------------------- CA3

    /**
     * CA3: el README documenta los pasos, los campos obligatorios y opcionales y la demostración.
     *
     * @throws IOException si no se puede leer el README
     */
    @Test
    public void ca3_elReadmeDocumentaPasosYCampos() throws IOException {
        String readme = Files.readString(Path.of("README.md"), StandardCharsets.UTF_8);
        assertTrue(readme.contains("## 3. Pasos de construcción y campos obligatorios u opcionales"));
        assertTrue(readme.contains("## 4. Demostración en ejecución: configuraciones válidas e inválidas"));
        assertTrue(readme.contains("SandwichInvalidoException"));
    }
}

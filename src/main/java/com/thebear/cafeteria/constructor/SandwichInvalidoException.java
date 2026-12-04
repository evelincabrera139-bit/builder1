package com.thebear.cafeteria.constructor;

import java.util.List;

/**
 * Rechazo <b>explícito</b> de una configuración inválida de sándwich.
 *
 * <p>La lanza {@link ConstructorSandwich#construir()} y reúne <b>todos</b> los problemas
 * encontrados (no solo el primero), para que la cocina corrija la comanda de una vez.
 * Mientras exista un problema, el sándwich <b>no se crea</b>.</p>
 */
public class SandwichInvalidoException extends IllegalStateException {

    /** Versión de serialización. */
    private static final long serialVersionUID = 1L;

    /** Problemas encontrados en la configuración. */
    private final transient List<String> problemas;

    /**
     * Crea el rechazo con la lista de problemas.
     *
     * @param nombre    nombre del pedido rechazado
     * @param problemas problemas encontrados (al menos uno)
     */
    public SandwichInvalidoException(String nombre, List<String> problemas) {
        super("Sándwich \"" + nombre + "\" rechazado: " + String.join("; ", problemas));
        this.problemas = List.copyOf(problemas);
    }

    /**
     * Problemas encontrados en la configuración.
     *
     * @return lista inmodificable de problemas
     */
    public List<String> obtenerProblemas() {
        return problemas;
    }
}

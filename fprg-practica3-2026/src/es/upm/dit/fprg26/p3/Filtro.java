package es.upm.dit.fprg26.p3;

/**
 * Un filtro de secuencias: decide qué secuencias de una muestra se aceptan, por ejemplo, para
 * descartar las lecturas poco fiables antes de analizarlas (ver
 * {@link Muestra#filtrar(Filtro)}).
 * <p>
 * Como en {@link Reconocedor}, el tipo de las secuencias que examina el filtro se indica entre
 * ángulos al implementar la interfaz. Por ejemplo, un filtro por la longitud sirve para
 * cualquier secuencia ({@code Filtro<Secuencia>}), pero uno por los errores esperados solo
 * para las lecturas con calidad ({@code Filtro<LecturaConCalidad>}).
 * </p>
 *
 * @param <S> tipo de las secuencias que examina el filtro
 */
interface Filtro<S extends Secuencia> {

    /**
     * Indica si el filtro acepta una secuencia.
     *
     * @param secuencia secuencia que se examina (puede asumir que nunca es null)
     * @return true si la secuencia pasa el filtro; false si se descarta
     * @throws Exception si se produce algún error al examinar la secuencia
     */
    boolean acepta(S secuencia) throws Exception;
}

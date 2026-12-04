package es.upm.dit.fprg26.p3;

/**
 * Un filtro que acepta las secuencias que tienen al menos una longitud mínima; por ejemplo,
 * para descartar las lecturas demasiado cortas para contener el patrón de una sonda.
 * <p>
 * Sirve para cualquier tipo de secuencia (lecturas, lecturas con calidad o proteínas), porque
 * todas tienen longitud. Por eso, como {@link Muestra}, tiene entre ángulos el tipo de las
 * secuencias que filtra, {@code S}, que tiene que ser el de la muestra que se filtra. Por
 * ejemplo, {@code new FiltroLongitudMinima<LecturaConCalidad>(30)} es un filtro para una
 * muestra leída de un fichero FASTQ ({@code Muestra<LecturaConCalidad>}).
 * </p>
 * <p>
 * Puede usarla como modelo para {@link FiltroErroresEsperados}, que no lleva tipo entre
 * ángulos porque solo filtra lecturas con calidad.
 * </p>
 *
 * @param <S> tipo de las secuencias que filtra
 */
class FiltroLongitudMinima<S extends Secuencia> implements Filtro<S> {

    /** Longitud mínima de las secuencias aceptadas. */
    private final int longitudMinima;

    /**
     * Crea un filtro por longitud.
     *
     * @param longitudMinima longitud mínima de las secuencias aceptadas; tiene que ser
     *                       positiva
     * @throws Exception si la longitud mínima no es positiva
     */
    FiltroLongitudMinima(int longitudMinima) throws Exception {
        if (longitudMinima < 1) {
            throw new Exception("La longitud mínima de un filtro tiene que ser positiva: " + longitudMinima);
        }
        this.longitudMinima = longitudMinima;
    }

    /**
     * Indica si una secuencia tiene al menos la longitud mínima del filtro.
     *
     * @param secuencia secuencia que se examina (puede asumir que nunca es null)
     * @return true si su longitud es mayor o igual que la mínima; false en otro caso
     */
    public boolean acepta(S secuencia) {
        return secuencia.getLongitud() >= longitudMinima;
    }

    /**
     * Devuelve una descripción del filtro.
     *
     * @return descripción del filtro, por ejemplo, "longitud ≥ 30"
     */
    @Override
    public String toString() {
        return "longitud ≥ " + longitudMinima;
    }
}

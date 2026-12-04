package es.upm.dit.fprg26.p3;

/**
 * Un filtro que acepta las lecturas con pocos errores esperados (ver
 * {@link LecturaConCalidad#getErroresEsperados()}): las que tienen, como mucho, un número
 * máximo de errores esperados. Es el filtro de calidad habitual antes de analizar las
 * lecturas de un fichero FASTQ.
 * <p>
 * Solo sirve para lecturas con calidad ({@code Filtro<LecturaConCalidad>}): las lecturas de un
 * fichero FASTA no tienen calidades.
 * </p>
 */
class FiltroErroresEsperados implements Filtro<LecturaConCalidad> {

    /** Número máximo de errores esperados de las lecturas aceptadas. */
    private final double erroresMaximos;

    /**
     * Crea un filtro por errores esperados.
     *
     * @param erroresMaximos número máximo de errores esperados de las lecturas aceptadas; no
     *                       puede ser negativo
     * @throws Exception si el número máximo de errores es negativo
     */
    FiltroErroresEsperados(double erroresMaximos) throws Exception {
        if (erroresMaximos < 0) {
            throw new Exception("El número máximo de errores esperados no puede ser negativo: " + erroresMaximos);
        }
        this.erroresMaximos = erroresMaximos;
    }

    /**
     * Indica si una lectura tiene, como mucho, el número máximo de errores esperados del
     * filtro.
     *
     * @param lectura lectura que se examina (puede asumir que nunca es null)
     * @return true si sus errores esperados son menores o iguales que el máximo; false en otro
     *         caso
     * @throws Exception si se produce algún error al calcular los errores esperados
     */
    public boolean acepta(LecturaConCalidad lectura) throws Exception {
        // TODO: desarrollar
        return false;
    }

    /**
     * Devuelve una descripción del filtro.
     *
     * @return descripción del filtro, por ejemplo, "errores esperados ≤ 1.0"
     */
    @Override
    public String toString() {
        return "errores esperados ≤ " + erroresMaximos;
    }
}

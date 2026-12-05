package es.upm.dit.fprg26.p3;

/**
 * Una lectura de un fichero FASTQ: además de las bases, guarda la calidad con que el
 * secuenciador ha leído cada una.
 * <p>
 * Es una <strong>subclase</strong> de {@link Lectura} ({@code extends Lectura}): una lectura
 * con calidad <em>es</em> una lectura, y se puede usar en cualquier sitio donde se espere una
 * {@link Lectura}. Por ejemplo, una {@link Sonda} busca su patrón en ella sin saber que tiene
 * calidades. Hereda todos los métodos de {@link Lectura}, añade los de las calidades y
 * redefine {@link #toString()}, para que devuelva un registro FASTQ en lugar de uno FASTA.
 * </p>
 * <h2>Calidades Phred+33</h2>
 * <p>
 * En un fichero FASTQ, la cuarta línea de cada registro tiene un carácter por cada base de la
 * lectura. El código de ese carácter menos 33 es la <em>calidad Phred</em> de la base, q, que
 * indica la probabilidad de que el secuenciador se haya equivocado al leerla:
 * p = 10<sup>−q/10</sup>. Por ejemplo, el carácter {@code 'I'} (código 73) indica una calidad
 * de 40, es decir, una probabilidad de error de 10<sup>−4</sup> (una entre diez mil); y
 * {@code '+'} (código 43), una calidad de 10, una probabilidad de error de 0,1.
 * </p>
 * <p>
 * Los caracteres válidos van del {@code '!'} (código 33, calidad 0) al {@code '~'} (código 126,
 * calidad 93).
 * </p>
 */
class LecturaConCalidad extends Lectura {

    /** Lo que se resta al código de cada carácter de calidad para obtener la calidad Phred. */
    static final int DESPLAZAMIENTO_PHRED = 33;

    /** Carácter de calidad más bajo (calidad 0). */
    static final char CALIDAD_MINIMA = '!';

    /** Carácter de calidad más alto (calidad 93). */
    static final char CALIDAD_MAXIMA = '~';

    /** Caracteres de calidad, uno por base, tal como aparecen en el fichero FASTQ. */
    private final String calidades;

    /**
     * Crea una lectura con calidades.
     * <p>
     * Primero crea la parte de {@link Lectura} con {@code super(id, bases)}, que comprueba el
     * identificador y las bases. Después comprueba las calidades.
     * </p>
     *
     * @param id identificador de la lectura; no puede ser nulo ni estar en blanco
     * @param bases secuencia de bases leídas; no puede ser nula ni vacía, y solo puede
     *              contener A, C, G, T y N
     * @param calidades caracteres de calidad (Phred+33), uno por base: no puede ser nula,
     *                  tiene que tener la misma longitud que las bases, y cada carácter tiene
     *                  que estar entre {@code '!'} y {@code '~'}
     * @throws Exception si alguno de los datos no es válido
     */
    LecturaConCalidad(String id, String bases, String calidades) throws Exception {
        super(id, bases);
        if (calidades == null || calidades.length() != bases.length()) {
            throw new Exception("La lectura " + id + " tiene que tener una calidad por cada base");
        }
        for (int i = 0; i < calidades.length(); i++) {
            if (calidades.charAt(i) < CALIDAD_MINIMA || calidades.charAt(i) > CALIDAD_MAXIMA) {
                throw new Exception("La lectura " + id + " tiene un carácter de calidad no válido en la posición " + i);
            }
        }
        this.calidades = calidades;
    }

    /**
     * Devuelve los caracteres de calidad de la lectura, tal como aparecen en el fichero FASTQ.
     *
     * @return caracteres de calidad, uno por base
     */
    String getCalidades() {
        return calidades;
    }

    /**
     * Devuelve la calidad Phred de la base que ocupa una posición de la lectura: el código de
     * su carácter de calidad menos {@link #DESPLAZAMIENTO_PHRED}.
     * <p>
     * Por ejemplo, si el carácter de calidad de esa posición es {@code 'I'} (código 73), la
     * calidad es 73 − 33 = 40.
     * </p>
     *
     * @param posicion posición de la base, empezando a contar en 0
     * @return calidad Phred de la base (de 0 a 93)
     * @throws Exception si la posición está fuera de la lectura
     */
    int getCalidad(int posicion) throws Exception {
        // TODO: desarrollar
        return 0;
    }

    /**
     * Devuelve la probabilidad de que el secuenciador se haya equivocado al leer la base que
     * ocupa una posición: p = 10<sup>−q/10</sup>, siendo q su calidad Phred.
     * <p>
     * Por ejemplo, con calidad 20 la probabilidad de error es 0,01; con calidad 0, 1.
     * </p>
     *
     * @param posicion posición de la base, empezando a contar en 0
     * @return probabilidad de error de la base (entre 0 y 1)
     * @throws Exception si la posición está fuera de la lectura
     */
    double getProbabilidadError(int posicion) throws Exception {
        // TODO: desarrollar
        return 0;
    }

    /**
     * Devuelve el número de <em>errores esperados</em> de la lectura: la suma de las
     * probabilidades de error de todas sus bases, que es el número de bases erróneas que cabe
     * esperar en ella en promedio. No es estrictamente una probabilidad: puede ser mayor que 1.
     * <p>
     * Es el criterio con que se suelen descartar las lecturas poco fiables antes de
     * analizarlas (por ejemplo, las que tienen más de un error esperado). Por ejemplo, una
     * lectura de cuatro bases con calidades 10, 20, 20 y 40 tiene
     * 0,1 + 0,01 + 0,01 + 0,0001 = 0,1201 errores esperados.
     * </p>
     *
     * @return errores esperados en la lectura
     * @throws Exception si se produce algún error al obtener las probabilidades (no debería
     *                   ocurrir)
     */
    double getErroresEsperados() throws Exception {
        // TODO: desarrollar
        return 0;
    }

    /**
     * Devuelve la <em>fiabilidad</em> de un tramo de la lectura: la probabilidad de que
     * todas sus bases se hayan leído correctamente, que es el producto de 1 − p para cada
     * base del tramo, siendo p su probabilidad de error (suponiendo que los errores de las
     * bases son independientes).
     * <p>
     * Sirve para saber si puede uno fiarse de un encaje: por ejemplo, si una sonda encaja a
     * partir de la posición 3 y su patrón tiene 6 símbolos, la fiabilidad del encaje es
     * getFiabilidad(3, 6). Con dos bases de calidad 10 y 20, la fiabilidad es
     * 0,9 · 0,99 = 0,891.
     * </p>
     *
     * @param inicio posición de la primera base del tramo
     * @param longitud número de bases del tramo (al menos una)
     * @return fiabilidad del tramo (entre 0 y 1)
     * @throws Exception si el tramo no tiene al menos una base o se sale de la lectura
     */
    double getFiabilidad(int inicio, int longitud) throws Exception {
        if (inicio < 0 || longitud < 1 || inicio + longitud > getLongitud()) {
            throw new Exception("El tramo de " + longitud + " bases a partir de la posición " + inicio
                    + " no está dentro de la lectura " + getId());
        }
        double fiabilidad = 1;
        for (int i = inicio; i < inicio + longitud; i++) {
            fiabilidad *= 1 - getProbabilidadError(i);
        }
        return fiabilidad;
    }

    /**
     * Devuelve una copia de la lectura en la que las bases con una calidad menor que la
     * indicada se sustituyen por N (base indeterminada). Las calidades no cambian.
     * <p>
     * Como una N de la lectura solo encaja con el comodín N de un patrón, una base poco fiable
     * ya no puede confirmar ningún encaje. Por ejemplo, si las bases son "GATTACA" y sus
     * calidades, 40, 40, 5, 40, 40, 12, 40, enmascarar(20) devuelve una lectura con las bases
     * "GANTANA".
     * </p>
     *
     * @param calidadMinima calidad que tiene que tener una base para conservarla
     * @return nueva lectura, con el mismo identificador y las mismas calidades, y con las bases
     *         poco fiables sustituidas por N
     * @throws Exception si se produce algún error al crear la nueva lectura (no debería
     *                   ocurrir)
     */
    LecturaConCalidad enmascarar(int calidadMinima) throws Exception {
        String bases = "";
        for (int i = 0; i < getLongitud(); i++) {
            if (getCalidad(i) < calidadMinima) {
                bases += 'N';
            } else {
                bases += getBase(i);
            }
        }
        return new LecturaConCalidad(getId(), bases, calidades);
    }

    /**
     * Devuelve la lectura con el formato de un registro FASTQ: la cabecera ({@code @} seguida
     * del identificador), las bases, el separador ({@code +}) y las calidades, en cuatro líneas.
     * <p>
     * Redefine el {@link Lectura#toString()} de la superclase, que devuelve un registro FASTA.
     * </p>
     *
     * @return representación de la lectura, por ejemplo, "@L1\nGATTACA\n+\nIIIII#I"
     */
    @Override
    public String toString() {
        return "@" + getId() + "\n" + getSimbolos() + "\n+\n" + calidades;
    }
}

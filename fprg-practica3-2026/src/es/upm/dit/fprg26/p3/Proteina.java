package es.upm.dit.fprg26.p3;

/**
 * Una proteína: una secuencia de aminoácidos, por ejemplo, de un fichero FASTA de proteínas
 * (extensión .faa) o la traducción de una lectura (ver {@link CodigoGenetico}).
 * <p>
 * Cada aminoácido se representa con su código de una letra de la IUPAC. Además de los 20
 * aminoácidos estándar, se admiten la X (aminoácido desconocido, por ejemplo, si al traducir
 * un codón tiene alguna N) y el asterisco (codón de parada, que marca el final de una
 * proteína).
 * </p>
 * <p>
 * Una proteína no se puede modificar una vez creada.
 * </p>
 */
class Proteina implements Secuencia {

    /** Los 20 aminoácidos estándar, por su código de una letra. */
    static final String AMINOACIDOS = "ACDEFGHIKLMNPQRSTVWY";

    /** Símbolos que pueden aparecer en una proteína: los 20 aminoácidos, la X y el asterisco. */
    static final String SIMBOLOS = AMINOACIDOS + "X*";

    /** Identificador de la proteína. */
    private final String id;

    /** Secuencia de aminoácidos, por ejemplo, "MRGDK". */
    private final String aminoacidos;

    /**
     * Crea una proteína.
     *
     * @param id identificador de la proteína; no puede ser nulo ni estar en blanco
     * @param aminoacidos secuencia de aminoácidos; no puede ser nula ni vacía, y solo puede
     *                    contener los símbolos de {@link #SIMBOLOS}
     * @throws Exception si el identificador o la secuencia no son válidos
     */
    Proteina(String id, String aminoacidos) throws Exception {
        if (id == null || id.isBlank()) {
            throw new Exception("El identificador de la proteína no puede ser nulo ni estar en blanco");
        }
        if (aminoacidos == null || aminoacidos.isEmpty()) {
            throw new Exception("La secuencia de la proteína " + id + " no puede ser nula ni vacía");
        }
        for (int i = 0; i < aminoacidos.length(); i++) {
            if (SIMBOLOS.indexOf(aminoacidos.charAt(i)) < 0) {
                throw new Exception("La proteína " + id + " contiene el carácter '" + aminoacidos.charAt(i)
                        + "' en la posición " + i + ", que no es un aminoácido");
            }
        }
        this.id = id;
        this.aminoacidos = aminoacidos;
    }

    /**
     * Devuelve el identificador de la proteína.
     *
     * @return identificador de la proteína
     */
    public String getId() {
        return id;
    }

    /**
     * Devuelve la secuencia de aminoácidos.
     *
     * @return secuencia de la proteína, por ejemplo, "MRGDK"
     */
    public String getSimbolos() {
        return aminoacidos;
    }

    /**
     * Devuelve la longitud de la proteína (su número de aminoácidos).
     *
     * @return número de aminoácidos
     */
    public int getLongitud() {
        return aminoacidos.length();
    }

    /**
     * Devuelve el aminoácido que ocupa una posición de la proteína.
     *
     * @param posicion posición del aminoácido, empezando a contar en 0
     * @return aminoácido de esa posición
     * @throws Exception si la posición está fuera de la proteína
     */
    public char getSimbolo(int posicion) throws Exception {
        if (posicion < 0 || posicion >= getLongitud()) {
            throw new Exception("La posición " + posicion + " está fuera de la proteína " + id
                    + ", de " + getLongitud() + " aminoácidos");
        }
        return aminoacidos.charAt(posicion);
    }

    /**
     * Devuelve la proteína con el formato de un registro FASTA: la cabecera ({@code >} seguido
     * del identificador) y la secuencia, en dos líneas.
     *
     * @return representación de la proteína, por ejemplo, "&gt;P1\nMRGDK"
     */
    @Override
    public String toString() {
        return ">" + id + "\n" + aminoacidos;
    }
}

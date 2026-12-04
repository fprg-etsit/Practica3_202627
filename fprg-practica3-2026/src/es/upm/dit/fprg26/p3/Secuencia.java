package es.upm.dit.fprg26.p3;

/**
 * Una secuencia biológica: una cadena de símbolos con un identificador. Puede ser una
 * secuencia de nucleótidos, como una {@link Lectura} de ADN, o de aminoácidos, como una
 * {@link Proteina}.
 * <p>
 * Esta interfaz recoge lo que tienen en común todas las secuencias, sea cual sea su tipo de
 * símbolos. Cada clase que la implementa decide qué símbolos admite y los comprueba en su
 * constructor. Las posiciones se numeran desde 0.
 * </p>
 * <p>
 * Los métodos de una interfaz son siempre públicos, aunque no se escriba {@code public}: por
 * eso, las clases que la implementan tienen que declarar estos métodos con {@code public}.
 * </p>
 */
interface Secuencia {

    /**
     * Devuelve el identificador de la secuencia (en un fichero FASTQ o FASTA, la primera
     * palabra de la cabecera).
     *
     * @return identificador de la secuencia
     */
    String getId();

    /**
     * Devuelve los símbolos de la secuencia, por ejemplo, "GATTACA" en una lectura de ADN o
     * "MRGDK" en una proteína.
     *
     * @return símbolos de la secuencia
     */
    String getSimbolos();

    /**
     * Devuelve la longitud de la secuencia (su número de símbolos).
     *
     * @return número de símbolos de la secuencia
     */
    int getLongitud();

    /**
     * Devuelve el símbolo que ocupa una posición de la secuencia.
     *
     * @param posicion posición del símbolo, empezando a contar en 0
     * @return símbolo de esa posición
     * @throws Exception si la posición está fuera de la secuencia
     */
    char getSimbolo(int posicion) throws Exception;
}

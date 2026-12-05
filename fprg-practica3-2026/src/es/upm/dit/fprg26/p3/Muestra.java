package es.upm.dit.fprg26.p3;

import module java.base;

/**
 * Una muestra secuenciada: su identificador, su origen (dato de procedencia: de qué fichero,
 * dirección web o entrada se ha leído) y sus secuencias, en una lista.
 * <p>
 * Todas las secuencias de una muestra son del mismo tipo, que se indica entre paréntesis
 * angulares ({@code <} y {@code >}):
 * {@code Muestra<LecturaConCalidad>} para las lecturas de un fichero FASTQ,
 * {@code Muestra<Lectura>} para las de un fichero FASTA de nucleótidos y
 * {@code Muestra<Proteina>} para las de un fichero FASTA de proteínas. Dentro de la clase, ese
 * tipo se llama {@code S}: por ejemplo, el atributo {@code secuencias} es una {@code List<S>}, y
 * {@link #getSecuencia(int)} devuelve un {@code S}.
 * </p>
 * <p>
 * Una muestra no se puede modificar una vez creada. El constructor guarda una copia de la lista
 * que recibe, y {@link #getSecuencias()} devuelve otra copia. Una muestra puede no tener
 * ninguna secuencia (por ejemplo, si un filtro las descarta todas).
 * </p>
 *
 * @param <S> tipo de las secuencias de la muestra
 */
class Muestra<S extends Secuencia> {

    /** Identificador de la muestra. */
    private final String id;

    /** Origen de la muestra: de dónde se han leído sus secuencias. */
    private final String origen;

    /** Secuencias de la muestra, en el orden en que se leyeron. */
    private final List<S> secuencias;

    /**
     * Crea una muestra.
     *
     * @param id identificador de la muestra; no puede ser nulo ni estar en blanco
     * @param origen origen de la muestra (por ejemplo, la ruta del fichero del que se ha leído);
     *               no puede ser nulo ni estar en blanco
     * @param secuencias secuencias de la muestra; la lista no puede ser nula (aunque sí estar
     *                   vacía), y ninguna secuencia puede ser nula
     * @throws Exception si alguno de los datos no es válido
     */
    Muestra(String id, String origen, List<S> secuencias) throws Exception {
        if (id == null || id.isBlank()) {
            throw new Exception("El identificador de la muestra no puede ser nulo ni estar en blanco");
        }
        if (origen == null || origen.isBlank()) {
            throw new Exception("El origen de la muestra " + id + " no puede ser nulo ni estar en blanco");
        }
        if (secuencias == null) {
            throw new Exception("La lista de secuencias de la muestra " + id + " no puede ser nula");
        }
        for (int i = 0; i < secuencias.size(); i++) {
            if (secuencias.get(i) == null) {
                throw new Exception("La secuencia " + i + " de la muestra " + id + " es nula");
            }
        }
        this.id = id;
        this.origen = origen;
        // Se guarda una copia: si quien creó la muestra modifica después su lista, la muestra no cambia
        this.secuencias = new ArrayList<S>(secuencias);
    }

    /**
     * Devuelve el identificador de la muestra.
     *
     * @return identificador de la muestra
     */
    String getId() {
        return id;
    }

    /**
     * Devuelve el origen de la muestra.
     *
     * @return origen de la muestra
     */
    String getOrigen() {
        return origen;
    }

    /**
     * Devuelve cuántas secuencias tiene la muestra.
     *
     * @return número de secuencias
     */
    int getNumeroSecuencias() {
        return secuencias.size();
    }

    /**
     * Devuelve una de las secuencias de la muestra.
     *
     * @param indice posición de la secuencia en la muestra, empezando a contar en 0
     * @return secuencia que ocupa esa posición
     * @throws Exception si el índice está fuera del rango de secuencias
     */
    S getSecuencia(int indice) throws Exception {
        if (indice < 0 || indice >= secuencias.size()) {
            throw new Exception("La muestra " + id + " no tiene secuencia " + indice
                    + " (tiene " + secuencias.size() + ")");
        }
        return secuencias.get(indice);
    }

    /**
     * Devuelve todas las secuencias de la muestra, por ejemplo, para recorrerlas con un bucle
     * for-each. Si la muestra es una {@code Muestra<LecturaConCalidad>}:
     * {@code for (LecturaConCalidad lectura : muestra.getSecuencias())}.
     * <p>
     * Devuelve una copia de la lista: modificarla no cambia la muestra.
     * </p>
     *
     * @return copia de la lista de secuencias de la muestra
     */
    List<S> getSecuencias() {
        return new ArrayList<S>(secuencias);
    }

    /**
     * Devuelve una nueva muestra, con el mismo identificador y el mismo origen, que solo
     * contiene las secuencias que acepta un filtro, en el mismo orden.
     * <p>
     * Por ejemplo, con un {@link FiltroErroresEsperados} se descartan las lecturas poco
     * fiables de una muestra leída de un fichero FASTQ.
     * </p>
     * <p>
     * El filtro es para el mismo tipo de secuencia que la muestra: una
     * {@code Muestra<LecturaConCalidad>} se filtra con un {@code Filtro<LecturaConCalidad>},
     * como un {@link FiltroErroresEsperados} o un {@code FiltroLongitudMinima<LecturaConCalidad>}.
     * </p>
     *
     * @param filtro filtro que se aplica (puede asumir que nunca es null)
     * @return nueva muestra con las secuencias que acepta el filtro
     * @throws Exception si el filtro lanza una excepción al examinar alguna secuencia
     */
    Muestra<S> filtrar(Filtro<S> filtro) throws Exception {
        List<S> aceptadas = new ArrayList<S>();
        // TODO: añadir a la lista aceptadas, en orden, las secuencias que acepta el filtro
        return new Muestra<S>(id, origen, aceptadas);
    }

    /**
     * Devuelve una descripción de la muestra: su identificador, su origen y su número de
     * secuencias.
     *
     * @return descripción de la muestra, por ejemplo, "M1 (datos/m1.fastq, 120 secuencias)"
     */
    @Override
    public String toString() {
        return id + " (" + origen + ", " + secuencias.size() + " secuencias)";
    }
}

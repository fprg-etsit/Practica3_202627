package es.upm.dit.fprg26.p3;

import module java.base;

/**
 * Un microarray: un chip con reconocedores de patrones (sondas o motivos) colocados en una
 * cuadrícula, fila a fila.
 * <p>
 * Al analizar una muestra, se cuenta cuántas de sus secuencias reconoce cada punto del chip:
 * cuantas más, más se ilumina (es la <em>intensidad</em> del punto).
 * </p>
 * <p>
 * Todos los reconocedores de un chip buscan en el mismo tipo de secuencia, que se indica entre
 * paréntesis angulares ({@code <} y {@code >}): {@code Microarray<Lectura>} es un chip de
 * sondas de ADN, y {@code Microarray<Proteina>}, un panel de motivos de proteínas. Dentro de
 * la clase, ese tipo se llama {@code S}: los reconocedores son de tipo {@code Reconocedor<S>}.
 * El código de la clase no sabe si son sondas o motivos: solo usa los métodos de
 * {@link Reconocedor}.
 * </p>
 * <p>
 * Un chip analiza muestras de su mismo tipo de secuencia: un {@code Microarray<Lectura>},
 * muestras {@code Muestra<Lectura>}, y un {@code Microarray<LecturaConCalidad>}, muestras
 * {@code Muestra<LecturaConCalidad>} (las de un fichero FASTQ). Por eso, para analizar con
 * sondas una muestra FASTQ, cada sonda se envuelve en un {@link ReconocedorFiable} (ver
 * {@link DatosEjemplo#panelDePatogenosParaFastq(double)}).
 * </p>
 * <p>
 * Los reconocedores ocupan la cuadrícula fila a fila, en el orden en que se dan al crear el
 * chip. Si su número no es múltiplo del número de columnas, la última fila queda incompleta.
 * </p>
 *
 * @param <S> tipo de las secuencias en que buscan los reconocedores del chip
 */
class Microarray<S extends Secuencia> {

    /** Nombre del microarray. */
    private final String nombre;

    /** Número de columnas de la cuadrícula. */
    private final int columnas;

    /** Reconocedores del chip, fila a fila. */
    private final List<Reconocedor<S>> reconocedores;

    /**
     * Crea un microarray.
     *
     * @param nombre nombre del microarray; no puede ser nulo ni estar en blanco
     * @param columnas número de columnas de la cuadrícula; tiene que ser positivo
     * @param reconocedores reconocedores del chip, fila a fila; la lista no puede ser nula ni
     *                      estar vacía, ninguno puede ser nulo y no puede haber dos con el
     *                      mismo nombre
     * @throws Exception si alguno de los datos no es válido
     */
    Microarray(String nombre, int columnas, List<Reconocedor<S>> reconocedores) throws Exception {
        if (nombre == null || nombre.isBlank()) {
            throw new Exception("El nombre del microarray no puede ser nulo ni estar en blanco");
        }
        if (columnas < 1) {
            throw new Exception("El microarray " + nombre + " tiene que tener al menos una columna");
        }
        if (reconocedores == null || reconocedores.isEmpty()) {
            throw new Exception("El microarray " + nombre + " tiene que tener al menos un reconocedor");
        }
        Set<String> nombres = new HashSet<String>();
        for (int i = 0; i < reconocedores.size(); i++) {
            if (reconocedores.get(i) == null) {
                throw new Exception("El microarray " + nombre + " tiene un reconocedor nulo");
            }
            if (!nombres.add(reconocedores.get(i).getNombre())) {
                throw new Exception("El microarray " + nombre + " tiene dos reconocedores con el nombre "
                        + reconocedores.get(i).getNombre());
            }
        }
        this.nombre = nombre;
        this.columnas = columnas;
        this.reconocedores = new ArrayList<Reconocedor<S>>(reconocedores);
    }

    /**
     * Devuelve el nombre del microarray.
     *
     * @return nombre del microarray
     */
    String getNombre() {
        return nombre;
    }

    /**
     * Devuelve el número de filas de la cuadrícula (la última puede estar incompleta).
     *
     * @return número de filas
     */
    int getFilas() {
        return (reconocedores.size() + columnas - 1) / columnas;
    }

    /**
     * Devuelve el número de columnas de la cuadrícula.
     *
     * @return número de columnas
     */
    int getColumnas() {
        return columnas;
    }

    /**
     * Devuelve el número de reconocedores del chip.
     *
     * @return número de reconocedores
     */
    int getNumeroReconocedores() {
        return reconocedores.size();
    }

    /**
     * Devuelve el reconocedor que ocupa un punto de la cuadrícula.
     *
     * @param fila fila del punto, empezando a contar en 0
     * @param columna columna del punto, empezando a contar en 0
     * @return reconocedor de ese punto
     * @throws Exception si el punto está fuera de la cuadrícula o está vacío (al final de una
     *                   última fila incompleta)
     */
    Reconocedor<S> getReconocedor(int fila, int columna) throws Exception {
        int indice = fila * columnas + columna;
        if (fila < 0 || columna < 0 || columna >= columnas || indice >= reconocedores.size()) {
            throw new Exception("No hay ningún reconocedor en el punto (" + fila + ", " + columna
                    + ") del microarray " + nombre);
        }
        return reconocedores.get(indice);
    }

    /**
     * Devuelve todos los reconocedores del chip, fila a fila.
     * <p>
     * Devuelve una copia de la lista: modificarla no cambia el microarray.
     * </p>
     *
     * @return copia de la lista de reconocedores
     */
    List<Reconocedor<S>> getReconocedores() {
        return new ArrayList<Reconocedor<S>>(reconocedores);
    }

    /**
     * Cuenta cuántas secuencias de una muestra reconoce cada reconocedor del chip.
     * <p>
     * Devuelve un mapa ({@link HashMap}) con una entrada por reconocedor: la clave es el nombre
     * del reconocedor, y el valor, el número de secuencias de la muestra que reconoce (0 si no
     * reconoce ninguna).
     * </p>
     * <p>
     * {@link Reconocedor#reconoce(Secuencia)} puede lanzar una excepción. Como en la práctica
     * 2, este método la captura: si no se puede saber si un reconocedor reconoce una secuencia,
     * no se cuenta, y se escribe en la consola ({@code IO.println}) un mensaje con el nombre del
     * reconocedor y el motivo (el mensaje de la excepción), por ejemplo:
     * {@code No se sabe si VirusA reconoce una secuencia: …}.
     * </p>
     *
     * @param muestra muestra que se analiza (puede asumir que nunca es null)
     * @return mapa con el número de secuencias que reconoce cada reconocedor, por su nombre
     */
    Map<String, Integer> contar(Muestra<S> muestra) {
        // TODO: desarrollar
        return null;
    }

    /**
     * Analiza una muestra con el chip en la fecha actual: cuenta cuántas secuencias reconoce
     * cada reconocedor (ver {@link #contar(Muestra)}) y guarda el resultado en un
     * {@link Analisis}.
     *
     * @param muestra muestra que se analiza (puede asumir que nunca es null)
     * @return resultado del análisis
     * @throws Exception si no se puede crear el análisis (por ejemplo, si {@link #contar(Muestra)}
     *                   devuelve null)
     */
    Analisis analizar(Muestra<S> muestra) throws Exception {
        return new Analisis(muestra.getId(), muestra.getOrigen(), nombre, LocalDate.now().toString(),
                muestra.getNumeroSecuencias(), contar(muestra));
    }

    /**
     * Devuelve una descripción del microarray: su nombre, su tamaño y su número de
     * reconocedores.
     *
     * @return descripción del microarray, por ejemplo, "Panel A (3x4, 12 reconocedores)"
     */
    @Override
    public String toString() {
        return nombre + " (" + getFilas() + "x" + columnas + ", " + reconocedores.size() + " reconocedores)";
    }
}

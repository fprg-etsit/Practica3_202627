package es.upm.dit.fprg26.p3;

import module java.base;

/**
 * Un reconocedor que solo da por buenos los encajes fiables de una sonda: los de las posiciones
 * en que las bases de la lectura que coinciden con el patrón tienen una fiabilidad mínima (ver
 * {@link LecturaConCalidad#getFiabilidad(int, int)}).
 * <p>
 * No busca el patrón por sí mismo: se lo pide a la sonda que <em>envuelve</em>, y después
 * descarta las posiciones poco fiables. Es otra forma de combinar clases mediante interfaces:
 * un {@code ReconocedorFiable} es un {@link Reconocedor} que contiene otro objeto (la sonda) y
 * le delega el trabajo, añadiendo algo por su cuenta.
 * </p>
 * <p>
 * Como necesita las calidades, solo busca en lecturas con calidad
 * ({@code Reconocedor<LecturaConCalidad>}). Por eso, con estos reconocedores se construye un
 * {@code Microarray<LecturaConCalidad>}, el chip que analiza las muestras de ficheros FASTQ
 * (ver {@link DatosEjemplo#chipParaFastq(String, int, List, double)}). Con fiabilidad mínima
 * 0, un reconocedor fiable reconoce las mismas lecturas que su sonda.
 * </p>
 * <p>
 * No es necesario entender el código de esta clase para hacer la práctica.
 * </p>
 */
class ReconocedorFiable implements Reconocedor<LecturaConCalidad> {

    /**
     * Sonda que busca el patrón. Se guarda como un {@code Reconocedor<Lectura>}, porque solo
     * se usan los métodos de la interfaz.
     */
    private final Reconocedor<Lectura> sonda;

    /** Longitud del patrón de la sonda: el número de bases de cada encaje. */
    private final int longitud;

    /** Fiabilidad mínima de un encaje para darlo por bueno. */
    private final double fiabilidadMinima;

    /**
     * Crea un reconocedor fiable.
     *
     * @param sonda sonda que busca el patrón; no puede ser nula
     * @param fiabilidadMinima fiabilidad mínima de un encaje, entre 0 y 1
     * @throws Exception si la sonda es nula o la fiabilidad no está entre 0 y 1
     */
    ReconocedorFiable(Sonda sonda, double fiabilidadMinima) throws Exception {
        if (sonda == null) {
            throw new Exception("La sonda de un reconocedor fiable no puede ser nula");
        }
        if (fiabilidadMinima < 0 || fiabilidadMinima > 1) {
            throw new Exception("La fiabilidad mínima tiene que estar entre 0 y 1: " + fiabilidadMinima);
        }
        this.sonda = sonda;
        this.longitud = sonda.getLongitud();
        this.fiabilidadMinima = fiabilidadMinima;
    }

    /**
     * Crea un reconocedor fiable por cada sonda de una lista, todos con la misma fiabilidad
     * mínima.
     *
     * @param sondas sondas que se envuelven
     * @param fiabilidadMinima fiabilidad mínima de un encaje, entre 0 y 1
     * @return lista de reconocedores fiables, en el mismo orden que las sondas, lista para crear
     *         un {@code Microarray<LecturaConCalidad>}
     * @throws Exception si alguna sonda es nula o la fiabilidad no está entre 0 y 1
     */
    static List<Reconocedor<LecturaConCalidad>> envolver(List<Sonda> sondas, double fiabilidadMinima)
            throws Exception {
        List<Reconocedor<LecturaConCalidad>> fiables = new ArrayList<Reconocedor<LecturaConCalidad>>();
        for (Sonda sonda : sondas) {
            fiables.add(new ReconocedorFiable(sonda, fiabilidadMinima));
        }
        return fiables;
    }

    /**
     * Devuelve el nombre de la sonda.
     *
     * @return nombre de la sonda
     */
    public String getNombre() {
        return sonda.getNombre();
    }

    /**
     * Devuelve el patrón de la sonda.
     *
     * @return patrón de la sonda
     */
    public String getPatron() {
        return sonda.getPatron();
    }

    /**
     * Busca la primera posición de una lectura en que encaja la sonda con la fiabilidad mínima.
     *
     * @param lectura lectura en la que se busca el patrón (puede asumir que nunca es null)
     * @return primera posición fiable, o -1 si no hay ninguna
     * @throws Exception si se produce algún error al buscar el patrón o al calcular la
     *                   fiabilidad
     */
    public int encontrarEn(LecturaConCalidad lectura) throws Exception {
        List<Integer> posiciones = encontrarTodasEn(lectura);
        if (posiciones.isEmpty()) {
            return -1;
        }
        return posiciones.get(0);
    }

    /**
     * Busca todas las posiciones de una lectura en que encaja la sonda con la fiabilidad
     * mínima: las que encuentra la sonda, salvo aquellas en que las bases que coinciden con el
     * patrón no alcanzan la fiabilidad mínima. Con fiabilidad mínima 0 no calcula la
     * fiabilidad: devuelve todas las posiciones que encuentra la sonda.
     *
     * @param lectura lectura en la que se busca el patrón (puede asumir que nunca es null)
     * @return lista con las posiciones fiables, de menor a mayor
     * @throws Exception si se produce algún error al buscar el patrón o al calcular la
     *                   fiabilidad
     */
    public List<Integer> encontrarTodasEn(LecturaConCalidad lectura) throws Exception {
        List<Integer> fiables = new ArrayList<Integer>();
        for (int posicion : sonda.encontrarTodasEn(lectura)) {
            if (fiabilidadMinima == 0 || lectura.getFiabilidad(posicion, longitud) >= fiabilidadMinima) {
                fiables.add(posicion);
            }
        }
        return fiables;
    }

    /**
     * Indica si la sonda encaja con la lectura con la fiabilidad mínima en alguna posición.
     *
     * @param lectura lectura que se analiza (puede asumir que nunca es null)
     * @return true si hay alguna posición fiable; false en otro caso
     * @throws Exception si se produce algún error al buscar el patrón o al calcular la
     *                   fiabilidad
     */
    public boolean reconoce(LecturaConCalidad lectura) throws Exception {
        return encontrarEn(lectura) >= 0;
    }

    /**
     * Devuelve una descripción del reconocedor: la de la sonda y la fiabilidad mínima.
     *
     * @return descripción del reconocedor, por ejemplo, "Virus A [ACCGTTAGCTGA] (fiabilidad ≥ 0.9)"
     */
    @Override
    public String toString() {
        return sonda + " (fiabilidad ≥ " + fiabilidadMinima + ")";
    }
}

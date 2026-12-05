package es.upm.dit.fprg26.p3;

import module java.base;

/**
 * Un código genético: la tabla que indica qué aminoácido codifica cada codón (cada grupo de
 * tres bases) del ADN. Sirve para traducir lecturas de ADN a proteínas, y buscar en ellas
 * motivos de proteínas (ver {@link Motivo}).
 * <p>
 * La tabla se guarda en un mapa, {@code Map<String, Character>}, que asocia cada uno de los 64
 * codones con el código de una letra de su aminoácido, o con un asterisco si es un codón de
 * parada. Por ejemplo, en el código estándar, el codón "ATG" se asocia con 'M' (metionina), y
 * "TAA", con '*'.
 * </p>
 * <p>
 * El mapa se construye a partir de una cadena de 64 letras, con los aminoácidos de los codones
 * en un orden fijo, que es como publica el NCBI cada código genético (ver
 * {@link #ESTANDAR}). Así, la tabla es un dato y no código: para usar otro código genético,
 * basta con otra cadena. Si la tabla se escribiera con un {@code switch}, como en la práctica 1,
 * habría que escribir otro método.
 * </p>
 * <h2>Los seis marcos de lectura</h2>
 * <p>
 * Una lectura se puede traducir de seis formas, llamadas <em>marcos de lectura</em>: empezando
 * en su primera, segunda o tercera base (marcos +1, +2 y +3), o en la primera, segunda o
 * tercera base de su complementaria inversa (marcos −1, −2 y −3), que es la secuencia de la
 * otra hebra. Como no se sabe de qué hebra procede una lectura, ni dónde empieza en ella un
 * codón, se traducen los seis marcos.
 * </p>
 * <p>
 * No es necesario entender el código de esta clase para hacer la práctica; basta con saber qué
 * hace cada método.
 * </p>
 */
class CodigoGenetico {

    /** Las cuatro bases, en el orden en que el NCBI ordena los codones. */
    static final String BASES = "TCAG";

    /**
     * Aminoácidos del código genético estándar (tabla 1 del NCBI), uno por codón. Los codones
     * están ordenados según {@link #BASES}: TTT, TTC, TTA, TTG, TCT, TCC... GGG. Por ejemplo, la
     * primera letra, F, indica que el codón TTT codifica la fenilalanina.
     */
    static final String ESTANDAR = "FFLLSSSSYY**CC*WLLLLPPPPHHQQRRRRIIIMTTTTNNKKSSRRVVVVAAAADDEEGGGG";

    /**
     * Aminoácidos del código genético mitocondrial de los vertebrados (tabla 2 del NCBI). Se
     * diferencia del estándar en cuatro codones: TGA codifica el triptófano (W), ATA la
     * metionina (M), y AGA y AGG son codones de parada.
     */
    static final String MITOCONDRIAL_VERTEBRADOS =
            "FFLLSSSSYY**CCWWLLLLPPPPHHQQRRRRIIMMTTTTNNKKSS**VVVVAAAADDEEGGGG";

    /** Nombre del código genético. */
    private final String nombre;

    /** Aminoácido que codifica cada codón. */
    private final Map<String, Character> tabla = new HashMap<String, Character>();

    /**
     * Crea un código genético a partir de los aminoácidos de sus 64 codones.
     *
     * @param nombre nombre del código genético; no puede ser nulo ni estar en blanco
     * @param aminoacidos cadena de 64 caracteres con el aminoácido de cada codón, en el orden
     *                    del NCBI (por ejemplo, {@link #ESTANDAR}); cada carácter tiene que ser
     *                    un aminoácido o un asterisco
     * @throws Exception si el nombre o la cadena de aminoácidos no son válidos
     */
    CodigoGenetico(String nombre, String aminoacidos) throws Exception {
        if (nombre == null || nombre.isBlank()) {
            throw new Exception("El nombre del código genético no puede ser nulo ni estar en blanco");
        }
        if (aminoacidos == null || aminoacidos.length() != 64) {
            throw new Exception("El código genético " + nombre + " tiene que tener 64 aminoácidos, uno por codón");
        }
        int indice = 0;
        for (int primera = 0; primera < BASES.length(); primera++) {
            for (int segunda = 0; segunda < BASES.length(); segunda++) {
                for (int tercera = 0; tercera < BASES.length(); tercera++) {
                    char aminoacido = aminoacidos.charAt(indice);
                    if (Proteina.AMINOACIDOS.indexOf(aminoacido) < 0 && aminoacido != '*') {
                        throw new Exception("El código genético " + nombre + " tiene un aminoácido no válido: '"
                                + aminoacido + "'");
                    }
                    String codon = "" + BASES.charAt(primera) + BASES.charAt(segunda) + BASES.charAt(tercera);
                    tabla.put(codon, aminoacido);
                    indice++;
                }
            }
        }
        this.nombre = nombre;
    }

    /**
     * Devuelve el código genético estándar.
     *
     * @return código genético estándar
     */
    static CodigoGenetico estandar() {
        try {
            return new CodigoGenetico("estándar", ESTANDAR);
        } catch (Exception e) {
            throw new IllegalStateException("El código genético estándar no es válido", e);
        }
    }

    /**
     * Devuelve el nombre del código genético.
     *
     * @return nombre del código genético
     */
    String getNombre() {
        return nombre;
    }

    /**
     * Devuelve el aminoácido que codifica un codón. Si el codón no está en la tabla (por
     * ejemplo, porque tiene alguna N), devuelve 'X', el aminoácido desconocido.
     *
     * @param codon codón, de tres bases
     * @return código de una letra del aminoácido, '*' si es un codón de parada, o 'X' si no se
     *         conoce
     */
    char traducir(String codon) {
        return tabla.getOrDefault(codon, 'X');
    }

    /**
     * Traduce una lectura en uno de sus seis marcos de lectura.
     * <p>
     * La proteína resultante tiene como identificador el de la lectura seguido del marco: por
     * ejemplo, al traducir la lectura "L7" en el marco −2, "L7_-2". Por ejemplo, la lectura
     * "ATGCGTGGTGATTAA" se traduce en el marco +1 como "MRGD*", y en el +2 como "CVVI".
     * </p>
     *
     * @param lectura lectura que se traduce (puede asumir que nunca es null)
     * @param marco marco de lectura: 1, 2 o 3 para traducir a partir de la primera, segunda o
     *              tercera base de la lectura; −1, −2 o −3 para hacerlo a partir de la primera,
     *              segunda o tercera base de su complementaria inversa
     * @return proteína traducida
     * @throws Exception si el marco no es válido o la lectura es demasiado corta para tener un
     *                   codón en ese marco
     */
    Proteina traducir(Lectura lectura, int marco) throws Exception {
        if (marco == 0 || marco < -3 || marco > 3) {
            throw new Exception("El marco de lectura tiene que ser 1, 2, 3, -1, -2 o -3: " + marco);
        }
        String bases = lectura.getSimbolos();
        if (marco < 0) {
            bases = complementariaInversa(bases);
        }
        String aminoacidos = "";
        for (int i = Math.abs(marco) - 1; i + 3 <= bases.length(); i += 3) {
            aminoacidos += traducir(bases.substring(i, i + 3));
        }
        String id = lectura.getId() + "_" + (marco > 0 ? "+" : "") + marco;
        return new Proteina(id, aminoacidos);
    }

    /**
     * Traduce una lectura en sus seis marcos de lectura: +1, +2, +3, −1, −2 y −3. Si la lectura
     * es tan corta que no tiene ningún codón en algún marco, ese marco no se incluye.
     *
     * @param lectura lectura que se traduce (puede asumir que nunca es null)
     * @return lista con las proteínas traducidas, en el orden de los marcos
     * @throws Exception si se produce algún error al traducir (no debería ocurrir)
     */
    List<Proteina> traducirSeisMarcos(Lectura lectura) throws Exception {
        List<Proteina> proteinas = new ArrayList<Proteina>();
        for (int marco : new int[] { 1, 2, 3, -1, -2, -3 }) {
            if (Math.abs(marco) + 2 <= lectura.getLongitud()) {
                proteinas.add(traducir(lectura, marco));
            }
        }
        return proteinas;
    }

    /**
     * Traduce todas las lecturas de una muestra en sus seis marcos de lectura (ver
     * {@link #traducirSeisMarcos(Lectura)}). La muestra resultante tiene el mismo
     * identificador, y su origen indica que es una traducción.
     * <p>
     * La muestra puede ser de lecturas sin calidad ({@code Muestra<Lectura>}) o con calidad
     * ({@code Muestra<LecturaConCalidad>}): es un método genérico, con su propio tipo entre
     * paréntesis angulares ({@code <} y {@code >}), {@code L}, que es el de las lecturas de la
     * muestra.
     * </p>
     *
     * @param <L> tipo de las lecturas de la muestra
     * @param muestra muestra que se traduce (puede asumir que nunca es null)
     * @return muestra de proteínas, con seis proteínas por cada lectura (o menos, si alguna es
     *         muy corta)
     * @throws Exception si se produce algún error al traducir (no debería ocurrir)
     */
    <L extends Lectura> Muestra<Proteina> traducir(Muestra<L> muestra) throws Exception {
        List<Proteina> proteinas = new ArrayList<Proteina>();
        for (Lectura lectura : muestra.getSecuencias()) {
            proteinas.addAll(traducirSeisMarcos(lectura));
        }
        return new Muestra<Proteina>(muestra.getId(), muestra.getOrigen() + ", traducida en seis marcos", proteinas);
    }

    /** Devuelve la complementaria inversa de una secuencia de bases: la de la otra hebra, leída en el mismo sentido. */
    private static String complementariaInversa(String bases) throws Exception {
        String inversa = "";
        for (int i = bases.length() - 1; i >= 0; i--) {
            inversa += Lectura.complementaria(bases.charAt(i));
        }
        return inversa;
    }

    /**
     * Devuelve una descripción del código genético.
     *
     * @return descripción del código genético, por ejemplo, "Código genético estándar"
     */
    @Override
    public String toString() {
        return "Código genético " + nombre;
    }
}

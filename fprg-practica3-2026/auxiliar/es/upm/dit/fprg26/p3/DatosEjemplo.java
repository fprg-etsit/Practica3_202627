package es.upm.dit.fprg26.p3;

import module java.base;

/**
 * Microarrays y muestras de ejemplo para las pruebas y para la interfaz gráfica.
 * <p>
 * Los ficheros de ejemplo están en la carpeta {@code datos} del proyecto:
 * </p>
 * <ul>
 *   <li>{@code sondas.fna}: las 12 sondas de un panel de patógenos (FASTA de nucleótidos,
 *       con comodines IUPAC).</li>
 *   <li>{@code motivos.dat}: 8 motivos de proteínas, con los patrones de PROSITE (formato
 *       PROSITE).</li>
 *   <li>{@code m1.fastq}: muestra del paciente 1 (FASTQ), con 40 lecturas de calidad
 *       variable.</li>
 *   <li>{@code m2.fna}: muestra del paciente 2 (FASTA de nucleótidos, sin calidades), con 24
 *       lecturas; algunas codifican motivos de proteínas.</li>
 *   <li>{@code proteinas.faa}: 8 proteínas (FASTA de aminoácidos).</li>
 *   <li>{@code consola.fastq}: tres registros cortos, para copiarlos en la consola.</li>
 *   <li>{@code con-errores.fastq} y {@code mal-formado.fastq}: registros con errores de
 *       contenido y de estructura.</li>
 * </ul>
 * <p>
 * Las secuencias son <strong>sintéticas</strong>: se han generado para la práctica y no
 * corresponden a ningún organismo real. Los patrones de los motivos sí son reales: son los de
 * PROSITE.
 * </p>
 * <p>
 * Los chips se leen directamente de sus ficheros, sin usar la clase {@link Fuentes}, para que
 * se puedan usar aunque esa clase esté incompleta. Como un fichero FASTA no indica la forma de
 * la cuadrícula, se colocan en una cuadrícula casi cuadrada (ver {@link #columnasPara(int)}).
 * </p>
 * <p>
 * Un chip analiza muestras de su mismo tipo de secuencia. Por eso, de cada chip de sondas hay
 * dos versiones: la normal ({@code Microarray<Lectura>}), para muestras de lecturas sin
 * calidad, como las de un fichero FASTA, y la versión «para FASTQ»
 * ({@code Microarray<LecturaConCalidad>}), para muestras de lecturas con calidad, como las que
 * devuelve {@link LectorFastq#leer(String, String, BufferedReader)}. Con fiabilidad mínima 0, las
 * dos reconocen las mismas lecturas (ver {@link #chipParaFastq(String, int, List, double)}).
 * </p>
 * <p>
 * No es necesario entender el código de esta clase para hacer la práctica; basta con saber qué
 * datos ofrece cada método.
 * </p>
 */
final class DatosEjemplo {

    /** Carpeta de los ficheros de ejemplo, relativa a la carpeta del proyecto. */
    static final String CARPETA = "datos";

    /** Fichero FASTA con las sondas del panel de patógenos. */
    static final String SONDAS = CARPETA + "/sondas.fna";

    /** Fichero PROSITE con los motivos del panel de motivos. */
    static final String MOTIVOS = CARPETA + "/motivos.dat";

    /** Fichero FASTQ con la muestra del paciente 1. */
    static final String M1 = CARPETA + "/m1.fastq";

    /** Fichero FASTA de nucleótidos con la muestra del paciente 2. */
    static final String M2 = CARPETA + "/m2.fna";

    /** Fichero FASTA de aminoácidos con proteínas. */
    static final String PROTEINAS = CARPETA + "/proteinas.faa";

    /**
     * Dirección web de ejemplo: la copia de {@code m1.fastq} de la carpeta del proyecto, que
     * publica en la web, con GitHub Pages, el repositorio de la práctica.
     */
    static final String URL_EJEMPLO = "https://fprg-etsit.github.io/Practica3_202627/datos/m1.fastq";

    private DatosEjemplo() {
        // No se instancia: solo contiene métodos estáticos
    }

    /**
     * Devuelve el número de columnas de una cuadrícula casi cuadrada para un número de puntos:
     * la raíz cuadrada, redondeada hacia arriba. Por ejemplo, 12 puntos se colocan en 4
     * columnas (y 3 filas), y 8, en 3 columnas (y 3 filas, la última incompleta).
     *
     * @param puntos número de puntos de la cuadrícula
     * @return número de columnas
     */
    static int columnasPara(int puntos) {
        return Math.max(1, (int) Math.ceil(Math.sqrt(puntos)));
    }

    /**
     * Crea un chip de sondas para analizar muestras de lecturas con calidad, como las de un
     * fichero FASTQ: un {@code Microarray<LecturaConCalidad>} en el que cada sonda se envuelve
     * en un {@link ReconocedorFiable}. Con fiabilidad mínima 0, cada punto del chip reconoce
     * las mismas lecturas que su sonda; con una mayor, solo cuenta los encajes fiables.
     *
     * @param nombre nombre del chip
     * @param columnas número de columnas de la cuadrícula
     * @param sondas sondas del chip, fila a fila
     * @param fiabilidadMinima fiabilidad mínima de un encaje, entre 0 y 1
     * @return chip para muestras de lecturas con calidad
     * @throws Exception si alguno de los datos no es válido
     */
    static Microarray<LecturaConCalidad> chipParaFastq(String nombre, int columnas, List<Sonda> sondas,
            double fiabilidadMinima) throws Exception {
        return new Microarray<LecturaConCalidad>(nombre, columnas, ReconocedorFiable.envolver(sondas, fiabilidadMinima));
    }

    /**
     * Devuelve las tres sondas del chip de prueba, que se diferencian en sus comodines:
     * GATTACA (exacta), GANTACA (con N) y GAYTRCA (con Y y R).
     *
     * @return lista de sondas
     * @throws Exception si alguna sonda no se puede crear
     */
    static List<Sonda> sondasDePrueba() throws Exception {
        return List.of(new Sonda("Exacta", "GATTACA"), new Sonda("Con N", "GANTACA"),
                new Sonda("Con Y y R", "GAYTRCA"));
    }

    /**
     * Devuelve un chip de prueba de 1x3 con las tres sondas de {@link #sondasDePrueba()}, para
     * muestras de lecturas sin calidad.
     *
     * @return chip de prueba
     * @throws Exception si alguno de los objetos no se puede crear
     */
    static Microarray<Lectura> chipDePrueba() throws Exception {
        List<Reconocedor<Lectura>> sondas = new ArrayList<Reconocedor<Lectura>>(sondasDePrueba());
        return new Microarray<Lectura>("Chip de prueba", 3, sondas);
    }

    /**
     * Devuelve el chip de prueba de 1x3 para muestras de lecturas con calidad, como las de un
     * fichero FASTQ (ver {@link #chipParaFastq(String, int, List, double)}).
     *
     * @param fiabilidadMinima fiabilidad mínima de un encaje, entre 0 y 1; con 0, reconoce las
     *                         mismas lecturas que {@link #chipDePrueba()}
     * @return chip de prueba para lecturas con calidad
     * @throws Exception si alguno de los objetos no se puede crear
     */
    static Microarray<LecturaConCalidad> chipDePruebaParaFastq(double fiabilidadMinima) throws Exception {
        return chipParaFastq("Chip de prueba", 3, sondasDePrueba(), fiabilidadMinima);
    }

    /**
     * Devuelve una muestra de prueba con tres lecturas: GATTACA, GANTACA y TTGACTGCATT.
     *
     * @return muestra de prueba
     * @throws Exception si alguno de los objetos no se puede crear
     */
    static Muestra<Lectura> muestraDePrueba() throws Exception {
        return new Muestra<Lectura>("Prueba", "DatosEjemplo", List.of(new Lectura("L1", "GATTACA"),
                new Lectura("L2", "GANTACA"), new Lectura("L3", "TTGACTGCATT")));
    }

    /**
     * Lee las sondas del panel de patógenos de {@link #SONDAS}.
     *
     * @return lista de sondas
     * @throws Exception si no se puede leer el fichero
     */
    static List<Sonda> sondas() throws Exception {
        try (BufferedReader entrada = Files.newBufferedReader(Path.of(SONDAS))) {
            return new LectorFasta().leerSondas(entrada);
        }
    }

    /**
     * Devuelve el panel de patógenos: un chip de 3x4 con las 12 sondas de {@link #SONDAS}, para
     * muestras de lecturas sin calidad, como las de un fichero FASTA ({@code .fna}).
     *
     * @return panel de patógenos
     * @throws Exception si no se puede leer el fichero o crear el chip
     */
    static Microarray<Lectura> panelDePatogenos() throws Exception {
        List<Reconocedor<Lectura>> sondas = new ArrayList<Reconocedor<Lectura>>(sondas());
        return new Microarray<Lectura>("Panel de patógenos (sintético)", columnasPara(sondas.size()), sondas);
    }

    /**
     * Devuelve el panel de patógenos para muestras de lecturas con calidad, como las de un
     * fichero FASTQ: cada sonda se envuelve en un {@link ReconocedorFiable}, que solo da por
     * buenos los encajes con una fiabilidad mínima.
     *
     * @param fiabilidadMinima fiabilidad mínima de un encaje, entre 0 y 1; con 0, reconoce las
     *                         mismas lecturas que {@link #panelDePatogenos()}
     * @return panel de patógenos para lecturas con calidad
     * @throws Exception si no se puede leer el fichero o crear el chip
     */
    static Microarray<LecturaConCalidad> panelDePatogenosParaFastq(double fiabilidadMinima) throws Exception {
        List<Sonda> sondas = sondas();
        String nombre = "Panel de patógenos (sintético)";
        if (fiabilidadMinima > 0) {
            nombre = "Panel de patógenos (sintético, fiabilidad ≥ " + fiabilidadMinima + ")";
        }
        return chipParaFastq(nombre, columnasPara(sondas.size()), sondas, fiabilidadMinima);
    }

    /**
     * Devuelve el panel de motivos: los 8 motivos de {@link #MOTIVOS}, en una cuadrícula de 3
     * columnas.
     *
     * @return panel de motivos
     * @throws Exception si no se puede leer el fichero o crear el chip
     */
    static Microarray<Proteina> panelDeMotivos() throws Exception {
        try (BufferedReader entrada = Files.newBufferedReader(Path.of(MOTIVOS))) {
            List<Reconocedor<Proteina>> motivos = new ArrayList<Reconocedor<Proteina>>(new LectorProsite().leer(entrada));
            return new Microarray<Proteina>("Motivos de PROSITE", columnasPara(motivos.size()), motivos);
        }
    }

    /**
     * Enmascara todas las lecturas de una muestra (ver {@link LecturaConCalidad#enmascarar(int)}).
     *
     * @param muestra muestra de lecturas con calidad
     * @param calidadMinima calidad que tiene que tener una base para conservarla
     * @return nueva muestra, con el mismo identificador y el mismo origen, y las lecturas
     *         enmascaradas
     * @throws Exception si no se puede enmascarar alguna lectura
     */
    static Muestra<LecturaConCalidad> enmascarar(Muestra<LecturaConCalidad> muestra, int calidadMinima)
            throws Exception {
        List<LecturaConCalidad> enmascaradas = new ArrayList<LecturaConCalidad>();
        for (LecturaConCalidad lectura : muestra.getSecuencias()) {
            enmascaradas.add(lectura.enmascarar(calidadMinima));
        }
        return new Muestra<LecturaConCalidad>(muestra.getId(), muestra.getOrigen() + ", enmascarada con calidad " + calidadMinima,
                enmascaradas);
    }
}

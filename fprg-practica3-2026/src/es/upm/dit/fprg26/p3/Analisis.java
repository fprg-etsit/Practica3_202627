package es.upm.dit.fprg26.p3;

import module java.base;
import module java.desktop;
import java.util.List;

/**
 * El resultado de analizar una muestra con un microarray: de qué muestra se trata y de dónde
 * se leyó, con qué chip y en qué fecha se analizó, cuántas secuencias tenía y cuántas
 * reconoció cada punto del chip.
 * <p>
 * El resultado se puede guardar en un fichero XML con {@link #guardar(String)} y volver a
 * leer con {@link #cargar(String)}, para consultarlo más adelante sin repetir el análisis.
 * Para eso se usan las clases {@link XMLEncoder} y {@link XMLDecoder} de la biblioteca de
 * Java, que guardan un objeto describiendo cómo volver a crearlo: con qué constructor, y con
 * qué valores. Por eso esta clase tiene algunas particularidades:
 * </p>
 * <ul>
 *   <li>La clase, su constructor y sus métodos de acceso son públicos ({@code public}):
 *       {@link XMLEncoder} y {@link XMLDecoder} no están en el paquete de la práctica, y no
 *       podrían usarlos si no lo fueran.</li>
 *   <li>La anotación {@link ConstructorProperties} del constructor indica qué método de acceso
 *       da el valor de cada parámetro: el primer parámetro, "idMuestra", se obtiene con
 *       {@link #getIdMuestra()}, y así sucesivamente.</li>
 * </ul>
 * <p>
 * Un análisis no se puede modificar una vez creado.
 * </p>
 */
public class Analisis {

    /** Identificador de la muestra analizada. */
    private final String idMuestra;

    /** Origen de la muestra analizada. */
    private final String origen;

    /** Nombre del microarray con que se ha analizado la muestra. */
    private final String nombreMicroarray;

    /** Fecha del análisis. */
    private final LocalDate fecha;

    /** Número de secuencias de la muestra analizada. */
    private final int numeroSecuencias;

    /** Número de secuencias que reconoce cada punto del chip, por el nombre de su reconocedor. */
    private final Map<String, Integer> recuentos;

    /**
     * Indica a {@link XMLEncoder} cómo guardar una fecha ({@link LocalDate}), que no sabe
     * guardar por sí mismo: como la invocación {@code LocalDate.parse("2026-12-04")}, que
     * vuelve a crear la fecha a partir de su texto. Basta con pasárselo con
     * {@code setPersistenceDelegate(LocalDate.class, PERSISTENCIA_FECHAS)} antes de guardar.
     */
    static final PersistenceDelegate PERSISTENCIA_FECHAS = new PersistenceDelegate() {
        @Override
        protected Expression instantiate(Object fecha, Encoder salida) {
            return new Expression(fecha, LocalDate.class, "parse", new Object[] { fecha.toString() });
        }
    };

    /**
     * Crea el resultado de un análisis. Normalmente no se invoca directamente, sino con
     * {@link Microarray#analizar(Muestra)}, o al leerlo de un fichero XML con
     * {@link #cargar(String)}.
     *
     * @param idMuestra identificador de la muestra analizada; no puede ser nulo ni estar en blanco
     * @param origen origen de la muestra; no puede ser nulo ni estar en blanco
     * @param nombreMicroarray nombre del microarray; no puede ser nulo ni estar en blanco
     * @param fecha fecha del análisis; no puede ser nula
     * @param numeroSecuencias número de secuencias de la muestra; no puede ser negativo
     * @param recuentos número de secuencias que reconoce cada punto del chip, por el nombre de
     *                  su reconocedor, en el orden del chip; no puede ser nulo, ni tener
     *                  valores nulos, negativos o mayores que el número de secuencias
     * @throws Exception si alguno de los datos no es válido
     */
    @ConstructorProperties({ "idMuestra", "origen", "nombreMicroarray", "fecha", "numeroSecuencias", "recuentos" })
    public Analisis(String idMuestra, String origen, String nombreMicroarray, LocalDate fecha, int numeroSecuencias,
            Map<String, Integer> recuentos) throws Exception {
        if (idMuestra == null || idMuestra.isBlank() || origen == null || origen.isBlank()
                || nombreMicroarray == null || nombreMicroarray.isBlank()) {
            throw new Exception("El identificador de la muestra, su origen y el nombre del microarray"
                    + " no pueden ser nulos ni estar en blanco");
        }
        if (fecha == null) {
            throw new Exception("La fecha del análisis no puede ser nula");
        }
        if (numeroSecuencias < 0) {
            throw new Exception("El número de secuencias no puede ser negativo: " + numeroSecuencias);
        }
        if (recuentos == null) {
            throw new Exception("Los recuentos del análisis no pueden ser nulos"
                    + " (¿devuelve null Microarray.contar(Muestra)?)");
        }
        for (String nombre : recuentos.keySet()) {
            Integer recuento = recuentos.get(nombre);
            if (recuento == null || recuento < 0 || recuento > numeroSecuencias) {
                throw new Exception("El recuento de " + nombre + " (" + recuento + ") no está entre 0 y el número"
                        + " de secuencias de la muestra (" + numeroSecuencias + ")");
            }
        }
        this.idMuestra = idMuestra;
        this.origen = origen;
        this.nombreMicroarray = nombreMicroarray;
        this.fecha = fecha;
        this.numeroSecuencias = numeroSecuencias;
        this.recuentos = new LinkedHashMap<String, Integer>(recuentos);
    }

    /**
     * Devuelve el identificador de la muestra analizada.
     *
     * @return identificador de la muestra
     */
    public String getIdMuestra() {
        return idMuestra;
    }

    /**
     * Devuelve el origen de la muestra analizada.
     *
     * @return origen de la muestra
     */
    public String getOrigen() {
        return origen;
    }

    /**
     * Devuelve el nombre del microarray con que se ha analizado la muestra.
     *
     * @return nombre del microarray
     */
    public String getNombreMicroarray() {
        return nombreMicroarray;
    }

    /**
     * Devuelve la fecha del análisis.
     *
     * @return fecha del análisis
     */
    public LocalDate getFecha() {
        return fecha;
    }

    /**
     * Devuelve el número de secuencias de la muestra analizada.
     *
     * @return número de secuencias
     */
    public int getNumeroSecuencias() {
        return numeroSecuencias;
    }

    /**
     * Devuelve el número de secuencias que reconoce cada punto del chip, por el nombre de su
     * reconocedor, en el orden del chip.
     * <p>
     * Devuelve una copia del mapa: modificarla no cambia el análisis.
     * </p>
     *
     * @return copia del mapa de recuentos
     */
    public Map<String, Integer> getRecuentos() {
        return new LinkedHashMap<String, Integer>(recuentos);
    }

    /**
     * Devuelve los nombres de los reconocedores que han reconocido al menos un número mínimo
     * de secuencias, en el orden del chip.
     *
     * @param minimo número mínimo de secuencias reconocidas
     * @return conjunto con los nombres de los reconocedores detectados
     */
    Set<String> detectados(int minimo) {
        Set<String> detectados = new LinkedHashSet<String>();
        for (String nombre : recuentos.keySet()) {
            if (recuentos.get(nombre) >= minimo) {
                detectados.add(nombre);
            }
        }
        return detectados;
    }

    /**
     * Guarda el análisis en un fichero XML, con {@link XMLEncoder}. Si el fichero ya existe, lo
     * sustituye.
     * <p>
     * {@link XMLEncoder} no sabe guardar fechas por sí mismo: antes de guardar el análisis hay
     * que pasarle {@link #PERSISTENCIA_FECHAS}. Además, hay que cerrarlo al terminar (por
     * ejemplo, creándolo en un {@code try} con recursos), porque escribe el final del
     * documento al cerrarse; al cerrarse, cierra también el flujo de salida del fichero.
     * </p>
     *
     * @param ruta ruta del fichero
     * @throws Exception si no se puede escribir el fichero
     */
    void guardar(String ruta) throws Exception {
        // TODO: desarrollar
    }

    /**
     * Lee un análisis de un fichero XML guardado con {@link #guardar(String)}.
     * <p>
     * <strong>Atención:</strong> {@link XMLDecoder} crea los objetos que indica el fichero,
     * sean de la clase que sean. Use este método solo con ficheros guardados por usted.
     * </p>
     *
     * @param ruta ruta del fichero
     * @return análisis leído
     * @throws Exception si no se puede leer el fichero o no contiene un análisis
     */
    static Analisis cargar(String ruta) throws Exception {
        if (Files.size(Path.of(ruta)) == 0) {
            throw new Exception("El fichero " + ruta + " está vacío");
        }
        List<Exception> errores = new ArrayList<Exception>();
        Object leido;
        try (XMLDecoder decodificador = new XMLDecoder(Files.newInputStream(Path.of(ruta)), null, errores::add)) {
            leido = decodificador.readObject();
        } catch (ArrayIndexOutOfBoundsException e) {
            throw new Exception("El fichero " + ruta + " no contiene ningún objeto (¿se guardó sin"
                    + " PERSISTENCIA_FECHAS, o sin que la clase Analisis fuera pública? Al guardarlo,"
                    + " XMLEncoder escribe en la consola el motivo)");
        }
        if (!errores.isEmpty()) {
            throw new Exception("No se puede leer el análisis del fichero " + ruta + ": " + errores.get(0));
        }
        if (!(leido instanceof Analisis analisis)) {
            throw new Exception("El fichero " + ruta + " no contiene un análisis");
        }
        return analisis;
    }

    /**
     * Devuelve un resumen del análisis: la muestra, el microarray, la fecha y el número de
     * secuencias que reconoce cada punto del chip.
     *
     * @return resumen del análisis en varias líneas
     */
    @Override
    public String toString() {
        String texto = "Análisis de la muestra " + idMuestra + " (" + origen + ") con el microarray "
                + nombreMicroarray + "\n"
                + "Fecha del análisis: " + fecha + "\n"
                + "Secuencias analizadas: " + numeroSecuencias + "\n";
        for (String nombre : recuentos.keySet()) {
            texto += "  " + nombre + ": " + recuentos.get(nombre) + "\n";
        }
        return texto;
    }
}

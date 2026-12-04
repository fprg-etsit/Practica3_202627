package es.upm.dit.fprg26.p3;

import module java.base;

/**
 * Las fuentes de las que se pueden leer los datos: un fichero, una dirección web o la consola.
 * <p>
 * Cada método devuelve un {@link BufferedReader}: un lector que lee el texto de la fuente línea
 * a línea, con {@code readLine()}. Los lectores de ficheros ({@link LectorFastq},
 * {@link LectorFasta}...) leen de él sin saber de qué fuente procede: esa es la ventaja de que
 * todas las fuentes se presenten igual.
 * </p>
 * <p>
 * Una fuente da sus datos como una sucesión de bytes, un <em>flujo de entrada</em>
 * ({@link InputStream}). Para leerlos como texto hay que convertir los bytes en caracteres, con
 * una codificación (en esta práctica, UTF-8): lo hace un {@link InputStreamReader}. Y para leer
 * el texto línea a línea, se envuelve en un {@link BufferedReader}:
 * {@code new BufferedReader(new InputStreamReader(flujo, StandardCharsets.UTF_8))}.
 * </p>
 * <p>
 * Quien abre un lector tiene que cerrarlo cuando termine de usarlo (al cerrarlo se cierra
 * también la fuente), por ejemplo, con un {@code try} con recursos. La excepción es la consola:
 * no hay que cerrarla, porque después no se podría volver a leer de ella.
 * </p>
 */
final class Fuentes {

    /** Tiempo máximo de espera, en milisegundos, para conectar con un servidor y para recibir sus datos. */
    static final int TIEMPO_MAXIMO = 10_000;

    /**
     * Lector de la consola ({@link System#in}). Es siempre el mismo, para no perder lo que ya
     * haya leído de la consola y aún no se haya usado.
     */
    private static final BufferedReader CONSOLA =
            new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));

    private Fuentes() {
        // No se instancia: solo contiene métodos estáticos
    }

    /**
     * Abre un fichero de texto para leerlo línea a línea, con la codificación UTF-8. Basta con
     * el método {@code newBufferedReader} de la clase {@link Files}, que recibe la ruta como un
     * {@link Path}: {@code Path.of(ruta)}.
     * <p>
     * No hace falta comprobar nada antes: si el fichero no existe o no se puede leer,
     * {@code newBufferedReader} lanza una excepción, y este método la propaga. Si la ruta es la
     * de una carpeta, la excepción se lanza al abrirla (en Windows) o al leer de ella (en Linux y
     * macOS).
     * </p>
     *
     * @param ruta ruta del fichero (por ejemplo, "datos/m1.fastq", relativa a la carpeta del
     *             proyecto)
     * @return lector del texto del fichero
     * @throws Exception si el fichero no existe o no se puede leer
     */
    static BufferedReader abrirFichero(String ruta) throws Exception {
        // TODO: desarrollar
        return null;
    }

    /**
     * Abre una dirección web para leer su contenido línea a línea, con {@link URLConnection}.
     * <p>
     * Pasos (los dos primeros se proporcionan hechos):
     * </p>
     * <ol>
     *   <li>Obtener la conexión: {@code URI.create(direccion).toURL().openConnection()}.</li>
     *   <li>Fijar los tiempos máximos de espera para conectar y para leer (métodos
     *       {@code setConnectTimeout} y {@code setReadTimeout}), con {@link #TIEMPO_MAXIMO}: si
     *       no, una conexión con un servidor que no responde podría esperar indefinidamente.</li>
     *   <li>Obtener el flujo de entrada con {@code getInputStream()} y devolverlo envuelto en
     *       un {@link BufferedReader}, como se explica en la documentación de la clase. Si el
     *       servidor responde que no tiene esa dirección (el error 404 de HTTP),
     *       {@code getInputStream()} lanza una {@link FileNotFoundException}, cuyo mensaje es
     *       solo la dirección. Captúrela y lance en su lugar una {@link Exception} con un
     *       mensaje más claro.</li>
     * </ol>
     *
     * @param direccion dirección web, por ejemplo, {@link DatosEjemplo#URL_EJEMPLO}
     * @return lector del contenido de esa dirección
     * @throws Exception si la dirección no es válida, no se puede conectar con el servidor, o el
     *                   servidor no tiene esa dirección
     */
    static BufferedReader abrirUrl(String direccion) throws Exception {
        URLConnection conexion = URI.create(direccion).toURL().openConnection();
        conexion.setConnectTimeout(TIEMPO_MAXIMO);
        conexion.setReadTimeout(TIEMPO_MAXIMO);
        // TODO: devolver el flujo de entrada de la conexión, envuelto en un BufferedReader
        return null;
    }

    /**
     * Devuelve el lector de la consola, para leer lo que se escriba (o se pegue) en ella. Es un
     * {@link BufferedReader} sobre el flujo de entrada de la consola, {@link System#in}.
     * <p>
     * No hay que cerrarlo: si se cerrara, ya no se podría volver a leer de la consola. Por eso
     * devuelve siempre el mismo lector.
     * </p>
     *
     * @return lector de la consola
     */
    static BufferedReader abrirConsola() {
        return CONSOLA;
    }
}

package es.upm.dit.fprg26.p3;

import module java.base;

/**
 * Un lector de ficheros FASTA: lee secuencias línea a línea, de un {@link BufferedReader}, sin
 * importar de dónde procedan (un fichero, una dirección web o la consola: ver {@link Fuentes}).
 * <h2>El formato FASTA</h2>
 * <p>
 * Cada registro de un fichero FASTA empieza con una cabecera: una línea que empieza por
 * {@code >}, seguida del identificador de la secuencia y, opcionalmente, de un espacio y una
 * descripción. Las líneas siguientes, hasta la próxima cabecera, contienen la secuencia, que
 * puede ocupar una o varias líneas. Por ejemplo:
 * </p>
 * <pre>
 * &gt;L1 primera lectura
 * GATTACAGATTACA
 * GATTACA
 * &gt;L2
 * CCGTTAGCTGA
 * </pre>
 * <p>
 * Un fichero FASTA no indica el tipo de sus secuencias. Por convención, la extensión .fna se
 * usa para los de nucleótidos, y .faa para los de aminoácidos. Por eso hay un método de lectura
 * para cada tipo: {@link #leerLecturas}, {@link #leerProteinas} y {@link #leerSondas}.
 * </p>
 * <h2>Errores</h2>
 * <p>
 * Si el texto no tiene la estructura de un fichero FASTA (por ejemplo, la primera línea no es
 * una cabecera), los métodos de lectura lanzan una excepción, porque no se puede seguir: no
 * se sabe dónde empieza cada registro. Pero si un registro tiene la estructura correcta y un
 * contenido no válido (por ejemplo, una secuencia con algún carácter no válido, o un
 * identificador repetido), se descarta, se anota un aviso y se sigue leyendo. Cada aviso tiene
 * la forma "Se descarta el registro ", el identificador, ": " y el motivo; los de la última
 * lectura se obtienen con {@link #getAvisos()}.
 * </p>
 * <p>
 * Los métodos de lectura no cierran el lector: debe hacerlo quien lo abrió. Puede usar esta
 * clase como modelo para {@link LectorFastq}.
 * </p>
 */
class LectorFasta {

    /** Avisos de la última lectura: uno por cada registro descartado. */
    private final List<String> avisos = new ArrayList<String>();

    /**
     * Devuelve los avisos de la última lectura: uno por cada registro que se ha descartado,
     * con el motivo.
     *
     * @return copia de la lista de avisos (vacía si no se ha descartado ningún registro)
     */
    List<String> getAvisos() {
        return new ArrayList<String>(avisos);
    }

    /**
     * Lee una muestra de lecturas de ADN de un texto con formato FASTA (como un fichero .fna).
     *
     * @param id identificador de la muestra
     * @param origen origen de la muestra (por ejemplo, la ruta del fichero)
     * @param entrada lector del texto (puede asumir que nunca es null); no se cierra
     * @return muestra con las lecturas válidas
     * @throws Exception si no se puede leer el texto o no tiene formato FASTA, o si el
     *                   identificador o el origen no son válidos
     */
    Muestra<Lectura> leerLecturas(String id, String origen, BufferedReader entrada) throws Exception {
        Map<String, String> registros = leerRegistros(entrada);
        List<Lectura> lecturas = new ArrayList<Lectura>();
        for (String idLectura : registros.keySet()) {
            try {
                lecturas.add(new Lectura(idLectura, registros.get(idLectura)));
            } catch (Exception e) {
                avisos.add("Se descarta el registro " + idLectura + ": " + e.getMessage());
            }
        }
        return new Muestra<Lectura>(id, origen, lecturas);
    }

    /**
     * Lee una muestra de proteínas de un texto con formato FASTA (como un fichero .faa).
     *
     * @param id identificador de la muestra
     * @param origen origen de la muestra (por ejemplo, la ruta del fichero)
     * @param entrada lector del texto (puede asumir que nunca es null); no se cierra
     * @return muestra con las proteínas válidas
     * @throws Exception si no se puede leer el texto o no tiene formato FASTA, o si el
     *                   identificador o el origen no son válidos
     */
    Muestra<Proteina> leerProteinas(String id, String origen, BufferedReader entrada) throws Exception {
        Map<String, String> registros = leerRegistros(entrada);
        List<Proteina> proteinas = new ArrayList<Proteina>();
        for (String idProteina : registros.keySet()) {
            try {
                proteinas.add(new Proteina(idProteina, registros.get(idProteina)));
            } catch (Exception e) {
                avisos.add("Se descarta el registro " + idProteina + ": " + e.getMessage());
            }
        }
        return new Muestra<Proteina>(id, origen, proteinas);
    }

    /**
     * Lee las sondas de un chip de un texto con formato FASTA: el identificador de cada
     * registro es el nombre de la sonda, y la secuencia, su patrón (que puede tener los
     * comodines N, R e Y).
     *
     * @param entrada lector del texto (puede asumir que nunca es null); no se cierra
     * @return lista con las sondas válidas, en el orden del texto
     * @throws Exception si no se puede leer el texto o no tiene formato FASTA
     */
    List<Sonda> leerSondas(BufferedReader entrada) throws Exception {
        Map<String, String> registros = leerRegistros(entrada);
        List<Sonda> sondas = new ArrayList<Sonda>();
        for (String nombre : registros.keySet()) {
            try {
                sondas.add(new Sonda(nombre, registros.get(nombre)));
            } catch (Exception e) {
                avisos.add("Se descarta el registro " + nombre + ": " + e.getMessage());
            }
        }
        return sondas;
    }

    /**
     * Lee los registros de un texto con formato FASTA y los devuelve en un mapa que asocia el
     * identificador de cada registro con su secuencia, en el orden del texto. Los registros
     * con un identificador repetido se descartan, con un aviso.
     */
    private Map<String, String> leerRegistros(BufferedReader entrada) throws Exception {
        avisos.clear();
        Map<String, String> registros = new LinkedHashMap<String, String>();
        String id = null;
        String secuencia = "";
        String linea = entrada.readLine();
        while (linea != null) {
            if (linea.startsWith(">")) {
                guardarRegistro(registros, id, secuencia);
                id = identificador(linea);
                secuencia = "";
            } else if (id == null && !linea.isBlank()) {
                throw new Exception("Un fichero FASTA tiene que empezar con una cabecera (una línea que empieza"
                        + " por >), y empieza por «" + linea + "»");
            } else {
                secuencia += linea.strip();
            }
            linea = entrada.readLine();
        }
        guardarRegistro(registros, id, secuencia);
        return registros;
    }

    /** Guarda un registro en el mapa si su identificador no está repetido; si lo está, anota un aviso. */
    private void guardarRegistro(Map<String, String> registros, String id, String secuencia) throws Exception {
        if (id == null) {
            return;
        }
        if (secuencia.isEmpty()) {
            throw new Exception("El registro " + id + " no tiene secuencia");
        }
        if (registros.containsKey(id)) {
            avisos.add("Se descarta el registro " + id + ": identificador repetido");
        } else {
            registros.put(id, secuencia);
        }
    }

    /**
     * Extrae el identificador de una secuencia de su cabecera: el texto que sigue al primer
     * carácter ({@code >} o {@code @}) hasta el primer espacio, sin incluirlo, o hasta el final
     * de la línea si no hay espacios.
     */
    private static String identificador(String cabecera) {
        int espacio = cabecera.indexOf(' ');
        if (espacio == -1) {
            return cabecera.substring(1);
        }
        return cabecera.substring(1, espacio);
    }
}

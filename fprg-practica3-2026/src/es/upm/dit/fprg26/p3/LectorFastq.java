package es.upm.dit.fprg26.p3;

import module java.base;

/**
 * Un lector de ficheros FASTQ: lee lecturas con calidades línea a línea, de un
 * {@link BufferedReader}, sin importar de dónde procedan (un fichero, una dirección web o la
 * consola: ver {@link Fuentes}).
 * <h2>El formato FASTQ</h2>
 * <p>
 * Cada registro de un fichero FASTQ ocupa cuatro líneas:
 * </p>
 * <ol>
 *   <li>la cabecera: {@code @} seguida del identificador de la lectura y, opcionalmente, de un
 *       espacio y una descripción;</li>
 *   <li>las bases leídas;</li>
 *   <li>el separador: una línea que empieza por {@code +};</li>
 *   <li>las calidades, un carácter por base (ver {@link LecturaConCalidad}).</li>
 * </ol>
 * <p>
 * Por ejemplo:
 * </p>
 * <pre>
 * &#64;L1 primera lectura
 * GATTACA
 * +
 * IIIII#I
 * </pre>
 * <p>
 * La lectura termina al llegar al final del texto o a una línea vacía en lugar de una
 * cabecera. Así, al escribir un fichero FASTQ en la consola, basta con una línea vacía para
 * terminar.
 * </p>
 * <h2>Errores</h2>
 * <p>
 * Como en {@link LectorFasta}, hay dos tipos de errores:
 * </p>
 * <ul>
 *   <li>Si falla la <strong>estructura</strong> de un registro (la cabecera no empieza por
 *       {@code @}, el separador no empieza por {@code +}, o el texto termina antes de la línea
 *       de calidades), se lanza una excepción, porque no se puede seguir: no se sabe dónde
 *       empieza el siguiente registro.</li>
 *   <li>Si falla su <strong>contenido</strong> (por ejemplo, una base o un carácter de calidad
 *       no válidos, o un identificador repetido), se descarta el registro, se anota un aviso y
 *       se sigue leyendo.</li>
 * </ul>
 * <p>
 * Los avisos tienen la misma forma que los de {@link LectorFasta}: "Se descarta el registro ",
 * el identificador de la lectura, ": " y el motivo. Los mensajes de las excepciones incluyen la
 * cabecera del registro, para que quien escribió el fichero pueda encontrarlo.
 * </p>
 * <p>
 * El método de lectura no cierra el lector: debe hacerlo quien lo abrió.
 * </p>
 */
class LectorFastq {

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
     * Lee una muestra de lecturas con calidad de un texto con formato FASTQ.
     * <p>
     * Antes de empezar, borra los avisos de la lectura anterior. Lee las líneas de cuatro en
     * cuatro, y valida la estructura de cada registro con
     * {@link #validarEstructura(String, String, String)}. Si el constructor de
     * {@link LecturaConCalidad} lanza una excepción o el identificador de la lectura está
     * repetido, descarta el registro y anota un aviso: "Se descarta el registro ", el
     * identificador, ": " y el motivo (el mensaje de la excepción, o "identificador repetido").
     * Por ejemplo: "Se descarta el registro L2: identificador repetido".
     * </p>
     * <p>
     * Para detectar los identificadores repetidos, guarda los de las lecturas válidas en un
     * conjunto ({@code Set<String>}): su método {@code add} devuelve false si el elemento ya
     * estaba.
     * </p>
     *
     * @param id identificador de la muestra
     * @param origen origen de la muestra (por ejemplo, la ruta del fichero)
     * @param entrada lector del texto (puede asumir que nunca es null); no se cierra
     * @return muestra con las lecturas válidas, en el orden del texto
     * @throws Exception si no se puede leer el texto o algún registro no tiene la estructura de
     *                   un registro FASTQ, o si el identificador o el origen de la muestra no son
     *                   válidos
     */
    Muestra<LecturaConCalidad> leer(String id, String origen, BufferedReader entrada) throws Exception {
        // TODO: desarrollar
        return null;
    }

    /**
     * Valida la estructura de un registro FASTQ, a partir de sus líneas: que la cabecera empieza
     * por {@code @}, que el registro está completo (el texto no termina antes de la línea de
     * calidades) y que el separador empieza por {@code +}. No valida su contenido (las bases y
     * las calidades), que valida el constructor de {@link LecturaConCalidad}.
     *
     * @param cabecera primera línea del registro (no puede ser null)
     * @param separador tercera línea del registro, o null si el texto ha terminado antes
     * @param calidades cuarta línea del registro, o null si el texto ha terminado antes
     * @throws Exception si el registro no tiene la estructura de un registro FASTQ, con un
     *                   mensaje que incluye su cabecera
     */
    static void validarEstructura(String cabecera, String separador, String calidades) throws Exception {
        if (!cabecera.startsWith("@")) {
            throw new Exception("La cabecera de un registro FASTQ tiene que empezar por @: «" + cabecera + "»");
        }
        if (calidades == null) {
            throw new Exception("El registro «" + cabecera + "» está incompleto");
        }
        if (!separador.startsWith("+")) {
            throw new Exception("La tercera línea del registro «" + cabecera + "» tiene que empezar por +");
        }
    }

    /**
     * Extrae el identificador de una lectura de la cabecera de su registro: el texto que sigue
     * a la {@code @} inicial hasta el primer espacio, sin incluirlo, o hasta el final de la
     * línea si no hay espacios. Por ejemplo, el identificador de "@SEQ_7 1:N:0:ACGT" es
     * "SEQ_7".
     *
     * @param cabecera cabecera del registro, que empieza por {@code @}
     * @return identificador de la lectura
     */
    static String identificador(String cabecera) {
        int espacio = cabecera.indexOf(' ');
        if (espacio == -1) {
            return cabecera.substring(1);
        }
        return cabecera.substring(1, espacio);
    }
}

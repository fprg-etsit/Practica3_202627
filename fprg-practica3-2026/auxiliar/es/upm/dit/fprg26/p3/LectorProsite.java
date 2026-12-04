package es.upm.dit.fprg26.p3;

import module java.base;

/**
 * Un lector de ficheros con el formato de la base de datos de motivos de proteínas PROSITE:
 * lee línea a línea, de un {@link BufferedReader}, los motivos de un panel.
 * <p>
 * En un fichero PROSITE, cada entrada ocupa varias líneas, y termina con una línea {@code //}.
 * Cada línea empieza con un código de dos letras que indica qué contiene, seguido de tres
 * espacios. Este lector solo tiene en cuenta dos códigos:
 * </p>
 * <ul>
 *   <li>{@code ID}: el nombre del motivo, seguido de un punto y coma y del tipo de entrada.
 *       Solo se leen las entradas de tipo {@code PATTERN}, que son las que tienen un
 *       patrón.</li>
 *   <li>{@code PA}: el patrón (ver {@link Motivo}). Si es largo, puede ocupar varias líneas
 *       {@code PA} seguidas.</li>
 * </ul>
 * <p>
 * El resto de las líneas (por ejemplo, {@code AC}, con el número de acceso, o {@code DE}, con
 * la descripción) se ignoran. Por ejemplo:
 * </p>
 * <pre>
 * ID   RGD; PATTERN.
 * AC   PS00016;
 * DE   Cell attachment sequence.
 * PA   R-G-D.
 * //
 * </pre>
 * <p>
 * Como en {@link LectorFasta}, una entrada con un patrón no válido o con un nombre repetido
 * se descarta con un aviso (ver {@link #getAvisos()}), y una entrada sin nombre o sin patrón
 * hace que se lance una excepción. El método de lectura no cierra el lector: debe hacerlo
 * quien lo abrió.
 * </p>
 * <p>
 * No es necesario entender el código de esta clase para hacer la práctica.
 * </p>
 */
class LectorProsite {

    /** Avisos de la última lectura: uno por cada entrada descartada. */
    private final List<String> avisos = new ArrayList<String>();

    /**
     * Devuelve los avisos de la última lectura: uno por cada entrada que se ha descartado, con
     * el motivo.
     *
     * @return copia de la lista de avisos (vacía si no se ha descartado ninguna entrada)
     */
    List<String> getAvisos() {
        return new ArrayList<String>(avisos);
    }

    /**
     * Lee los motivos de un texto con formato PROSITE.
     *
     * @param entrada lector del texto (puede asumir que nunca es null); no se cierra
     * @return lista con los motivos válidos, en el orden del texto
     * @throws Exception si no se puede leer el texto o alguna entrada de tipo {@code PATTERN}
     *                   no tiene nombre o patrón
     */
    List<Motivo> leer(BufferedReader entrada) throws Exception {
        avisos.clear();
        List<Motivo> motivos = new ArrayList<Motivo>();
        Set<String> nombres = new HashSet<String>();
        String nombre = null;
        String patron = "";
        boolean esPatron = false;
        String linea = entrada.readLine();
        while (linea != null) {
            if (linea.startsWith("ID   ")) {
                String[] partes = linea.substring(5).split(";");
                nombre = partes[0].strip();
                esPatron = partes.length > 1 && partes[1].strip().startsWith("PATTERN");
            } else if (linea.startsWith("PA   ")) {
                patron += linea.substring(5).strip();
            } else if (linea.startsWith("//")) {
                if (esPatron) {
                    if (nombre == null || nombre.isEmpty() || patron.isEmpty()) {
                        throw new Exception("Una entrada PATTERN no tiene nombre (ID) o patrón (PA)"
                                + (nombre == null ? "" : ": " + nombre));
                    }
                    try {
                        Motivo motivo = new Motivo(nombre, patron);
                        if (nombres.add(nombre)) {
                            motivos.add(motivo);
                        } else {
                            avisos.add("Se descarta el motivo " + nombre + ": nombre repetido");
                        }
                    } catch (Exception e) {
                        avisos.add("Se descarta el motivo " + nombre + ": " + e.getMessage());
                    }
                }
                nombre = null;
                patron = "";
                esPatron = false;
            }
            linea = entrada.readLine();
        }
        return motivos;
    }
}

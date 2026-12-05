package es.upm.dit.fprg26.p3;

import module java.base;

/**
 * Pruebas de {@link LectorFastq#leer(String, String, BufferedReader)} (apartado 5). Superarlas
 * no garantiza que su código sea correcto: añada sus propios casos de prueba en
 * {@link #pruebasPropias()}.
 * <p>
 * La mayoría de los casos leen de un texto escrito aquí mismo, con un {@link BufferedReader}
 * sobre un {@link StringReader}: un lector que lee de un {@code String} en memoria. Es otra
 * fuente de datos más, y el lector FASTQ la trata como cualquier otra. Los últimos casos leen
 * ficheros de la carpeta {@code datos}.
 * </p>
 */
class PruebaLectorFastq {

    /**
     * Ejecuta las pruebas.
     */
    void main() {
        probarRegistrosValidos();
        probarFinDeLaLectura();
        probarErroresDeContenido();
        probarErroresDeEstructura();
        probarFicheros();
        pruebasPropias();
        Comprobador.resumen();
    }

    private static void probarRegistrosValidos() {
        Comprobador.titulo("Registros válidos");
        probarLeer("dos registros", "@L1\nGATTACA\n+\nIIIII#I\n@L2 segunda lectura\nCCGTA\n+L2\n+++++\n",
                List.of("@L1\nGATTACA\n+\nIIIII#I", "@L2\nCCGTA\n+\n+++++"), List.of());
        probarLeer("sin salto de línea al final", "@L1\nGATTACA\n+\nIIIIIII",
                List.of("@L1\nGATTACA\n+\nIIIIIII"), List.of());
        probarLeer("calidades que empiezan por @", "@L1\nGATT\n+\n@@@@\n@L2\nACGT\n+\nIIII\n",
                List.of("@L1\nGATT\n+\n@@@@", "@L2\nACGT\n+\nIIII"), List.of());
        probarLeer("vacío", "", List.of(), List.of());
        try {
            Muestra<LecturaConCalidad> muestra = new LectorFastq().leer("M7", "PruebaLectorFastq", lector("@L1\nG\n+\nI\n"));
            if (muestra != null) {
                Comprobador.comprobar("getId() de la muestra", "M7", muestra.getId());
                Comprobador.comprobar("getOrigen() de la muestra", "PruebaLectorFastq", muestra.getOrigen());
            }
        } catch (Exception e) {
            Comprobador.fallo("No debería lanzar excepción: " + e);
        }
    }

    private static void probarFinDeLaLectura() {
        Comprobador.titulo("Una línea vacía termina la lectura");
        probarLeer("línea vacía tras el primer registro", "@L1\nGATTACA\n+\nIIIIIII\n\n@L2\nCCGTA\n+\n+++++\n",
                List.of("@L1\nGATTACA\n+\nIIIIIII"), List.of());
        probarLeer("línea vacía al principio", "\n@L1\nGATTACA\n+\nIIIIIII\n", List.of(), List.of());
    }

    private static void probarErroresDeContenido() {
        Comprobador.titulo("Errores de contenido: se descarta el registro y se anota un aviso");
        probarLeer("una base no válida en el segundo registro",
                "@L1\nGATTACA\n+\nIIIIIII\n@L2\nGAUUACA\n+\nIIIIIII\n@L3\nCCGTA\n+\n+++++\n",
                List.of("@L1\nGATTACA\n+\nIIIIIII", "@L3\nCCGTA\n+\n+++++"), List.of("L2"));
        probarLeer("menos calidades que bases", "@L1\nGATTACA\n+\nIIII\n@L2\nCCGTA\n+\n+++++\n",
                List.of("@L2\nCCGTA\n+\n+++++"), List.of("L1"));
        probarLeer("identificador repetido", "@L1\nGATTACA\n+\nIIIIIII\n@L2\nCCGTA\n+\n+++++\n@L1 otra\nTT\n+\nII\n",
                List.of("@L1\nGATTACA\n+\nIIIIIII", "@L2\nCCGTA\n+\n+++++"), List.of("L1"));
        probarLeer("identificador repetido de un registro descartado",
                "@L1\nGAUUACA\n+\nIIIIIII\n@L1\nCCGTA\n+\n+++++\n", List.of("@L1\nCCGTA\n+\n+++++"), List.of("L1"));
    }

    private static void probarErroresDeEstructura() {
        Comprobador.titulo("Errores de estructura: se lanza una excepción, que indica la cabecera del registro");
        probarLeerMalFormado("la cabecera no empieza por @", ">L1\nGATTACA\n+\nIIIIIII\n", ">L1");
        probarLeerMalFormado("falta el separador del segundo registro",
                "@L1\nGATTACA\n+\nIIIIIII\n@L2\nCCGTA\nIIIII\n@L3\nGG\n+\nII\n", "@L2");
        probarLeerMalFormado("el último registro está incompleto", "@L1\nGATTACA\n+\nIIIIIII\n@L2\nCCGTA\n", "@L2");
        probarLeerMalFormado("solo una cabecera", "@L1\n", "@L1");
    }

    private static void probarFicheros() {
        Comprobador.titulo("Ficheros de la carpeta datos");
        try {
            BufferedReader entrada = Files.newBufferedReader(Path.of(DatosEjemplo.M1));
            Muestra<LecturaConCalidad> muestra = new LectorFastq().leer("M1", DatosEjemplo.M1, entrada);
            if (muestra != null) {
                Comprobador.comprobar("m1.fastq: número de lecturas", 40, muestra.getNumeroSecuencias());
                Comprobador.comprobar("m1.fastq: identificador de la última lectura", "m1_40",
                        muestra.getSecuencia(39).getId());
            } else {
                Comprobador.fallo("m1.fastq: leer devuelve null");
            }
        } catch (Exception e) {
            Comprobador.fallo("m1.fastq: no debería lanzar excepción: " + e);
        }
        try {
            BufferedReader entrada = Files.newBufferedReader(Path.of(DatosEjemplo.CARPETA, "con-errores.fastq"));
            LectorFastq lector = new LectorFastq();
            Muestra<LecturaConCalidad> muestra = lector.leer("E", "con-errores.fastq", entrada);
            if (muestra != null) {
                Comprobador.comprobar("con-errores.fastq: lecturas válidas", List.of("e1", "e5"), identificadores(muestra));
                Comprobador.comprobar("con-errores.fastq: registros descartados, según los avisos",
                        List.of("e2", "e3", "e1", "e4"), registros(lector.getAvisos()));
            } else {
                Comprobador.fallo("con-errores.fastq: leer devuelve null");
            }
        } catch (Exception e) {
            Comprobador.fallo("con-errores.fastq: no debería lanzar excepción: " + e);
        }
        try {
            BufferedReader entrada = Files.newBufferedReader(Path.of(DatosEjemplo.CARPETA, "mal-formado.fastq"));
            new LectorFastq().leer("F", "mal-formado.fastq", entrada);
            Comprobador.fallo("mal-formado.fastq: debería lanzar una excepción");
        } catch (RuntimeException e) {
            Comprobador.fallo("mal-formado.fastq: lanza una excepción inesperada, " + e);
        } catch (Exception e) {
            probarMensaje("mal-formado.fastq", e.getMessage(), "@f2");
        }
    }

    // Métodos auxiliares: cada uno comprueba un caso, y también le pueden servir para sus pruebas

    /** Devuelve un lector que lee de un texto. */
    private static BufferedReader lector(String texto) {
        return new BufferedReader(new StringReader(texto));
    }

    /**
     * Lee un texto con formato FASTQ y comprueba las lecturas obtenidas (cada una, con el
     * formato de {@link LecturaConCalidad#toString()}) y los identificadores de los registros
     * descartados, según los avisos.
     */
    private static void probarLeer(String descripcion, String texto, List<String> lecturas, List<String> descartados) {
        try {
            LectorFastq lector = new LectorFastq();
            Muestra<LecturaConCalidad> muestra = lector.leer("M", "PruebaLectorFastq", lector(texto));
            if (muestra == null) {
                Comprobador.fallo(descripcion + ": leer devuelve null");
                return;
            }
            List<String> obtenidas = new ArrayList<String>();
            for (LecturaConCalidad lectura : muestra.getSecuencias()) {
                obtenidas.add(lectura.toString());
            }
            Comprobador.comprobar(descripcion + ": lecturas", lecturas, obtenidas);
            Comprobador.comprobar(descripcion + ": registros descartados, según los avisos", descartados,
                    registros(lector.getAvisos()));
        } catch (Exception e) {
            Comprobador.fallo(descripcion + ": no debería lanzar excepción: " + e);
        }
    }

    /**
     * Lee un texto mal formado y comprueba que se lanza una excepción que indica la cabecera
     * del registro mal formado.
     */
    private static void probarLeerMalFormado(String descripcion, String texto, String cabecera) {
        try {
            new LectorFastq().leer("M", "PruebaLectorFastq", lector(texto));
            Comprobador.fallo(descripcion + ": debería lanzar una excepción");
        } catch (RuntimeException e) {
            Comprobador.fallo(descripcion + ": lanza una excepción inesperada, " + e + ": ¿falta alguna comprobación?");
        } catch (Exception e) {
            probarMensaje(descripcion, e.getMessage(), cabecera);
        }
    }

    /** Comprueba que el mensaje de una excepción de estructura indica la cabecera esperada. */
    private static void probarMensaje(String descripcion, String mensaje, String cabecera) {
        if (mensaje != null && mensaje.contains("«" + cabecera + "»")) {
            Comprobador.acierto(descripcion + ": lanza excepción: " + mensaje);
        } else {
            Comprobador.fallo(descripcion + ": el mensaje de la excepción debería indicar el registro «" + cabecera
                    + "», y es: " + mensaje);
        }
    }

    private static List<String> identificadores(Muestra<LecturaConCalidad> muestra) {
        List<String> identificadores = new ArrayList<String>();
        for (LecturaConCalidad lectura : muestra.getSecuencias()) {
            identificadores.add(lectura.getId());
        }
        return identificadores;
    }

    /** Devuelve los identificadores de los registros de una lista de avisos (ver {@link #registro(String)}). */
    private static List<String> registros(List<String> avisos) {
        List<String> registros = new ArrayList<String>();
        for (String aviso : avisos) {
            registros.add(registro(aviso));
        }
        return registros;
    }

    /**
     * Devuelve el identificador del registro de un aviso que empieza por "Se descarta el
     * registro ", seguido del identificador y de ": " (por ejemplo, "L2" para "Se descarta el
     * registro L2: identificador repetido"), o el aviso entero si no tiene esa forma.
     */
    private static String registro(String aviso) {
        String inicio = "Se descarta el registro ";
        if (aviso == null || !aviso.startsWith(inicio) || aviso.indexOf(": ", inicio.length()) < 0) {
            return aviso;
        }
        return aviso.substring(inicio.length(), aviso.indexOf(": ", inicio.length()));
    }

    /**
     * Sus propios casos de prueba.
     */
    private static void pruebasPropias() {
        Comprobador.titulo("Pruebas propias");
        // TODO: añada aquí sus propios casos de prueba. Puede usar los métodos auxiliares de
        // esta clase; por ejemplo: probarLeer("un registro", "@A\nCC\n+\nII\n", List.of("@A\nCC\n+\nII"), List.of());
    }
}

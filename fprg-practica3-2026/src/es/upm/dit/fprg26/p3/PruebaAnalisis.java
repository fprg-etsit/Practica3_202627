package es.upm.dit.fprg26.p3;

import module java.base;

/**
 * Pruebas de {@link Analisis#guardar(String)} (apartado 7) y de la práctica completa: lee las
 * muestras y los chips de ejemplo de la carpeta {@code datos}, los analiza y compara los
 * recuentos con los esperados. Superarlas no garantiza que su código sea correcto: añada sus
 * propios casos de prueba en {@link #pruebasPropias()}.
 * <p>
 * Los recuentos esperados los ha calculado un programa independiente, escrito en otro lenguaje
 * (Python), a partir de las mismas reglas de encaje.
 * </p>
 */
class PruebaAnalisis {

    /** Nombres de las sondas del panel de patógenos, en el orden del chip. */
    private static final List<String> SONDAS = List.of("VirusA", "VirusB", "VirusC", "VirusH", "BacteriaD",
            "BacteriaE", "BacteriaI", "HongoF", "ParasitoG", "HongoJ", "ControlPositivo", "ControlNegativo");

    /** Nombres de los motivos del panel de motivos, en el orden del chip. */
    private static final List<String> MOTIVOS = List.of("ASN_GLYCOSYLATION", "PKC_PHOSPHO_SITE",
            "CK2_PHOSPHO_SITE", "MYRISTYL", "RGD", "ATP_GTP_A", "ZINC_FINGER_C2H2_1", "ER_TARGET");

    /**
     * Ejecuta las pruebas.
     */
    void main() {
        probarGuardarYCargar();
        probarMuestra1();
        probarMuestra2();
        probarProteinas();
        pruebasPropias();
        Comprobador.resumen();
    }

    private static void probarGuardarYCargar() {
        Comprobador.titulo("guardar y cargar");
        try {
            Map<String, Integer> recuentos = new HashMap<String, Integer>();
            recuentos.put("VirusA", 6);
            recuentos.put("VirusB", 0);
            recuentos.put("ControlPositivo", 10);
            Analisis analisis = new Analisis("M1", "datos/m1.fastq", "Panel", "2026-12-04", 34, recuentos);
            Path fichero = Files.createTempFile("analisis", ".xml");
            analisis.guardar(fichero.toString());
            String xml = Files.readString(fichero);
            Comprobador.comprobar("el fichero es un documento XML de XMLEncoder", true,
                    xml.startsWith("<?xml") && xml.contains("java.beans.XMLDecoder"));
            Comprobador.comprobar("el fichero contiene un Analisis", true, xml.contains("es.upm.dit.fprg26.p3.Analisis"));
            Comprobador.comprobar("el fichero contiene la fecha", true, xml.contains("<string>2026-12-04</string>"));
            Analisis leido = Analisis.cargar(fichero.toString());
            Comprobador.comprobar("getIdMuestra() del análisis leído", "M1", leido.getIdMuestra());
            Comprobador.comprobar("getOrigen() del análisis leído", "datos/m1.fastq", leido.getOrigen());
            Comprobador.comprobar("getNombreMicroarray() del análisis leído", "Panel", leido.getNombreMicroarray());
            Comprobador.comprobar("getFecha() del análisis leído", "2026-12-04", leido.getFecha());
            Comprobador.comprobar("getNumeroSecuencias() del análisis leído", 34, leido.getNumeroSecuencias());
            Comprobador.comprobar("getRecuentos() del análisis leído", recuentos, leido.getRecuentos());
            Files.delete(fichero);
        } catch (Exception e) {
            Comprobador.fallo("No debería lanzar excepción: " + e);
        }
    }

    private static void probarMuestra1() {
        Comprobador.titulo("Muestra 1 (m1.fastq) con el panel de patógenos para FASTQ");
        try {
            BufferedReader entrada = Fuentes.abrirFichero(DatosEjemplo.M1);
            Muestra<LecturaConCalidad> muestra = new LectorFastq().leer("M1", DatosEjemplo.M1, entrada);
            Microarray<LecturaConCalidad> panel = DatosEjemplo.panelDePatogenosParaFastq(0);
            probarAnalisis("sin filtrar (40 lecturas)", panel.analizar(muestra), 40,
                    List.of(6, 5, 0, 0, 3, 4, 0, 3, 2, 0, 11, 0));
            Muestra<LecturaConCalidad> filtrada = muestra.filtrar(new FiltroErroresEsperados(1.0));
            probarAnalisis("con errores esperados ≤ 1 (se descartan las lecturas de mala calidad)",
                    panel.analizar(filtrada), 34, List.of(6, 5, 0, 0, 3, 4, 0, 0, 2, 0, 10, 0));
            probarAnalisis("con errores esperados ≤ 1 y enmascarada con calidad 20 (BacteriaD baja)",
                    panel.analizar(DatosEjemplo.enmascarar(filtrada, 20)), 34, List.of(6, 5, 0, 0, 1, 4, 0, 0, 2, 0, 10, 0));
            probarAnalisis("con errores esperados ≤ 1 y fiabilidad ≥ 0,99 (BacteriaD y ParasitoG bajan)",
                    DatosEjemplo.panelDePatogenosParaFastq(0.99).analizar(filtrada), 34,
                    List.of(6, 5, 0, 0, 1, 4, 0, 0, 0, 0, 10, 0));
        } catch (Exception e) {
            Comprobador.fallo("No debería lanzar excepción: " + e);
        }
    }

    private static void probarMuestra2() {
        Comprobador.titulo("Muestra 2 (m2.fna, sin calidades)");
        try {
            BufferedReader entrada = Fuentes.abrirFichero(DatosEjemplo.M2);
            Muestra<Lectura> muestra = new LectorFasta().leerLecturas("M2", DatosEjemplo.M2, entrada);
            probarAnalisis("con el panel de patógenos (24 lecturas)", DatosEjemplo.panelDePatogenos().analizar(muestra), 24,
                    List.of(0, 0, 4, 2, 0, 0, 3, 0, 0, 0, 8, 0));
            Muestra<Proteina> traducida = CodigoGenetico.estandar().traducir(muestra);
            // Los motivos cortos aparecen muchas veces por azar; los largos, solo donde se han puesto
            probarAnalisis("traducida en seis marcos, con el panel de motivos (144 proteínas)",
                    DatosEjemplo.panelDeMotivos().analizar(traducida), 144, List.of(13, 59, 26, 39, 1, 1, 1, 1));
        } catch (Exception e) {
            Comprobador.fallo("No debería lanzar excepción: " + e);
        }
    }

    private static void probarProteinas() {
        Comprobador.titulo("Proteínas (proteinas.faa) con el panel de motivos");
        try {
            BufferedReader entrada = Fuentes.abrirFichero(DatosEjemplo.PROTEINAS);
            Muestra<Proteina> muestra = new LectorFasta().leerProteinas("P", DatosEjemplo.PROTEINAS, entrada);
            probarAnalisis("8 proteínas", DatosEjemplo.panelDeMotivos().analizar(muestra), 8,
                    List.of(1, 4, 6, 4, 1, 1, 1, 1));
        } catch (Exception e) {
            Comprobador.fallo("No debería lanzar excepción: " + e);
        }
    }

    // Métodos auxiliares: cada uno comprueba un caso, y también le pueden servir para sus pruebas

    /** Comprueba el número de secuencias de un análisis y sus recuentos, en el orden del chip. */
    private static void probarAnalisis(String descripcion, Analisis analisis, int secuencias, List<Integer> recuentos) {
        Comprobador.comprobar(descripcion + ": secuencias", secuencias, analisis.getNumeroSecuencias());
        Map<String, Integer> esperados = new HashMap<String, Integer>();
        List<String> nombres = recuentos.size() == SONDAS.size() ? SONDAS : MOTIVOS;
        for (int i = 0; i < recuentos.size(); i++) {
            esperados.put(nombres.get(i), recuentos.get(i));
        }
        Comprobador.comprobar(descripcion + ": recuentos", esperados, analisis.getRecuentos());
    }

    /**
     * Sus propios casos de prueba.
     */
    private static void pruebasPropias() {
        Comprobador.titulo("Pruebas propias");
        // TODO: añada aquí sus propios casos de prueba. Puede usar el método auxiliar de esta
        // clase (con el panel de patógenos o con el de motivos), dentro de un try (porque crear los
        // datos puede lanzar excepciones); por ejemplo:
        // probarAnalisis("una proteína", DatosEjemplo.panelDeMotivos().analizar(new Muestra<Proteina>("P",
        //         "PruebaAnalisis", List.of(new Proteina("P1", "MRGDKDEL")))), 1, List.of(0, 0, 0, 0, 1, 0, 0, 1));
    }
}

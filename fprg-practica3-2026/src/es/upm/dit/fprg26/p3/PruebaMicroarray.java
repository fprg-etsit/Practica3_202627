package es.upm.dit.fprg26.p3;

import module java.base;

/**
 * Pruebas de {@link Microarray#contar(Muestra)} (apartado 4), con chips de sondas y de
 * motivos. Superarlas no garantiza que su código sea correcto: añada sus propios casos de
 * prueba en {@link #pruebasPropias()}.
 */
class PruebaMicroarray {

    /**
     * Ejecuta las pruebas.
     */
    void main() {
        probarContarConSondas();
        probarContarConMotivos();
        probarContarConLecturasConCalidad();
        probarAnalizar();
        pruebasPropias();
        Comprobador.resumen();
    }

    private static void probarContarConSondas() {
        Comprobador.titulo("contar, con el chip de prueba (GATTACA | GANTACA | GAYTRCA)");
        try {
            Microarray<Lectura> chip = DatosEjemplo.chipDePrueba();
            // Lecturas: GATTACA, GANTACA y TTGACTGCATT
            probarContar("muestra de prueba", chip, DatosEjemplo.muestraDePrueba(),
                    List.of("Exacta", "Con N", "Con Y y R"), List.of(1, 2, 2));
            probarContar("muestra vacía", chip, new Muestra<Lectura>("Vacía", "PruebaMicroarray", List.of()),
                    List.of("Exacta", "Con N", "Con Y y R"), List.of(0, 0, 0));
        } catch (Exception e) {
            Comprobador.fallo("Se ha producido una excepción al crear los datos de ejemplo: " + e);
        }
    }

    private static void probarContarConMotivos() {
        Comprobador.titulo("contar, con un panel de motivos");
        try {
            Microarray<Proteina> panel = new Microarray<Proteina>("Panel", 2, List.of(new Motivo("RGD", "R-G-D"),
                    new Motivo("Glicosilación", "N-{P}-[ST]-{P}"), new Motivo("KDEL", "K-D-E-L>")));
            Muestra<Proteina> muestra = new Muestra<Proteina>("P", "PruebaMicroarray", List.of(
                    new Proteina("P1", "MRGDKNVSAG"), new Proteina("P2", "MKNPSAKDEL"), new Proteina("P3", "MRGDSKDEL*")));
            probarContar("tres proteínas", panel, muestra, List.of("RGD", "Glicosilación", "KDEL"), List.of(2, 1, 1));
        } catch (Exception e) {
            Comprobador.fallo("Se ha producido una excepción al crear los datos de ejemplo: " + e);
        }
    }

    private static void probarContarConLecturasConCalidad() {
        Comprobador.titulo("contar, con lecturas con calidad (con el chip de prueba para FASTQ)");
        try {
            Muestra<LecturaConCalidad> muestra = new Muestra<LecturaConCalidad>("Q", "PruebaMicroarray", List.of(
                    new LecturaConCalidad("Q1", "GATTACA", "IIIIIII"),
                    new LecturaConCalidad("Q2", "GATTACA", "II#IIII")));
            probarContar("dos lecturas", DatosEjemplo.chipDePruebaParaFastq(0), muestra,
                    List.of("Exacta", "Con N", "Con Y y R"), List.of(2, 2, 2));
            probarContar("dos lecturas, enmascaradas con calidad 20", DatosEjemplo.chipDePruebaParaFastq(0),
                    DatosEjemplo.enmascarar(muestra, 20), List.of("Exacta", "Con N", "Con Y y R"), List.of(1, 2, 1));
            probarContar("dos lecturas, solo encajes con fiabilidad ≥ 0,9", DatosEjemplo.chipDePruebaParaFastq(0.9),
                    muestra, List.of("Exacta", "Con N", "Con Y y R"), List.of(1, 1, 1));
        } catch (Exception e) {
            Comprobador.fallo("Se ha producido una excepción al crear los datos de ejemplo: " + e);
        }
    }

    private static void probarAnalizar() {
        Comprobador.titulo("analizar (proporcionado, usa contar)");
        try {
            Analisis analisis = DatosEjemplo.chipDePrueba().analizar(DatosEjemplo.muestraDePrueba());
            Comprobador.comprobar("getIdMuestra()", "Prueba", analisis.getIdMuestra());
            Comprobador.comprobar("getNombreMicroarray()", "Chip de prueba", analisis.getNombreMicroarray());
            Comprobador.comprobar("getNumeroSecuencias()", 3, analisis.getNumeroSecuencias());
            Comprobador.comprobar("getFecha()", LocalDate.now().toString(), analisis.getFecha());
            Comprobador.comprobar("detectados(2)", Set.of("Con N", "Con Y y R"), analisis.detectados(2));
        } catch (Exception e) {
            Comprobador.fallo("No debería lanzar excepción: " + e);
        }
    }

    // Métodos auxiliares: cada uno comprueba un caso, y también le pueden servir para sus pruebas

    /**
     * Comprueba los recuentos de un chip con una muestra: el número de secuencias que reconoce
     * cada reconocedor, por su nombre. Los nombres y los recuentos esperados se indican en dos
     * listas, en el mismo orden; el mapa que devuelve contar puede tener cualquier orden.
     */
    private static <S extends Secuencia> void probarContar(String descripcion, Microarray<S> chip,
            Muestra<S> muestra, List<String> nombres, List<Integer> recuentos) {
        try {
            Map<String, Integer> obtenido = chip.contar(muestra);
            if (obtenido == null) {
                Comprobador.fallo(descripcion + ": contar devuelve null");
                return;
            }
            Map<String, Integer> esperados = new HashMap<String, Integer>();
            for (int i = 0; i < nombres.size(); i++) {
                esperados.put(nombres.get(i), recuentos.get(i));
            }
            Comprobador.comprobar(descripcion + ": recuentos", esperados, obtenido);
        } catch (RuntimeException e) {
            Comprobador.fallo(descripcion + ": contar lanza una excepción inesperada, " + e);
        }
    }

    /**
     * Sus propios casos de prueba.
     */
    private static void pruebasPropias() {
        Comprobador.titulo("Pruebas propias");
        // TODO: añada aquí sus propios casos de prueba. Puede usar el método auxiliar de esta
        // clase, dentro de un try (porque crear los datos puede lanzar excepciones); por ejemplo:
        // probarContar("una lectura", DatosEjemplo.chipDePrueba(), new Muestra<Lectura>("Una", "PruebaMicroarray",
        //         List.of(new Lectura("L1", "GATTACA"))), List.of("Exacta", "Con N", "Con Y y R"), List.of(1, 1, 1));
    }
}

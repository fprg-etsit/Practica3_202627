package es.upm.dit.fprg26.p3;

import module java.base;

/**
 * Pruebas de la clase {@link Sonda} como {@link Reconocedor} (apartado 1). Superarlas no
 * garantiza que su clase sea correcta: añada sus propios casos de prueba en
 * {@link #pruebasPropias()}.
 */
class PruebaSonda {

    /**
     * Ejecuta las pruebas.
     */
    void main() {
        probarComoReconocedor();
        probarEncontrarTodasEn();
        probarReconoce();
        probarConLecturaConCalidad();
        pruebasPropias();
        Comprobador.resumen();
    }

    private static void probarComoReconocedor() {
        Comprobador.titulo("Una sonda es un Reconocedor<Lectura>");
        try {
            // Esta línea solo compila si Sonda implementa Reconocedor<Lectura>
            Reconocedor<Lectura> reconocedor = new Sonda("Virus B", "TTGRCATCCAGT");
            Comprobador.comprobar("getNombre()", "Virus B", reconocedor.getNombre());
            Comprobador.comprobar("getPatron()", "TTGRCATCCAGT", reconocedor.getPatron());
            Comprobador.comprobar("encontrarEn(\"CATTGACATCCAGTTT\")", 2,
                    reconocedor.encontrarEn(new Lectura("L", "CATTGACATCCAGTTT")));
        } catch (Exception e) {
            Comprobador.fallo("No debería lanzar excepción: " + e);
        }
    }

    private static void probarEncontrarTodasEn() {
        Comprobador.titulo("encontrarTodasEn");
        probarEncontrarTodasEn("GATTACA", "GATTACAGATTACA", List.of(0, 7), " (sin comodines)");
        probarEncontrarTodasEn("TRC", "GATACATGCA", List.of(2, 6, 7), " (con comodines y en los dos sentidos)");
        probarEncontrarTodasEn("AA", "AAAA", List.of(0, 1, 2), " (solapadas)");
        probarEncontrarTodasEn("NNNN", "GATACA", List.of(0, 1, 2), " (solo comodines)");
        probarEncontrarTodasEn("CAGCT", "GATTAGCTGTTAGC", List.of(4), " (en la otra hebra)");
        probarEncontrarTodasEn("CCC", "GATACA", List.of(), " (no está)");
        probarEncontrarTodasEn("GATACATGCAT", "GATACATGCA", List.of(), " (más largo que la lectura)");
    }

    private static void probarReconoce() {
        Comprobador.titulo("reconoce");
        probarReconoce("ACCGTTAGCTGA", "GGAACCGTTAGCTGACCAT", true, " (Virus A, con su diana)");
        probarReconoce("ACCGTTAGCTGA", "GGAACCGTTAGGTGACCAT", false, " (Virus A, sin su diana)");
        probarReconoce("ACCGTTAGCTGA", "GGATTCAGCTAACGGTCCAT", true, " (Virus A, con su diana en la otra hebra)");
        probarReconoce("TTGRCATCCAGT", "CATTGGCATCCAGTTT", true, " (Virus B, variante 2)");
        probarReconoce("TTGRCATCCAGT", "CATTGCCATCCAGTTT", false, " (Virus B, otra variante)");
    }

    private static void probarConLecturaConCalidad() {
        Comprobador.titulo("Una sonda busca también en lecturas con calidad (son lecturas)");
        try {
            Reconocedor<Lectura> sonda = new Sonda("S", "TRC");
            LecturaConCalidad lectura = new LecturaConCalidad("Q", "GATACATGCA", "IIIIIIIIII");
            Comprobador.comprobar("encontrarTodasEn(@Q GATACATGCA)", List.of(2, 6, 7), sonda.encontrarTodasEn(lectura));
            Comprobador.comprobar("reconoce(@Q GATACATGCA)", true, sonda.reconoce(lectura));
        } catch (Exception e) {
            Comprobador.fallo("No debería lanzar excepción: " + e);
        }
    }

    // Métodos auxiliares: cada uno comprueba un caso, y también le pueden servir para sus pruebas

    private static void probarEncontrarTodasEn(String patron, String lectura, List<Integer> esperado, String nota) {
        String descripcion = "\"" + patron + "\" en \"" + lectura + "\"" + nota;
        try {
            Reconocedor<Lectura> sonda = new Sonda("S", patron);
            Comprobador.comprobar(descripcion, esperado, sonda.encontrarTodasEn(new Lectura("L", lectura)));
        } catch (Exception e) {
            Comprobador.fallo(descripcion + " no debería lanzar excepción: " + e);
        }
    }

    private static void probarReconoce(String patron, String lectura, boolean esperado, String nota) {
        String descripcion = "\"" + patron + "\" en \"" + lectura + "\"" + nota;
        try {
            Reconocedor<Lectura> sonda = new Sonda("S", patron);
            Comprobador.comprobar(descripcion, esperado, sonda.reconoce(new Lectura("L", lectura)));
        } catch (Exception e) {
            Comprobador.fallo(descripcion + " no debería lanzar excepción: " + e);
        }
    }

    /**
     * Sus propios casos de prueba.
     */
    private static void pruebasPropias() {
        Comprobador.titulo("Pruebas propias");
        // TODO: añada aquí sus propios casos de prueba. Puede usar los métodos auxiliares de
        // esta clase; por ejemplo: probarEncontrarTodasEn("GAT", "GATCCGAT", List.of(0, 5), "");
    }
}

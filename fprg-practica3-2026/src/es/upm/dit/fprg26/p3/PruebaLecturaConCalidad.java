package es.upm.dit.fprg26.p3;

/**
 * Pruebas de las calidades de la clase {@link LecturaConCalidad} (apartado 2). Superarlas no
 * garantiza que su clase sea correcta: añada sus propios casos de prueba en
 * {@link #pruebasPropias()}.
 * <p>
 * Recuerde la codificación Phred+33: el carácter {@code '!'} (código 33) es la calidad 0;
 * {@code '+'} (43), la 10; {@code '5'} (53), la 20; {@code '?'} (63), la 30; {@code 'I'} (73),
 * la 40; y {@code '~'} (126), la 93.
 * </p>
 */
class PruebaLecturaConCalidad {

    /**
     * Ejecuta las pruebas.
     */
    void main() {
        probarConstructor();
        probarGetCalidad();
        probarGetProbabilidadError();
        probarGetErroresEsperados();
        probarEnmascarar();
        probarGetFiabilidad();
        pruebasPropias();
        Comprobador.resumen();
    }

    private static void probarConstructor() {
        Comprobador.titulo("Constructor y toString (proporcionados)");
        try {
            LecturaConCalidad lectura = new LecturaConCalidad("L1", "GATTACA", "IIIII#I");
            Comprobador.comprobar("getId()", "L1", lectura.getId());
            Comprobador.comprobar("getSimbolos()", "GATTACA", lectura.getSimbolos());
            Comprobador.comprobar("getCalidades()", "IIIII#I", lectura.getCalidades());
            Comprobador.comprobar("toString() (un registro FASTQ)", "@L1\nGATTACA\n+\nIIIII#I", lectura.toString());
            Lectura comoLectura = lectura;
            Comprobador.comprobar("getBase(2), con una variable de tipo Lectura", 'T', comoLectura.getBase(2));
        } catch (Exception e) {
            Comprobador.fallo("new LecturaConCalidad(\"L1\", \"GATTACA\", \"IIIII#I\") no debería lanzar excepción: " + e);
        }
        probarLecturaNoValida("L1", "GATTACA", "IIII", " (menos calidades que bases)");
        probarLecturaNoValida("L1", "GATTACA", "IIII III", " (un espacio no es una calidad)");
        probarLecturaNoValida("L1", "GAUUACA", "IIIIIII", " (una U no es una base de ADN)");
        probarLecturaNoValida("L1", "GATTACA", null, "");
    }

    private static void probarGetCalidad() {
        Comprobador.titulo("getCalidad");
        probarGetCalidad("I!+5?~", 0, 40);
        probarGetCalidad("I!+5?~", 1, 0);
        probarGetCalidad("I!+5?~", 2, 10);
        probarGetCalidad("I!+5?~", 3, 20);
        probarGetCalidad("I!+5?~", 4, 30);
        probarGetCalidad("I!+5?~", 5, 93);
        probarFueraDeLaLectura("I!+5?~", 6);
        probarFueraDeLaLectura("I!+5?~", -1);
    }

    private static void probarGetProbabilidadError() {
        Comprobador.titulo("getProbabilidadError");
        probarGetProbabilidadError("I!+5?", 0, 0.0001);
        probarGetProbabilidadError("I!+5?", 1, 1.0);
        probarGetProbabilidadError("I!+5?", 2, 0.1);
        probarGetProbabilidadError("I!+5?", 3, 0.01);
        probarGetProbabilidadError("I!+5?", 4, 0.001);
        probarGetProbabilidadError("#", 0, Math.pow(10, -0.2));
    }

    private static void probarGetErroresEsperados() {
        Comprobador.titulo("getErroresEsperados");
        probarGetErroresEsperados("+55I", 0.1 + 0.01 + 0.01 + 0.0001);
        probarGetErroresEsperados("IIIIIIIIII", 10 * 0.0001);
        probarGetErroresEsperados("!", 1.0);
        probarGetErroresEsperados("++++++++++++", 12 * 0.1);
    }

    private static void probarEnmascarar() {
        Comprobador.titulo("enmascarar (proporcionado; usa getCalidad)");
        // Calidades: 40, 40, 5, 40, 40, 12, 40
        probarEnmascarar("GATTACA", "II&II-I", 20, "GANTANA");
        probarEnmascarar("GATTACA", "II&II-I", 10, "GANTACA");
        probarEnmascarar("GATTACA", "II&II-I", 5, "GATTACA");
        probarEnmascarar("GATTACA", "II&II-I", 0, "GATTACA");
        probarEnmascarar("GATTACA", "II&II-I", 41, "NNNNNNN");
        try {
            LecturaConCalidad original = new LecturaConCalidad("L1", "GATTACA", "II&II-I");
            LecturaConCalidad enmascarada = original.enmascarar(20);
            Comprobador.comprobar("getId() de la enmascarada", "L1", enmascarada.getId());
            Comprobador.comprobar("getCalidades() de la enmascarada", "II&II-I", enmascarada.getCalidades());
            Comprobador.comprobar("getSimbolos() de la original, que no cambia", "GATTACA", original.getSimbolos());
            Sonda sonda = new Sonda("S", "TTAC");
            Comprobador.comprobar("la sonda TTAC hibrida con la original", true, sonda.hibridaCon(original));
            Comprobador.comprobar("la sonda TTAC no hibrida con la enmascarada", false, sonda.hibridaCon(enmascarada));
        } catch (Exception e) {
            Comprobador.fallo("enmascarar no debería lanzar excepción: " + e);
        }
    }

    private static void probarGetFiabilidad() {
        Comprobador.titulo("getFiabilidad (proporcionado; usa getProbabilidadError)");
        try {
            LecturaConCalidad lectura = new LecturaConCalidad("L1", "GATTACA", "+5IIIII");
            Comprobador.comprobar("getFiabilidad(0, 2)", 0.9 * 0.99, lectura.getFiabilidad(0, 2));
            Comprobador.comprobar("getFiabilidad(2, 5)", Math.pow(1 - 0.0001, 5), lectura.getFiabilidad(2, 5));
        } catch (Exception e) {
            Comprobador.fallo("getFiabilidad no debería lanzar excepción: " + e);
        }
    }

    // Métodos auxiliares: cada uno comprueba un caso, y también le pueden servir para sus pruebas

    /** Crea una lectura de bases A con las calidades indicadas. */
    private static LecturaConCalidad lecturaConCalidades(String calidades) throws Exception {
        return new LecturaConCalidad("L", "A".repeat(calidades.length()), calidades);
    }

    private static void probarLecturaNoValida(String id, String bases, String calidades, String nota) {
        String descripcion = "new LecturaConCalidad(\"" + id + "\", \"" + bases + "\", "
                + (calidades == null ? "null" : "\"" + calidades + "\"") + ")" + nota;
        try {
            new LecturaConCalidad(id, bases, calidades);
            Comprobador.fallo(descripcion + " debería lanzar una excepción");
        } catch (RuntimeException e) {
            Comprobador.fallo(descripcion + " lanza una excepción inesperada, " + e + ": ¿falta alguna comprobación?");
        } catch (Exception e) {
            Comprobador.acierto(descripcion + " lanza excepción: " + e.getMessage());
        }
    }

    private static void probarGetCalidad(String calidades, int posicion, int esperado) {
        String descripcion = "getCalidad(" + posicion + ") con calidades \"" + calidades + "\"";
        try {
            Comprobador.comprobar(descripcion, esperado, lecturaConCalidades(calidades).getCalidad(posicion));
        } catch (Exception e) {
            Comprobador.fallo(descripcion + " no debería lanzar excepción: " + e);
        }
    }

    private static void probarFueraDeLaLectura(String calidades, int posicion) {
        String descripcion = "getCalidad(" + posicion + ") con calidades \"" + calidades + "\" (fuera de la lectura)";
        try {
            lecturaConCalidades(calidades).getCalidad(posicion);
            Comprobador.fallo(descripcion + " debería lanzar una excepción");
        } catch (RuntimeException e) {
            Comprobador.fallo(descripcion + " lanza una excepción inesperada, " + e + ": ¿falta alguna comprobación?");
        } catch (Exception e) {
            Comprobador.acierto(descripcion + " lanza excepción: " + e.getMessage());
        }
    }

    private static void probarGetProbabilidadError(String calidades, int posicion, double esperado) {
        String descripcion = "getProbabilidadError(" + posicion + ") con calidades \"" + calidades + "\"";
        try {
            Comprobador.comprobar(descripcion, esperado, lecturaConCalidades(calidades).getProbabilidadError(posicion));
        } catch (Exception e) {
            Comprobador.fallo(descripcion + " no debería lanzar excepción: " + e);
        }
    }

    private static void probarGetErroresEsperados(String calidades, double esperado) {
        String descripcion = "getErroresEsperados() con calidades \"" + calidades + "\"";
        try {
            Comprobador.comprobar(descripcion, esperado, lecturaConCalidades(calidades).getErroresEsperados());
        } catch (Exception e) {
            Comprobador.fallo(descripcion + " no debería lanzar excepción: " + e);
        }
    }

    private static void probarEnmascarar(String bases, String calidades, int calidadMinima, String esperado) {
        String descripcion = "enmascarar(" + calidadMinima + ") con \"" + bases + "\" y \"" + calidades + "\"";
        try {
            LecturaConCalidad enmascarada = new LecturaConCalidad("L", bases, calidades).enmascarar(calidadMinima);
            Comprobador.comprobar(descripcion, esperado, enmascarada == null ? null : enmascarada.getSimbolos());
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
        // esta clase; por ejemplo: probarGetCalidad("ABC", 1, 33);
    }
}

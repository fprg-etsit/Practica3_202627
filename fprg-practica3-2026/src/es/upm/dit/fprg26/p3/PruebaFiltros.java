package es.upm.dit.fprg26.p3;

import module java.base;

/**
 * Pruebas de {@link FiltroErroresEsperados} y de {@link Muestra#filtrar(Filtro)}
 * (apartado 3). Superarlas no garantiza que su código sea correcto: añada sus propios casos de
 * prueba en {@link #pruebasPropias()}.
 */
class PruebaFiltros {

    /**
     * Ejecuta las pruebas.
     */
    void main() {
        probarFiltroErroresEsperados();
        probarFiltrar();
        pruebasPropias();
        Comprobador.resumen();
    }

    private static void probarFiltroErroresEsperados() {
        Comprobador.titulo("FiltroErroresEsperados");
        try {
            // Esta línea solo compila si FiltroErroresEsperados implementa Filtro<LecturaConCalidad>
            Filtro<LecturaConCalidad> filtro = new FiltroErroresEsperados(1.0);
            // 0,1 + 0,01 + 0,01 + 0,0001 = 0,1201 errores esperados
            Comprobador.comprobar("acepta una lectura con 0,1201 errores esperados", true,
                    filtro.acepta(new LecturaConCalidad("L1", "GATT", "+55I")));
            // 9 · 0,1 + 0,01 = 0,91 errores esperados
            Comprobador.comprobar("acepta una lectura con 0,91 errores esperados", true,
                    filtro.acepta(new LecturaConCalidad("L2", "GATTACAGAT", "+++++++++5")));
            // 11 · 0,1 = 1,1 errores esperados
            Comprobador.comprobar("descarta una lectura con 1,1 errores esperados", false,
                    filtro.acepta(new LecturaConCalidad("L3", "GATTACAGATT", "+++++++++++")));
            Filtro<LecturaConCalidad> estricto = new FiltroErroresEsperados(0.0);
            Comprobador.comprobar("con 0 errores como máximo, descarta una lectura de calidad 40", false,
                    estricto.acepta(new LecturaConCalidad("L4", "G", "I")));
        } catch (Exception e) {
            Comprobador.fallo("No debería lanzar excepción: " + e);
        }
        String descripcion = "new FiltroErroresEsperados(-0.5)";
        try {
            new FiltroErroresEsperados(-0.5);
            Comprobador.fallo(descripcion + " debería lanzar una excepción");
        } catch (RuntimeException e) {
            Comprobador.fallo(descripcion + " lanza una excepción inesperada, " + e + ": ¿falta alguna comprobación?");
        } catch (Exception e) {
            Comprobador.acierto(descripcion + " lanza excepción: " + e.getMessage());
        }
    }

    private static void probarFiltrar() {
        Comprobador.titulo("filtrar");
        try {
            Muestra<LecturaConCalidad> muestra = new Muestra<LecturaConCalidad>("M", "PruebaFiltros", List.of(
                    new LecturaConCalidad("L1", "GATTACA", "IIIIIII"),
                    new LecturaConCalidad("L2", "GATTACAGAT", "+++++++++5"),
                    new LecturaConCalidad("L3", "GATTACAGATT", "+++++++++++"),
                    new LecturaConCalidad("L4", "GAT", "!!!"),
                    new LecturaConCalidad("L5", "GATTACAGATTACA", "IIIIIIIIIIIIII")));
            probarFiltrar("errores esperados ≤ 1", muestra, new FiltroErroresEsperados(1.0), List.of("L1", "L2", "L5"));
            probarFiltrar("errores esperados ≤ 0", muestra, new FiltroErroresEsperados(0.0), List.of());
            probarFiltrar("longitud ≥ 10", muestra, new FiltroLongitudMinima<LecturaConCalidad>(10), List.of("L2", "L3", "L5"));
            Muestra<LecturaConCalidad> filtrada = muestra.filtrar(new FiltroLongitudMinima<LecturaConCalidad>(10));
            if (filtrada != null) {
                Comprobador.comprobar("getId() de la muestra filtrada", "M", filtrada.getId());
                Comprobador.comprobar("getOrigen() de la muestra filtrada", "PruebaFiltros", filtrada.getOrigen());
                Comprobador.comprobar("la muestra original no cambia", 5, muestra.getNumeroSecuencias());
                probarFiltrar("errores esperados ≤ 1, tras longitud ≥ 10", filtrada, new FiltroErroresEsperados(1.0),
                        List.of("L2", "L5"));
            }
            Muestra<Proteina> proteinas = new Muestra<Proteina>("P", "PruebaFiltros", List.of(
                    new Proteina("P1", "MRGDK"), new Proteina("P2", "MKNVSAGRGDSP")));
            probarFiltrar("proteínas de longitud ≥ 6", proteinas, new FiltroLongitudMinima<Proteina>(6), List.of("P2"));
        } catch (Exception e) {
            Comprobador.fallo("No debería lanzar excepción: " + e);
        }
    }

    // Métodos auxiliares: cada uno comprueba un caso, y también le pueden servir para sus pruebas

    /**
     * Comprueba que, al filtrar una muestra, se obtienen las secuencias con los identificadores
     * esperados.
     */
    private static <S extends Secuencia> void probarFiltrar(String descripcion, Muestra<S> muestra,
            Filtro<S> filtro, List<String> esperados) {
        try {
            Muestra<S> filtrada = muestra.filtrar(filtro);
            if (filtrada == null) {
                Comprobador.fallo(descripcion + ": filtrar devuelve null");
                return;
            }
            List<String> obtenidos = new ArrayList<String>();
            for (S secuencia : filtrada.getSecuencias()) {
                obtenidos.add(secuencia.getId());
            }
            Comprobador.comprobar(descripcion, esperados, obtenidos);
        } catch (Exception e) {
            Comprobador.fallo(descripcion + " no debería lanzar excepción: " + e);
        }
    }

    /**
     * Sus propios casos de prueba.
     */
    private static void pruebasPropias() {
        Comprobador.titulo("Pruebas propias");
        // TODO: añada aquí sus propios casos de prueba. Puede usar el método auxiliar de esta
        // clase, dentro de un try (porque crear los datos puede lanzar excepciones); por ejemplo:
        // probarFiltrar("longitud ≥ 8", DatosEjemplo.muestraDePrueba(), new FiltroLongitudMinima<Lectura>(8), List.of("L3"));
    }
}

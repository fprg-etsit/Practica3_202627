package es.upm.dit.fprg26.p3;

/**
 * Lee una muestra en formato FASTQ de la consola y la analiza con el panel de patógenos.
 * <p>
 * Al ejecutarlo, escriba o pegue en la consola uno o varios registros FASTQ (por ejemplo, los
 * del fichero {@code datos/consola.fastq}) y termine con una línea vacía. Después se muestran
 * las lecturas leídas, los avisos de los registros descartados y el resultado del análisis,
 * antes y después de enmascarar las bases de calidad menor que 20.
 * </p>
 */
class PruebaConsola {

    /**
     * Lee la muestra de la consola y la analiza.
     *
     * @throws Exception si no se puede leer la muestra o el panel de patógenos
     */
    void main() throws Exception {
        IO.println("Escriba o pegue registros FASTQ (por ejemplo, los de datos/consola.fastq),");
        IO.println("y termine con una línea vacía:");
        LectorFastq lector = new LectorFastq();
        // La consola no se cierra: por eso no se usa un try con recursos
        Muestra<LecturaConCalidad> muestra = lector.leer("Consola", "consola", Fuentes.abrirConsola());
        IO.println();
        if (muestra == null) {
            IO.println("LectorFastq.leer ha devuelto null: ¿lo ha desarrollado ya?");
            return;
        }
        IO.println("Muestra leída: " + muestra);
        for (LecturaConCalidad lectura : muestra.getSecuencias()) {
            IO.println(lectura);
        }
        for (String aviso : lector.getAvisos()) {
            IO.println("Aviso: " + aviso);
        }
        Microarray<LecturaConCalidad> panel = DatosEjemplo.panelDePatogenosParaFastq(0);
        IO.println();
        IO.println(panel.analizar(muestra));
        IO.println("Detectados: " + panel.analizar(muestra).detectados(1));
        IO.println("Detectados, tras enmascarar las bases de calidad menor que 20: "
                + panel.analizar(DatosEjemplo.enmascarar(muestra, 20)).detectados(1));
    }
}

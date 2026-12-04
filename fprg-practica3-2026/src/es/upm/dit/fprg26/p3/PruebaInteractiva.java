package es.upm.dit.fprg26.p3;

/**
 * Abre la ventana para leer y analizar muestras (ver {@link VentanaAnalisis}).
 * <p>
 * Con la ventana puede leer una muestra de un fichero, de una dirección web o de la consola;
 * aplicarle las opciones de calidad; analizarla con el panel de patógenos, con el de motivos o
 * con un chip propio (un fichero .fna con sondas, o un fichero con el formato de PROSITE con
 * motivos); y guardar el análisis en un fichero XML, o abrir uno guardado.
 * </p>
 */
class PruebaInteractiva {

    /**
     * Abre la ventana.
     */
    void main() {
        VentanaAnalisis.abrir();
    }
}

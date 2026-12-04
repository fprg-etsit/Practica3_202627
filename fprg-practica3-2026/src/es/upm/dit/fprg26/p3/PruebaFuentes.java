package es.upm.dit.fprg26.p3;

import module java.base;

/**
 * Pruebas de los métodos de {@link Fuentes} que abren un fichero y una dirección web
 * (apartado 6). Superarlas no garantiza que su código sea correcto: añada sus propios casos de
 * prueba en {@link #pruebasPropias()}.
 * <p>
 * Las pruebas de {@link Fuentes#abrirUrl(String)} leen la copia de {@code m1.fastq} que publica
 * en la web el repositorio de la práctica ({@link DatosEjemplo#URL_EJEMPLO}): necesitan
 * conexión a Internet.
 * </p>
 */
class PruebaFuentes {

    /**
     * Ejecuta las pruebas.
     */
    void main() {
        probarAbrirFichero();
        probarAbrirUrl();
        pruebasPropias();
        Comprobador.resumen();
    }

    private static void probarAbrirFichero() {
        Comprobador.titulo("abrirFichero");
        try (BufferedReader entrada = Fuentes.abrirFichero(DatosEjemplo.M1)) {
            Comprobador.comprobar(DatosEjemplo.M1 + ": primera línea", "@m1_01", primeraLinea(entrada));
        } catch (Exception e) {
            Comprobador.fallo(DatosEjemplo.M1 + ": no debería lanzar excepción: " + e);
        }
        try (BufferedReader entrada = Fuentes.abrirFichero(DatosEjemplo.M1)) {
            Muestra<LecturaConCalidad> muestra = new LectorFastq().leer("M1", DatosEjemplo.M1, entrada);
            Comprobador.comprobar(DatosEjemplo.M1 + ": lecturas leídas con LectorFastq", 40,
                    muestra == null ? null : muestra.getNumeroSecuencias());
        } catch (Exception e) {
            Comprobador.fallo(DatosEjemplo.M1 + ": no debería lanzar excepción: " + e);
        }
        probarAbrirFicheroNoValido("datos/no-existe.fastq", " (no existe)");
        probarAbrirFicheroNoValido("datos", " (es una carpeta)");
    }

    private static void probarAbrirUrl() {
        Comprobador.titulo("abrirUrl (necesita conexión a Internet)");
        String direccion = DatosEjemplo.URL_EJEMPLO;
        try (BufferedReader entrada = Fuentes.abrirUrl(direccion)) {
            Comprobador.comprobar(direccion + ": primera línea", "@m1_01", primeraLinea(entrada));
        } catch (Exception e) {
            Comprobador.fallo(direccion + ": no debería lanzar excepción (¿tiene conexión a Internet?): " + e);
        }
        try (BufferedReader entrada = Fuentes.abrirUrl(direccion)) {
            Muestra<LecturaConCalidad> muestra = new LectorFastq().leer("M1", direccion, entrada);
            Comprobador.comprobar(direccion + ": lecturas leídas con LectorFastq", 40,
                    muestra == null ? null : muestra.getNumeroSecuencias());
        } catch (Exception e) {
            Comprobador.fallo(direccion + ": no debería lanzar excepción (¿tiene conexión a Internet?): " + e);
        }
        probarAbrirUrlNoValida(direccion.replace("m1.fastq", "no-existe.fastq"), " (el servidor no la tiene)");
        probarAbrirUrlNoValida("http://127.0.0.1:1/m1.fastq", " (no hay ningún servidor)");
    }

    // Métodos auxiliares: cada uno comprueba un caso, y también le pueden servir para sus pruebas

    /** Lee la primera línea de un lector (o null si es null). */
    private static String primeraLinea(BufferedReader entrada) throws Exception {
        if (entrada == null) {
            return null;
        }
        return entrada.readLine();
    }

    /** Cierra un lector, si no es null. */
    private static void cerrar(BufferedReader entrada) throws Exception {
        if (entrada != null) {
            entrada.close();
        }
    }

    /**
     * Comprueba que abrirFichero lanza una excepción al abrir un fichero o al leer de él (con
     * una carpeta, según el sistema operativo, la excepción se lanza al abrirla o al leer).
     */
    private static void probarAbrirFicheroNoValido(String ruta, String nota) {
        String descripcion = "abrirFichero(\"" + ruta + "\")" + nota;
        try (BufferedReader entrada = Fuentes.abrirFichero(ruta)) {
            if (entrada != null) {
                entrada.read();
            }
            Comprobador.fallo(descripcion + " debería lanzar una excepción al abrirlo o al leer de él");
        } catch (RuntimeException e) {
            Comprobador.fallo(descripcion + " lanza una excepción inesperada, " + e);
        } catch (Exception e) {
            Comprobador.acierto(descripcion + " lanza excepción: " + e);
        }
    }

    private static void probarAbrirUrlNoValida(String direccion, String nota) {
        String descripcion = "abrirUrl(\"" + direccion + "\")" + nota;
        try {
            cerrar(Fuentes.abrirUrl(direccion));
            Comprobador.fallo(descripcion + " debería lanzar una excepción");
        } catch (RuntimeException e) {
            Comprobador.fallo(descripcion + " lanza una excepción inesperada, " + e);
        } catch (FileNotFoundException e) {
            Comprobador.fallo(descripcion + " lanza " + e + ", en lugar de una excepción con un mensaje más claro");
        } catch (Exception e) {
            Comprobador.acierto(descripcion + " lanza excepción: " + e.getMessage());
        }
    }

    /**
     * Sus propios casos de prueba.
     */
    private static void pruebasPropias() {
        Comprobador.titulo("Pruebas propias");
        // TODO: añada aquí sus propios casos de prueba. Puede usar los métodos auxiliares de
        // esta clase; por ejemplo: probarAbrirFicheroNoValido("src", " (es una carpeta)");
    }
}

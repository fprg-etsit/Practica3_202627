package es.upm.dit.fprg26.p3;

import module java.base;

/**
 * Un reconocedor de patrones: algo que busca un patrón en secuencias de un tipo, como una
 * {@link Sonda} en lecturas de ADN o un {@link Motivo} en proteínas.
 * <p>
 * Un microarray guarda sus reconocedores sin saber de qué clase son: solo sabe que tienen
 * estos métodos. Así, el mismo código de {@link Microarray} sirve para un chip de sondas y para
 * un panel de motivos.
 * </p>
 * <h2>El tipo de secuencia, entre paréntesis angulares ({@code <} y {@code >})</h2>
 * <p>
 * Cada reconocedor busca en un tipo de secuencia: una sonda, en lecturas; un motivo, en
 * proteínas. Ese tipo se indica entre paréntesis angulares ({@code <} y {@code >}) al
 * implementar la interfaz, igual que se indica con qué se compara un objeto al implementar
 * {@code Comparable<T>}:
 * </p>
 * <pre>
 * class Sonda implements Reconocedor&lt;Lectura&gt; { ... }
 * class Motivo implements Reconocedor&lt;Proteina&gt; { ... }
 * </pre>
 * <p>
 * En la interfaz, ese tipo se llama {@code S} (de «secuencia»), y {@code S extends Secuencia}
 * indica que tiene que ser una clase que implementa {@link Secuencia}. Al implementar la
 * interfaz, cada {@code S} de los métodos se sustituye por el tipo indicado: en {@link Sonda},
 * el método {@code encontrarEn(S secuencia)} se escribe {@code encontrarEn(Lectura lectura)}.
 * Así, el compilador impide buscar una sonda en una proteína.
 * </p>
 *
 * @param <S> tipo de las secuencias en que busca el reconocedor
 */
interface Reconocedor<S extends Secuencia> {

    /**
     * Devuelve el nombre del reconocedor (por ejemplo, el del patógeno o el del motivo que
     * detecta). En un microarray, cada reconocedor tiene un nombre distinto.
     *
     * @return nombre del reconocedor
     */
    String getNombre();

    /**
     * Devuelve el patrón que busca el reconocedor, en su notación (por ejemplo, "GAYTRCA" en
     * una sonda, o "N-{P}-[ST]-{P}" en un motivo).
     *
     * @return patrón del reconocedor
     */
    String getPatron();

    /**
     * Busca la primera posición de una secuencia en la que encaja el patrón.
     *
     * @param secuencia secuencia en la que se busca el patrón (puede asumir que nunca es null)
     * @return primera posición de la secuencia en la que encaja el patrón, o -1 si no encaja
     *         en ninguna
     * @throws Exception si se produce algún error al comparar el patrón con la secuencia
     */
    int encontrarEn(S secuencia) throws Exception;

    /**
     * Busca todas las posiciones de una secuencia en las que encaja el patrón, de menor a
     * mayor.
     *
     * @param secuencia secuencia en la que se busca el patrón (puede asumir que nunca es null)
     * @return lista con las posiciones de la secuencia en las que encaja el patrón, de menor a
     *         mayor; vacía si no encaja en ninguna
     * @throws Exception si se produce algún error al comparar el patrón con la secuencia
     */
    List<Integer> encontrarTodasEn(S secuencia) throws Exception;

    /**
     * Indica si el patrón aparece en una secuencia.
     *
     * @param secuencia secuencia que se analiza (puede asumir que nunca es null)
     * @return true si el patrón encaja con la secuencia en alguna posición; false en otro caso
     * @throws Exception si se produce algún error al buscar el patrón en la secuencia
     */
    boolean reconoce(S secuencia) throws Exception;
}

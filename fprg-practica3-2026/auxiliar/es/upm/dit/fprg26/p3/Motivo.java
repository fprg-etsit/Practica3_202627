package es.upm.dit.fprg26.p3;

import module java.base;

/**
 * Un motivo de proteína: un patrón de aminoácidos, escrito con la sintaxis de los patrones de
 * la base de datos PROSITE, que reconoce las proteínas que lo contienen.
 * <p>
 * Un motivo es un {@link Reconocedor} que busca en proteínas ({@code Reconocedor<Proteina>}):
 * para usarlo, basta con conocer los métodos de esa interfaz y la sintaxis de los patrones.
 * No es necesario entender el código de esta clase.
 * </p>
 * <h2>Sintaxis de los patrones</h2>
 * <p>
 * Un patrón es una serie de elementos separados por guiones, y puede terminar en punto. Cada
 * elemento encaja con un aminoácido de la proteína:
 * </p>
 * <ul>
 *   <li>Una letra mayúscula encaja con ese aminoácido. Además de los 20 aminoácidos estándar,
 *       se admiten los códigos de ambigüedad de la IUPAC: B (D o N), Z (E o Q) y J (I o L).</li>
 *   <li>{@code x} encaja con cualquier aminoácido.</li>
 *   <li>Varias letras entre corchetes encajan con cualquiera de ellas: {@code [ST]} encaja con
 *       S o con T.</li>
 *   <li>Varias letras entre llaves encajan con cualquier aminoácido <em>salvo</em> esos:
 *       {@code {P}} encaja con cualquiera menos con P.</li>
 *   <li>Un elemento seguido de un número entre paréntesis se repite ese número de veces:
 *       {@code x(3)} equivale a {@code x-x-x}. Con dos números, se repite entre uno y otro
 *       número de veces: {@code x(2,4)} encaja con 2, 3 o 4 aminoácidos cualesquiera.</li>
 *   <li>Un {@code <} al principio del patrón indica que tiene que encajar al principio de la
 *       proteína (en su extremo N-terminal), y un {@code >} al final, que tiene que encajar al
 *       final (en su extremo C-terminal).</li>
 * </ul>
 * <p>
 * Por ejemplo, {@code N-{P}-[ST]-{P}} (el sitio de N-glicosilación, PS00001 en PROSITE) encaja
 * con una N, seguida de cualquier aminoácido menos P, de una S o una T, y de cualquier
 * aminoácido menos P: aparece en la proteína "MKNVSAG" en la posición 2 (NVSA).
 * </p>
 * <p>
 * Como en las lecturas de ADN, un aminoácido desconocido (X) de la proteína solo encaja con el
 * elemento {@code x} del patrón, porque no se sabe cuál es; y un codón de parada ({@code *})
 * no encaja con ningún elemento.
 * </p>
 */
class Motivo implements Reconocedor<Proteina> {

    /** Aminoácidos con los que encaja el elemento {@code x}: todos, incluido el desconocido. */
    private static final String CUALQUIERA = Proteina.AMINOACIDOS + "X";

    /** Nombre del motivo. */
    private final String nombre;

    /** Patrón del motivo, tal como se ha escrito, con la sintaxis de PROSITE. */
    private final String patron;

    /** Si el patrón tiene que encajar al principio de la proteína ({@code <}). */
    private final boolean alPrincipio;

    /** Si el patrón tiene que encajar al final de la proteína ({@code >}). */
    private final boolean alFinal;

    /** Aminoácidos con los que encaja cada elemento del patrón. */
    private final List<String> admitidos = new ArrayList<String>();

    /** Número mínimo de repeticiones de cada elemento del patrón. */
    private final List<Integer> minimos = new ArrayList<Integer>();

    /** Número máximo de repeticiones de cada elemento del patrón. */
    private final List<Integer> maximos = new ArrayList<Integer>();

    /**
     * Crea un motivo.
     *
     * @param nombre nombre del motivo; no puede ser nulo ni estar en blanco
     * @param patron patrón del motivo, con la sintaxis de PROSITE (ver la descripción de la
     *               clase); no puede ser nulo ni estar en blanco
     * @throws Exception si el nombre no es válido o el patrón no sigue la sintaxis de PROSITE
     */
    Motivo(String nombre, String patron) throws Exception {
        if (nombre == null || nombre.isBlank()) {
            throw new Exception("El nombre del motivo no puede ser nulo ni estar en blanco");
        }
        if (patron == null || patron.isBlank()) {
            throw new Exception("El patrón del motivo " + nombre + " no puede ser nulo ni estar en blanco");
        }
        this.nombre = nombre;
        this.patron = patron;
        String texto = patron.strip();
        if (texto.endsWith(".")) {
            texto = texto.substring(0, texto.length() - 1);
        }
        alPrincipio = texto.startsWith("<");
        if (alPrincipio) {
            texto = texto.substring(1);
        }
        alFinal = texto.endsWith(">");
        if (alFinal) {
            texto = texto.substring(0, texto.length() - 1);
        }
        for (String elemento : texto.split("-", -1)) {
            analizarElemento(elemento.strip());
        }
    }

    /**
     * Analiza un elemento del patrón (por ejemplo, "[ST]" o "x(2,4)") y añade a las listas los
     * aminoácidos con los que encaja y sus números de repeticiones.
     */
    private void analizarElemento(String elemento) throws Exception {
        String simbolos = elemento;
        int minimo = 1;
        int maximo = 1;
        int parentesis = elemento.indexOf('(');
        if (parentesis >= 0) {
            if (!elemento.endsWith(")")) {
                throw errorDeSintaxis(elemento);
            }
            simbolos = elemento.substring(0, parentesis);
            String[] limites = elemento.substring(parentesis + 1, elemento.length() - 1).split(",", -1);
            if (limites.length > 2) {
                throw errorDeSintaxis(elemento);
            }
            try {
                minimo = Integer.parseInt(limites[0].strip());
                maximo = limites.length == 1 ? minimo : Integer.parseInt(limites[1].strip());
            } catch (NumberFormatException e) {
                throw errorDeSintaxis(elemento);
            }
            if (minimo < 0 || maximo < minimo || maximo == 0) {
                throw errorDeSintaxis(elemento);
            }
        }
        admitidos.add(aminoacidosAdmitidos(simbolos, elemento));
        minimos.add(minimo);
        maximos.add(maximo);
    }

    /** Devuelve los aminoácidos con los que encaja un elemento, sin sus repeticiones. */
    private String aminoacidosAdmitidos(String simbolos, String elemento) throws Exception {
        if (simbolos.equals("x") || simbolos.equals("X")) {
            return CUALQUIERA;
        }
        if (simbolos.length() == 1) {
            return expandir(simbolos.charAt(0), elemento);
        }
        boolean corchetes = simbolos.startsWith("[") && simbolos.endsWith("]");
        boolean llaves = simbolos.startsWith("{") && simbolos.endsWith("}");
        if (simbolos.length() < 3 || !corchetes && !llaves) {
            throw errorDeSintaxis(elemento);
        }
        String letras = "";
        for (int i = 1; i < simbolos.length() - 1; i++) {
            letras += expandir(simbolos.charAt(i), elemento);
        }
        if (corchetes) {
            return letras;
        }
        String resto = "";
        for (int i = 0; i < Proteina.AMINOACIDOS.length(); i++) {
            if (letras.indexOf(Proteina.AMINOACIDOS.charAt(i)) < 0) {
                resto += Proteina.AMINOACIDOS.charAt(i);
            }
        }
        return resto;
    }

    /** Devuelve los aminoácidos que representa una letra, teniendo en cuenta los códigos de ambigüedad. */
    private String expandir(char letra, String elemento) throws Exception {
        switch (letra) {
            case 'B' -> { return "DN"; }
            case 'Z' -> { return "EQ"; }
            case 'J' -> { return "IL"; }
            default -> {
                if (Proteina.AMINOACIDOS.indexOf(letra) < 0) {
                    throw errorDeSintaxis(elemento);
                }
                return String.valueOf(letra);
            }
        }
    }

    private Exception errorDeSintaxis(String elemento) {
        return new Exception("El patrón del motivo " + nombre + " (" + patron + ") tiene un elemento no válido: '"
                + elemento + "'");
    }

    /**
     * Devuelve el nombre del motivo.
     *
     * @return nombre del motivo
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Devuelve el patrón del motivo, tal como se escribió al crearlo.
     *
     * @return patrón del motivo, con la sintaxis de PROSITE
     */
    public String getPatron() {
        return patron;
    }

    /**
     * Busca la primera posición de una proteína en la que encaja el patrón del motivo.
     *
     * @param proteina proteína en la que se busca el patrón (puede asumir que nunca es null)
     * @return primera posición de la proteína en la que encaja el patrón, o -1 si no encaja en
     *         ninguna
     */
    public int encontrarEn(Proteina proteina) {
        List<Integer> posiciones = encontrarTodasEn(proteina);
        if (posiciones.isEmpty()) {
            return -1;
        }
        return posiciones.get(0);
    }

    /**
     * Busca todas las posiciones de una proteína en las que encaja el patrón del motivo.
     *
     * @param proteina proteína en la que se busca el patrón (puede asumir que nunca es null)
     * @return lista con las posiciones de la proteína en las que encaja el patrón, de menor a
     *         mayor; vacía si no encaja en ninguna
     */
    public List<Integer> encontrarTodasEn(Proteina proteina) {
        List<Integer> posiciones = new ArrayList<Integer>();
        String aminoacidos = proteina.getSimbolos();
        int ultimoInicio = alPrincipio ? 0 : aminoacidos.length() - 1;
        for (int inicio = 0; inicio <= ultimoInicio; inicio++) {
            if (encajaDesde(aminoacidos, inicio, 0)) {
                posiciones.add(inicio);
            }
        }
        return posiciones;
    }

    /**
     * Indica si el motivo aparece en una proteína.
     *
     * @param proteina proteína que se analiza (puede asumir que nunca es null)
     * @return true si el patrón encaja con la proteína en alguna posición; false en otro caso
     */
    public boolean reconoce(Proteina proteina) {
        return encontrarEn(proteina) >= 0;
    }

    /**
     * Indica si los elementos del patrón, a partir del indicado, encajan con la proteína a
     * partir de una posición. Prueba todas las repeticiones posibles de cada elemento.
     */
    private boolean encajaDesde(String aminoacidos, int posicion, int elemento) {
        if (elemento == admitidos.size()) {
            return !alFinal || posicion == aminoacidos.length();
        }
        String admitido = admitidos.get(elemento);
        int fin = posicion;
        while (fin - posicion < maximos.get(elemento) && fin < aminoacidos.length()
                && admitido.indexOf(aminoacidos.charAt(fin)) >= 0) {
            fin++;
        }
        for (int hasta = fin; hasta >= posicion + minimos.get(elemento); hasta--) {
            if (encajaDesde(aminoacidos, hasta, elemento + 1)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Devuelve una descripción del motivo: su nombre y su patrón.
     *
     * @return descripción del motivo, por ejemplo, "RGD [R-G-D]"
     */
    @Override
    public String toString() {
        return nombre + " [" + patron + "]";
    }
}

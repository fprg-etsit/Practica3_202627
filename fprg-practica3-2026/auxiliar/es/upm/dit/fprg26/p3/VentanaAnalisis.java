package es.upm.dit.fprg26.p3;

import module java.base;
import module java.desktop;
import java.util.List;

/**
 * Ventana para leer una muestra de un fichero, de una dirección web o de la consola, analizarla
 * con un chip y ver el resultado como un mapa de calor.
 * <p>
 * La ventana usa el código de la práctica: {@link Fuentes} para abrir la fuente,
 * {@link LectorFastq} o {@link LectorFasta} para leer la muestra, {@link Muestra#filtrar(Filtro)}
 * con un {@link FiltroErroresEsperados} y {@link LecturaConCalidad#enmascarar(int)} para las
 * opciones de calidad, {@link Microarray#contar(Muestra)} para el análisis, y
 * {@link Analisis#guardar(String)} para guardarlo. Si alguna parte está incompleta, la ventana
 * muestra el error que se produce.
 * </p>
 * <p>
 * El formato de la muestra se deduce de la extensión del fichero o de la dirección: .fastq o
 * .fq para FASTQ, .fna para FASTA de nucleótidos y .faa para FASTA de proteínas. Si la
 * extensión no lo indica, o si la muestra se lee de la consola, se mira su primer carácter (su
 * <em>número mágico</em>): {@code @} en un fichero FASTQ y {@code >} en uno FASTA. Como un
 * fichero FASTA puede ser de nucleótidos o de proteínas, en ese caso hay que elegir el formato.
 * </p>
 * <p>
 * Si se analiza una muestra de ADN con un panel de motivos de proteínas, antes se traducen sus
 * lecturas en los seis marcos de lectura (ver {@link CodigoGenetico}).
 * </p>
 * <p>
 * Forma parte de la interfaz gráfica auxiliar: <strong>no es necesario entender su código, ni
 * mucho menos modificarlo</strong>.
 * </p>
 */
final class VentanaAnalisis {

    private static final String FICHERO = "Fichero";
    private static final String DIRECCION = "Dirección web";
    private static final String CONSOLA = "Consola";

    private static final String AUTOMATICO = "Formato: automático";
    private static final String FASTQ = "FASTQ";
    private static final String FNA = "FASTA de nucleótidos";
    private static final String FAA = "FASTA de proteínas";

    private static final String PATOGENOS = "Panel de patógenos (" + DatosEjemplo.SONDAS + ")";
    private static final String MOTIVOS = "Motivos de PROSITE (" + DatosEjemplo.MOTIVOS + ")";
    private static final String OTRO_CHIP = "Otro chip: un fichero .fna de sondas o PROSITE de motivos…";

    /**
     * Resultado de un análisis, con lo necesario para mostrarlo: los nombres y los patrones de
     * los reconocedores, en el orden del chip (los recuentos del análisis no tienen orden).
     */
    private record Resultado(Analisis analisis, List<String> nombres, List<String> patrones, int columnas,
            String informe) {
    }

    /** Reconocedores de un chip: sondas o motivos (solo una de las dos listas no es null). */
    private record Chip(String nombre, List<Sonda> sondas, List<Motivo> motivos, String avisos) {
    }

    private final JFrame ventana = new JFrame("FPRG 2026-27 · Práctica 3 · Análisis de muestras");
    private final JComboBox<String> fuente = new JComboBox<String>(new String[] { FICHERO, DIRECCION, CONSOLA });
    private final JTextField ubicacion = new JTextField(DatosEjemplo.M1, 36);
    private final JButton examinar = new JButton("Examinar…");
    private final JComboBox<String> formato = new JComboBox<String>(new String[] { AUTOMATICO, FASTQ, FNA, FAA });
    private final JCheckBox filtrar = new JCheckBox("Descartar lecturas con más errores esperados que", true);
    private final JSpinner erroresMaximos = new JSpinner(new SpinnerNumberModel(1.0, 0.0, 100.0, 0.1));
    private final JCheckBox enmascarar = new JCheckBox("Enmascarar bases de calidad menor que");
    private final JSpinner calidadMinima = new JSpinner(new SpinnerNumberModel(20, 0, 93, 1));
    private final JCheckBox fiables = new JCheckBox("Solo encajes con fiabilidad de al menos");
    private final JSpinner fiabilidadMinima = new JSpinner(new SpinnerNumberModel(0.99, 0.0, 1.0, 0.01));
    private final JComboBox<String> chip = new JComboBox<String>(new String[] { PATOGENOS, MOTIVOS, OTRO_CHIP });
    private final JButton analizar = new JButton("Leer y analizar");
    private final JButton guardar = new JButton("Guardar análisis…");
    private final JButton abrir = new JButton("Abrir análisis…");
    private final PanelChip panel = new PanelChip();
    private final JTextArea texto = new JTextArea();
    private final JLabel estado = new JLabel(" ");

    private String rutaOtroChip;
    private Analisis ultimo;

    /**
     * Abre una ventana nueva. La crea en el hilo de la interfaz gráfica de Swing, como exige
     * esta biblioteca.
     */
    static void abrir() {
        SwingUtilities.invokeLater(() -> new VentanaAnalisis().ventana.setVisible(true));
    }

    /**
     * Crea la ventana, sin mostrarla.
     */
    private VentanaAnalisis() {
        texto.setEditable(false);
        texto.setLineWrap(true);
        texto.setWrapStyleWord(true);
        texto.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        formatear(erroresMaximos, "0.0");
        formatear(calidadMinima, "0");
        formatear(fiabilidadMinima, "0.00");
        texto.setMargin(new Insets(8, 8, 8, 8));
        guardar.setEnabled(false);

        JPanel muestra = fila("Muestra:", fuente, ubicacion, examinar, formato);
        JPanel calidad = fila("Calidad (FASTQ):", filtrar, erroresMaximos, enmascarar, calidadMinima, fiables,
                fiabilidadMinima);
        JPanel analisis = fila("Chip:", chip, analizar, guardar, abrir);
        JPanel controles = new JPanel(new GridLayout(3, 1));
        controles.add(muestra);
        controles.add(calidad);
        controles.add(analisis);

        JScrollPane izquierda = new JScrollPane(panel);
        izquierda.setPreferredSize(new Dimension(660, 500));
        JScrollPane derecha = new JScrollPane(texto);
        derecha.setPreferredSize(new Dimension(600, 500));
        JSplitPane division = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, izquierda, derecha);
        division.setResizeWeight(0.5);
        estado.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        ventana.setLayout(new BorderLayout());
        ventana.add(controles, BorderLayout.NORTH);
        ventana.add(division, BorderLayout.CENTER);
        ventana.add(estado, BorderLayout.SOUTH);
        ventana.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        ventana.setSize(1320, 720);
        ventana.setLocationRelativeTo(null);

        fuente.addActionListener(_ -> cambiarFuente());
        examinar.addActionListener(_ -> elegirFichero());
        chip.addActionListener(_ -> cambiarChip());
        analizar.addActionListener(_ -> leerYAnalizar());
        guardar.addActionListener(_ -> guardarAnalisis());
        abrir.addActionListener(_ -> abrirAnalisis());
        cambiarChip();
    }

    private static void formatear(JSpinner selector, String formato) {
        selector.setEditor(new JSpinner.NumberEditor(selector, formato));
        ((JSpinner.DefaultEditor) selector.getEditor()).getTextField().setColumns(4);
    }

    private static JPanel fila(String titulo, JComponent... componentes) {
        JPanel fila = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        JLabel etiqueta = new JLabel(titulo);
        etiqueta.setPreferredSize(new Dimension(110, etiqueta.getPreferredSize().height));
        fila.add(etiqueta);
        for (JComponent componente : componentes) {
            fila.add(componente);
        }
        return fila;
    }

    // ---------------------------------------------------------------------------------------
    // Fuente, fichero y chip
    // ---------------------------------------------------------------------------------------

    private void cambiarFuente() {
        String elegida = (String) fuente.getSelectedItem();
        examinar.setEnabled(FICHERO.equals(elegida));
        ubicacion.setEnabled(!CONSOLA.equals(elegida));
        if (DIRECCION.equals(elegida) && !ubicacion.getText().contains("://")) {
            ubicacion.setText(DatosEjemplo.URL_EJEMPLO);
        } else if (FICHERO.equals(elegida) && ubicacion.getText().contains("://")) {
            ubicacion.setText(DatosEjemplo.M1);
        }
    }

    private void elegirFichero() {
        JFileChooser selector = new JFileChooser(new File(DatosEjemplo.CARPETA));
        if (selector.showOpenDialog(ventana) == JFileChooser.APPROVE_OPTION) {
            ubicacion.setText(rutaRelativa(selector.getSelectedFile()));
        }
    }

    /** Devuelve la ruta de un fichero relativa a la carpeta del proyecto, si está dentro de ella. */
    private static String rutaRelativa(File fichero) {
        Path actual = Path.of("").toAbsolutePath();
        Path ruta = fichero.toPath().toAbsolutePath();
        return ruta.startsWith(actual) ? actual.relativize(ruta).toString().replace('\\', '/') : ruta.toString();
    }

    private void cambiarChip() {
        if (OTRO_CHIP.equals(chip.getSelectedItem())) {
            JFileChooser selector = new JFileChooser(new File(DatosEjemplo.CARPETA));
            if (selector.showOpenDialog(ventana) != JFileChooser.APPROVE_OPTION) {
                chip.setSelectedItem(PATOGENOS);
                return;
            }
            rutaOtroChip = rutaRelativa(selector.getSelectedFile());
        }
        try {
            Chip elegido = cargarChip();
            List<String> nombres = new ArrayList<String>();
            List<String> patrones = new ArrayList<String>();
            if (elegido.sondas() != null) {
                for (Sonda sonda : elegido.sondas()) {
                    nombres.add(sonda.getNombre());
                    patrones.add(sonda.getPatron());
                }
            } else {
                for (Motivo motivo : elegido.motivos()) {
                    nombres.add(motivo.getNombre());
                    patrones.add(motivo.getPatron());
                }
            }
            panel.mostrar(nombres, patrones, null, DatosEjemplo.columnasPara(nombres.size()), 0);
            texto.setText("Chip: " + elegido.nombre() + ", con " + nombres.size() + " reconocedores.\n"
                    + elegido.avisos() + "\nElija la muestra y pulse «Leer y analizar».\n");
            estado.setText(" ");
        } catch (Throwable error) {
            mostrarError("No se puede leer el chip", error);
        }
    }

    /** Lee los reconocedores del chip elegido. */
    private Chip cargarChip() throws Exception {
        String elegido = (String) chip.getSelectedItem();
        String ruta;
        String nombre;
        if (PATOGENOS.equals(elegido)) {
            ruta = DatosEjemplo.SONDAS;
            nombre = "Panel de patógenos (sintético)";
        } else if (MOTIVOS.equals(elegido)) {
            ruta = DatosEjemplo.MOTIVOS;
            nombre = "Motivos de PROSITE";
        } else {
            ruta = rutaOtroChip;
            nombre = Path.of(ruta).getFileName().toString();
        }
        try (BufferedReader entrada = Files.newBufferedReader(Path.of(ruta))) {
            if (ruta.toLowerCase(Locale.ROOT).endsWith(".fna")) {
                LectorFasta lector = new LectorFasta();
                List<Sonda> sondas = lector.leerSondas(entrada);
                return new Chip(nombre, sondas, null, avisos(lector.getAvisos()));
            }
            LectorProsite lector = new LectorProsite();
            List<Motivo> motivos = lector.leer(entrada);
            if (motivos.isEmpty()) {
                throw new Exception("El fichero " + ruta + " no tiene sondas (.fna) ni motivos en formato PROSITE");
            }
            return new Chip(nombre, null, motivos, avisos(lector.getAvisos()));
        }
    }

    // ---------------------------------------------------------------------------------------
    // Lectura y análisis
    // ---------------------------------------------------------------------------------------

    private void leerYAnalizar() {
        String fuenteElegida = (String) fuente.getSelectedItem();
        String ubicacionElegida = ubicacion.getText().strip();
        String formatoElegido = (String) formato.getSelectedItem();
        analizar.setEnabled(false);
        if (CONSOLA.equals(fuenteElegida)) {
            texto.setText("Escriba o pegue los registros en la consola (por ejemplo, los de datos/consola.fastq)\n"
                    + "y termine con una línea vacía.\n");
            estado.setText("Leyendo de la consola…");
        } else {
            estado.setText("Leyendo " + ubicacionElegida + "…");
        }
        new SwingWorker<Resultado, Void>() {
            @Override
            protected Resultado doInBackground() throws Exception {
                return leerYAnalizar(fuenteElegida, ubicacionElegida, formatoElegido);
            }

            @Override
            protected void done() {
                analizar.setEnabled(true);
                try {
                    mostrar(get());
                } catch (ExecutionException e) {
                    mostrarError("No se ha podido analizar la muestra", e.getCause());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }.execute();
    }

    private Resultado leerYAnalizar(String fuenteElegida, String ubicacionElegida, String formatoElegido)
            throws Exception {
        Chip elegido = cargarChip();
        boolean consola = CONSOLA.equals(fuenteElegida);
        BufferedReader entrada;
        if (consola) {
            entrada = Fuentes.abrirConsola();
        } else if (FICHERO.equals(fuenteElegida)) {
            entrada = comprobar(Fuentes.abrirFichero(ubicacionElegida), "Fuentes.abrirFichero");
        } else {
            entrada = comprobar(Fuentes.abrirUrl(ubicacionElegida), "Fuentes.abrirUrl");
        }
        try {
            String tipo = decidirFormato(formatoElegido, consola ? null : ubicacionElegida, entrada);
            String id = consola ? "consola" : nombreSinExtension(ubicacionElegida);
            String origen = consola ? "consola" : ubicacionElegida;
            String informe = "Formato: " + tipo + "\n";
            if (FASTQ.equals(tipo)) {
                LectorFastq lector = new LectorFastq();
                Muestra<LecturaConCalidad> muestra = comprobar(lector.leer(id, origen, entrada), "LectorFastq.leer");
                informe += avisos(lector.getAvisos()) + "Muestra leída: " + muestra + "\n";
                if (filtrar.isSelected()) {
                    FiltroErroresEsperados filtro = new FiltroErroresEsperados((Double) erroresMaximos.getValue());
                    muestra = comprobar(muestra.filtrar(filtro), "Muestra.filtrar");
                    informe += "Tras el filtro (" + filtro + "): " + muestra.getNumeroSecuencias() + " lecturas\n";
                }
                if (enmascarar.isSelected()) {
                    muestra = DatosEjemplo.enmascarar(muestra, (Integer) calidadMinima.getValue());
                    informe += "Bases de calidad menor que " + calidadMinima.getValue() + " enmascaradas con N\n";
                }
                if (elegido.sondas() == null) {
                    return analizarTraduccion(CodigoGenetico.estandar().traducir(muestra), elegido, informe);
                }
                // Un chip analiza muestras de su mismo tipo: para lecturas con calidad, cada sonda se
                // envuelve en un ReconocedorFiable (con fiabilidad mínima 0, reconoce lo mismo que la sonda)
                String nombre = elegido.nombre();
                double minima = 0;
                if (fiables.isSelected()) {
                    minima = (Double) fiabilidadMinima.getValue();
                    nombre += " (fiabilidad ≥ " + minima + ")";
                    informe += "Solo se cuentan los encajes con fiabilidad de al menos " + minima + "\n";
                }
                Microarray<LecturaConCalidad> sondas = DatosEjemplo.chipParaFastq(nombre,
                        DatosEjemplo.columnasPara(elegido.sondas().size()), elegido.sondas(), minima);
                return resultado(sondas.analizar(muestra), elegido, informe);
            }
            if (FNA.equals(tipo)) {
                LectorFasta lector = new LectorFasta();
                Muestra<Lectura> muestra = lector.leerLecturas(id, origen, entrada);
                informe += avisos(lector.getAvisos()) + "Muestra leída: " + muestra + "\n"
                        + "(las opciones de calidad solo se aplican a las muestras FASTQ)\n";
                if (elegido.sondas() == null) {
                    return analizarTraduccion(CodigoGenetico.estandar().traducir(muestra), elegido, informe);
                }
                List<Reconocedor<Lectura>> reconocedores = new ArrayList<Reconocedor<Lectura>>(elegido.sondas());
                Microarray<Lectura> sondas = new Microarray<Lectura>(elegido.nombre(),
                        DatosEjemplo.columnasPara(reconocedores.size()), reconocedores);
                return resultado(sondas.analizar(muestra), elegido, informe);
            }
            LectorFasta lector = new LectorFasta();
            Muestra<Proteina> muestra = lector.leerProteinas(id, origen, entrada);
            informe += avisos(lector.getAvisos()) + "Muestra leída: " + muestra + "\n";
            if (elegido.sondas() != null) {
                throw new Exception("Un chip de sondas de ADN no puede analizar proteínas: elija un panel de motivos");
            }
            return resultado(chipDeMotivos(elegido).analizar(muestra), elegido, informe);
        } finally {
            if (!consola) {
                entrada.close();
            }
        }
    }

    /** Analiza con el panel de motivos una muestra de lecturas ya traducida en seis marcos. */
    private Resultado analizarTraduccion(Muestra<Proteina> traducida, Chip elegido, String informe)
            throws Exception {
        informe += "Traducida en seis marcos de lectura: " + traducida.getNumeroSecuencias() + " proteínas\n";
        return resultado(chipDeMotivos(elegido).analizar(traducida), elegido, informe);
    }

    private static Microarray<Proteina> chipDeMotivos(Chip elegido) throws Exception {
        List<Reconocedor<Proteina>> motivos = new ArrayList<Reconocedor<Proteina>>(elegido.motivos());
        return new Microarray<Proteina>(elegido.nombre(), DatosEjemplo.columnasPara(motivos.size()), motivos);
    }

    private static Resultado resultado(Analisis analisis, Chip elegido, String informe) {
        List<String> nombres = new ArrayList<String>();
        List<String> patrones = new ArrayList<String>();
        if (elegido.sondas() != null) {
            for (Sonda sonda : elegido.sondas()) {
                nombres.add(sonda.getNombre());
                patrones.add(sonda.getPatron());
            }
        } else {
            for (Motivo motivo : elegido.motivos()) {
                nombres.add(motivo.getNombre());
                patrones.add(motivo.getPatron());
            }
        }
        return new Resultado(analisis, nombres, patrones, DatosEjemplo.columnasPara(patrones.size()), informe);
    }

    /**
     * Decide el formato de la muestra: el elegido; si no, el que indica la extensión; si no, el
     * que indica su primer carácter, que se lee y se devuelve al lector (con mark y reset).
     */
    private static String decidirFormato(String elegido, String ubicacion, BufferedReader entrada)
            throws Exception {
        if (!AUTOMATICO.equals(elegido)) {
            return elegido;
        }
        if (ubicacion != null) {
            String extension = nombreDeFichero(ubicacion).toLowerCase(Locale.ROOT);
            if (extension.endsWith(".fastq") || extension.endsWith(".fq")) {
                return FASTQ;
            }
            if (extension.endsWith(".fna")) {
                return FNA;
            }
            if (extension.endsWith(".faa")) {
                return FAA;
            }
        }
        entrada.mark(1);
        int primero = entrada.read();
        entrada.reset();
        if (primero == '@') {
            return FASTQ;
        }
        if (primero == '>') {
            throw new Exception("La muestra tiene formato FASTA, pero no se sabe si es de nucleótidos o de proteínas:"
                    + " elija el formato");
        }
        throw new Exception("La muestra no empieza por @ (FASTQ) ni por > (FASTA): elija el formato");
    }

    private static String nombreDeFichero(String ubicacion) {
        String ruta = ubicacion;
        int consulta = ruta.indexOf('?');
        if (consulta >= 0) {
            ruta = ruta.substring(0, consulta);
        }
        return ruta.substring(Math.max(ruta.lastIndexOf('/'), ruta.lastIndexOf('\\')) + 1);
    }

    private static String nombreSinExtension(String ubicacion) {
        String nombre = nombreDeFichero(ubicacion);
        int punto = nombre.indexOf('.');
        String sinExtension = punto > 0 ? nombre.substring(0, punto) : nombre;
        return sinExtension.isBlank() ? "muestra" : sinExtension;
    }

    private static String avisos(List<String> avisos) {
        String texto = "";
        for (String aviso : avisos) {
            texto += "Aviso: " + aviso + "\n";
        }
        return texto;
    }

    /** Comprueba que un método del alumnado no ha devuelto null. */
    private static <T> T comprobar(T valor, String metodo) throws Exception {
        if (valor == null) {
            throw new Exception(metodo + " devuelve null: ¿lo ha desarrollado?");
        }
        return valor;
    }

    private void mostrar(Resultado resultado) {
        ultimo = resultado.analisis();
        guardar.setEnabled(true);
        mostrarAnalisis(resultado.analisis(), resultado.nombres(), resultado.patrones(), resultado.columnas(),
                resultado.informe());
        estado.setText("Analizada la muestra " + ultimo.getIdMuestra() + " con " + ultimo.getNombreMicroarray());
    }

    /**
     * Muestra un análisis. Los puntos del chip se colocan en el orden de los nombres; si no se
     * conocen (un análisis leído de un fichero, sin su chip), por orden alfabético.
     */
    private void mostrarAnalisis(Analisis analisis, List<String> nombres, List<String> patrones, int columnas,
            String informe) {
        Map<String, Integer> recuentos = analisis.getRecuentos();
        List<String> orden = nombres;
        if (orden == null) {
            orden = new ArrayList<String>(recuentos.keySet());
            Collections.sort(orden);
        }
        List<Integer> enOrden = new ArrayList<Integer>();
        for (String nombre : orden) {
            enOrden.add(recuentos.get(nombre));
        }
        panel.mostrar(orden, patrones, enOrden, columnas, analisis.getNumeroSecuencias());
        List<String> detectados = new ArrayList<String>(analisis.detectados(1));
        Collections.sort(detectados);
        texto.setText(informe + "\n" + analisis + "\nDetectados (al menos una secuencia): " + detectados + "\n");
        texto.setCaretPosition(0);
    }

    // ---------------------------------------------------------------------------------------
    // Guardar y abrir
    // ---------------------------------------------------------------------------------------

    private void guardarAnalisis() {
        JFileChooser selector = new JFileChooser(new File("."));
        selector.setSelectedFile(new File("analisis-" + ultimo.getIdMuestra() + ".xml"));
        if (selector.showSaveDialog(ventana) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        String ruta = selector.getSelectedFile().getPath();
        try {
            Files.deleteIfExists(Path.of(ruta));
            ultimo.guardar(ruta);
            if (!Files.exists(Path.of(ruta)) || Files.size(Path.of(ruta)) == 0) {
                throw new Exception("Analisis.guardar no ha escrito nada en " + ruta + ": ¿lo ha desarrollado, y cierra el XMLEncoder?");
            }
            estado.setText("Análisis guardado en " + ruta);
        } catch (Throwable error) {
            mostrarError("No se ha podido guardar el análisis", error);
        }
    }

    private void abrirAnalisis() {
        JFileChooser selector = new JFileChooser(new File("."));
        if (selector.showOpenDialog(ventana) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        String ruta = selector.getSelectedFile().getPath();
        try {
            Analisis analisis = Analisis.cargar(ruta);
            ultimo = analisis;
            guardar.setEnabled(true);
            mostrarAnalisis(analisis, null, null, DatosEjemplo.columnasPara(analisis.getRecuentos().size()),
                    "Análisis leído de " + ruta + "\n");
            estado.setText("Análisis leído de " + ruta);
        } catch (Throwable error) {
            mostrarError("No se ha podido leer el análisis", error);
        }
    }

    private void mostrarError(String titulo, Throwable error) {
        String mensaje = error.getMessage() == null ? error.toString() : error.getMessage();
        if (error instanceof Error && mensaje.contains("Unresolved compilation")) {
            mensaje = "Hay errores de compilación pendientes. " + mensaje;
        } else if (error instanceof NoSuchFileException e) {
            // Las excepciones de la biblioteca de ficheros solo tienen como mensaje la ruta
            mensaje = "No existe el fichero o la carpeta " + e.getFile();
        } else if (error instanceof AccessDeniedException e) {
            mensaje = "No tiene permiso para acceder a " + e.getFile();
        } else if (error instanceof IOException) {
            mensaje = error.toString();
        } else if (error instanceof RuntimeException) {
            mensaje = "Se ha producido una excepción inesperada: " + error;
        }
        texto.setText(titulo + ":\n" + mensaje + "\n");
        estado.setText(titulo);
    }
}

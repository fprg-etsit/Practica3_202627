<img  align="left" width="150" style="float: left;" src="https://www.upm.es/sfs/Rectorado/Gabinete%20del%20Rector/Logos/UPM/CEI/LOGOTIPO%20leyenda%20color%20JPG%20p.png">

<img  align="right" width="250" style="float: right;" src="logos/LogoMoodleOscuro.png">

<br/><br/>
<br/><br/>

# Práctica 3: Reconocedores, colecciones y ficheros de secuencias

## Contenido

- [Práctica 3: Reconocedores, colecciones y ficheros de secuencias](#práctica-3-reconocedores-colecciones-y-ficheros-de-secuencias)
  - [Contenido](#contenido)
  - [Introducción](#introducción)
    - [Contexto de la práctica](#contexto-de-la-práctica)
    - [Organización del proyecto](#organización-del-proyecto)
  - [Objetivos](#objetivos)
  - [Requisitos previos](#requisitos-previos)
  - [Temas relacionados con la práctica](#temas-relacionados-con-la-práctica)
  - [Actividades de la práctica](#actividades-de-la-práctica)
    - [Crear el proyecto en Eclipse](#crear-el-proyecto-en-eclipse)
    - [Explorar el proyecto](#explorar-el-proyecto)
    - [1. Una `Sonda` es un `Reconocedor`](#1-una-sonda-es-un-reconocedor)
    - [2. Calidades de las lecturas](#2-calidades-de-las-lecturas)
    - [3. Filtrar muestras](#3-filtrar-muestras)
    - [4. Contar mediante un mapa](#4-contar-mediante-un-mapa)
    - [5. Leer ficheros FASTQ](#5-leer-ficheros-fastq)
    - [6. Abrir ficheros, direcciones web y la consola](#6-abrir-ficheros-direcciones-web-y-la-consola)
    - [7. Guardar el informe del análisis](#7-guardar-el-informe-del-análisis)
    - [8. Probar el sistema completo](#8-probar-el-sistema-completo)
    - [Exportar el proyecto](#exportar-el-proyecto)
  - [Evaluación](#evaluación)


## Introducción

### Contexto de la práctica

En la práctica 2 construimos un microarray virtual: una cuadrícula de sondas que buscaban su patrón en las lecturas de una muestra. Pero aquel microarray solo sabía hacer una cosa: buscar patrones de ADN, con una única clase de sonda, en lecturas que escribíamos a mano en el programa.

En esta práctica lo convertiremos en un **laboratorio de análisis más general**:

- Analizará **distintos tipos de secuencias**:
  - lecturas de ADN;
  - lecturas enriquecidas con la **calidad** de cada base (como las lecturas que produce un secuenciador real);
  - cadenas de aminoácidos (**proteínas**).
- Usará **distintos tipos de reconocedores de patrones**:
  - las propias sondas de la práctica 2;
  - **motivos de proteínas**: patrones cortos y característicos de aminoácidos (que suelen asociarse a una función biológica concreta), escritos con la notación de la base de datos PROSITE;
  - reconocedores que solo dan por buenos los encajes **fiables**: los que tienen una fiabilidad (calidad) por encima de un mínimo dado.
- Guardará sus datos en **colecciones** (listas, conjuntos y mapas), que crecen a medida que se necesita, en lugar de en arrays de tamaño fijo.
- Leerá las muestras de **ficheros con los formatos habituales en bioinformática** (FASTQ, FASTA y PROSITE), tanto si están en el disco como en una **dirección web** o si se escriben en la **consola**.
- **Guardará el resultado** de cada análisis en un fichero XML, para poder consultarlo más adelante.

Si programásemos esto de la forma habitual, tendríamos que duplicar el microarray para cada combinación de secuencia y reconocedor. Para evitarlo, usaremos **interfaces**: contratos que especifican *qué* sabe hacer un objeto (por ejemplo, comportarse como una secuencia o buscar un patrón) sin importar *cómo* esté implementado por dentro. Combinadas con los **tipos genéricos** —que se escriben entre paréntesis angulares (`<` y `>`) y garantizan que cada microarray trabaje con tipos compatibles—, permitirán que un mismo código sirva para todos estos análisis. Irá conociendo unas y otros en los primeros apartados.

### Organización del proyecto

El código está en el paquete `es.upm.dit.fprg26.p3`.

| Elementos | Qué son | Qué debe hacer usted |
|---|---|---|
| `Secuencia` y `Reconocedor` (apartado 1), `Filtro` (apartado 3) | Las interfaces de la práctica | Estudiarlas: son las que implementan las demás clases |
| `Lectura` y `Proteina` (apartado 1), `FiltroLongitudMinima` (apartado 3), `LectorFasta` (apartado 5) | Clases ya programadas que implementan las interfaces o leen ficheros | Estudiarlas: son el modelo de las que completará usted |
| `Sonda` (apartado 1) | La sonda de la práctica 2 | Adaptarla para que implemente `Reconocedor<Lectura>` |
| `LecturaConCalidad` (apartado 2), `FiltroErroresEsperados` y `Muestra` (apartado 3), `Microarray` (apartado 4), `LectorFastq` (apartado 5), `Fuentes` (apartado 6), `Analisis` (apartado 7; en el 4 habrá estudiado `detectados`) | Las clases que completará usted | Completar los métodos que se indican en cada apartado |
| `PruebaSonda` (apartado 1), `PruebaLecturaConCalidad` (apartado 2), `PruebaFiltros` (apartado 3), `PruebaMicroarray` (apartado 4), `PruebaLectorFastq` (apartado 5), `PruebaFuentes` (apartado 6), `PruebaAnalisis` (apartado 7) | Pruebas de cada apartado, con una muestra de casos | Ejecutarlas y añadir sus propios casos de prueba |
| `PruebaConsola` (apartado 6) | Programa que lee una muestra FASTQ de la consola y la analiza | Ejecutarlo |
| `PruebaInteractiva` (apartado 8) | Programa que abre la ventana del laboratorio | Ejecutarlo |
| Carpeta `auxiliar` (en el mismo paquete; `Motivo`, en el apartado 4) | Motivos de PROSITE (`Motivo`, `LectorProsite`), traducción de ADN a proteínas (`CodigoGenetico`), `ReconocedorFiable`, chips y muestras de ejemplo (`DatosEjemplo`), comprobaciones de las pruebas (`Comprobador`) y ventana gráfica | Usarlo en todos los apartados (**no es necesario entender su código, ni mucho menos modificarlo**) |
| Carpeta `datos` (apartados 4 a 8) | Ficheros de ejemplo: chips (`sondas.fna`, `motivos.dat`), muestras (`m1.fastq`, `m2.fna`, `proteinas.faa`, `consola.fastq`, y dos ficheros con errores) y un análisis guardado (`ejemplo-analisis.xml`) | Abrirlos con Eclipse (con doble clic, o con el botón derecho ➤ _Open With ➤ Text Editor_) para ver su formato |
| Carpeta `doc` (todos los apartados) | Documentación de todo el proyecto, en HTML (generada con Javadoc) | Consultarla con el navegador |

> [!WARNING]
> No modifique las cabeceras de los métodos que se proporcionan, ni añada más atributos a las clases que completa: sus atributos ya están declarados.

Este diagrama resume las secuencias, los reconocedores y los filtros: arriba, las interfaces, y debajo, las clases que las implementan. Las flechas de línea discontinua con punta hueca indican que una clase implementa una interfaz; la de línea continua, que `LecturaConCalidad` es un tipo de `Lectura`:

````mermaid
classDiagram
direction TB

class Secuencia {
<<interface>>
getId() String
getSimbolos() String
getLongitud() int
getSimbolo(int) char
}
class Lectura
class LecturaConCalidad {
……………A completar……………()
getCalidad(int) int
getProbabilidadError(int) double
getErroresEsperados() double
……………Proporcionados……………()
getFiabilidad(int, int) double
enmascarar(int) LecturaConCalidad
toString() String
}
class Proteina

class Reconocedor~S~ {
<<interface>>
getNombre() String
getPatron() String
encontrarEn(S) int
encontrarTodasEn(S) List~Integer~
reconoce(S) boolean
}
class Sonda {
……………De la práctica 2……………()
getNombre() String
getPatron() String
encontrarEn(Lectura) int
hibridaCon(Lectura) boolean
……………A completar……………()
encontrarTodasEn(Lectura) List~Integer~
reconoce(Lectura) boolean
}
class Motivo
class ReconocedorFiable

class Filtro~S~ {
<<interface>>
acepta(S) boolean
}
class FiltroLongitudMinima~S~
class FiltroErroresEsperados {
……………A completar……………()
acepta(LecturaConCalidad) boolean
……………Proporcionados……………()
FiltroErroresEsperados(double)
}

Secuencia <|.. Lectura
Secuencia <|.. Proteina
Lectura <|-- LecturaConCalidad
Reconocedor <|.. Sonda : S = Lectura
Reconocedor <|.. Motivo : S = Proteina
Reconocedor <|.. ReconocedorFiable : S = LecturaConCalidad
ReconocedorFiable --> Sonda
Filtro <|.. FiltroLongitudMinima
Filtro <|.. FiltroErroresEsperados : S = LecturaConCalidad
````

Y este, las muestras, los chips y la lectura de ficheros:

````mermaid
classDiagram
direction LR

class Muestra~S~ {
-id: String
-origen: String
-secuencias: List~S~
getSecuencias() List~S~
getNumeroSecuencias() int
getSecuencia(int) S
……………A completar……………()
filtrar(Filtro~S~) Muestra~S~
}
class Microarray~S~ {
-nombre: String
-columnas: int
-reconocedores: List~Reconocedor~S~~
……………A completar……………()
contar(Muestra~S~) Map~String,Integer~
……………Proporcionados……………()
analizar(Muestra~S~) Analisis
}
class Analisis {
-recuentos: Map~String,Integer~
detectados(int) Set~String~
……………A completar……………()
guardar(String)
……………Proporcionados……………()
cargar(String) Analisis$
}
class LectorFasta {
leerLecturas(String, String, BufferedReader) Muestra~Lectura~
leerProteinas(String, String, BufferedReader) Muestra~Proteina~
leerSondas(BufferedReader) List~Sonda~
}
class LectorFastq {
……………A completar……………()
leer(String, String, BufferedReader) Muestra~LecturaConCalidad~
}
class Fuentes {
……………A completar……………()
abrirFichero(String) BufferedReader$
abrirUrl(String) BufferedReader$
……………Proporcionados……………()
abrirConsola() BufferedReader$
}

Muestra o-- Secuencia : secuencias
Microarray o-- Reconocedor : reconocedores
Microarray ..> Muestra : analiza
Microarray ..> Analisis : crea
LectorFasta ..> Muestra : crea
LectorFastq ..> Muestra : crea
Fuentes ..> LectorFastq : le da el BufferedReader
````

## Objetivos

- Implementar una interfaz en una clase, y comprender cómo permite el polimorfismo: un mismo código que trabaja con objetos de clases distintas.
- Usar en una subclase los métodos que hereda, y comprender cómo redefine uno de ellos (`toString`).
- Usar tipos genéricos (`List<Lectura>`, `Reconocedor<Proteina>`…) y comprender cómo ayudan al compilador a detectar errores.
- Usar colecciones (listas, conjuntos y mapas) y elegir la adecuada en cada caso.
- Leer texto línea a línea (con un `BufferedReader`) de un fichero, de una dirección web o de la consola, sin que el código que lo lee dependa de la fuente.
- Tratar los errores de un fichero: distinguir los que impiden seguir leyendo de los que solo invalidan un registro.
- Guardar objetos en un fichero XML y volver a leerlos.
- Desarrollar código a partir de su especificación en Javadoc, y probarlo con sus propios casos de prueba.

## Requisitos previos

- Disponer de un entorno de desarrollo que permita desarrollar programas en Java 25. Las indicaciones de este enunciado se refieren a **Eclipse 2025-12 (4.38) o posterior**, con un **JDK 25** instalado.
- Haber realizado la práctica 2: esta práctica amplía su microarray. No necesita su propio código de la práctica 2: el proyecto ya incluye las clases de la práctica 2 de las que parte (como `Sonda`), tomadas de su solución.

## Temas relacionados con la práctica

Los temas del curso dedicados a las interfaces, las colecciones y la entrada y salida. La práctica usa también los de las prácticas anteriores: clases y objetos, bucles, cadenas de caracteres y excepciones.

## Actividades de la práctica

### Crear el proyecto en Eclipse

En Eclipse debe seguir los siguientes pasos:

- Descargue el proyecto de la página de GitHub de la práctica (la de este enunciado): pulse el botón _Code ➤ Download ZIP_.
- Importe el proyecto con _File ➤ Import ➤ General ➤ Existing Projects into Workspace_ e indique la localización del fichero zip descargado usando la opción _Select archive file_.

> [!NOTE]
> El proyecto está configurado para Java 25 (_JavaSE-25_). Si Eclipse indica que no encuentra ese entorno, añada su JDK 25 en _Window ➤ Preferences ➤ Java ➤ Installed JREs_.

- Las clases de la práctica están en la carpeta _src_, en el paquete `es.upm.dit.fprg26.p3`. El código auxiliar está en la carpeta _auxiliar_, en el mismo paquete: no es necesario que entienda su código, ni mucho menos que lo modifique.

> [!IMPORTANT]
> Al importar el proyecto, Eclipse marcará **varios errores en `Sonda.java`**. Es intencionado: la clase dice que implementa la interfaz `Reconocedor`, pero la versión actual todavía es la de la práctica 2. Resolverá estos errores en el apartado 1, que tiene que hacer antes que los demás.

- Para ejecutar un programa, pulse con el botón derecho sobre el fichero (por ejemplo, `PruebaSonda.java`) y elija _Run As ➤ Java Application_.

### Explorar el proyecto

Irá estudiando las clases del proyecto a medida que las necesite, en cada apartado. Antes de empezar, abra su documentación en el navegador: pulse con el botón derecho sobre `doc/index.html` y elija _Open With ➤ Web Browser_. La consultará a lo largo de toda la práctica.

> [!IMPORTANT]
> **Sus propios casos de prueba.** Como en la práctica 2, cada clase de prueba comprueba una **muestra** de casos y escribe `✓` o `✗` en cada comprobación, con el resultado esperado y el obtenido. Aunque todas sus comprobaciones sean correctas, eso no garantiza que su código lo sea: añada sus propios casos en el método `pruebasPropias` de cada clase de prueba, con los métodos auxiliares de la propia clase (cada uno lleva un ejemplo). Si una prueba indica que su código lanza una «excepción inesperada» (por ejemplo, una `NullPointerException`), es la señal de un error: probablemente le falta alguna comprobación.

### 1. Una `Sonda` es un `Reconocedor`

Recuerde que una **interfaz** describe _qué sabe hacer_ un objeto, sin decir _cómo_: es una lista de cabeceras de métodos, y cada clase que la **implementa** (`implements`) programa esos métodos a su manera. En esta práctica, `Secuencia` y `Reconocedor` son interfaces, y la clase `Sonda` de la práctica 2 tiene que pasar a implementar `Reconocedor`.

**Pasos:**

1. Estudie la interfaz `Secuencia`: una secuencia de símbolos con un identificador. Estudie también las dos clases que la implementan: `Lectura` (una lectura de ADN, con las bases `A`, `C`, `G`, `T` y `N`) y `Proteina` (una secuencia de aminoácidos). Fíjese en la cabecera de cada clase y en cómo declara los métodos de la interfaz. Los demás métodos, como `getBase` en `Lectura`, no son de la interfaz: solo los tiene esa clase.
2. Estudie la interfaz `Reconocedor`: un objeto que busca un patrón en una secuencia. Un reconocedor no busca en cualquier secuencia: una sonda busca en lecturas de ADN, y un motivo de proteínas, en proteínas. Por eso la interfaz tiene un **tipo genérico**, como la interfaz `Comparable<T>`: se escribe `Reconocedor<S extends Secuencia>`. Igual que una `List<Integer>` es una lista de enteros, un `Reconocedor<S>` es «un reconocedor de algo», y `S` es ese algo: el tipo de las secuencias en las que busca, que tiene que ser una `Secuencia`. Cada clase que implementa la interfaz indica entre paréntesis angulares (`<` y `>`) su tipo de secuencia:
   ```java
   class Sonda implements Reconocedor<Lectura> { ... }      // un reconocedor de lecturas
   class Motivo implements Reconocedor<Proteina> { ... }    // un reconocedor de proteínas
   ```
   Y donde la interfaz dice `S`, cada clase escribe su tipo. Compare, por ejemplo, la cabecera de `encontrarEn` en la interfaz, `int encontrarEn(S secuencia)`, con la que tiene en `Sonda`, `int encontrarEn(Lectura lectura)`, y en `Motivo` (en la carpeta `auxiliar`), `int encontrarEn(Proteina proteina)`. La ventaja es que el compilador comprueba que no se mezclan los tipos: no deja, por ejemplo, buscar un motivo de proteínas en una lectura de ADN.

> [!NOTE]
> Es lo mismo que en el ejemplo de la interfaz `Comparable<T>` que se explicó en las transparencias. No necesita entenderlo en profundidad: le basta con saber leer las cabeceras de la interfaz, poniendo en lugar de `S` el tipo de secuencia de cada clase.

3. Abra `Sonda.java`. Su cabecera dice ahora que implementa la interfaz `Reconocedor<Lectura>`, pero la clase todavía es la de la práctica 2: no cumple todo lo que exige la interfaz, y por eso no compila. Deje el ratón sobre cada error que marca Eclipse y lea su mensaje.

   > ❓ **Pregunta**
   >
   > ¿Qué le indica cada uno?
4. **Añada los métodos que faltan con una corrección rápida de Eclipse.** Deje el ratón sobre el error de la cabecera de la clase y elija _Add unimplemented methods_. Puede llegar a la misma corrección rápida de otras formas: con un clic en el icono del error, en el margen izquierdo del editor; con el cursor en el error, pulsando _Ctrl+1_ (_Cmd+1_ en macOS), o con el botón derecho y _Quick Fix_. Los errores aparecen también en la vista _Problems_, en la parte inferior de la ventana: con el botón derecho sobre uno de ellos, _Quick Fix_ ofrece las mismas correcciones. Eclipse escribe en la clase los dos métodos de la interfaz que faltan, con su cabecera, en la que el tipo genérico `S` ya está sustituido por `Lectura`:
   ```java
   public List<Integer> encontrarTodasEn(Lectura secuencia) throws Exception
   public boolean reconoce(Lectura secuencia) throws Exception
   ```
   Eclipse pone delante de cada uno la anotación `@Override`, que indica que el método es de la interfaz (puede dejarla), y les da un cuerpo provisional, con un comentario `TODO` y un `return`, que tendrá que sustituir.
5. **Desarrolle `public boolean reconoce(Lectura secuencia) throws Exception`** (consulte su especificación en la documentación de la interfaz `Reconocedor`). Fíjese en que la clase `Sonda` ya sabe hacer esto, aunque con otro nombre: reutilice `hibridaCon`.
6. **Desarrolle `public List<Integer> encontrarTodasEn(Lectura secuencia) throws Exception`**: devuelve una lista (`List<Integer>`) con **todas** las posiciones de la lectura en las que encaja el patrón, de menor a mayor, o una lista vacía si no encaja en ninguna. Por ejemplo, el patrón `TRC` encaja en la lectura `GATACATGCA` en las posiciones 2 y 6 (en sentido directo) y 7 (en sentido inverso): el método devuelve `[2, 6, 7]`. Tome como modelo `encontrarEn`: es igual, pero no devuelve solo la primera posición en que encaja el patrón, sino que añade cada una a una lista (`new ArrayList<Integer>()`) y sigue buscando.

> [!NOTE]
> Tenga en cuenta que `encontrarEn` recibe la lectura en el parámetro `lectura`, y que en `encontrarTodasEn` este parámetro puede tener otro nombre (Eclipse le da el de la interfaz, `secuencia`).

7. **Corrija el resto de errores** que marca Eclipse en `Sonda.java`.
8. Ejecute `PruebaSonda`. Fíjese en su primera comprobación: guarda una sonda en una variable de tipo `Reconocedor<Lectura>`, y le pide su nombre, su patrón y dónde encaja. Esa línea solo compila si `Sonda` implementa la interfaz. Fíjese también en la última: busca con una sonda en una `LecturaConCalidad`, que verá en el apartado 2.

> [!NOTE]
> Una vez que `Sonda` compile, ya se pueden ejecutar todas las demás pruebas, aunque fallen la mayoría de sus comprobaciones hasta que complete el apartado correspondiente.

### 2. Calidades de las lecturas

Un secuenciador no está igual de seguro de todas las bases que lee. Para indicar esa confianza, asigna a cada base una **calidad Phred**, `q`: cuanto mayor es `q`, menor es la probabilidad `p` de que la base sea errónea, según la fórmula `p` = 10<sup>−`q`/10</sup>. En la práctica, cada 10 puntos de calidad la probabilidad de error se divide por 10, y cada 3 puntos se reduce aproximadamente a la mitad.

Las lecturas de un secuenciador se guardan en ficheros **FASTQ** (extensión `.fastq`), con un bloque de cuatro líneas por lectura:

1. La cabecera (`@` seguido del identificador).
2. La secuencia de bases.
3. Una línea separadora (`+`).
4. Las calidades (`q`), escritas con un carácter por cada base.

Por ejemplo:
```
@m1_01
GATTACAGCTTAGC
+
IIIIIII5IIII+I
```


Como la línea de calidades debe tener exactamente **un carácter por cada base**, no podemos escribir números de dos cifras como `40` o `20`. Para guardar cada calidad `q` en un solo carácter se usa la codificación **Phred+33**:

- En informática, cada carácter tiene asociado un número (su código ASCII). Los primeros 33 códigos (del 0 al 32) corresponden a caracteres invisibles o al espacio, así que los caracteres visibles empiezan en el 33 (`!`).
- Para **escribir** una calidad `q`, se le suma 33 y se pone el carácter con ese código: por ejemplo, `q` = 40 pasa a 40 + 33 = 73, que es la letra `I`.
- Para **leerla** desde el fichero, se hace la operación inversa: se toma el carácter y se le resta 33 (`q = carácter - 33`).

En el ejemplo anterior, casi todas las bases tienen una `I` (73 − 33 = 40, muy fiables), salvo la octava, con un `5` (53 − 33 = 20), y la penúltima, con un `+` (43 − 33 = 10). En la siguiente tabla puede encontrar algunos caracteres junto con su código ASCII y la calidad a la que corresponderían:

| Carácter | Código ASCII | Calidad `q` | Probabilidad de error `p` | Es decir |
|:-:|:-:|:-:|:-:|:-:|
| `!` | 33 | 0 | 1 | la base no es fiable en absoluto |
| `+` | 43 | 10 | 0,1 | un error de cada 10 bases |
| `.` | 46 | 13 | ≈ 0,05 | un error de cada 20, aproximadamente |
| `2` | 50 | 17 | ≈ 0,02 | un error de cada 50, aproximadamente |
| `5` | 53 | 20 | 0,01 | un error de cada 100 |
| `?` | 63 | 30 | 0,001 | un error de cada 1000 |
| `I` | 73 | 40 | 0,0001 | un error de cada 10 000 |

> [!NOTE]
> En Java, cada carácter (`char`) tiene un código numérico: su número en la tabla Unicode, que para estos caracteres es el mismo que en la tabla ASCII. Por eso un `char` se puede usar como un número entero: en una operación aritmética, Java usa su código. Por ejemplo, el código de `'I'` es 73, así que `'I' - 33` vale 40, la calidad que representa `'I'`. Por la misma razón, los caracteres se pueden comparar con `<` y `>`: así comprueba el constructor de `LecturaConCalidad` que cada carácter de calidad está entre `'!'` y `'~'`.

La clase `LecturaConCalidad` representa una lectura de un fichero FASTQ. Su cabecera (`extends Lectura`) indica que es una **subclase** de `Lectura`: una lectura con calidad **es** una lectura, y tiene todos sus métodos, además de los suyos. Por eso es también una `Secuencia`, y una sonda puede buscar su patrón en ella sin saber que tiene calidades. Además de las bases (que hereda de `Lectura`), guarda un `String` con el carácter de calidad de cada base.

A partir de las calidades se puede decidir qué hacer con las lecturas poco fiables. En esta práctica verá tres formas de hacerlo:

a) **Descartar** las lecturas con muchos **errores esperados** antes de analizarlas. Es lo que hará el filtro `FiltroErroresEsperados` (apartado 3). Los errores esperados de una lectura son la suma de las probabilidades de error de sus bases: el número de bases erróneas que cabe esperar en promedio. No son estrictamente una probabilidad.

> [!NOTE]
> Sumar las probabilidades de error de las bases da el número medio de errores de la lectura, pero no la probabilidad de que tenga algún error, que no se calcula simplemente sumando. Lo estudiará en la asignatura de Estadística.

b) **Enmascarar** las bases de poca calidad: sustituirlas por `N`, que no encaja con ninguna base de un patrón. Lo hace el método `enmascarar` de `LecturaConCalidad`.

c) Dar por bueno un encaje solo si es **fiable**: si la probabilidad de que todas las bases que encajan se hayan leído bien es suficiente. Lo hace `ReconocedorFiable`.

> [!WARNING]
> Recuerde que los resultados de tipo `double` tienen errores de redondeo: por ejemplo, `0.1 + 0.2` no da exactamente `0.3`. Por eso las pruebas comparan los números reales con una pequeña tolerancia (lo hace `Comprobador.comprobar`), y no con `==`. Téngalo en cuenta si en su código necesita comprobar si dos números reales son aproximadamente iguales.

**Pasos:**

1. Estudie la cabecera de `LecturaConCalidad` y su constructor, que crea primero la parte de `Lectura` con `super(id, bases)` y después comprueba las calidades.
2. **Desarrolle estos tres métodos**, según su documentación:
   ```java
   int getCalidad(int posicion) throws Exception
   double getProbabilidadError(int posicion) throws Exception
   double getErroresEsperados() throws Exception
   ```
3. Estudie los métodos `getFiabilidad` y `enmascarar`, que se proporcionan hechos y usan los que usted acaba de desarrollar.
4. Estudie el método `toString`, que también se proporciona hecho. `LecturaConCalidad` hereda el `toString` de `Lectura`, que devuelve la lectura como un registro FASTA (`>` y el identificador, y en otra línea, las bases), y lo **redefine** para que devuelva un registro FASTQ, como el del ejemplo. Fíjese en que, para obtener el identificador y las bases, usa los accesores que hereda (`getId` y `getSimbolos`), porque los atributos de `Lectura` son privados.
5. Ejecute `PruebaLecturaConCalidad`.

> [!NOTE]
> **Lo que puede usar una subclase.** En los métodos de `LecturaConCalidad` (los que desarrolla usted en el paso 2 y los que estudia en los pasos 3 y 4) puede usar sus propios atributos y métodos, y también los métodos de `Lectura`, porque una lectura con calidad es una lectura: por ejemplo, `getLongitud()`. Pero no puede usar los atributos de `Lectura`, porque son privados (`private`): para obtener sus valores, use sus accesores (`getId()`, `getSimbolos()`…).

### 3. Filtrar muestras

Recuerde que `S` es un tipo genérico: en cada muestra, `S` es un tipo de secuencia concreto (`LecturaConCalidad`, `Proteina`…). Una `Muestra<S>` guarda una lista (`List<S>`) de secuencias de ese tipo: una `Muestra<LecturaConCalidad>` es una muestra leída de un fichero FASTQ, y una `Muestra<Proteina>`, una de proteínas.

Para quedarse solo con algunas de sus secuencias se usa un **filtro**, un objeto que implementa la interfaz `Filtro<S>`, con un único método: `acepta`. Este método recibe una secuencia de tipo `S` y devuelve `true` si debe conservarse (por ejemplo, si supera una calidad mínima). Una muestra se filtra con un filtro de su mismo tipo de secuencia: una `Muestra<LecturaConCalidad>`, con un `Filtro<LecturaConCalidad>`.

**Pasos:**

1. Estudie la interfaz `Filtro` y la clase `FiltroLongitudMinima`, que acepta las secuencias cuya longitud es, al menos, la que se indica al crearlo. Sirve para cualquier tipo de secuencia, porque todas tienen longitud: por eso tiene también un tipo genérico, `S`, que es el de la muestra que se filtra y se indica al crearlo: `muestra.filtrar(new FiltroLongitudMinima<LecturaConCalidad>(30))`.
2. **Complete la clase `FiltroErroresEsperados`**, que acepta las lecturas cuyo número de errores esperados es, como mucho, el que se indica al crearlo. Es un `Filtro<LecturaConCalidad>`: solo sirve para lecturas con calidad. Su constructor se proporciona hecho. Desarrolle, según su documentación, el método:
   ```java
   public boolean acepta(LecturaConCalidad lectura) throws Exception
   ```
3. **Desarrolle `Muestra<S> filtrar(Filtro<S> filtro) throws Exception`** en `Muestra`: devuelve una muestra nueva, con el mismo identificador y el mismo origen, que solo contiene, en el mismo orden, las secuencias de la lista `secuencias` que acepta `filtro` (aquellas para las que su método `acepta()` devuelve `true`). Se dan hechas la primera línea, que crea la lista vacía `aceptadas`, y la última, que crea con ella la muestra nueva. Usted solo tiene que añadir a `aceptadas` esas secuencias: recorra con un índice la lista `secuencias` (con `secuencias.size()` y `secuencias.get(i)`), sin modificarla.
4. Ejecute `PruebaFiltros`.
5. Copie estas líneas al final del método `pruebasPropias` de `PruebaFiltros`. Intentan filtrar por calidad una muestra de lecturas sin calidades (como las de un fichero FASTA). Van dentro de un `try` porque `muestraDePrueba`, el constructor del filtro y `filtrar` pueden lanzar excepciones:
   ```java
   try {
       Muestra<Lectura> sinCalidades = DatosEjemplo.muestraDePrueba();
       sinCalidades.filtrar(new FiltroErroresEsperados(1));
   } catch (Exception e) {
       Comprobador.fallo("No debería lanzar excepción: " + e);
   }
   ```
   **Compruebe lo que no compila**: Eclipse marcará un error en la línea de `filtrar`. Deje el ratón sobre él y lea su mensaje. No intente corregirlo: el error es justo lo que se quiere observar.

   > ❓ **Preguntas**
   >
   > ¿Qué indica el mensaje de error? ¿Por qué es mejor que el error aparezca al compilar que al ejecutar el programa?

   Después, borre todo el bloque `try` que ha copiado, para que el proyecto vuelva a compilar.

### 4. Contar mediante un mapa

Un `Microarray<S>` guarda una lista de reconocedores de secuencias de tipo `S` (`List<Reconocedor<S>>`), que se colocan en la cuadrícula del chip fila a fila. Al analizar una muestra, cuenta cuántas de sus secuencias reconoce cada uno: es como el `hibridar` de la práctica 2, pero el resultado no es una matriz de `boolean`, sino un **mapa** del nombre de cada reconocedor a su número de secuencias reconocidas.

Además de las listas, usará otras dos colecciones: los **conjuntos** (`Set`), que guardan elementos sin repetir, y los **mapas** (`Map`), que guardan pares clave → valor, sin claves repetidas. En esta práctica, los conjuntos se crean con `HashSet` y los mapas con `HashMap`. Ninguno de los dos guarda sus elementos en un orden concreto: al recorrerlos, aparecen en un orden cualquiera. Un mapa se recorre recorriendo sus claves: `for (String nombre : recuentos.keySet())`.

> [!NOTE]
> **Un chip es un contenedor genérico, como una lista.** Igual que una `List<Lectura>` es una lista de lecturas, un `Microarray<S>` (se lee «microarray de S») es un contenedor de reconocedores de secuencias de tipo `S`: un `Microarray<Lectura>` es un microarray de lecturas, y un `Microarray<Proteina>`, uno de proteínas. La diferencia es que una lista es un contenedor que ofrece Java, y el microarray, un contenedor creado en esta práctica. Lo mismo ocurre con `Muestra<S>`, la «muestra de S» del apartado 3.
>
> **Un chip analiza muestras de su mismo tipo.** Un `Microarray<Lectura>` analiza muestras `Muestra<Lectura>` (como las de un fichero FASTA), y un `Microarray<Proteina>`, muestras `Muestra<Proteina>`. Aunque `LecturaConCalidad` es una subclase de `Lectura`, esa relación **no** se traslada a los tipos genéricos: una `Muestra<LecturaConCalidad>` no es una subclase de `Muestra<Lectura>`, así que el compilador no permite analizarla con un `Microarray<Lectura>`. Entre `<` y `>`, los tipos tienen que coincidir exactamente.
>
> **Para analizar muestras FASTQ**, use la versión «para FASTQ» de cada chip en `DatosEjemplo`, que devuelve un `Microarray<LecturaConCalidad>`: `chipDePruebaParaFastq`, `panelDePatogenosParaFastq` o, para sus propias sondas, `chipParaFastq`. En estos chips cada sonda va envuelta en un `ReconocedorFiable` (con fiabilidad mínima 0, reconoce exactamente las mismas lecturas que la sonda original).

**Pasos:**

1. **Consulte la documentación de `Motivo`** (en la carpeta `auxiliar`, sin entrar en su código fuente):
   - Es un reconocedor de patrones en proteínas que usa la notación de la base de datos [PROSITE](https://prosite.expasy.org).
   - Fíjese en que implementa la misma interfaz que `Sonda`, pero para proteínas: `Reconocedor<Proteina>`. No hace falta que entienda cómo realiza la búsqueda por dentro.
   - En la notación PROSITE los elementos del patrón van separados por guiones. Por ejemplo, `N-{P}-[ST]-{P}` busca cuatro aminoácidos seguidos: una `N`, cualquiera salvo `P` (`{P}`), una `S` o una `T` (`[ST]`), y de nuevo cualquiera salvo `P` (`{P}`).


2. **Abra el panel de motivos `datos/motivos.dat` en Eclipse** (con doble clic, o con botón derecho ➤ _Open With ➤ Text Editor_). Verá que cada motivo ocupa varias líneas y termina con `//`. Las líneas empiezan por un código de dos letras:
   - `CC`: comentarios (como la cabecera del principio del fichero).
   - `ID`: nombre del motivo.
   - `AC`: código de acceso en PROSITE.
   - `DE`: descripción breve.
   - `PA`: el patrón que se busca (por ejemplo, `N-{P}-[ST]-{P}.`).
   
3. Estudie el constructor de `Microarray`. Fíjese en que, para comprobar que no hay dos reconocedores con el mismo nombre, guarda los nombres en un conjunto (`Set<String>`): su método `add` devuelve `false` si el nombre ya estaba.

4. **Desarrolle `Map<String, Integer> contar(Muestra<S> muestra)`**: devuelve un mapa (un `HashMap`) con una entrada por reconocedor, donde la clave es su nombre y el valor es el número de secuencias de la muestra que reconoce.

   Recorra con un índice los reconocedores del chip (`reconocedores.size()` y `reconocedores.get(i)`) y, para cada uno, las secuencias de la muestra (`muestra.getNumeroSecuencias()` y `muestra.getSecuencia(j)`). Fíjese en que así no necesita escribir el tipo `S` en ningún sitio. Pase `muestra.getSecuencia(j)` directamente a `reconoce`, sin guardarla antes en una variable: si la guardara en una variable de tipo `Secuencia`, el compilador no le dejaría pasarla a `reconoce`, que solo admite secuencias del tipo del chip.

   Como en la práctica 2, `reconoce` puede lanzar una excepción: si no se puede saber si un reconocedor reconoce una secuencia, no se cuenta. Pero no la oculte: escriba en la consola, con `IO.println`, un mensaje con el nombre del reconocedor y el motivo (el mensaje de la excepción), por ejemplo, `No se sabe si VirusA reconoce una secuencia: …`.

4. Estudie `analizar`, que se proporciona hecho y guarda el resultado de `contar` en un `Analisis`. De la clase `Analisis`, estudie por ahora solo el método `detectados`, que recorre el mapa para obtener el conjunto de los reconocedores que reconocen, al menos, un número de secuencias; el resto de la clase lo verá en el apartado 7.

5. Ejecute `PruebaMicroarray`. Fíjese en que el mismo método `contar`, que usted ha escrito una sola vez, cuenta con sondas en lecturas, con motivos en proteínas y con reconocedores fiables en lecturas con calidad. El microarray no sabe qué tipo de reconocedores tiene: solo sabe que son reconocedores, y les pide que reconozcan secuencias con `reconoce`; cada clase lo hace a su manera. Esto es el **polimorfismo**: el mismo código funciona con objetos de clases distintas.

### 5. Leer ficheros FASTQ

Las muestras FASTQ tienen el formato que vio en el apartado 2: un registro de cuatro líneas por lectura. Las sondas del panel de patógenos (`datos/sondas.fna`) y la muestra `datos/m2.fna` están en otro formato, **FASTA**: cada secuencia tiene una cabecera (`>` y el identificador, seguido opcionalmente de un espacio y una descripción) y una o varias líneas con sus símbolos. En un chip de sondas, el identificador es el nombre de la sonda, y la secuencia, su patrón. Estas son las primeras líneas de `datos/sondas.fna`:

```
>VirusA Virus A (sintetico)
ACCGTTAGCTGA
>VirusB Virus B, variantes 1 y 2 (sintetico)
TTGRCATCCAGT
```

El lector de ficheros FASTQ de este apartado recibe un `BufferedReader`, que le da el texto línea a línea venga de donde venga: de un fichero, de una dirección web o de la consola. Así, el mismo lector sirve para las tres fuentes; en el apartado 6 obtendrá el `BufferedReader` de cada una.

> [!NOTE]
> Para leer un texto línea a línea, Java ofrece la clase `BufferedReader`: su método `readLine()` devuelve la siguiente línea, o `null` cuando el texto se termina.

Un fichero puede tener errores, de dos tipos:

- Si falla la **estructura** de un registro (la cabecera no empieza por `@`, el separador no empieza por `+`, o el texto termina antes de la línea de calidades), no se puede seguir leyendo, porque ya no se sabe dónde empieza el siguiente registro: se lanza una **excepción**.
- Si falla su **contenido** (una base o un carácter de calidad no válidos, distinto número de bases que de calidades, o un identificador repetido), se descarta ese registro, se anota un **aviso** y se sigue leyendo.

Para que quien escribió el fichero pueda encontrar el error, cada aviso indica el identificador del registro descartado, y cada excepción, la cabecera del registro mal formado.

**Pasos:**

1. Abra con Eclipse (con doble clic, o con el botón derecho ➤ _Open With ➤ Text Editor_) los ficheros `m1.fastq`, `sondas.fna` y `m2.fna` de la carpeta `datos`, y compruebe que reconoce su formato.
2. Estudie estos métodos de `LectorFasta`, que lee un fichero FASTA y es el modelo de su lector:
   - `leerRegistros`: cómo lee las líneas con `readLine()`, en la propia condición del `while`, hasta que se termina el texto, y cómo lanza una excepción si falla la estructura;
   - `guardarRegistro`: cómo añade cada registro a dos listas, una con los identificadores y otra con las secuencias (la secuencia de la posición `i` es la del identificador de la posición `i`), y cómo descarta con un aviso los que tienen el identificador repetido;
   - `leerLecturas`: cómo recorre esas listas con un índice, crea una lectura con cada registro y la guarda en una lista y, si no es válida, la descarta con un aviso.
3. En `LectorFastq`, **desarrolle `Muestra<LecturaConCalidad> leer(String id, String origen, BufferedReader entrada) throws Exception`**, según su documentación y la de la clase. Se proporcionan hechos los métodos `validarEstructura` e `identificador`. Es el método más largo de la práctica: siga estos pasos.
   1. Borre los avisos de la lectura anterior: use el método `clear` de la interfaz `List`.
   2. Cree una lista vacía para las lecturas válidas (`List<LecturaConCalidad>`) y un conjunto vacío para sus identificadores (`Set<String>`).
   3. Lea los registros, de cuatro en cuatro líneas, con un bucle como el de `leerRegistros` en `LectorFasta`. La primera línea de cada registro es su cabecera, y la lectura termina cuando no hay más líneas (`readLine()` devuelve `null`) o cuando la cabecera es una línea vacía. Como en `leerRegistros`, la línea se lee en la propia condición del `while`: primero se guarda en `cabecera`, y después se comprueba:
      ```java
      String cabecera;
      while ((cabecera = entrada.readLine()) != null && !cabecera.isEmpty()) {
          // leer las siguientes líneas y tratar el resto del registro
      }
      ```
      Con cada registro:
      1. Lea sus otras tres líneas: las bases, el separador y las calidades.
      2. Compruebe su estructura con `validarEstructura(cabecera, separador, calidades)`. Si falla, el método lanza una excepción: no la capture, porque ya no se puede seguir leyendo.
      3. Obtenga el identificador de la lectura, `idLectura`, con `identificador(cabecera)`.
      4. Dentro de un `try`, cree la `LecturaConCalidad` y, en el mismo `try`, añada su identificador al conjunto. Si `add` devuelve `false`, el identificador está repetido: anote el aviso `"Se descarta el registro " + idLectura + ": identificador repetido"`; si no, añada la lectura a la lista. Fíjese en que así un registro no válido no «ocupa» su identificador.
      5. Si el constructor de `LecturaConCalidad` lanza una excepción (porque el contenido del registro no es válido), captúrela y anote en `avisos` el aviso `"Se descarta el registro " + idLectura + ": " + e.getMessage()`.
   4. Devuelva una muestra nueva con el identificador, el origen y la lista de lecturas.
4. Ejecute `PruebaLectorFastq`. Sus primeras pruebas leen textos escritos en el propio programa, con un `BufferedReader` sobre un `StringReader` (un lector que lee de un `String` en memoria, en lugar de un fichero); las últimas leen los ficheros de la carpeta `datos`. Abra `con-errores.fastq` y `mal-formado.fastq`, y compruebe que entiende cada aviso y cada excepción.

### 6. Abrir ficheros, direcciones web y la consola

La clase `Fuentes` obtiene un `BufferedReader` de cada fuente de datos. Una vez obtenido, el resto del programa lo lee igual, venga de donde venga. El de la consola (`abrirConsola`) se proporciona hecho; usted desarrollará los otros dos.

Por debajo, una fuente da sus datos como una sucesión de bytes, un **flujo de entrada** (`InputStream`): es lo que se obtiene de una conexión con una dirección web, y lo que es la consola (`System.in`). Para leer esos bytes como texto, hay que convertirlos en caracteres con una codificación (en esta práctica, UTF-8), y para leer el texto línea a línea, envolverlo en un `BufferedReader`. La documentación de `Fuentes` explica cómo hacerlo; con un fichero, la clase `Files` lo hace por usted. Lo tiene explicado también en las transparencias del tema 7.

**Pasos:**

1. **Desarrolle `static BufferedReader abrirFichero(String ruta) throws Exception`**, según su documentación. No hace falta que compruebe nada antes de abrir el fichero: si no existe o no se puede leer, el método de la biblioteca que lo abre lanza una excepción.
2. **Complete `static BufferedReader abrirUrl(String direccion) throws Exception`**, siguiendo su documentación. Se dan hechas sus tres primeras líneas, que obtienen la conexión (un `URLConnection`) y fijan los tiempos máximos de espera, para que el programa no espere indefinidamente a un servidor que no responde. Usted tiene que obtener el flujo de entrada de la conexión y devolverlo envuelto en un `BufferedReader`, y, si el servidor no tiene esa dirección, transformar la excepción de la biblioteca, con un mensaje poco claro, en otra con un mensaje que entienda el usuario.
3. Ejecute `PruebaFuentes`. Las pruebas de `abrirUrl` leen la copia de `m1.fastq` que publica en la web el repositorio de la práctica (la dirección es `DatosEjemplo.URL_EJEMPLO`): necesitan conexión a Internet.
4. Ejecute `PruebaConsola`, que lee una muestra de la consola con su `LectorFastq`. Abra `datos/consola.fastq`, copie su contenido, péguelo en la consola de Eclipse y pulse _Intro_ en una línea vacía para terminar. El programa muestra las lecturas (con su `toString`) y el resultado de analizarlas con el panel de patógenos, antes y después de enmascarar las bases de calidad menor que 20.

   > ❓ **Pregunta**
   >
   > ¿Qué patógeno deja de detectarse al enmascarar? Mire las calidades de su lectura para averiguar por qué.

### 7. Guardar el informe del análisis

El resultado de analizar una muestra con un chip es un objeto `Analisis`: el informe del análisis, con la muestra, el chip, la fecha y los recuentos. Para guardar un objeto en un fichero y volver a leerlo más adelante, Java ofrece `XMLEncoder` y `XMLDecoder`, que lo escriben y lo leen en formato XML, un formato de texto que puede abrir con cualquier editor.

> [!NOTE]
> **Particularidades de `Analisis`.** Para que `XMLEncoder` y `XMLDecoder` puedan guardar y leer sus objetos, la clase `Analisis` cumple unos requisitos que no necesita entender en detalle:
>
> - Es **pública** (`public`), y también lo son su constructor y sus accesores (`get…`), porque `XMLEncoder` y `XMLDecoder` no están en el paquete de la práctica. Es la única clase pública del proyecto.
> - Guarda la fecha como un texto (año-mes-día, por ejemplo, `2026-12-04`), y no como un `LocalDate`, porque `XMLEncoder` no sabe guardar un `LocalDate`.
> - Su constructor lleva la anotación `@ConstructorProperties`. Hace falta para `XMLEncoder`, pero no necesita saber cómo funciona.

`XMLEncoder` guarda los valores que hay que pasar al constructor para volver a crear el objeto, en el orden de sus parámetros. Puede ver un ejemplo en `datos/ejemplo-analisis.xml`: es el fichero que guardará usted en el paso 4.

> [!TIP]
> Consulte la documentación de [`XMLEncoder`](https://docs.oracle.com/en/java/javase/25/docs/api/java.desktop/java/beans/XMLEncoder.html): incluye un ejemplo de uso. Su constructor recibe un flujo de salida (`OutputStream`), y su método `writeObject` escribe un objeto en XML. También tiene explicados `XMLEncoder` y `XMLDecoder` en las transparencias del tema 7.

**Pasos:**

1. Estudie la clase `Analisis`, y en especial el método `cargar`, que se proporciona hecho: crea un `XMLDecoder` en un `try` con recursos y lee con él el análisis.
2. **Desarrolle `void guardar(String ruta) throws Exception`**, según su documentación:
   - cree un `XMLEncoder` sobre el flujo de salida del fichero, que obtiene con `Files.newOutputStream(Path.of(ruta))`;
   - escriba el análisis con el método `writeObject(this)` del `XMLEncoder`;
   - créelo en un `try` con recursos, como hace `cargar` con el `XMLDecoder`, para que se cierre al terminar: el `XMLEncoder` no escribe el documento en el fichero hasta que se cierra, y si no se cierra, el fichero queda vacío.
3. Ejecute `PruebaAnalisis`. Las primeras comprobaciones guardan un análisis y lo vuelven a cargar; las siguientes hacen un análisis completo de los ficheros de la carpeta `datos`, que solo serán correctas si lo son todos sus apartados anteriores.
4. Guarde un análisis en un fichero de la carpeta del proyecto, por ejemplo, con esta línea en `pruebasPropias` de `PruebaAnalisis` (dentro de un `try`, porque puede lanzar excepciones):
   ```java
   DatosEjemplo.chipDePrueba().analizar(DatosEjemplo.muestraDePrueba()).guardar("analisis.xml");
   ```
   Pulse _F5_ sobre el proyecto para que Eclipse vea el fichero, y ábralo. Compárelo con `datos/ejemplo-analisis.xml`: solo deberían cambiar la fecha y, quizá, la versión de Java de la segunda línea.

   > ❓ **Preguntas**
   >
   > ¿Reconoce los atributos del análisis? ¿En qué orden aparecen? ¿Por qué los recuentos no siguen (siempre) el orden del chip?

> [!TIP]
> Si falla alguna de las comprobaciones del análisis completo, localice el error siguiendo las dependencias: primero, las pruebas de cada clase (`PruebaLectorFastq`, `PruebaFiltros`, `PruebaMicroarray`…); después, el sistema completo.

### 8. Probar el sistema completo

Ejecute `PruebaInteractiva`. Se abrirá la ventana del laboratorio, en la que puede elegir:

- la **muestra**: un fichero, una dirección web o la consola, y su formato. Si elige el formato automático, la ventana lo deduce de la extensión (`.fastq`, `.fq`, `.fna` o `.faa`) o del primer carácter (`@`, en FASTQ); si no puede deducirlo (con `>` no sabe si son nucleótidos o proteínas), le pedirá que lo elija;
- las **opciones de calidad**, para las muestras FASTQ: descartar las lecturas con demasiados errores esperados, enmascarar las bases de poca calidad o dar por buenos solo los encajes fiables;
- el **chip**: el panel de patógenos (las sondas de `datos/sondas.fna`), el de motivos de proteínas (`datos/motivos.dat`), u otro fichero de sondas o de motivos.

![Ventana del laboratorio tras analizar la muestra m1.fastq con el panel de patógenos](img/ventana-m1.png)

**Pasos:**

1. Analice `datos/m1.fastq` con el panel de patógenos cuatro veces: sin ninguna opción de calidad; descartando solo las lecturas con más de un error esperado; descartándolas y enmascarando las bases de calidad menor que 20; y descartándolas y exigiendo encajes con una fiabilidad de 0,99. Anote los recuentos de cada sonda en cada caso, y explique las diferencias. Pase el ratón sobre un punto del chip para ver su patrón y su porcentaje de lecturas.

   > ❓ **Preguntas**
   >
   > ¿En qué sondas baja el recuento al descartar las lecturas de muchos errores esperados? ¿Y al enmascarar? ¿Y al exigir encajes fiables?
2. Analice `datos/m2.fna`, una muestra en formato FASTA, con el panel de patógenos. La ventana le indicará que no aplica las opciones de calidad.

   > ❓ **Pregunta**
   >
   > ¿Por qué no aplica las opciones de calidad?
3. Analice `datos/m2.fna` con el **panel de motivos**. Los motivos buscan en proteínas, y la muestra es de ADN: la ventana **traduce** primero cada lectura a proteínas, con el código genético, en sus seis marcos de lectura (tres en cada hebra), y analiza las proteínas resultantes.

   > ❓ **Pregunta**
   >
   > ¿Cuántas proteínas se analizan, y por qué?

   ![Ventana del laboratorio tras analizar la muestra m2.fna con el panel de motivos](img/ventana-motivos.png)
4. Analice `datos/proteinas.faa` con el panel de motivos. Después, inténtelo con el panel de patógenos.

   > ❓ **Pregunta**
   >
   > ¿Qué ocurre? ¿Por qué?
5. Elija como fuente la **consola**, pulse _Leer y analizar_, y pegue en la consola de Eclipse el contenido de `datos/consola.fastq` (termine con una línea vacía).
6. Elija como fuente la **dirección web**: la ventana le propone la de una copia de `m1.fastq` publicada en la web del repositorio de la práctica (necesita conexión a Internet). Analícela con el panel de patógenos y compruebe que obtiene los mismos recuentos que con el fichero.
7. **Guarde** uno de los análisis con _Guardar análisis…_ y vuelva a abrirlo con _Abrir análisis…_.
8. Escriba su propio chip: un fichero `.fna` con algunas sondas (por ejemplo, las dianas de tres patógenos que se inventa usted) y un fichero FASTQ con algunas lecturas que contengan esas dianas, con distintas calidades. Analícelo con la opción _Otro chip_, y compruebe que el resultado es el que espera.

### Exportar el proyecto

Para guardar una copia de su proyecto, expórtelo a un fichero ZIP: elija _File ➤ Export ➤ General ➤ Archive File_, marque el proyecto, indique el fichero de destino, deje marcado el formato ZIP y pulse _Finish_.

## Evaluación

La evaluación se realizará mediante una prueba escrita individual centrada en la aplicación de los conceptos trabajados (interfaces, tipos genéricos, colecciones, lectura de ficheros y tratamiento de sus errores, y pruebas), con ejercicios similares a los desarrollados durante la práctica. Por ejemplo, se le podrá pedir que:
- implemente una interfaz en una clase nueva (por ejemplo, un nuevo filtro o un nuevo reconocedor);
- desarrolle un método que recorra o construya una lista, un conjunto o un mapa;
- lea un fichero con un formato sencillo, distinguiendo sus errores;
- prediga el resultado de una invocación, o localice y corrija un error en un método;
- escriba las pruebas de un método.

---

Los patrones de los motivos de `datos/motivos.dat` proceden de la base de datos [PROSITE](https://prosite.expasy.org) (© SIB Swiss Institute of Bioinformatics), que se distribuye con la licencia [CC BY-NC-ND 4.0](https://creativecommons.org/licenses/by-nc-nd/4.0/).

package es.uclm.esi.iso2.aparcamiento.interfaz;

import es.uclm.esi.iso2.aparcamiento.dominio.Tarifa;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("P1 · Pairwise de la interfaz")
class InterfazPairwiseTest {

    private static final String ENTRADA = "20/05/2026 10:00";
    private static final String SALIDA = "20/05/2026 11:00";
    private static final String SALIDA_ANTERIOR = "20/05/2026 09:00";

    /*
     * C1: estancia válida.
     * C2: salida anterior a la entrada.
     * C3: formato incorrecto seguido de datos correctos.
     * C4: EOF al pedir la entrada.
     * C5: EOF al pedir la salida.
     *
     * R1: s, seguida de otra estancia válida y n.
     * R2: n.
     * R3: x y después n.
     * R4: EOF al preguntar si se continúa.
     *
     * C1–C3 × R1–R4 = 12 casos.
     * C4 y C5 no llegan a leer la respuesta: dos casos adicionales.
     */
    static Stream<Arguments> casosEjecucion() {
        List<Arguments> casos = new ArrayList<>();

        for (int c = 1; c <= 3; c++) {
            for (int r = 1; r <= 4; r++) {
                casos.add(Arguments.of(
                        "C" + c + "-R" + r, c, r));
            }
        }

        casos.add(Arguments.of("C4-EOF-entrada", 4, 0));
        casos.add(Arguments.of("C5-EOF-salida", 5, 0));

        return casos.stream();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("casosEjecucion")
    @DisplayName("Ejecuta los 14 escenarios del diseño")
    void combinaEscenarioYContinuacion(
            String identificador,
            int escenario,
            int respuesta) {

        List<String> lineas = new ArrayList<>();

        switch (escenario) {
            case 1 -> {
                lineas.add(ENTRADA);
                lineas.add(SALIDA);
            }
            case 2 -> {
                lineas.add(ENTRADA);
                lineas.add(SALIDA_ANTERIOR);
            }
            case 3 -> {
                lineas.add("hola");
                lineas.add(ENTRADA);
                lineas.add(SALIDA);
            }
            case 4 -> {
                // Sin datos: EOF en la primera lectura.
            }
            case 5 -> lineas.add(ENTRADA);
            default -> throw new AssertionError(
                    "Escenario desconocido: " + escenario);
        }

        if (escenario <= 3) {
            switch (respuesta) {
                case 1 -> {
                    lineas.add("s");
                    lineas.add(ENTRADA);
                    lineas.add(SALIDA);
                    lineas.add("n");
                }
                case 2 -> lineas.add("n");
                case 3 -> {
                    lineas.add("x");
                    lineas.add("n");
                }
                case 4 -> {
                    // Sin respuesta: EOF al preguntar si se continúa.
                }
                default -> throw new AssertionError(
                        "Respuesta desconocida: " + respuesta);
            }
        }

        Resultado resultado = ejecutar(lineas);

        int costesEsperados = switch (escenario) {
            case 1, 3 -> respuesta == 1 ? 2 : 1;
            case 2 -> respuesta == 1 ? 1 : 0;
            case 4, 5 -> 0;
            default -> throw new AssertionError();
        };

        boolean finDeEntradaEsperado =
                escenario >= 4 || respuesta == 4;

        boolean errorFormatoEsperado = escenario == 3;
        boolean errorEstanciaEsperado = escenario == 2;
        boolean errorRespuestaEsperado =
                escenario <= 3 && respuesta == 3;

        assertAll(
                () -> assertEquals(
                        costesEsperados,
                        contarInicio(
                                resultado.mensajes(),
                                "Coste de la estancia:"),
                        identificador),
                () -> assertEquals(
                        costesEsperados,
                        contarExacto(
                                resultado.mensajes(),
                                "Coste de la estancia: 1,50 EUR")),
                () -> assertEquals(
                        finDeEntradaEsperado,
                        resultado.mensajes().contains(
                                "Fin de la entrada de datos.")),
                () -> assertEquals(
                        1,
                        contarExacto(
                                resultado.mensajes(),
                                "Hasta pronto.")),
                () -> assertEquals(
                        errorFormatoEsperado ? 1 : 0,
                        contarInicio(
                                resultado.errores(),
                                "Fecha y hora incorrectas")),
                () -> assertEquals(
                        errorEstanciaEsperado ? 1 : 0,
                        contarContiene(
                                resultado.errores(),
                                "es anterior a la entrada")),
                () -> assertEquals(
                        errorRespuestaEsperado ? 1 : 0,
                        contarExacto(
                                resultado.errores(),
                                "Responda s o n.")),
                () -> assertEquals(
                        (errorFormatoEsperado ? 1 : 0)
                                + (errorEstanciaEsperado ? 1 : 0)
                                + (errorRespuestaEsperado ? 1 : 0),
                        resultado.errores().size()),
                () -> assertEquals(
                        lineas.size(), resultado.lineasConsumidas())
        );

        if (escenario <= 3) {
            int preguntasEsperadas = switch (respuesta) {
                case 1, 3 -> 2;
                case 2, 4 -> 1;
                default -> throw new AssertionError();
            };

            assertEquals(
                    preguntasEsperadas,
                    contarExacto(
                            resultado.mensajes(),
                            "Calcular otra estancia? (s/n)"),
                    identificador);
        } else {
            assertEquals(
                    0,
                    contarExacto(
                            resultado.mensajes(),
                            "Calcular otra estancia? (s/n)"),
                    identificador);
        }
    }

    /*
     * X1–X11 del Word, combinados con Entrada y Salida.
     * Los tres primeros son válidos.
     */
    static Stream<Arguments> casosFechas() {
        String[] textos = {
                "20/05/2026 10:00",
                "29/02/2024 10:00",
                " 20/05/2026 10:00 ",
                "31/04/2026 10:00",
                "29/02/2025 10:00",
                "",
                "hola",
                "20/05/2026",
                "10:00",
                "20-05-2026 10:00",
                "20/05/2026 25:00"
        };

        List<Arguments> casos = new ArrayList<>();

        for (String etiqueta : List.of("Entrada", "Salida")) {
            for (int x = 0; x < textos.length; x++) {
                casos.add(Arguments.of(
                        etiqueta + "-X" + (x + 1),
                        etiqueta,
                        textos[x],
                        x < 3));
            }
        }

        return casos.stream();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("casosFechas")
    @DisplayName("Combina los 11 textos con Entrada y Salida")
    void combinaEtiquetaYTexto(
            String identificador,
            String etiqueta,
            String texto,
            boolean valido) {

        List<String> lineas = new ArrayList<>();

        /*
         * Para textos válidos se usa la misma fecha como entrada y salida.
         * Para los no válidos se introduce después una fecha correcta.
         * Así, el resultado final siempre debe ser una estancia de coste cero.
         */
        String fechaCorrecta = valido ? texto.strip() : ENTRADA;

        if ("Entrada".equals(etiqueta)) {
            lineas.add(texto);

            if (!valido) {
                lineas.add(fechaCorrecta);
            }

            lineas.add(fechaCorrecta);
        } else {
            lineas.add(fechaCorrecta);
            lineas.add(texto);

            if (!valido) {
                lineas.add(fechaCorrecta);
            }
        }

        lineas.add("n");

        Resultado resultado = ejecutar(lineas);

        String preguntaProbada =
                etiqueta + " (dd/MM/aaaa HH:mm):";

        String otraPregunta =
                ("Entrada".equals(etiqueta) ? "Salida" : "Entrada")
                        + " (dd/MM/aaaa HH:mm):";

        assertAll(
                () -> assertEquals(
                        valido ? 1 : 2,
                        contarExacto(
                                resultado.mensajes(), preguntaProbada),
                        identificador),
                () -> assertEquals(
                        1,
                        contarExacto(
                                resultado.mensajes(), otraPregunta)),
                () -> assertEquals(
                        valido ? 0 : 1,
                        resultado.errores().size()),
                () -> assertEquals(
                        valido ? 0 : 1,
                        contarInicio(
                                resultado.errores(),
                                "Fecha y hora incorrectas")),
                () -> assertEquals(
                        1,
                        contarExacto(
                                resultado.mensajes(),
                                "Coste de la estancia: 0,00 EUR")),
                () -> assertTrue(
                        resultado.mensajes().contains("Hasta pronto.")),
                () -> assertFalse(
                        resultado.mensajes().contains(
                                "Fin de la entrada de datos.")),
                () -> assertEquals(
                        lineas.size(), resultado.lineasConsumidas())
        );
    }

    private static Resultado ejecutar(List<String> lineas) {
        LectorSimulado lector = new LectorSimulado(lineas);
        EscritorSimulado escritor = new EscritorSimulado();

        AplicacionInterfaz aplicacion = new AplicacionInterfaz(
                lector,
                escritor,
                Tarifa.porDefecto());

        assertDoesNotThrow(aplicacion::ejecutar);

        return new Resultado(
                List.copyOf(escritor.mensajes),
                List.copyOf(escritor.errores),
                lector.posicion);
    }

    private static long contarExacto(
            List<String> mensajes, String esperado) {

        return mensajes.stream()
                .filter(esperado::equals)
                .count();
    }

    private static long contarInicio(
            List<String> mensajes, String inicio) {

        return mensajes.stream()
                .filter(mensaje -> mensaje.startsWith(inicio))
                .count();
    }

    private static long contarContiene(
            List<String> mensajes, String texto) {

        return mensajes.stream()
                .filter(mensaje -> mensaje.contains(texto))
                .count();
    }

    private record Resultado(
            List<String> mensajes,
            List<String> errores,
            int lineasConsumidas) {
    }

    private static final class LectorSimulado implements ILectorDatos {

        private final List<String> lineas;
        private int posicion;

        LectorSimulado(List<String> lineas) {
            this.lineas = List.copyOf(lineas);
        }

        @Override
        public String leerLinea() {
            if (posicion >= lineas.size()) {
                throw new FinDeEntradaException();
            }

            return lineas.get(posicion++);
        }
    }

    private static final class EscritorSimulado
            implements IEscritorPantalla {

        private final List<String> mensajes = new ArrayList<>();
        private final List<String> errores = new ArrayList<>();

        @Override
        public void mostrar(String texto) {
            mensajes.add(texto);
        }

        @Override
        public void mostrarError(String texto) {
            errores.add(texto);
        }
    }
}
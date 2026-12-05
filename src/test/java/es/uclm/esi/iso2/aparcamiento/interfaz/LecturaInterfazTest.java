package es.uclm.esi.iso2.aparcamiento.interfaz;

import es.uclm.esi.iso2.aparcamiento.dominio.Tarifa;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("P1 · Respuestas y lectura de líneas del Paso 2")
class LecturaInterfazTest {

    private static final String ENTRADA = "20/05/2026 10:00";
    private static final String SALIDA = "20/05/2026 11:00";

    static Stream<Arguments> respuestas() {
        return Stream.of(
                Arguments.of("Q1", "s",  true,  false),
                Arguments.of("Q2", "S",  true,  false),
                Arguments.of("Q3", "s ", true,  false),
                Arguments.of("Q4", "n",  false, false),
                Arguments.of("Q5", "N",  false, false),
                Arguments.of("Q6", "x",  false, true),
                Arguments.of("Q7", "",   false, true),
                Arguments.of("Q8", "si", false, true),
                Arguments.of("Q9", "no", false, true)
        );
    }

    @ParameterizedTest(name = "{0}: respuesta «{1}»")
    @MethodSource("respuestas")
    @DisplayName("Comprueba Q1–Q9 mediante el flujo público de la aplicación")
    void compruebaRespuesta(
            String caso,
            String respuesta,
            boolean continuar,
            boolean incorrecta) {

        List<String> lineas = new ArrayList<>();
        lineas.add(ENTRADA);
        lineas.add(SALIDA);
        lineas.add(respuesta);

        if (continuar) {
            lineas.add(ENTRADA);
            lineas.add(SALIDA);
            lineas.add("n");
        } else if (incorrecta) {
            lineas.add("n");
        }

        AtomicInteger posicion = new AtomicInteger();

        ILectorDatos lector = () -> {
            int indice = posicion.get();

            if (indice >= lineas.size()) {
                throw new FinDeEntradaException();
            }

            posicion.incrementAndGet();
            return lineas.get(indice);
        };

        SalidaPrueba escritor = new SalidaPrueba();

        AplicacionInterfaz aplicacion = new AplicacionInterfaz(
                lector,
                escritor,
                Tarifa.porDefecto());

        assertDoesNotThrow(aplicacion::ejecutar, caso);

        long calculos = escritor.mensajes.stream()
                .filter("Coste de la estancia: 1,50 EUR"::equals)
                .count();

        long preguntas = escritor.mensajes.stream()
                .filter("Calcular otra estancia? (s/n)"::equals)
                .count();

        assertAll(
                () -> assertEquals(
                        continuar ? 2L : 1L, calculos, caso),
                () -> assertEquals(
                        continuar || incorrecta ? 2L : 1L,
                        preguntas,
                        caso),
                () -> assertEquals(
                        incorrecta
                                ? List.of("Responda s o n.")
                                : List.of(),
                        escritor.errores,
                        caso),
                () -> assertTrue(
                        escritor.mensajes.contains("Hasta pronto.")),
                () -> assertFalse(
                        escritor.mensajes.contains(
                                "Fin de la entrada de datos.")),
                () -> assertEquals(
                        lineas.size(), posicion.get())
        );
    }

    static Stream<Arguments> lineas() {
        return Stream.of(
                Arguments.of(
                        "L1",
                        "20/05/2026 10:00\n",
                        "20/05/2026 10:00",
                        false),
                Arguments.of("L2", "\n", "", false),
                Arguments.of("L3", "", null, true),
                Arguments.of("L4", "a\n", "a", false),
                Arguments.of("L5", "s\r\n", "s", false)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("lineas")
    @DisplayName("Comprueba L1–L5 con una entrada de bytes")
    void compruebaLectura(
            String caso,
            String contenido,
            String esperado,
            boolean finInmediato) {

        ByteArrayInputStream entrada = new ByteArrayInputStream(
                contenido.getBytes(StandardCharsets.UTF_8));

        LectorInterfaz lector = new LectorInterfaz(entrada);

        if (finInmediato) {
            assertThrows(
                    FinDeEntradaException.class,
                    lector::leerLinea,
                    caso);
            return;
        }

        assertEquals(esperado, lector.leerLinea(), caso);

        assertThrows(
                FinDeEntradaException.class,
                lector::leerLinea,
                "Tras consumir la línea debe alcanzarse EOF.");
    }

    private static final class SalidaPrueba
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
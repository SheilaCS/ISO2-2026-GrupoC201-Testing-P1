package es.uclm.esi.iso2.aparcamiento.dominio;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("P1 · Pairwise del constructor de Estancia")
class EstanciaPairwiseTest {

    private static final LocalDateTime BASE =
            LocalDateTime.of(2026, 5, 20, 10, 0);

    /*
     * Entradas E1–E4 del diseño:
     * fecha habitual, cambio de año, año bisiesto y null.
     */
    private static final LocalDateTime[] ENTRADAS = {
            BASE,
            LocalDateTime.of(2026, 12, 31, 23, 59),
            LocalDateTime.of(2024, 2, 29, 12, 0),
            null
    };

    static Stream<Arguments> casosEstancia() {
        List<Arguments> casos = new ArrayList<>();

        for (int e = 0; e < ENTRADAS.length; e++) {
            LocalDateTime entrada = ENTRADAS[e];

            // El Word establece esta referencia para E4.
            LocalDateTime referencia =
                    entrada == null ? BASE : entrada;

            LocalDateTime[] salidas = {
                    null,                       // S1
                    referencia.minusDays(1),    // S2
                    referencia.minusMinutes(1), // S3
                    referencia.minusSeconds(1), // S4
                    referencia,                 // S5
                    referencia.plusSeconds(1),  // S6
                    referencia.plusMinutes(1),  // S7
                    referencia.plusDays(1),     // S8
                    referencia.plusYears(1)     // S9
            };

            for (int s = 0; s < salidas.length; s++) {
                String identificador =
                        "E" + (e + 1) + "-S" + (s + 1);

                casos.add(Arguments.of(
                        identificador,
                        entrada,
                        salidas[s],
                        s + 1));
            }
        }

        return casos.stream();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("casosEstancia")
    @DisplayName("Ejecuta las 36 combinaciones de entrada y salida")
    void compruebaCombinacion(
            String identificador,
            LocalDateTime entrada,
            LocalDateTime salida,
            int numeroSalida) {

        if (entrada == null || numeroSalida == 1) {
            assertThrows(
                    FechaNulaException.class,
                    () -> new Estancia(entrada, salida),
                    identificador);
            return;
        }

        if (numeroSalida >= 2 && numeroSalida <= 4) {
            assertThrows(
                    SalidaAnteriorAEntradaException.class,
                    () -> new Estancia(entrada, salida),
                    identificador);
            return;
        }

        long minutosEsperados = switch (numeroSalida) {
            case 5 -> 0;
            case 6, 7 -> 1;
            case 8 -> 1440;
            case 9 -> 525600;
            default -> throw new AssertionError(
                    "Caso de salida desconocido.");
        };

        Estancia estancia = assertDoesNotThrow(
                () -> new Estancia(entrada, salida),
                identificador);

        assertAll(
                () -> assertEquals(
                        entrada, estancia.getEntrada()),
                () -> assertEquals(
                        salida, estancia.getSalida()),
                () -> assertEquals(
                        minutosEsperados,
                        estancia.minutosEmpezados(),
                        identificador)
        );
    }
}
package es.uclm.esi.iso2.aparcamiento.dominio;

import java.time.LocalDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("P1 · Valores de minutos empezados del Paso 2")
class EstanciaMinutosTest {

    private static final LocalDateTime ENTRADA =
            LocalDateTime.of(2026, 5, 20, 10, 0);

    /*
     * M1–M10 del Word.
     * Se separan segundos y nanosegundos para representar M2.
     */
    @ParameterizedTest(name = "{0}: {1} segundos y {2} ns → {3} minutos")
    @CsvSource({
            "M1,     0, 0,  0",
            "M2,     0, 1,  1",
            "M3,     1, 0,  1",
            "M4,    59, 0,  1",
            "M5,    60, 0,  1",
            "M6,  1799, 0, 30",
            "M7,  1800, 0, 30",
            "M8,  1801, 0, 31",
            "M9,  3599, 0, 60",
            "M10, 3600, 0, 60"
    })
    @DisplayName("Comprueba los diez valores de duración seleccionados")
    void compruebaMinutosEmpezados(
            String caso,
            long segundos,
            long nanosegundos,
            long esperado) {

        LocalDateTime salida = ENTRADA
                .plusSeconds(segundos)
                .plusNanos(nanosegundos);

        Estancia estancia = new Estancia(ENTRADA, salida);

        assertEquals(esperado, estancia.minutosEmpezados(), caso);
    }
}
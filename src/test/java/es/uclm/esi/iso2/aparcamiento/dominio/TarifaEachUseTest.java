package es.uclm.esi.iso2.aparcamiento.dominio;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("P1 · Each use del constructor de Tarifa")
class TarifaEachUseTest {

    /*
     * Siete combinaciones exactas del apartado each use del Word.
     *
     * V: construcción válida.
     * M: rechazo por minutos negativos.
     * P: rechazo por precio no válido.
     */
    @ParameterizedTest(name = "{0} → {4}")
    @CsvSource({
            "G5-P6-T6, 30,             0.05,  20.00, V",
            "G3-P5-T4, 0,              0.01,  0.01,  V",
            "G4-P4-T7, 1,              0.005, 1E10,  V",
            "G6-P7-T5, Long.MAX_VALUE, 1E10,  0.03,  V",
            "G1-P1-T1, Long.MIN_VALUE, null,  null,  M",
            "G2-P2-T2, -1,             -0.01, -0.01, M",
            "G5-P3-T3, 30,             0.00,  0.00,  P"
    })
    @DisplayName("Ejecuta los siete casos each use del diseño")
    void constructorEachUse(
            String caso,
            String minutosTexto,
            String precioTexto,
            String topeTexto,
            String esperado) {

        long minutos = switch (minutosTexto) {
            case "Long.MIN_VALUE" -> Long.MIN_VALUE;
            case "Long.MAX_VALUE" -> Long.MAX_VALUE;
            default -> Long.parseLong(minutosTexto);
        };

        BigDecimal precio = importe(precioTexto);
        BigDecimal tope = importe(topeTexto);

        if ("V".equals(esperado)) {
            Tarifa tarifa = assertDoesNotThrow(
                    () -> new Tarifa(minutos, precio, tope),
                    caso);

            assertAll(
                    () -> assertEquals(
                            minutos, tarifa.getMinutosGratis()),
                    () -> assertEquals(
                            precio, tarifa.getPrecioPorMinuto()),
                    () -> assertEquals(
                            tope, tarifa.getTopeDiario())
            );

            return;
        }

        TarifaInvalidaException error = assertThrows(
                TarifaInvalidaException.class,
                () -> new Tarifa(minutos, precio, tope),
                caso);

        String mensaje = switch (esperado) {
            case "M" ->
                    "Los minutos gratuitos no pueden ser negativos.";
            case "P" ->
                    "El precio por minuto debe ser mayor que cero.";
            default -> throw new AssertionError(
                    "Resultado esperado desconocido: " + esperado);
        };

        assertEquals(mensaje, error.getMessage(), caso);
    }

    private static BigDecimal importe(String texto) {
        return "null".equals(texto)
                ? null
                : new BigDecimal(texto);
    }
}
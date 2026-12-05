package es.uclm.esi.iso2.aparcamiento.dominio;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("P1 · Pairwise del cálculo del coste")
class CalculoCostePairwiseTest {

    private static final LocalDateTime ENTRADA =
            LocalDateTime.of(2026, 5, 20, 10, 0);

    /*
     * N1–N16 del diseño.
     */
    private static final long[] DURACIONES = {
            0, 29, 30, 31,
            429, 430, 431,
            1439, 1440, 1441, 1470,
            1839, 1840,
            2879, 2880, 2881
    };

    /*
     * Resultados esperados fijados para:
     * TA: 30 minutos gratis.
     * TB: 0 minutos gratis.
     * TC: 1500 minutos gratis.
     *
     * Las tres tarifas usan precio 0.05 y tope 20.00.
     */
    private static final String[][] COSTES = {
            {"0.00",  "0.00",  "0.00"},
            {"0.00",  "1.45",  "0.00"},
            {"0.00",  "1.50",  "0.00"},
            {"0.05",  "1.55",  "0.00"},
            {"19.95", "20.00", "0.00"},
            {"20.00", "20.00", "0.00"},
            {"20.00", "20.00", "0.00"},
            {"20.00", "20.00", "0.00"},
            {"20.00", "20.00", "0.00"},
            {"20.05", "20.05", "0.00"},
            {"21.50", "21.50", "0.00"},
            {"39.95", "39.95", "16.95"},
            {"40.00", "40.00", "17.00"},
            {"40.00", "40.00", "20.00"},
            {"40.00", "40.00", "20.00"},
            {"40.05", "40.05", "20.05"}
    };

    static Stream<Arguments> casosCalculo() {
        List<Arguments> casos = new ArrayList<>();
        String[] tarifas = {"TA", "TB", "TC"};

        for (int n = 0; n < DURACIONES.length; n++) {
            for (int t = 0; t < tarifas.length; t++) {
                casos.add(Arguments.of(
                        "N" + (n + 1) + "-" + tarifas[t],
                        DURACIONES[n],
                        tarifas[t],
                        new BigDecimal(COSTES[n][t])));
            }
        }

        return casos.stream();
    }

    @ParameterizedTest(name = "{0}: {1} minutos → {3} EUR")
    @MethodSource("casosCalculo")
    @DisplayName("Combina las 16 duraciones con las tres tarifas")
    void calculaCoste(
            String identificador,
            long minutos,
            String tipoTarifa,
            BigDecimal esperado) {

        Tarifa tarifa = crearTarifa(tipoTarifa);
        LocalDateTime salida = ENTRADA.plusMinutes(minutos);
        Estancia estancia = new Estancia(ENTRADA, salida);

        BigDecimal resultado = tarifa.calcularCoste(estancia);

        assertAll(
                () -> assertEquals(
                        esperado, resultado, identificador),
                () -> assertEquals(2, resultado.scale()),
                () -> assertEquals(
                        esperado,
                        tarifa.calcularCoste(ENTRADA, salida),
                        "La sobrecarga con fechas debe dar el mismo coste")
        );
    }

    @Test
    @DisplayName("N0: rechaza una estancia nula")
    void rechazaEstanciaNula() {
        Tarifa tarifa = Tarifa.porDefecto();

        assertThrows(
                EstanciaInvalidaException.class,
                () -> tarifa.calcularCoste((Estancia) null));
    }

    private static Tarifa crearTarifa(String tipo) {
        long minutosGratis = switch (tipo) {
            case "TA" -> 30;
            case "TB" -> 0;
            case "TC" -> 1500;
            default -> throw new IllegalArgumentException(
                    "Tarifa desconocida: " + tipo);
        };

        return new Tarifa(
                minutosGratis,
                new BigDecimal("0.05"),
                new BigDecimal("20.00"));
    }
}
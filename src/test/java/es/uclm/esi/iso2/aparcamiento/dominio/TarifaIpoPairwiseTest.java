package es.uclm.esi.iso2.aparcamiento.dominio;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("P1 · Pairwise IPO del constructor de Tarifa")
class TarifaIpoPairwiseTest {

    /*
     * Valores y matriz del apartado «Conjunto pairwise»
     * del Paso 2 de Yasmine y Miriam.
     */
    private static final String[] PRECIOS = {
            null, "-0.01", "0.00", "0.005", "0.01", "0.05", "1E10"
    };

    private static final String[] TOPES = {
            null, "-0.01", "0.00", "0.01", "0.03", "20.00", "1E10"
    };

    private static final long[] MINUTOS = {
            Long.MIN_VALUE, -1, 0, 1, 30, Long.MAX_VALUE
    };

    /*
     * Cada fila corresponde a P1–P7.
     * Cada columna corresponde a T1–T7.
     * Los números identifican G1–G6 en el documento.
     */
    private static final int[][] MATRIZ_G = {
            {1, 2, 3, 4, 5, 6, 1},
            {2, 3, 4, 5, 6, 1, 2},
            {3, 4, 5, 6, 1, 2, 3},
            {4, 5, 6, 1, 2, 3, 4},
            {5, 6, 1, 2, 3, 4, 5},
            {6, 1, 2, 3, 4, 5, 6},
            {1, 2, 3, 4, 5, 6, 1}
    };

    /*
     * Resultados esperados fijados para cada celda:
     * M: excepción por minutos.
     * P: excepción por precio.
     * T: excepción por tope.
     * V: construcción válida.
     */
    private static final String[] RESULTADOS = {
            "MMPPPPM",
            "MPPPPMM",
            "PPPPMMP",
            "TTTMMVV",
            "TTMMVVV",
            "TMMVVVV",
            "MMTVVVM"
    };

    static Stream<Arguments> casosIpo() {
        List<Arguments> casos = new ArrayList<>();

        for (int p = 0; p < PRECIOS.length; p++) {
            for (int t = 0; t < TOPES.length; t++) {
                int g = MATRIZ_G[p][t];

                String identificador =
                        "G" + g + "-P" + (p + 1) + "-T" + (t + 1);

                casos.add(Arguments.of(
                        identificador,
                        MINUTOS[g - 1],
                        importe(PRECIOS[p]),
                        importe(TOPES[t]),
                        RESULTADOS[p].charAt(t)));
            }
        }

        return casos.stream();
    }

    @ParameterizedTest(name = "{0} → {4}")
    @MethodSource("casosIpo")
    @DisplayName("Ejecuta las 49 combinaciones IPO del diseño")
    void constructorConPairwiseIpo(
            String identificador,
            long minutos,
            BigDecimal precio,
            BigDecimal tope,
            char esperado) {

        if (esperado == 'V') {
            Tarifa tarifa = assertDoesNotThrow(
                    () -> new Tarifa(minutos, precio, tope),
                    identificador);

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
                identificador);

        String mensajeEsperado = switch (esperado) {
            case 'M' ->
                    "Los minutos gratuitos no pueden ser negativos.";
            case 'P' ->
                    "El precio por minuto debe ser mayor que cero.";
            case 'T' ->
                    "El tope diario debe ser mayor que cero.";
            default -> throw new AssertionError(
                    "Resultado esperado desconocido: " + esperado);
        };

        assertEquals(
                mensajeEsperado, error.getMessage(), identificador);
    }

    private static BigDecimal importe(String texto) {
        return texto == null ? null : new BigDecimal(texto);
    }
}
package es.uclm.esi.iso2.aparcamiento.dominio;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

// Pairwise del constructor de Tarifa (diseño de docs/tarifa_pairwise.txt)
class TarifaPairwiseTest {

    @ParameterizedTest(name = "{0}")
    @CsvFileSource(resources = "/tarifa_pairwise.csv", numLinesToSkip = 1)
    void constructor(String caso, String precio, String tope,
                     long minutosGratis, String esperado) {

        BigDecimal p = importe(precio);
        BigDecimal t = importe(tope);

        if (esperado.equals("EXCEPCION")) {
            assertThrows(TarifaInvalidaException.class,
                    () -> new Tarifa(minutosGratis, p, t));
        } else {
            Tarifa tarifa = new Tarifa(minutosGratis, p, t);
            assertEquals(minutosGratis, tarifa.getMinutosGratis());
            assertEquals(p, tarifa.getPrecioPorMinuto());
            assertEquals(t, tarifa.getTopeDiario());
        }
    }

    private static BigDecimal importe(String texto) {
        return "null".equals(texto) ? null : new BigDecimal(texto);
    }
}

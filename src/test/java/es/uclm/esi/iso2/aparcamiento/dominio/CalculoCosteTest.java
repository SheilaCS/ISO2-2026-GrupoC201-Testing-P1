package es.uclm.esi.iso2.aparcamiento.dominio;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

// PROVISIONAL: casos sacados del README, a contrastar con el diseño del Paso 2
class CalculoCosteTest {

    private static final LocalDateTime ENTRADA = LocalDateTime.of(2026, 12, 1, 10, 0);

    @ParameterizedTest(name = "{0} min = {1}")
    @CsvSource({
            "0, 0.00", "29, 0.00", "30, 0.00", "31, 0.05", "60, 1.50",
            "430, 20.00", "431, 20.00", "1440, 20.00", "1441, 20.05",
            "1470, 21.50", "2880, 40.00"
    })
    void costePorDefecto(long minutos, BigDecimal esperado) {
        assertEquals(esperado, Tarifa.porDefecto()
                .calcularCoste(ENTRADA, ENTRADA.plusMinutes(minutos)));
    }

    @Test
    void minutoEmpezadoCuentaEntero() {
        assertEquals(new BigDecimal("0.05"), Tarifa.porDefecto()
                .calcularCoste(ENTRADA, ENTRADA.plusMinutes(30).plusSeconds(1)));
    }

    // Un bloque incluido por completo en el periodo gratuito
    // permite comprobar la rama falsa de hasta > desde.
    @Test
    void bloqueCompletoGratuito() {
        Tarifa tarifa = new Tarifa(1440, new BigDecimal("0.05"), new BigDecimal("20.00"));
        assertEquals(new BigDecimal("0.05"),
                tarifa.calcularCoste(ENTRADA, ENTRADA.plusMinutes(1441)));
    }

    @Test
    void entradaNula() {
        assertThrows(FechaNulaException.class,
                () -> Tarifa.porDefecto().calcularCoste(null, ENTRADA));
    }

    @Test
    void salidaNula() {
        assertThrows(FechaNulaException.class,
                () -> Tarifa.porDefecto().calcularCoste(ENTRADA, null));
    }

    @Test
    void salidaAnterior() {
        assertThrows(SalidaAnteriorAEntradaException.class,
                () -> Tarifa.porDefecto().calcularCoste(ENTRADA, ENTRADA.minusSeconds(1)));
    }

    @Test
    void estanciaNula() {
        assertThrows(EstanciaInvalidaException.class,
                () -> Tarifa.porDefecto().calcularCoste((Estancia) null));
    }

    @Test
    void estanciaConservaLasFechas() {
        Estancia estancia = new Estancia(ENTRADA, ENTRADA.plusHours(1));
        assertEquals(ENTRADA, estancia.getEntrada());
        assertEquals(ENTRADA.plusHours(1), estancia.getSalida());
    }
}

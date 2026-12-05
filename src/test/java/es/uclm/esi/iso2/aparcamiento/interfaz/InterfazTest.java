package es.uclm.esi.iso2.aparcamiento.interfaz;

import es.uclm.esi.iso2.aparcamiento.dominio.Tarifa;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InterfazTest {

    private static InputStream teclado(String... lineas) {
        return new ByteArrayInputStream(
                String.join("\n", lineas).getBytes(StandardCharsets.UTF_8));
    }

    private static String ejecutar(String... lineas) {
        ByteArrayOutputStream pantalla = new ByteArrayOutputStream();
        new AplicacionInterfaz(
                new LectorInterfaz(teclado(lineas)),
                new EscritorInterfaz(new PrintStream(pantalla, true, StandardCharsets.UTF_8)),
                Tarifa.porDefecto()).ejecutar();
        return pantalla.toString(StandardCharsets.UTF_8);
    }

    @Test
    void calculaYTermina() {
        String salida = ejecutar("01/12/2026 10:00", "01/12/2026 11:00", "n");
        assertTrue(salida.contains("Coste de la estancia: 1,50 EUR"));
        assertTrue(salida.contains("Hasta pronto."));
    }

    @Test
    void repiteAnteErroresYCalculaOtra() {
        String salida = ejecutar(
                "hola", "31/04/2026 10:00",
                "01/12/2026 10:00", "01/12/2026 09:00",
                "quiza", "S",
                "01/12/2026 10:00", "01/12/2026 10:31", "N");
        assertTrue(salida.contains("Fecha y hora incorrectas"));
        assertTrue(salida.contains("es anterior a la entrada"));
        assertTrue(salida.contains("Responda s o n."));
        assertTrue(salida.contains("0,05 EUR"));
    }

    @Test
    void finDeEntrada() {
        assertTrue(ejecutar("01/12/2026 10:00").contains("Fin de la entrada de datos."));
    }

    @Test
    void dependenciasNulas() {
        ILectorDatos lector = new LectorInterfaz(teclado());
        IEscritorPantalla escritor = new EscritorInterfaz(System.out);
        Tarifa tarifa = Tarifa.porDefecto();
        assertThrows(NullPointerException.class, () -> new AplicacionInterfaz(null, escritor, tarifa));
        assertThrows(NullPointerException.class, () -> new AplicacionInterfaz(lector, null, tarifa));
        assertThrows(NullPointerException.class, () -> new AplicacionInterfaz(lector, escritor, null));
    }

    @Test
    void main() {
        InputStream tecladoOriginal = System.in;
        PrintStream pantallaOriginal = System.out;
        ByteArrayOutputStream pantalla = new ByteArrayOutputStream();
        try {
            System.setIn(teclado("01/12/2026 10:00", "01/12/2026 10:00", "n"));
            System.setOut(new PrintStream(pantalla, true, StandardCharsets.UTF_8));
            Main.main(new String[0]);
        } finally {
            System.setIn(tecladoOriginal);
            System.setOut(pantallaOriginal);
        }
        assertTrue(pantalla.toString(StandardCharsets.UTF_8).contains("0,00 EUR"));
    }
}

package com.fca.calidad.unitarias;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class CalculadoraTest {

    private Calculadora calculadora;

    @BeforeEach
    public void setUp() {
        // Se inicializa una nueva instancia antes de cada prueba
        calculadora = new Calculadora();
    }

    @Test
    public void testSuma() {
        double operador1 = 5.0;
        double operador2 = 3.0;
        double resultadoEsperado = 8.0;

        double resultadoEjecucion = calculadora.suma(operador1, operador2);

        assertThat(resultadoEjecucion).isEqualTo(resultadoEsperado);
    }

    @Test
    public void testResta() {
        double operador1 = 10.0;
        double operador2 = 4.0;
        double resultadoEsperado = 6.0;

        double resultadoEjecucion = calculadora.resta(operador1, operador2);

        assertThat(resultadoEjecucion).isEqualTo(resultadoEsperado);
    }

    @Test
    public void testMultiplica() {
        double operador1 = 4.0;
        double operador2 = 2.5;
        double resultadoEsperado = 10.0;

        double resultadoEjecucion = calculadora.multiplica(operador1, operador2);

        assertThat(resultadoEjecucion).isEqualTo(resultadoEsperado);
    }

    @Test
    public void testDivide() {
        double operador1 = 15.0;
        double operador2 = 3.0;
        double resultadoEsperado = 5.0;

        double resultadoEjecucion = calculadora.divide(operador1, operador2);

        assertThat(resultadoEjecucion).isEqualTo(resultadoEsperado);
    }

    @Test
    public void testDividePorCero() {
        double operador1 = 10.0;
        double operador2 = 0.0;
        double resultadoEsperado = Double.POSITIVE_INFINITY;

        double resultadoEjecucion = calculadora.divide(operador1, operador2);

        assertThat(resultadoEjecucion).isEqualTo(resultadoEsperado);
    }
}

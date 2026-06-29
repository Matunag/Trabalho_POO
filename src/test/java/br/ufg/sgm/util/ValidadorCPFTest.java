package br.ufg.sgm.util;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Testes unitários do ValidadorCPF.
 */
public class ValidadorCPFTest {

    // CT23 — CPF válido com formatação
    @Test
    public void testCpfValidoComMascara() {
        assertTrue(ValidadorCPF.validar("529.982.247-25"));
    }

    // CT24 — CPF válido apenas dígitos
    @Test
    public void testCpfValidoSoDigitos() {
        assertTrue(ValidadorCPF.validar("52998224725"));
    }

    // CT25 — CPF com todos os dígitos iguais é inválido
    @Test
    public void testCpfTodosIguais() {
        assertFalse(ValidadorCPF.validar("11111111111"));
        assertFalse(ValidadorCPF.validar("00000000000"));
    }

    // CT26 — CPF com comprimento errado é inválido
    @Test
    public void testCpfComprimentoErrado() {
        assertFalse(ValidadorCPF.validar("1234567890")); // 10 dígitos
    }

    // CT27 — CPF com dígito verificador errado é inválido
    @Test
    public void testCpfDigitoErrado() {
        assertFalse(ValidadorCPF.validar("52998224720")); // último dígito trocado
    }

    // CT28 — CPF nulo ou vazio é inválido
    @Test
    public void testCpfNuloOuVazio() {
        assertFalse(ValidadorCPF.validar(null));
        assertFalse(ValidadorCPF.validar(""));
        assertFalse(ValidadorCPF.validar("   "));
    }
}

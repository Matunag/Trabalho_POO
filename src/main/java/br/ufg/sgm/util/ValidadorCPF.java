package br.ufg.sgm.util;

/**
 * Utilitário estático para validação de CPF brasileiro.
 * Aplica o algoritmo oficial dos dois dígitos verificadores.
 */
public class ValidadorCPF {

    private ValidadorCPF() {}

    /**
     * Valida um CPF.
     *
     * @param cpf CPF com ou sem formatação (aceita "000.000.000-00" e "00000000000")
     * @return {@code true} se o CPF for válido
     */
    public static boolean validar(String cpf) {
        if (cpf == null) return false;
        String digits = cpf.replaceAll("[^0-9]", "");
        if (digits.length() != 11) return false;
        if (digits.chars().distinct().count() == 1) return false; // ex.: 111.111.111-11

        int d1 = calcularDigito(digits, 10);
        int d2 = calcularDigito(digits, 11);

        return digits.charAt(9)  == ('0' + d1)
            && digits.charAt(10) == ('0' + d2);
    }

    private static int calcularDigito(String digits, int peso) {
        int soma = 0;
        for (int i = 0; i < peso - 1; i++)
            soma += (digits.charAt(i) - '0') * (peso - i);
        int resto = soma % 11;
        return (resto < 2) ? 0 : 11 - resto;
    }
}

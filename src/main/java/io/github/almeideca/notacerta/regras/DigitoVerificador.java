package io.github.almeideca.notacerta.regras;

/** Cálculo dos dígitos verificadores (módulo 11) usados em chave de acesso, CNPJ e CPF. */
public final class DigitoVerificador {

    private DigitoVerificador() {
    }

    /** Dígito da chave de acesso da NF-e: pesos 2 a 9 da direita para a esquerda. */
    public static int chaveAcesso(String base43) {
        int soma = 0, peso = 2;
        for (int i = base43.length() - 1; i >= 0; i--) {
            soma += (base43.charAt(i) - '0') * peso;
            peso = peso == 9 ? 2 : peso + 1;
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }

    public static boolean cnpjValido(String cnpj) {
        if (cnpj == null || !cnpj.matches("\\d{14}") || cnpj.chars().distinct().count() == 1) {
            return false;
        }
        int d1 = dvCnpj(cnpj.substring(0, 12));
        int d2 = dvCnpj(cnpj.substring(0, 12) + d1);
        return cnpj.endsWith("" + d1 + d2);
    }

    public static boolean cpfValido(String cpf) {
        if (cpf == null || !cpf.matches("\\d{11}") || cpf.chars().distinct().count() == 1) {
            return false;
        }
        int d1 = dvCpf(cpf.substring(0, 9));
        int d2 = dvCpf(cpf.substring(0, 9) + d1);
        return cpf.endsWith("" + d1 + d2);
    }

    private static int dvCnpj(String base) {
        int soma = 0, peso = 2;
        for (int i = base.length() - 1; i >= 0; i--) {
            soma += (base.charAt(i) - '0') * peso;
            peso = peso == 9 ? 2 : peso + 1;
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }

    private static int dvCpf(String base) {
        int soma = 0, peso = base.length() + 1;
        for (char c : base.toCharArray()) {
            soma += (c - '0') * peso--;
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }
}

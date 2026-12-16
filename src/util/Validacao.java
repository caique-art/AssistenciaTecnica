package util;

/** Validações de formato e tamanho alinhadas ao schema do banco de dados. */
public final class Validacao {

    public static final int MAX_NOME = 100;
    public static final int MAX_EMAIL = 100;
    public static final int MAX_TELEFONE = 20;
    public static final int MAX_SENHA = 50;
    public static final int MAX_PRODUTO = 100;
    public static final int MAX_MARCA = 100;
    public static final int MAX_MODELO = 100;
    public static final int MAX_DEFEITO = 255;

    private Validacao() {
    }

    public static String somenteDigitos(String s) {
        return s == null ? "" : s.replaceAll("\\D", "");
    }

    /**
     * Valida CPF aceitando apenas dígitos, '.', '-' e espaços.
     * Exige 11 dígitos, rejeita sequências repetidas e confere os dois dígitos verificadores.
     */
    public static boolean cpfValido(String cpf) {
        if (cpf == null || !cpf.matches("[0-9.\\-\\s]+")) {
            return false;
        }
        String d = somenteDigitos(cpf);
        if (d.length() != 11 || d.matches("(\\d)\\1{10}")) {
            return false;
        }

        int soma1 = 0;
        for (int i = 0; i < 9; i++) {
            soma1 += (d.charAt(i) - '0') * (10 - i);
        }
        int r1 = (soma1 * 10) % 11;
        if (r1 == 10) {
            r1 = 0;
        }
        if (r1 != (d.charAt(9) - '0')) {
            return false;
        }

        int soma2 = 0;
        for (int i = 0; i < 10; i++) {
            soma2 += (d.charAt(i) - '0') * (11 - i);
        }
        int r2 = (soma2 * 10) % 11;
        if (r2 == 10) {
            r2 = 0;
        }
        return r2 == (d.charAt(10) - '0');
    }

    /** Formata 11 dígitos como XXX.XXX.XXX-XX; caso contrário, devolve o valor original. */
    public static String formatarCpf(String digitos) {
        if (digitos != null && digitos.matches("\\d{11}")) {
            return digitos.substring(0, 3) + "."
                    + digitos.substring(3, 6) + "."
                    + digitos.substring(6, 9) + "-"
                    + digitos.substring(9);
        }
        return digitos;
    }

    public static boolean numeroFuncionarioValido(String s) {
        return s != null && s.matches("[1-9]\\d{0,8}");
    }

    public static boolean excede(String valor, int max) {
        return valor != null && valor.length() > max;
    }
}

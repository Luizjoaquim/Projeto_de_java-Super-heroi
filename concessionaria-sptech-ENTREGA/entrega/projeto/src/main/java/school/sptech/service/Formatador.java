package school.sptech.service;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/** Formatação de valores para exibição (padrão brasileiro). */
public final class Formatador {

    private static final DecimalFormatSymbols SIMBOLOS = new DecimalFormatSymbols(Locale.of("pt", "BR"));

    private Formatador() {
    }

    public static String moeda(Double valor) {
        if (valor == null) {
            return "—";
        }
        return new DecimalFormat("'R$' #,##0.00", SIMBOLOS).format(valor);
    }

    public static String inteiro(Integer valor) {
        if (valor == null) {
            return "—";
        }
        return new DecimalFormat("#,##0", SIMBOLOS).format(valor);
    }

    public static String percentual(Double fracao) {
        if (fracao == null) {
            return "—";
        }
        return new DecimalFormat("0.##%", SIMBOLOS).format(fracao);
    }

    public static String cpf(String digitos) {
        if (digitos == null || !digitos.matches("\\d{11}")) {
            return digitos == null ? "" : digitos;
        }
        return digitos.substring(0, 3) + "." + digitos.substring(3, 6) + "." + digitos.substring(6, 9) + "-" + digitos.substring(9);
    }

    public static String cnpj(String digitos) {
        if (digitos == null || !digitos.matches("\\d{14}")) {
            return digitos == null ? "" : digitos;
        }
        return digitos.substring(0, 2) + "." + digitos.substring(2, 5) + "." + digitos.substring(5, 8) + "/"
                + digitos.substring(8, 12) + "-" + digitos.substring(12);
    }
}

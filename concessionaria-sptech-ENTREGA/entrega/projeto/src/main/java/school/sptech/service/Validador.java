package school.sptech.service;

import java.util.regex.Pattern;

/**
 * Converte e valida o texto digitado nos formulários. As regras de negócio
 * (tamanho do CPF/CNPJ, limite de parcelas, etc.) continuam nas classes de
 * negócio; aqui só garantimos que o texto pode ser convertido nos tipos corretos.
 */
public final class Validador {

    private static final Pattern PLACA = Pattern.compile("^[A-Z]{3}[0-9][A-Z0-9][0-9]{2}$");
    private static final Pattern MILHAR = Pattern.compile("^\\d{1,3}(\\.\\d{3})+$");
    private static final Pattern DECIMAL = Pattern.compile("^\\d+(\\.\\d+)?$");

    private Validador() {
    }

    public static String textoObrigatorio(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new EntradaInvalidaException("Preencha o campo " + campo + ".");
        }
        String texto = valor.trim().replaceAll("\\s+", " ");
        if (texto.length() > 100) {
            throw new EntradaInvalidaException("O campo " + campo + " aceita no máximo 100 caracteres.");
        }
        return texto;
    }

    public static String nomePessoa(String valor) {
        String nome = textoObrigatorio(valor, "nome");
        if (nome.length() < 3 || !nome.matches("^[\\p{L}][\\p{L} .'’-]*$")) {
            throw new EntradaInvalidaException("Nome inválido. Use apenas letras e espaços (mínimo de 3 caracteres).");
        }
        return nome;
    }

    public static String placa(String valor) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new EntradaInvalidaException("Preencha o campo placa.");
        }
        String placa = valor.toUpperCase().replaceAll("[\\s-]", "");
        if (!PLACA.matcher(placa).matches()) {
            throw new EntradaInvalidaException("Placa inválida. Use o formato ABC1234 ou ABC1D23.");
        }
        return placa;
    }

    /** Devolve só os dígitos do CPF (aceita pontos e traço). */
    public static String cpf(String valor) {
        return documento(valor, "CPF", 11);
    }

    /** Devolve só os dígitos do CNPJ (aceita pontos, barra e traço). */
    public static String cnpj(String valor) {
        return documento(valor, "CNPJ", 14);
    }

    private static String documento(String valor, String nome, int tamanho) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new EntradaInvalidaException("Preencha o campo " + nome + ".");
        }
        String texto = valor.trim();
        if (!texto.matches("[0-9.\\-/\\s]+")) {
            throw new EntradaInvalidaException(nome + " inválido. Use apenas números.");
        }
        String digitos = texto.replaceAll("[^0-9]", "");
        if (digitos.length() != tamanho) {
            throw new EntradaInvalidaException(nome + " inválido: informe " + tamanho + " dígitos.");
        }
        return digitos;
    }

    /** Aceita "85000", "85000,50", "85.000,50" e "85000.50". */
    public static Double decimal(String valor, String campo, boolean aceitaZero) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new EntradaInvalidaException("Preencha o campo " + campo + ".");
        }
        String s = valor.trim().replace("R$", "").replace('\u00a0', ' ').replace(" ", "");
        boolean ponto = s.contains(".");
        boolean virgula = s.contains(",");
        if (ponto && virgula) {
            if (s.lastIndexOf(',') > s.lastIndexOf('.')) {
                s = s.replace(".", "").replace(",", ".");
            } else {
                s = s.replace(",", "");
            }
        } else if (virgula) {
            s = s.replace(",", ".");
        } else if (ponto && MILHAR.matcher(s).matches()) {
            s = s.replace(".", "");
        }
        if (!DECIMAL.matcher(s).matches()) {
            throw new EntradaInvalidaException("Valor inválido no campo " + campo + ". Use números, por exemplo 45000,00.");
        }
        double numero = Double.parseDouble(s);
        if (numero > 1_000_000_000_000.0) {
            throw new EntradaInvalidaException("O valor do campo " + campo + " é muito alto.");
        }
        if (numero < 0 || (numero == 0 && !aceitaZero)) {
            throw new EntradaInvalidaException("O campo " + campo + " deve ser maior que zero.");
        }
        return numero;
    }

    /** Aceita "42000" e "42.000". */
    public static Integer inteiro(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new EntradaInvalidaException("Preencha o campo " + campo + ".");
        }
        String s = valor.trim().replace(".", "").replace(" ", "");
        if (!s.matches("\\d+")) {
            throw new EntradaInvalidaException("O campo " + campo + " deve ser um número inteiro, sem sinais ou decimais.");
        }
        if (s.length() > 9) {
            throw new EntradaInvalidaException("O valor do campo " + campo + " é muito alto.");
        }
        return Integer.parseInt(s);
    }
}

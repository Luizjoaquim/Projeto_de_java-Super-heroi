package school.sptech.service;

import school.sptech.exceptions.DocumentoInvalidoException;
import school.sptech.exceptions.PagamentoInvalidoException;
import school.sptech.exceptions.RequisicaoDeFinanciamentoInvalidaException;
import school.sptech.exceptions.ValorInexistenteException;

/** Traduz as exceções do sistema em mensagens compreensíveis para o usuário. */
public final class Mensagens {

    private Mensagens() {
    }

    public static String amigavel(Throwable erro) {
        if (erro instanceof EntradaInvalidaException || erro instanceof DocumentoInvalidoException) {
            return erro.getMessage();
        }
        if (erro instanceof RequisicaoDeFinanciamentoInvalidaException) {
            return "Quantidade de parcelas inválida. Informe um número entre 1 e 600.";
        }
        if (erro instanceof ValorInexistenteException) {
            return "Faltam informações ou o registro não foi encontrado. Revise os dados e tente novamente.";
        }
        if (erro instanceof PagamentoInvalidoException) {
            String msg = erro.getMessage() == null ? "" : erro.getMessage().toLowerCase();
            if (msg.contains("quitado")) {
                return "Este financiamento já está quitado. Não há parcelas pendentes.";
            }
            return "O valor informado é diferente do valor da parcela. Pague exatamente o valor da parcela.";
        }
        erro.printStackTrace();
        return "Ocorreu um erro inesperado. Tente novamente.";
    }
}

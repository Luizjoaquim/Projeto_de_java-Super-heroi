package school.sptech.service;

import school.sptech.financiamento.Financiamento;
import school.sptech.financiamento.FinanciamentoPF;
import school.sptech.financiamento.FinanciamentoPJ;

/** Extrai, de um {@link Financiamento}, as informações apresentadas nas telas. */
public final class FinanciamentoInfo {

    private FinanciamentoInfo() {
    }

    public static boolean ehPessoaFisica(Financiamento f) {
        return f instanceof FinanciamentoPF;
    }

    public static boolean ehPessoaJuridica(Financiamento f) {
        return f instanceof FinanciamentoPJ;
    }

    public static String cliente(Financiamento f) {
        if (f instanceof FinanciamentoPF pf) {
            return pf.getPessoa().getNome();
        }
        if (f instanceof FinanciamentoPJ pj) {
            return pj.getEmpresa().getRazaoSocial();
        }
        return "—";
    }

    public static String documento(Financiamento f) {
        if (f instanceof FinanciamentoPF pf) {
            return Formatador.cpf(pf.getPessoa().getCpf());
        }
        if (f instanceof FinanciamentoPJ pj) {
            return Formatador.cnpj(pj.getEmpresa().getCnpj());
        }
        return "—";
    }

    public static String tipo(Financiamento f) {
        if (f instanceof FinanciamentoPF) {
            return "Pessoa física";
        }
        if (f instanceof FinanciamentoPJ pj) {
            return "Empresa · " + pj.getEmpresa().getTipo();
        }
        return "—";
    }

    /** "PF" ou "PJ · LTDA" (tipo da empresa). */
    public static String tipoCurto(Financiamento f) {
        if (f instanceof FinanciamentoPJ pj) {
            return "PJ · " + pj.getEmpresa().getTipo();
        }
        return "PF";
    }

    public static String placa(Financiamento f) {
        return f.getVeiculo().getPlaca();
    }

    public static String veiculo(Financiamento f) {
        return f.getVeiculo().getMarca() + " " + f.getVeiculo().getModelo();
    }

    public static String veiculoComPlaca(Financiamento f) {
        return placa(f) + " · " + veiculo(f);
    }

    public static boolean quitado(Financiamento f) {
        return f.getParcelasPagas() >= f.getParcelas();
    }

    public static String situacao(Financiamento f) {
        return quitado(f) ? "Quitado" : "Em andamento";
    }

    public static String progresso(Financiamento f) {
        return f.getParcelasPagas() + "/" + f.getParcelas();
    }
}

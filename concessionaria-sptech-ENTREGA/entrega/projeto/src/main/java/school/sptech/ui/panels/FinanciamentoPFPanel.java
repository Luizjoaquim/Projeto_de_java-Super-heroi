package school.sptech.ui.panels;

import school.sptech.Pessoa;
import school.sptech.Veiculo;
import school.sptech.financiamento.Financiamento;
import school.sptech.service.ConcessionariaService;
import school.sptech.service.Formatador;

import java.util.List;

/** Financiamento para pessoa física (juros fixos de 20%, definidos em FinanciamentoPF). */
public class FinanciamentoPFPanel extends FinanciamentoBasePanel<Pessoa> {

    public FinanciamentoPFPanel(ConcessionariaService service) {
        super(service, "Financiamento — Pessoa física",
                "Escolha um cliente e um veículo cadastrados e simule as parcelas antes de financiar",
                "Pessoa física", "Nenhuma pessoa cadastrada", "pf");
        montar();
    }

    @Override
    protected List<Pessoa> clientes() {
        return service.getPessoas();
    }

    @Override
    protected String textoCliente(Pessoa pessoa) {
        return pessoa.getNome() + " — " + Formatador.cpf(pessoa.getCpf());
    }

    @Override
    protected String nomeCliente(Pessoa pessoa) {
        return pessoa.getNome();
    }

    @Override
    protected String jurosTexto(Pessoa pessoa) {
        return "20% (fixo PF)";
    }

    @Override
    protected Financiamento simular(Pessoa pessoa, Veiculo veiculo, Integer parcelas) {
        return service.simularPessoaFisica(pessoa, veiculo, parcelas);
    }

    @Override
    protected Financiamento financiar(Pessoa pessoa, Veiculo veiculo, String parcelasTexto) {
        return service.financiarPessoa(pessoa, veiculo, parcelasTexto);
    }

    @Override
    protected List<Financiamento> financiamentosDoTipo() {
        return service.financiamentosPessoaFisica();
    }
}

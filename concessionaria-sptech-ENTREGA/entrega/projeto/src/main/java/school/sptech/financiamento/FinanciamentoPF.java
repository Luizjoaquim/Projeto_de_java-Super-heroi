package school.sptech.financiamento;

import school.sptech.Pessoa;
import school.sptech.Veiculo;

public class FinanciamentoPF extends Financiamento {
    private Pessoa pessoa;


    public FinanciamentoPF(Integer parcelas, Veiculo veiculo, Pessoa pessoa) {
        super(parcelas, veiculo);
        this.pessoa = pessoa;
    }

    public Pessoa getPessoa() {
        return pessoa;
    }

    public void setPessoa(Pessoa pessoa) {
        this.pessoa = pessoa;
    }
    @Override
    public Double calcularJuros() {
        return 0.20;
    }

    @Override
    public Double calcularValorFinanciamento() {
        return super.calcularValorFinanciamento();
    }
}

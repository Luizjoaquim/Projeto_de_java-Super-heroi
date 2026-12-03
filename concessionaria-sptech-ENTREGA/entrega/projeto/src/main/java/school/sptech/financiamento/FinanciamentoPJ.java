package school.sptech.financiamento;

import school.sptech.Empresa;
import school.sptech.TipoEmpresa;
import school.sptech.Veiculo;

public class FinanciamentoPJ extends Financiamento {
    private Empresa empresa;

    public FinanciamentoPJ(Integer parcelas,  Veiculo veiculo, Empresa empresa) {
        super(parcelas, veiculo);
        this.empresa = empresa;
    }

    public Empresa getEmpresa() {
        return empresa;
    }

    public void setEmpresa(Empresa empresa) {
        this.empresa = empresa;
    }
    @Override
    public Double calcularJuros() {
        return getEmpresa().getTipo().getJuros();
    }

    @Override
    public Double calcularValorFinanciamento() {
        return super.calcularValorFinanciamento();
    }
}

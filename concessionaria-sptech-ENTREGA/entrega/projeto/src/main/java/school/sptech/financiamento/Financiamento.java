package school.sptech.financiamento;

import school.sptech.Veiculo;
import school.sptech.exceptions.PagamentoInvalidoException;

import java.util.List;

public abstract class Financiamento {
    private Integer parcelas;
    private Integer parcelasPagas;
    private Veiculo veiculo;

    public Financiamento(Integer parcelas, Veiculo veiculo) {
        this.parcelas = parcelas;
        this.parcelasPagas = 0;
        this.veiculo = veiculo;
    }

    /** Retorna o percentual de juros aplicado por este tipo de financiamento. */
    public abstract Double calcularJuros();

    public Double calcularValorFinanciamento() {
        return veiculo.calcularValorFinal() * (1 + calcularJuros());
    }

    public Double calcularValorParcela(){
        return calcularValorFinanciamento()/parcelas;
    };

    public void pagarParcela(Double valor){

        if(valor == null){
            throw new PagamentoInvalidoException("Valor diferente que o que deve ser pago");
                }
        else if(!valor.equals(calcularValorParcela()) ){
            throw new PagamentoInvalidoException("Valor diferente que o que deve ser pago");
        }
        else if (parcelasPagas.equals(parcelas)){
            throw new PagamentoInvalidoException("Financiamento já quitado");
        }
        else {
            parcelasPagas+=1;
        }
    }

    public Double calcularValorPago(){
        Double valorPago =0.;
        valorPago = calcularValorFinanciamento()/parcelas * parcelasPagas;
        return valorPago;
    }

    public Double calcularValorAPagar (){
        Double valorFalta=0.;
        valorFalta = calcularValorFinanciamento() - calcularValorPago();
        return valorFalta;
    }

    public Integer getParcelas() {
        return parcelas;
    }

    public void setParcelas(Integer parcelas) {
        this.parcelas = parcelas;
    }

    public Integer getParcelasPagas() {
        return parcelasPagas;
    }

    public void setParcelasPagas(Integer parcelasPagas) {
        this.parcelasPagas = parcelasPagas;
    }

    public Veiculo getVeiculo() {
        return veiculo;
    }

    public void setVeiculo(Veiculo veiculo) {
        this.veiculo = veiculo;
    }

    @Override
    public String toString() {
        return "Financiamento{" +
                "parcelas=" + parcelas +
                ", parcelasPagas=" + parcelasPagas +
                ", veiculo=" + veiculo +
                '}';
    }
}

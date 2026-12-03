package school.sptech;

import school.sptech.exceptions.DocumentoInvalidoException;
import school.sptech.exceptions.RequisicaoDeFinanciamentoInvalidaException;
import school.sptech.exceptions.ValorInexistenteException;
import school.sptech.financiamento.Financiamento;
import school.sptech.financiamento.FinanciamentoPF;
import school.sptech.financiamento.FinanciamentoPJ;

import java.util.ArrayList;
import java.util.List;

public class Concessionaria {
    private String nome;
    private List<Financiamento> financiamentos;

    public Concessionaria(String nome) {
        this.nome = nome;
        this.financiamentos = new ArrayList<>();
    }

    public Concessionaria(String nome, List<Financiamento> financiamentoList) {
        this.nome = nome;
        this.financiamentos = new ArrayList<>();
        if (financiamentoList != null) {
            this.financiamentos.addAll(financiamentoList);
        }
    }

    public void financiarVeiculo(Pessoa pessoa, Veiculo veiculo, Integer parcelas) {
        if (pessoa == null|| veiculo == null|| parcelas == null){
            throw new ValorInexistenteException();
        }
        else if (parcelas<=0 || parcelas >600){
            throw new RequisicaoDeFinanciamentoInvalidaException();
        }
        else if(pessoa.getCpf()== null || pessoa.getCpf().length()!=11){
            throw new DocumentoInvalidoException("CPF inválido: deve conter exatamente 11 caracteres");
        }
        FinanciamentoPF financiamentoPF = new FinanciamentoPF(parcelas, veiculo,pessoa);
        financiamentos.add(financiamentoPF);
    }

    public void financiarVeiculo(Empresa empresa, Veiculo veiculo, Integer parcelas){
        if (empresa == null|| veiculo == null|| parcelas == null){
            throw new ValorInexistenteException();
        }
        else if (parcelas<=0 || parcelas >600){
            throw new RequisicaoDeFinanciamentoInvalidaException();
        }
        else if(empresa.getCnpj()== null || empresa.getCnpj().length()!=14){
            throw new DocumentoInvalidoException("CNPJ inválido: deve conter exatamente 14 caracteres");
        }

        FinanciamentoPJ financiamentoPJ = new FinanciamentoPJ(parcelas, veiculo, empresa);
        financiamentos.add(financiamentoPJ);
    }

    public List<Financiamento> buscarPorCpf(String busca){
        List<Financiamento> achado= new ArrayList<>();
        for (Financiamento financiamentos : financiamentos) {
            if(financiamentos instanceof FinanciamentoPF){
                if (((FinanciamentoPF) financiamentos).getPessoa().getCpf().equals(busca)){
                    achado.add(financiamentos);
                }
            }
        }
        return achado;
    }

    public List<Financiamento> buscarPorNomeOuRazaoSocial(String busca){
        List<Financiamento> achado= new ArrayList<>();
        for (Financiamento financiamento : financiamentos) {
            if( financiamento instanceof FinanciamentoPJ){
                if(((FinanciamentoPJ) financiamento).getEmpresa().getRazaoSocial().toLowerCase().contains(busca.toLowerCase())){
                    achado.add(financiamento);
                }
            }
            else if (financiamento instanceof FinanciamentoPF){
                if(((FinanciamentoPF) financiamento).getPessoa().getNome().toLowerCase().contains(busca.toLowerCase()))
                {achado.add(financiamento);}
            }
        }
        return achado;
    }

    public void pagarParcela(Double valor, String placa){
        Boolean achou = false;
        if (valor == null|| placa == null){
            throw new ValorInexistenteException();
        }
        for (Financiamento financiamento : financiamentos) {
            if(financiamento.getVeiculo().getPlaca().equalsIgnoreCase(placa)){
                financiamento.pagarParcela(valor);
                achou = true;
                break;
            }
        }
        if (!achou ){throw new ValorInexistenteException();}
    }

    public Double totalValorPago(){
        Double valorTOT=0.;
        for (Financiamento financiamento : financiamentos) {
            valorTOT+= financiamento.calcularValorPago();
        }
        return valorTOT;
    }

    public Double totalValorAPagar(){
        Double valorTOT=0.;
        for (Financiamento financiamento : financiamentos) {
            valorTOT+= financiamento.calcularValorAPagar();
        }
        return valorTOT;
    }

    public String getNome() {
        return nome;
    }

    public List<Financiamento> getFinanciamentos() {
        return financiamentos;
    }
}

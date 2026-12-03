package school.sptech.ui.panels;

import school.sptech.Empresa;
import school.sptech.Veiculo;
import school.sptech.financiamento.Financiamento;
import school.sptech.service.ConcessionariaService;
import school.sptech.service.Formatador;

import java.util.List;

/** Financiamento para pessoa jurídica (juros definidos pelo enum TipoEmpresa). */
public class FinanciamentoPJPanel extends FinanciamentoBasePanel<Empresa> {

    public FinanciamentoPJPanel(ConcessionariaService service) {
        super(service, "Financiamento — Empresa",
                "Os juros aplicados dependem do tipo da empresa selecionada",
                "Empresa", "Nenhuma empresa cadastrada", "pj");
        montar();
    }

    @Override
    protected List<Empresa> clientes() {
        return service.getEmpresas();
    }

    @Override
    protected String textoCliente(Empresa empresa) {
        return empresa.getRazaoSocial() + " — " + Formatador.cnpj(empresa.getCnpj());
    }

    @Override
    protected String nomeCliente(Empresa empresa) {
        return empresa.getRazaoSocial();
    }

    @Override
    protected String jurosTexto(Empresa empresa) {
        return Formatador.percentual(empresa.getTipo().getJuros()) + " (" + empresa.getTipo() + ")";
    }

    @Override
    protected Financiamento simular(Empresa empresa, Veiculo veiculo, Integer parcelas) {
        return service.simularPessoaJuridica(empresa, veiculo, parcelas);
    }

    @Override
    protected Financiamento financiar(Empresa empresa, Veiculo veiculo, String parcelasTexto) {
        return service.financiarEmpresa(empresa, veiculo, parcelasTexto);
    }

    @Override
    protected List<Financiamento> financiamentosDoTipo() {
        return service.financiamentosPessoaJuridica();
    }
}

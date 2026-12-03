package school.sptech.ui.panels;

import school.sptech.Empresa;
import school.sptech.TipoEmpresa;
import school.sptech.service.ConcessionariaService;
import school.sptech.service.Formatador;
import school.sptech.ui.Theme;
import school.sptech.ui.components.*;

import javax.swing.*;
import java.awt.*;

public class EmpresasPanel extends BasePanel {

    private final HintTextField razaoSocial = new HintTextField("Ex.: Silva & Filhos Transportes");
    private final HintTextField cnpj = new HintTextField("00.000.000/0000-00");
    private final ModernComboBox<TipoEmpresa> tipo = new ModernComboBox<>();
    private final JLabel jurosInfo = Theme.label(" ", Font.PLAIN, 13f, Theme.MUTED);

    private final ListTableModel<Empresa> modeloTabela = new ListTableModel<Empresa>()
            .coluna("Razão social", Empresa::getRazaoSocial)
            .coluna("CNPJ", e -> Formatador.cnpj(e.getCnpj()))
            .coluna("Tipo", e -> e.getTipo().name())
            .coluna("Juros", e -> Formatador.percentual(e.getTipo().getJuros()))
            .coluna("Financiamentos", e -> service.contarFinanciamentosDaEmpresa(e));
    private final ModernTable tabela = new ModernTable(modeloTabela);
    private final TableCard cardTabela;

    public EmpresasPanel(ConcessionariaService service) {
        super(service, "Empresas", "Cadastre clientes pessoa jurídica; os juros dependem do tipo da empresa");
        setName("painel.empresas");
        razaoSocial.setName("empresa.razao");
        cnpj.setName("empresa.cnpj");
        tipo.setName("empresa.tipo");

        for (TipoEmpresa t : TipoEmpresa.values()) {
            tipo.addItem(t);
        }
        tipo.setFormatador(t -> t.name() + "  ·  juros de " + Formatador.percentual(t.getJuros()));
        tipo.setSelectedIndex(-1);
        tipo.setTextoVazio("Selecione o tipo");
        tipo.addActionListener(e -> {
            TipoEmpresa t = (TipoEmpresa) tipo.getSelectedItem();
            jurosInfo.setText(t == null ? " " : "Juros aplicados nos financiamentos desta empresa: "
                    + Formatador.percentual(t.getJuros()));
        });

        tabela.setAlinhamentos(SwingConstants.LEFT, SwingConstants.LEFT, SwingConstants.LEFT,
                SwingConstants.RIGHT, SwingConstants.CENTER);
        tabela.setLarguras(260, 170, 120, 80, 120);
        cardTabela = new TableCard("Empresas cadastradas", tabela, "Nenhuma empresa cadastrada ainda.",
                Icons.Kind.BUILDING, "empresa(s)");

        Card form = new Card();
        form.setLayout(new BorderLayout(0, 16));
        form.add(Theme.secao("Nova empresa"), BorderLayout.NORTH);
        JPanel grade = Theme.transparente(new GridLayout(1, 3, 16, 0));
        grade.add(Theme.campo("Razão social", razaoSocial));
        grade.add(Theme.campo("CNPJ", cnpj));
        grade.add(Theme.campo("Tipo da empresa", tipo));
        form.add(grade, BorderLayout.CENTER);

        JPanel rodape = Theme.transparente(new BorderLayout());
        rodape.add(jurosInfo, BorderLayout.WEST);
        JPanel botoes = Theme.transparente(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        RoundedButton limpar = new RoundedButton("Limpar", RoundedButton.Variant.SECONDARY);
        RoundedButton cadastrar = new RoundedButton("Cadastrar empresa", RoundedButton.Variant.PRIMARY);
        cadastrar.setName("empresa.cadastrar");
        botoes.add(limpar);
        botoes.add(cadastrar);
        rodape.add(botoes, BorderLayout.EAST);
        form.add(rodape, BorderLayout.SOUTH);

        corpo.add(form, BorderLayout.NORTH);
        corpo.add(cardTabela, BorderLayout.CENTER);

        Theme.aoDigitar(razaoSocial, banner::ocultar);
        Theme.aoDigitar(cnpj, banner::ocultar);
        limpar.addActionListener(e -> limparCampos());
        cadastrar.addActionListener(e -> executar(() -> {
            Empresa empresa = service.cadastrarEmpresa(razaoSocial.getText(), cnpj.getText(),
                    (TipoEmpresa) tipo.getSelectedItem());
            limparCampos();
            banner.sucesso("Empresa " + empresa.getRazaoSocial() + " cadastrada (" + empresa.getTipo() + ").");
        }));
        atualizar();
    }

    private void limparCampos() {
        razaoSocial.setText("");
        cnpj.setText("");
        tipo.setSelectedIndex(-1);
        razaoSocial.requestFocusInWindow();
    }

    @Override
    public void atualizar() {
        modeloTabela.setLinhas(service.getEmpresas());
        cardTabela.atualizar(service.getEmpresas().size());
    }
}

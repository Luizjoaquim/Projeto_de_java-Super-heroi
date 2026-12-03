package school.sptech.ui.panels;

import school.sptech.Pessoa;
import school.sptech.service.ConcessionariaService;
import school.sptech.service.Formatador;
import school.sptech.ui.Theme;
import school.sptech.ui.components.*;

import javax.swing.*;
import java.awt.*;

public class PessoasPanel extends BasePanel {

    private final HintTextField nome = new HintTextField("Ex.: Ana Silva");
    private final HintTextField cpf = new HintTextField("000.000.000-00");

    private final ListTableModel<Pessoa> modeloTabela = new ListTableModel<Pessoa>()
            .coluna("Nome", Pessoa::getNome)
            .coluna("CPF", p -> Formatador.cpf(p.getCpf()))
            .coluna("Financiamentos", p -> service.contarFinanciamentosDaPessoa(p));
    private final ModernTable tabela = new ModernTable(modeloTabela);
    private final TableCard cardTabela;

    public PessoasPanel(ConcessionariaService service) {
        super(service, "Pessoas físicas", "Cadastre clientes para utilizá-los nos financiamentos");
        setName("painel.pessoas");
        nome.setName("pessoa.nome");
        cpf.setName("pessoa.cpf");

        tabela.setAlinhamentos(SwingConstants.LEFT, SwingConstants.LEFT, SwingConstants.CENTER);
        tabela.setLarguras(260, 160, 120);
        cardTabela = new TableCard("Clientes cadastrados", tabela, "Nenhuma pessoa física cadastrada ainda.",
                Icons.Kind.PERSON, "cliente(s)");

        Card form = new Card();
        form.setLayout(new BorderLayout(0, 16));
        form.add(Theme.secao("Nova pessoa física"), BorderLayout.NORTH);
        JPanel grade = Theme.transparente(new GridLayout(1, 2, 16, 0));
        grade.add(Theme.campo("Nome completo", nome));
        grade.add(Theme.campo("CPF", cpf));
        form.add(grade, BorderLayout.CENTER);
        JPanel botoes = Theme.transparente(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        RoundedButton limpar = new RoundedButton("Limpar", RoundedButton.Variant.SECONDARY);
        RoundedButton cadastrar = new RoundedButton("Cadastrar pessoa", RoundedButton.Variant.PRIMARY);
        cadastrar.setName("pessoa.cadastrar");
        botoes.add(limpar);
        botoes.add(cadastrar);
        form.add(botoes, BorderLayout.SOUTH);

        corpo.add(form, BorderLayout.NORTH);
        corpo.add(cardTabela, BorderLayout.CENTER);

        Theme.aoDigitar(nome, banner::ocultar);
        Theme.aoDigitar(cpf, banner::ocultar);
        limpar.addActionListener(e -> limparCampos());
        cadastrar.addActionListener(e -> executar(() -> {
            Pessoa p = service.cadastrarPessoa(nome.getText(), cpf.getText());
            limparCampos();
            banner.sucesso("Pessoa " + p.getNome() + " cadastrada com sucesso.");
        }));
        atualizar();
    }

    private void limparCampos() {
        nome.setText("");
        cpf.setText("");
        nome.requestFocusInWindow();
    }

    @Override
    public void atualizar() {
        modeloTabela.setLinhas(service.getPessoas());
        cardTabela.atualizar(service.getPessoas().size());
    }
}

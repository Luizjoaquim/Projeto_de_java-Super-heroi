package school.sptech.ui.panels;

import school.sptech.financiamento.Financiamento;
import school.sptech.service.ConcessionariaService;
import school.sptech.ui.Theme;
import school.sptech.ui.components.*;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.function.Supplier;

/** Pesquisa de financiamentos por CPF, nome da pessoa ou razão social da empresa. */
public class PesquisaPanel extends BasePanel {

    private final ModernComboBox<String> criterio = new ModernComboBox<>();
    private final HintTextField termo = new HintTextField("Digite o CPF (com ou sem pontuação)");
    private final FinanciamentoTabela resultados = new FinanciamentoTabela(FinanciamentoTabela.Modo.COMPLETO);
    private final TableCard cardResultados = new TableCard("Resultados", resultados.tabela(),
            "Nenhum financiamento registrado ainda.", Icons.Kind.SEARCH, "resultado(s)");
    private Supplier<List<Financiamento>> consultaAtual;

    public PesquisaPanel(ConcessionariaService service) {
        super(service, "Pesquisar financiamentos", "Localize financiamentos por CPF, nome do cliente ou razão social da empresa");
        setName("painel.pesquisa");
        criterio.setName("pesquisa.criterio");
        termo.setName("pesquisa.termo");
        criterio.addItem("CPF");
        criterio.addItem("Nome ou razão social");
        criterio.setSelectedIndex(0);
        criterio.addActionListener(e -> termo.setDica(criterio.getSelectedIndex() == 0
                ? "Digite o CPF (com ou sem pontuação)" : "Digite parte do nome ou da razão social"));

        Card busca = new Card();
        busca.setLayout(new BorderLayout(16, 0));
        JPanel campos = Theme.transparente(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 0.28;
        gbc.insets = new Insets(0, 0, 0, 16);
        campos.add(Theme.campo("Pesquisar por", criterio), gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.72;
        gbc.insets = new Insets(0, 0, 0, 0);
        campos.add(Theme.campo("Termo da busca", termo), gbc);
        busca.add(campos, BorderLayout.CENTER);

        JPanel botoes = Theme.transparente(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        RoundedButton pesquisar = new RoundedButton("Pesquisar", RoundedButton.Variant.PRIMARY, Icons.Kind.SEARCH);
        RoundedButton todos = new RoundedButton("Listar todos", RoundedButton.Variant.SECONDARY);
        pesquisar.setName("pesquisa.pesquisar");
        todos.setName("pesquisa.todos");
        botoes.add(todos);
        botoes.add(pesquisar);
        JPanel alinhado = Theme.transparente(new BorderLayout());
        alinhado.add(botoes, BorderLayout.SOUTH);
        busca.add(alinhado, BorderLayout.EAST);

        corpo.add(busca, BorderLayout.NORTH);
        corpo.add(cardResultados, BorderLayout.CENTER);

        pesquisar.addActionListener(e -> executar(this::pesquisar));
        termo.addActionListener(e -> executar(this::pesquisar));
        todos.addActionListener(e -> {
            consultaAtual = null;
            termo.setText("");
            banner.ocultar();
            atualizar();
        });
        atualizar();
    }

    private void pesquisar() {
        boolean porCpf = criterio.getSelectedIndex() == 0;
        String texto = termo.getText();
        Supplier<List<Financiamento>> consulta = porCpf
                ? () -> service.pesquisarPorCpf(texto)
                : () -> service.pesquisarPorNomeOuRazaoSocial(texto);
        List<Financiamento> achados = consulta.get(); // valida a entrada; lança exceção amigável se inválida
        consultaAtual = consulta;
        exibir(achados);
        if (achados.isEmpty()) {
            banner.info("Nenhum financiamento encontrado para a busca informada.");
        } else {
            banner.sucesso(achados.size() + " financiamento(s) encontrado(s).");
        }
    }

    private void exibir(List<Financiamento> lista) {
        resultados.setFinanciamentos(lista);
        cardResultados.setMensagemVazia(consultaAtual == null
                ? "Nenhum financiamento registrado ainda." : "Nenhum financiamento encontrado para a busca.");
        cardResultados.atualizar(lista.size());
    }

    @Override
    public void atualizar() {
        List<Financiamento> lista;
        if (consultaAtual == null) {
            lista = service.getFinanciamentos();
        } else {
            try {
                lista = consultaAtual.get();
            } catch (RuntimeException e) {
                consultaAtual = null;
                lista = service.getFinanciamentos();
            }
        }
        exibir(lista);
    }
}

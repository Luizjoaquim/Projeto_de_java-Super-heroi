package school.sptech.ui.panels;

import school.sptech.Veiculo;
import school.sptech.financiamento.Financiamento;
import school.sptech.service.ConcessionariaService;
import school.sptech.service.EntradaInvalidaException;
import school.sptech.service.FinanciamentoInfo;
import school.sptech.service.Formatador;
import school.sptech.service.Validador;
import school.sptech.ui.Theme;
import school.sptech.ui.components.*;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Tela de financiamento: formulário, simulação em tempo real e tabela dos financiamentos do tipo.
 * As subclasses definem apenas o que muda entre pessoa física e jurídica.
 */
public abstract class FinanciamentoBasePanel<C> extends BasePanel {

    private final String rotuloCliente;
    private final String avisoSemCliente;
    private final String prefixoNome;

    protected final ModernComboBox<C> comboCliente = new ModernComboBox<>();
    protected final ModernComboBox<Veiculo> comboVeiculo = new ModernComboBox<>();
    private final HintTextField parcelas = new HintTextField("De 1 a 600");

    private final JLabel lblValorVeiculo = Theme.label("—", Font.BOLD, 15f, Theme.TEXT);
    private final JLabel lblJuros = Theme.label("—", Font.BOLD, 15f, Theme.TEXT);
    private final JLabel lblTotal = Theme.label("—", Font.BOLD, 20f, Theme.ACCENT);
    private final JLabel lblParcela = Theme.label("—", Font.BOLD, 20f, Theme.SUCCESS);
    private final JLabel lblNota = Theme.label(" ", Font.PLAIN, 12f, Theme.MUTED);

    private final FinanciamentoTabela tabelaFinanciamentos = new FinanciamentoTabela(FinanciamentoTabela.Modo.RESUMO);
    private TableCard cardTabela;
    private boolean atualizando;

    protected FinanciamentoBasePanel(ConcessionariaService service, String titulo, String subtitulo,
                                     String rotuloCliente, String avisoSemCliente, String prefixoNome) {
        super(service, titulo, subtitulo);
        this.rotuloCliente = rotuloCliente;
        this.avisoSemCliente = avisoSemCliente;
        this.prefixoNome = prefixoNome;
    }

    // ----- pontos de variação -----
    protected abstract List<C> clientes();

    protected abstract String textoCliente(C cliente);

    protected abstract String nomeCliente(C cliente);

    protected abstract String jurosTexto(C cliente);

    protected abstract Financiamento simular(C cliente, Veiculo veiculo, Integer parcelas);

    protected abstract Financiamento financiar(C cliente, Veiculo veiculo, String parcelasTexto);

    protected abstract List<Financiamento> financiamentosDoTipo();

    /** Deve ser chamado ao final do construtor da subclasse. */
    protected final void montar() {
        setName("painel." + prefixoNome);
        comboCliente.setName(prefixoNome + ".cliente");
        comboVeiculo.setName(prefixoNome + ".veiculo");
        parcelas.setName(prefixoNome + ".parcelas");

        comboCliente.setFormatador(this::textoCliente);
        comboVeiculo.setFormatador(v -> v.getPlaca() + " — " + v.getMarca() + " " + v.getModelo());

        Card form = new Card();
        form.setLayout(new BorderLayout(0, 16));
        form.add(Theme.secao("Novo financiamento"), BorderLayout.NORTH);
        JPanel grade = Theme.transparente(new GridLayout(2, 2, 16, 14));
        grade.add(Theme.campo(rotuloCliente, comboCliente));
        grade.add(Theme.campo("Veículo disponível", comboVeiculo));
        grade.add(Theme.campo("Quantidade de parcelas", parcelas));
        grade.add(Theme.campo("Atalhos", criarAtalhos()));
        form.add(grade, BorderLayout.CENTER);
        JPanel botoes = Theme.transparente(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        RoundedButton financiar = new RoundedButton("Financiar veículo", RoundedButton.Variant.PRIMARY, Icons.Kind.DOCUMENT);
        financiar.setName(prefixoNome + ".financiar");
        botoes.add(financiar);
        form.add(botoes, BorderLayout.SOUTH);

        Card simulacao = new Card();
        simulacao.setLayout(new BorderLayout(0, 12));
        simulacao.add(Theme.secao("Simulação"), BorderLayout.NORTH);
        JPanel grade2 = Theme.transparente(new GridLayout(2, 2, 16, 14));
        grade2.add(celula("Valor final do veículo", lblValorVeiculo));
        grade2.add(celula("Juros aplicados", lblJuros));
        grade2.add(celula("Valor final do financiamento", lblTotal));
        grade2.add(celula("Valor de cada parcela", lblParcela));
        simulacao.add(grade2, BorderLayout.CENTER);
        simulacao.add(lblNota, BorderLayout.SOUTH);
        simulacao.setPreferredSize(new Dimension(410, 100));

        JPanel topo = Theme.transparente(new BorderLayout(18, 0));
        topo.add(form, BorderLayout.CENTER);
        topo.add(simulacao, BorderLayout.EAST);

        cardTabela = new TableCard("Financiamentos registrados", tabelaFinanciamentos.tabela(),
                "Nenhum financiamento deste tipo registrado ainda.", Icons.Kind.DOCUMENT, "financiamento(s)");
        corpo.add(topo, BorderLayout.NORTH);
        corpo.add(cardTabela, BorderLayout.CENTER);

        comboCliente.addActionListener(e -> aoAlterar());
        comboVeiculo.addActionListener(e -> aoAlterar());
        Theme.aoDigitar(parcelas, this::aoAlterar);
        financiar.addActionListener(e -> executar(this::financiarSelecionado));
        atualizar();
    }

    private JPanel criarAtalhos() {
        JPanel painel = Theme.transparente(new FlowLayout(FlowLayout.LEFT, 6, 4));
        for (int quantidade : new int[]{12, 24, 36, 48, 60}) {
            JButton chip = new RoundedButton(quantidade + "x", RoundedButton.Variant.SECONDARY) {
                @Override
                public Dimension getPreferredSize() {
                    return new Dimension(48, 34);
                }
            };
            chip.addActionListener(e -> parcelas.setText(String.valueOf(quantidade)));
            painel.add(chip);
        }
        return painel;
    }

    private JPanel celula(String rotulo, JLabel valor) {
        JPanel celula = Theme.transparente(new BorderLayout(0, 4));
        celula.add(Theme.label(rotulo, Font.PLAIN, 12f, Theme.MUTED), BorderLayout.NORTH);
        celula.add(valor, BorderLayout.CENTER);
        return celula;
    }

    @SuppressWarnings("unchecked")
    private C clienteSelecionado() {
        return (C) comboCliente.getSelectedItem();
    }

    private Veiculo veiculoSelecionado() {
        return (Veiculo) comboVeiculo.getSelectedItem();
    }

    private void financiarSelecionado() {
        C cliente = clienteSelecionado();
        Veiculo veiculo = veiculoSelecionado();
        Financiamento criado = financiar(cliente, veiculo, parcelas.getText());
        parcelas.setText("");
        tabelaFinanciamentos.selecionar(criado);
        banner.sucesso("Financiamento criado para " + nomeCliente(cliente) + " (" + veiculo.getPlaca() + "): "
                + criado.getParcelas() + "x de " + Formatador.moeda(criado.calcularValorParcela())
                + " — total " + Formatador.moeda(criado.calcularValorFinanciamento()) + ".");
    }

    private void aoAlterar() {
        if (!atualizando) {
            banner.ocultar();
            atualizarSimulacao();
        }
    }

    private void atualizarSimulacao() {
        C cliente = clienteSelecionado();
        Veiculo veiculo = veiculoSelecionado();
        lblValorVeiculo.setText(veiculo == null ? "—" : Formatador.moeda(veiculo.calcularValorFinal()));
        lblJuros.setText(cliente == null ? "—" : jurosTexto(cliente));
        lblTotal.setText("—");
        lblParcela.setText("—");
        lblNota.setText(" ");

        Integer quantidade = null;
        try {
            quantidade = Validador.inteiro(parcelas.getText(), "quantidade de parcelas");
        } catch (EntradaInvalidaException ignorada) {
            // enquanto o campo estiver vazio/inválido a simulação fica em branco
        }
        if (quantidade != null && (quantidade < 1 || quantidade > 600)) {
            lblNota.setText("A quantidade de parcelas deve estar entre 1 e 600.");
            return;
        }
        if (cliente != null && veiculo != null && quantidade != null) {
            Financiamento simulado = simular(cliente, veiculo, quantidade);
            lblTotal.setText(Formatador.moeda(simulado.calcularValorFinanciamento()));
            lblParcela.setText(Formatador.moeda(simulado.calcularValorParcela()));
        } else {
            lblNota.setText("Escolha o cliente, o veículo e as parcelas para ver a simulação.");
        }
    }

    @Override
    public void atualizar() {
        atualizando = true;
        try {
            C clienteAnterior = clienteSelecionado();
            Veiculo veiculoAnterior = veiculoSelecionado();

            List<C> lista = clientes();
            comboCliente.removeAllItems();
            lista.forEach(comboCliente::addItem);
            comboCliente.setTextoVazio(lista.isEmpty() ? avisoSemCliente : "Selecione");
            comboCliente.setSelectedItem(clienteAnterior != null && lista.contains(clienteAnterior) ? clienteAnterior : null);

            List<Veiculo> livres = service.veiculosDisponiveis();
            comboVeiculo.removeAllItems();
            livres.forEach(comboVeiculo::addItem);
            comboVeiculo.setTextoVazio(livres.isEmpty() ? "Nenhum veículo disponível" : "Selecione");
            comboVeiculo.setSelectedItem(veiculoAnterior != null && livres.contains(veiculoAnterior) ? veiculoAnterior : null);
            if (comboCliente.getSelectedItem() == null) {
                comboCliente.setSelectedIndex(-1);
            }
            if (comboVeiculo.getSelectedItem() == null) {
                comboVeiculo.setSelectedIndex(-1);
            }

            Financiamento selecionado = tabelaFinanciamentos.selecionado();
            List<Financiamento> doTipo = financiamentosDoTipo();
            tabelaFinanciamentos.setFinanciamentos(doTipo);
            cardTabela.atualizar(doTipo.size());
            if (selecionado != null) {
                tabelaFinanciamentos.selecionar(selecionado);
            }
        } finally {
            atualizando = false;
        }
        atualizarSimulacao();
    }

    protected static String situacao(Financiamento f) {
        return FinanciamentoInfo.situacao(f);
    }
}

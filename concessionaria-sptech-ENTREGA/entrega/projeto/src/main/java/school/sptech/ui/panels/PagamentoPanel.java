package school.sptech.ui.panels;

import school.sptech.financiamento.Financiamento;
import school.sptech.service.ConcessionariaService;
import school.sptech.service.FinanciamentoInfo;
import school.sptech.service.Formatador;
import school.sptech.service.Validador;
import school.sptech.ui.Theme;
import school.sptech.ui.components.*;

import javax.swing.*;
import java.awt.*;

/** Localiza um financiamento (pela placa ou pela lista) e paga uma parcela por vez. */
public class PagamentoPanel extends BasePanel {

    private final HintTextField placa = new HintTextField("Ex.: ABC1D23");
    private final FinanciamentoTabela lista = new FinanciamentoTabela(FinanciamentoTabela.Modo.PAGAMENTO);
    private final TableCard cardLista = new TableCard("Financiamentos", lista.tabela(),
            "Nenhum financiamento registrado ainda.", Icons.Kind.WALLET, "financiamento(s)");

    private final CardLayout layoutDetalhe = new CardLayout();
    private final JPanel areaDetalhe = Theme.transparente(layoutDetalhe);
    private final JLabel lblCliente = Theme.label(" ", Font.BOLD, 17f, Theme.TEXT);
    private final JLabel lblDocumento = Theme.label(" ", Font.PLAIN, 13f, Theme.MUTED);
    private final JLabel lblVeiculo = Theme.label(" ", Font.PLAIN, 13f, Theme.MUTED);
    private final JLabel lblParcela = Theme.label(" ", Font.BOLD, 28f, Theme.ACCENT);
    private final JLabel lblProgresso = Theme.label(" ", Font.BOLD, 13f, Theme.TEXT);
    private final ProgressBarFlat barra = new ProgressBarFlat(Theme.SUCCESS);
    private final JLabel lblPago = Theme.label(" ", Font.BOLD, 14f, Theme.SUCCESS);
    private final JLabel lblRestante = Theme.label(" ", Font.BOLD, 14f, Theme.DANGER);
    private final JLabel lblSituacao = Theme.label(" ", Font.PLAIN, 13f, Theme.MUTED);
    private final HintTextField valorPagar = new HintTextField("Valor da parcela");
    private final RoundedButton btnPagar = new RoundedButton("Pagar parcela", RoundedButton.Variant.SUCCESS, Icons.Kind.CHECK);

    private Financiamento atual;
    private String textoPadraoValor = "";

    public PagamentoPanel(ConcessionariaService service) {
        super(service, "Pagamento de parcelas", "Localize o financiamento pela placa do veículo e registre o pagamento da parcela");
        setName("painel.pagamento");
        placa.setName("pagamento.placa");
        valorPagar.setName("pagamento.valor");
        btnPagar.setName("pagamento.pagar");

        Card busca = new Card();
        busca.setLayout(new BorderLayout(16, 0));
        busca.add(Theme.campo("Placa do veículo", placa), BorderLayout.CENTER);
        RoundedButton buscar = new RoundedButton("Buscar financiamento", RoundedButton.Variant.PRIMARY, Icons.Kind.SEARCH);
        buscar.setName("pagamento.buscar");
        JPanel alinhado = Theme.transparente(new BorderLayout());
        alinhado.add(buscar, BorderLayout.SOUTH);
        busca.add(alinhado, BorderLayout.EAST);

        Card detalhe = criarCardDetalhe();
        detalhe.setPreferredSize(new Dimension(390, 100));
        JPanel meio = Theme.transparente(new BorderLayout(18, 0));
        meio.add(cardLista, BorderLayout.CENTER);
        meio.add(detalhe, BorderLayout.EAST);

        corpo.add(busca, BorderLayout.NORTH);
        corpo.add(meio, BorderLayout.CENTER);

        Theme.aoDigitar(valorPagar, banner::ocultar);
        Theme.aoDigitar(placa, banner::ocultar);
        buscar.addActionListener(e -> executar(this::buscarPorPlaca));
        placa.addActionListener(e -> executar(this::buscarPorPlaca));
        btnPagar.addActionListener(e -> executar(this::pagar));
        lista.tabela().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Financiamento escolhido = lista.selecionado();
                if (escolhido != null && escolhido != atual) {
                    carregar(escolhido);
                }
            }
        });
        atualizar();
    }

    private Card criarCardDetalhe() {
        Card card = new Card();
        card.setLayout(new BorderLayout(0, 14));
        card.add(Theme.secao("Pagamento"), BorderLayout.NORTH);

        JLabel vazio = Theme.label("<html><div style='text-align:center;width:260px'>Selecione um financiamento na lista "
                + "ou busque pela placa para ver os detalhes e pagar uma parcela.</div></html>",
                Font.PLAIN, 14f, Theme.MUTED);
        vazio.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel detalhe = Theme.transparente(new BorderLayout(0, 14));
        JPanel topo = Theme.transparente(new GridLayout(3, 1, 0, 2));
        topo.add(lblCliente);
        topo.add(lblDocumento);
        topo.add(lblVeiculo);
        detalhe.add(topo, BorderLayout.NORTH);

        JPanel centro = Theme.transparente(new GridLayout(0, 1, 0, 8));
        centro.add(Theme.label("VALOR DA PARCELA", Font.BOLD, 11f, Theme.MUTED));
        centro.add(lblParcela);
        JPanel progresso = Theme.transparente(new BorderLayout(0, 6));
        progresso.add(lblProgresso, BorderLayout.NORTH);
        progresso.add(barra, BorderLayout.CENTER);
        centro.add(progresso);
        centro.add(linha("Valor pago", lblPago));
        centro.add(linha("Valor restante", lblRestante));
        detalhe.add(centro, BorderLayout.CENTER);

        JPanel pagamento = Theme.transparente(new BorderLayout(0, 12));
        pagamento.add(Theme.campo("Valor a pagar", valorPagar), BorderLayout.NORTH);
        JPanel acao = Theme.transparente(new BorderLayout(0, 8));
        acao.add(btnPagar, BorderLayout.NORTH);
        acao.add(lblSituacao, BorderLayout.SOUTH);
        pagamento.add(acao, BorderLayout.CENTER);
        detalhe.add(pagamento, BorderLayout.SOUTH);

        areaDetalhe.add(vazio, "vazio");
        areaDetalhe.add(detalhe, "detalhe");
        card.add(areaDetalhe, BorderLayout.CENTER);
        layoutDetalhe.show(areaDetalhe, "vazio");
        return card;
    }

    private JPanel linha(String rotulo, JLabel valor) {
        JPanel linha = Theme.transparente(new BorderLayout());
        linha.add(Theme.label(rotulo, Font.PLAIN, 13f, Theme.MUTED), BorderLayout.WEST);
        linha.add(valor, BorderLayout.EAST);
        return linha;
    }

    private void buscarPorPlaca() {
        Financiamento encontrado = service.buscarFinanciamentoPorPlaca(placa.getText());
        banner.ocultar();
        carregar(encontrado);
        lista.selecionar(encontrado);
    }

    private void carregar(Financiamento financiamento) {
        this.atual = financiamento;
        placa.setText(FinanciamentoInfo.placa(financiamento));
        preencherDetalhe();
        layoutDetalhe.show(areaDetalhe, "detalhe");
    }

    private void preencherDetalhe() {
        Financiamento f = atual;
        lblCliente.setText(FinanciamentoInfo.cliente(f));
        lblDocumento.setText(FinanciamentoInfo.tipo(f) + " · " + FinanciamentoInfo.documento(f));
        lblVeiculo.setText(FinanciamentoInfo.veiculoComPlaca(f));
        lblParcela.setText(Formatador.moeda(f.calcularValorParcela()));
        lblProgresso.setText(f.getParcelasPagas() + " de " + f.getParcelas() + " parcelas pagas");
        barra.setProgresso(f.getParcelas() == 0 ? 0 : (double) f.getParcelasPagas() / f.getParcelas());
        lblPago.setText(Formatador.moeda(f.calcularValorPago()));
        lblRestante.setText(Formatador.moeda(f.calcularValorAPagar()));
        boolean quitado = FinanciamentoInfo.quitado(f);
        textoPadraoValor = Formatador.moeda(f.calcularValorParcela());
        valorPagar.setText(quitado ? "" : textoPadraoValor);
        valorPagar.setEnabled(!quitado);
        btnPagar.setEnabled(!quitado);
        lblSituacao.setForeground(quitado ? Theme.SUCCESS : Theme.MUTED);
        lblSituacao.setText(quitado
                ? "Financiamento quitado — não há parcelas pendentes."
                : "Restam " + (f.getParcelas() - f.getParcelasPagas()) + " parcela(s) a pagar.");
    }

    private void pagar() {
        if (atual == null) {
            banner.erro("Selecione ou busque um financiamento antes de pagar.");
            return;
        }
        String texto = valorPagar.getText();
        Double valor = texto.trim().equals(textoPadraoValor)
                ? atual.calcularValorParcela() // valor exato da parcela, sem arredondamento de tela
                : Validador.decimal(texto, "valor a pagar", false);
        Financiamento pago = service.pagarParcela(FinanciamentoInfo.placa(atual), valor);
        banner.sucesso("Pagamento confirmado: parcela " + pago.getParcelasPagas() + " de " + pago.getParcelas()
                + " (" + Formatador.moeda(valor) + "). Restante: " + Formatador.moeda(pago.calcularValorAPagar()) + ".");
    }

    @Override
    public void atualizar() {
        Financiamento selecionado = atual;
        lista.setFinanciamentos(service.getFinanciamentos());
        cardLista.atualizar(service.getFinanciamentos().size());
        if (selecionado != null && service.getFinanciamentos().contains(selecionado)) {
            lista.selecionar(selecionado);
            preencherDetalhe();
        }
    }
}

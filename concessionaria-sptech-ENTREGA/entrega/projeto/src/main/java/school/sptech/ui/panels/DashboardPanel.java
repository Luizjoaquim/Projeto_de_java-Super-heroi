package school.sptech.ui.panels;

import school.sptech.financiamento.Financiamento;
import school.sptech.service.ConcessionariaService;
import school.sptech.service.Formatador;
import school.sptech.ui.Theme;
import school.sptech.ui.components.*;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Tela inicial: indicadores calculados a partir dos dados reais da aplicação. */
public class DashboardPanel extends BasePanel {

    private final StatCard cardFinanciamentos = new StatCard("FINANCIAMENTOS", Icons.Kind.DOCUMENT,
            Theme.ACCENT, Theme.ACCENT_SOFT);
    private final StatCard cardVeiculos = new StatCard("VEÍCULOS", Icons.Kind.CAR,
            new Color(0x7C3AED), new Color(0xF1EAFE));
    private final StatCard cardClientes = new StatCard("PESSOAS FÍSICAS", Icons.Kind.PERSON,
            new Color(0x0E7490), new Color(0xE0F5FA));
    private final StatCard cardEmpresas = new StatCard("EMPRESAS", Icons.Kind.BUILDING,
            Theme.WARNING, Theme.WARNING_BG);
    private final StatCard cardPago = new StatCard("TOTAL PAGO", Icons.Kind.TREND,
            Theme.SUCCESS, Theme.SUCCESS_BG);
    private final StatCard cardAPagar = new StatCard("A PAGAR", Icons.Kind.CLOCK,
            Theme.DANGER, Theme.DANGER_BG);

    private final JLabel percentual = Theme.label("0%", Font.BOLD, 34f, Theme.TEXT);
    private final JLabel detalhePago = Theme.label(" ", Font.PLAIN, 13f, Theme.MUTED);
    private final JLabel detalheRestante = Theme.label(" ", Font.PLAIN, 13f, Theme.MUTED);
    private final JLabel detalheQuitados = Theme.label(" ", Font.PLAIN, 13f, Theme.MUTED);
    private final ProgressBarFlat barra = new ProgressBarFlat(Theme.SUCCESS);

    private final FinanciamentoTabela recentes = new FinanciamentoTabela(FinanciamentoTabela.Modo.RECENTES);
    private final TableCard cardRecentes = new TableCard("Últimos financiamentos", recentes.tabela(),
            "Nenhum financiamento registrado ainda.", Icons.Kind.DOCUMENT, "no total");
    private final JPanel avisoVazio;

    public DashboardPanel(ConcessionariaService service, Navegador navegador) {
        super(service, "Painel geral", "Resumo da operação de " + service.getNomeConcessionaria());
        setName("painel.dashboard");

        avisoVazio = criarAvisoVazio();
        corpo.add(avisoVazio, BorderLayout.NORTH);

        JPanel grade = Theme.transparente(new GridLayout(2, 3, 18, 18));
        grade.add(cardFinanciamentos);
        grade.add(cardVeiculos);
        grade.add(cardClientes);
        grade.add(cardEmpresas);
        grade.add(cardPago);
        grade.add(cardAPagar);

        JPanel inferior = Theme.transparente(new BorderLayout(18, 0));
        Card progresso = criarCardProgresso();
        progresso.setPreferredSize(new Dimension(320, 100));
        inferior.add(progresso, BorderLayout.WEST);
        inferior.add(cardRecentes, BorderLayout.CENTER);

        JPanel conteudo = Theme.transparente(new BorderLayout(0, 18));
        conteudo.add(grade, BorderLayout.NORTH);
        conteudo.add(inferior, BorderLayout.CENTER);
        corpo.add(conteudo, BorderLayout.CENTER);
        atualizar();
    }

    private JPanel criarAvisoVazio() {
        Card aviso = new Card();
        aviso.setLayout(new BorderLayout(16, 0));
        JPanel textos = Theme.transparente(new GridLayout(2, 1, 0, 3));
        textos.add(Theme.secao("Comece por aqui"));
        textos.add(Theme.label("Ainda não há dados. Cadastre veículos, pessoas e empresas no menu lateral, "
                + "ou carregue dados de exemplo para conhecer o sistema.", Font.PLAIN, 13f, Theme.MUTED));
        aviso.add(textos, BorderLayout.CENTER);
        RoundedButton botao = new RoundedButton("Carregar dados de exemplo", RoundedButton.Variant.PRIMARY, Icons.Kind.TREND);
        botao.setName("dashboard.exemplo");
        botao.addActionListener(e -> executar(() -> {
            service.carregarExemplo();
            banner.sucesso("Dados de exemplo carregados. Explore os menus para ver veículos, clientes e financiamentos.");
        }));
        aviso.add(botao, BorderLayout.EAST);
        JPanel wrap = Theme.transparente(new BorderLayout());
        wrap.add(aviso, BorderLayout.CENTER);
        wrap.setVisible(false);
        return wrap;
    }

    private Card criarCardProgresso() {
        Card card = new Card();
        card.setLayout(new BorderLayout(0, 14));
        card.add(Theme.secao("Recebimento da carteira"), BorderLayout.NORTH);
        JPanel meio = new JPanel();
        meio.setOpaque(false);
        meio.setLayout(new BoxLayout(meio, BoxLayout.Y_AXIS));
        barra.setMaximumSize(new Dimension(Integer.MAX_VALUE, 12));
        barra.setPreferredSize(new Dimension(100, 12));
        JComponent[] itens = {percentual, barra, detalhePago, detalheRestante, detalheQuitados};
        int[] espacos = {12, 16, 6, 6, 0};
        for (int i = 0; i < itens.length; i++) {
            itens[i].setAlignmentX(Component.LEFT_ALIGNMENT);
            meio.add(itens[i]);
            if (espacos[i] > 0) {
                meio.add(Box.createVerticalStrut(espacos[i]));
            }
        }
        JPanel topo = Theme.transparente(new BorderLayout());
        topo.add(meio, BorderLayout.NORTH);
        card.add(topo, BorderLayout.CENTER);
        return card;
    }

    @Override
    public void atualizar() {
        List<Financiamento> todos = service.getFinanciamentos();
        double pago = service.totalValorPago();
        double aPagar = service.totalValorAPagar();
        double total = pago + aPagar;

        cardFinanciamentos.setValor(String.valueOf(todos.size()));
        cardFinanciamentos.setLegenda(service.contarQuitados() + " quitado(s)");
        cardVeiculos.setValor(String.valueOf(service.getVeiculos().size()));
        cardVeiculos.setLegenda(service.veiculosDisponiveis().size() + " disponível(is) para financiar");
        cardClientes.setValor(String.valueOf(service.getPessoas().size()));
        cardClientes.setLegenda(service.financiamentosPessoaFisica().size() + " financiamento(s) PF");
        cardEmpresas.setValor(String.valueOf(service.getEmpresas().size()));
        cardEmpresas.setLegenda(service.financiamentosPessoaJuridica().size() + " financiamento(s) PJ");
        cardPago.setValor(Formatador.moeda(pago));
        cardPago.setLegenda("Soma de todas as parcelas pagas");
        cardAPagar.setValor(Formatador.moeda(aPagar));
        cardAPagar.setLegenda("Saldo restante da carteira");

        double fracao = total > 0 ? pago / total : 0;
        percentual.setText(Math.round(fracao * 100) + "% recebido");
        barra.setProgresso(fracao);
        detalhePago.setText("Pago: " + Formatador.moeda(pago));
        detalheRestante.setText("A pagar: " + Formatador.moeda(aPagar));
        detalheQuitados.setText("Quitados: " + service.contarQuitados() + " de " + todos.size());

        List<Financiamento> ultimos = new ArrayList<>(todos);
        Collections.reverse(ultimos);
        recentes.setFinanciamentos(ultimos.size() > 8 ? ultimos.subList(0, 8) : ultimos);
        cardRecentes.atualizar(todos.size());
        avisoVazio.setVisible(service.semDados());
        revalidate();
        repaint();
    }
}

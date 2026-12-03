package school.sptech.ui;

import school.sptech.service.ConcessionariaService;
import school.sptech.ui.components.Icons;
import school.sptech.ui.components.NavButton;
import school.sptech.ui.panels.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Estrutura principal: menu lateral de navegação e a área onde cada tela é exibida. */
public class AppShell extends JPanel {

    public static final String DASHBOARD = "dashboard";
    public static final String VEICULOS = "veiculos";
    public static final String PESSOAS = "pessoas";
    public static final String EMPRESAS = "empresas";
    public static final String FINANCIAR_PF = "financiarPF";
    public static final String FINANCIAR_PJ = "financiarPJ";
    public static final String PESQUISA = "pesquisa";
    public static final String PAGAMENTO = "pagamento";

    private final CardLayout layout = new CardLayout();
    private final JPanel conteudo = new JPanel(layout);
    private final Map<String, BasePanel> paineis = new LinkedHashMap<>();
    private final Map<String, NavButton> botoes = new LinkedHashMap<>();

    public AppShell(ConcessionariaService service) {
        super(new BorderLayout());
        setName("appshell");
        conteudo.setBackground(Theme.BG);

        registrar(DASHBOARD, new DashboardPanel(service, this::navegar));
        registrar(VEICULOS, new VeiculosPanel(service));
        registrar(PESSOAS, new PessoasPanel(service));
        registrar(EMPRESAS, new EmpresasPanel(service));
        registrar(FINANCIAR_PF, new FinanciamentoPFPanel(service));
        registrar(FINANCIAR_PJ, new FinanciamentoPJPanel(service));
        registrar(PESQUISA, new PesquisaPanel(service));
        registrar(PAGAMENTO, new PagamentoPanel(service));

        add(criarMenu(service), BorderLayout.WEST);
        add(conteudo, BorderLayout.CENTER);

        service.adicionarOuvinte(() -> paineis.values().forEach(BasePanel::atualizar));
        navegar(DASHBOARD);
    }

    private void registrar(String id, BasePanel painel) {
        paineis.put(id, painel);
        conteudo.add(painel, id);
    }

    public void navegar(String id) {
        BasePanel painel = paineis.get(id);
        if (painel == null) {
            return;
        }
        painel.atualizar();
        layout.show(conteudo, id);
        botoes.forEach((chave, botao) -> botao.setSelecionado(chave.equals(id)));
    }

    public BasePanel painel(String id) {
        return paineis.get(id);
    }

    private JPanel criarMenu(ConcessionariaService service) {
        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBackground(Theme.NAVY);
        menu.setBorder(new EmptyBorder(22, 16, 18, 16));
        menu.setPreferredSize(new Dimension(252, 100));

        menu.add(criarMarca(service.getNomeConcessionaria()));
        menu.add(Box.createVerticalStrut(22));

        menu.add(grupo("GERAL"));
        menu.add(item(DASHBOARD, "Painel geral", Icons.Kind.DASHBOARD));
        menu.add(Box.createVerticalStrut(14));
        menu.add(grupo("CADASTROS"));
        menu.add(item(VEICULOS, "Veículos", Icons.Kind.CAR));
        menu.add(item(PESSOAS, "Pessoas físicas", Icons.Kind.PERSON));
        menu.add(item(EMPRESAS, "Empresas", Icons.Kind.BUILDING));
        menu.add(Box.createVerticalStrut(14));
        menu.add(grupo("FINANCIAMENTOS"));
        menu.add(item(FINANCIAR_PF, "Financiamento PF", Icons.Kind.DOCUMENT));
        menu.add(item(FINANCIAR_PJ, "Financiamento PJ", Icons.Kind.DOCUMENT));
        menu.add(item(PAGAMENTO, "Pagamento de parcelas", Icons.Kind.WALLET));
        menu.add(item(PESQUISA, "Buscar financiamentos", Icons.Kind.SEARCH));
        menu.add(Box.createVerticalGlue());

        JLabel rodape = Theme.label("<html>Os dados ficam em memória<br>enquanto o sistema está aberto.</html>",
                Font.PLAIN, 11f, new Color(0x7F93B3));
        rodape.setAlignmentX(Component.LEFT_ALIGNMENT);
        rodape.setBorder(new EmptyBorder(0, 6, 0, 0));
        menu.add(rodape);
        return menu;
    }

    private JComponent criarMarca(String nome) {
        JComponent marca = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(Theme.ACCENT);
                g2.fillRoundRect(6, 4, 44, 44, 14, 14);
                Icons.paint(g2, Icons.Kind.CAR, 14, 12, 28, Color.WHITE);
                g2.setColor(Color.WHITE);
                g2.setFont(Theme.font(Font.BOLD, 17f));
                g2.drawString(nome, 62, 24);
                g2.setColor(new Color(0x9FB3D1));
                g2.setFont(Theme.font(Font.PLAIN, 12f));
                g2.drawString("Gestão de financiamentos", 62, 42);
                g2.dispose();
            }
        };
        marca.setPreferredSize(new Dimension(220, 52));
        marca.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        marca.setAlignmentX(Component.LEFT_ALIGNMENT);
        return marca;
    }

    private JLabel grupo(String texto) {
        JLabel label = Theme.label(texto, Font.BOLD, 11f, new Color(0x7F93B3));
        label.setBorder(new EmptyBorder(0, 8, 6, 0));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private NavButton item(String id, String texto, Icons.Kind icone) {
        NavButton botao = new NavButton(texto, icone);
        botao.setName("menu." + id);
        botao.setAlignmentX(Component.LEFT_ALIGNMENT);
        botao.aoClicar(() -> navegar(id));
        botoes.put(id, botao);
        return botao;
    }

    public List<String> ids() {
        return new ArrayList<>(paineis.keySet());
    }
}

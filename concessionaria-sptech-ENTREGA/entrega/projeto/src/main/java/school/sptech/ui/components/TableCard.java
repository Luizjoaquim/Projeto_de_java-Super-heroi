package school.sptech.ui.components;

import school.sptech.ui.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;

/** Card com título, contador de registros e uma tabela (ou uma mensagem quando não há registros). */
public class TableCard extends Card {

    private final JLabel contador = Theme.label("", Font.PLAIN, 13f, Theme.MUTED);
    private final CardLayout layoutCentro = new CardLayout();
    private final JPanel centro = new JPanel(layoutCentro);
    private final JLabel mensagemVazia;
    private final String unidade;

    public TableCard(String titulo, ModernTable tabela, String mensagemVazia, Icons.Kind iconeVazio, String unidade) {
        this.unidade = unidade;
        setLayout(new BorderLayout(0, 14));

        JPanel cabecalho = Theme.transparente(new BorderLayout());
        cabecalho.add(Theme.secao(titulo), BorderLayout.WEST);
        cabecalho.add(contador, BorderLayout.EAST);
        add(cabecalho, BorderLayout.NORTH);

        JScrollPane rolagem = new JScrollPane(tabela);
        rolagem.setColumnHeaderView(tabela.getTableHeader());
        rolagem.setBorder(new LineBorder(Theme.BORDER));
        rolagem.getViewport().setBackground(Color.WHITE);
        rolagem.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        rolagem.getHorizontalScrollBar().setUI(new ModernScrollBarUI());
        rolagem.getVerticalScrollBar().setUnitIncrement(18);

        centro.setOpaque(false);
        centro.add(rolagem, "tabela");
        centro.add(painelVazio(mensagemVazia, iconeVazio), "vazio");
        this.mensagemVazia = (JLabel) ((JPanel) ((JPanel) centro.getComponent(1)).getComponent(0)).getComponent(1);
        add(centro, BorderLayout.CENTER);
        atualizar(0);
    }

    private JPanel painelVazio(String mensagem, Icons.Kind icone) {
        JPanel externo = new JPanel(new GridBagLayout());
        externo.setBackground(Color.WHITE);
        externo.setBorder(new LineBorder(Theme.BORDER));
        JPanel interno = Theme.transparente(new BorderLayout(0, 10));
        JComponent icon = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0xF1F5F9));
                g2.fillOval((getWidth() - 56) / 2, 0, 56, 56);
                Icons.paint(g2, icone, (getWidth() - 26) / 2.0, 15, 26, new Color(0x94A3B8));
                g2.dispose();
            }

            @Override
            public Dimension getPreferredSize() {
                return new Dimension(240, 56);
            }
        };
        JLabel texto = Theme.label(mensagem, Font.PLAIN, 14f, Theme.MUTED);
        texto.setHorizontalAlignment(SwingConstants.CENTER);
        interno.add(icon, BorderLayout.NORTH);
        interno.add(texto, BorderLayout.CENTER);
        externo.add(interno);
        return externo;
    }

    public void setMensagemVazia(String mensagem) {
        mensagemVazia.setText(mensagem);
    }

    /** Atualiza o contador e alterna entre a tabela e a mensagem de "nenhum registro". */
    public void atualizar(int total) {
        contador.setText(total + " " + unidade);
        layoutCentro.show(centro, total == 0 ? "vazio" : "tabela");
    }
}

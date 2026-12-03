package school.sptech.ui.components;

import school.sptech.ui.Theme;

import javax.swing.*;
import java.awt.*;

/** Card de indicador do dashboard: ícone colorido, título, valor em destaque e legenda. */
public class StatCard extends Card {

    private final JLabel valor = Theme.label("0", Font.BOLD, 24f, Theme.TEXT);
    private final JLabel legenda = Theme.label(" ", Font.PLAIN, 12f, Theme.MUTED);

    public StatCard(String titulo, Icons.Kind icone, Color cor, Color corFundo) {
        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(16, 18, 19, 18));
        JComponent badge = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(corFundo);
                g2.fillRoundRect(0, 0, 36, 36, 11, 11);
                Icons.paint(g2, icone, 8, 8, 20, cor);
                g2.dispose();
            }

            @Override
            public Dimension getPreferredSize() {
                return new Dimension(36, 36);
            }
        };
        JPanel topo = Theme.transparente(new BorderLayout(10, 0));
        topo.add(badge, BorderLayout.WEST);
        topo.add(Theme.label(titulo, Font.BOLD, 11f, Theme.MUTED), BorderLayout.CENTER);
        add(topo, BorderLayout.NORTH);

        JPanel textos = Theme.transparente(new BorderLayout(0, 2));
        textos.add(valor, BorderLayout.CENTER);
        textos.add(legenda, BorderLayout.SOUTH);
        add(textos, BorderLayout.CENTER);
    }

    public void setValor(String texto) {
        valor.setText(texto);
    }

    public void setLegenda(String texto) {
        legenda.setText(texto == null || texto.isEmpty() ? " " : texto);
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(d.width, 118);
    }
}

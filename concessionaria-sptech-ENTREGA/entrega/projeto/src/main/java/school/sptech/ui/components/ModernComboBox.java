package school.sptech.ui.components;

import school.sptech.ui.Theme;

import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.Path2D;
import java.util.function.Function;

/** Caixa de seleção com visual plano, texto personalizável e mensagem quando vazia. */
public class ModernComboBox<T> extends JComboBox<T> {

    private Function<T, String> formatador = item -> String.valueOf(item);
    private String textoVazio = "Selecione";

    public ModernComboBox() {
        setUI(new Ui());
        setOpaque(false);
        setBorder(new FieldBorder(4, 8));
        setFont(Theme.font(Font.PLAIN, 14f));
        setForeground(Theme.TEXT);
        setMaximumRowCount(8);
        setRenderer(new Renderizador());
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                repaint();
            }
        });
    }

    public void setFormatador(Function<T, String> formatador) {
        this.formatador = formatador;
    }

    public void setTextoVazio(String textoVazio) {
        this.textoVazio = textoVazio;
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(Math.max(d.width, 140), 42);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(isEnabled() ? Color.WHITE : new Color(0xF1F5F9));
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
        g2.dispose();
        super.paintComponent(g);
    }

    private final class Renderizador extends DefaultListCellRenderer {
        @Override
        @SuppressWarnings("unchecked")
        public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice,
                                                      boolean selecionado, boolean foco) {
            super.getListCellRendererComponent(lista, valor, indice, false, false);
            boolean naLista = indice >= 0;
            setBorder(BorderFactory.createEmptyBorder(8, naLista ? 12 : 6, 8, 12));
            if (valor == null) {
                setText(textoVazio);
                setForeground(new Color(0x94A3B8));
            } else {
                setText(formatador.apply((T) valor));
                setForeground(Theme.TEXT);
            }
            setFont(Theme.font(Font.PLAIN, 14f));
            setOpaque(naLista);
            if (naLista) {
                setBackground(selecionado ? Theme.ACCENT_SOFT : Color.WHITE);
            }
            return this;
        }
    }

    private static final class Ui extends BasicComboBoxUI {
        @Override
        protected JButton createArrowButton() {
            JButton botao = new JButton() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(Theme.MUTED);
                    g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    double cx = getWidth() / 2.0;
                    double cy = getHeight() / 2.0;
                    Path2D seta = new Path2D.Double();
                    seta.moveTo(cx - 4, cy - 2);
                    seta.lineTo(cx, cy + 2);
                    seta.lineTo(cx + 4, cy - 2);
                    g2.draw(seta);
                    g2.dispose();
                }
            };
            botao.setBorder(BorderFactory.createEmptyBorder());
            botao.setContentAreaFilled(false);
            botao.setFocusable(false);
            botao.setPreferredSize(new Dimension(30, 30));
            return botao;
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle limites, boolean foco) {
            // o fundo é pintado pelo próprio componente
        }

        @Override
        protected ComboPopup createPopup() {
            BasicComboPopup popup = new BasicComboPopup(comboBox);
            popup.setBorder(new LineBorder(Theme.BORDER_STRONG));
            return popup;
        }
    }
}

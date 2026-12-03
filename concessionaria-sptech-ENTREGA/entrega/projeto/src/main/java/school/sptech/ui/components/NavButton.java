package school.sptech.ui.components;

import school.sptech.ui.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** Item do menu lateral. */
public class NavButton extends JComponent {

    private final String texto;
    private final Icons.Kind icone;
    private boolean selecionado;
    private boolean sobre;
    private Runnable acao = () -> { };

    public NavButton(String texto, Icons.Kind icone) {
        this.texto = texto;
        this.icone = icone;
        setFocusable(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFont(Theme.font(Font.PLAIN, 14f));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                sobre = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                sobre = false;
                repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                acao.run();
            }
        });
        getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "ativar");
        getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "ativar");
        getActionMap().put("ativar", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                acao.run();
            }
        });
        addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                repaint();
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                repaint();
            }
        });
    }

    public void aoClicar(Runnable acao) {
        this.acao = acao;
    }

    public void setSelecionado(boolean selecionado) {
        this.selecionado = selecionado;
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(220, 44);
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, 44);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        if (selecionado) {
            g2.setColor(Theme.ACCENT);
            g2.fillRoundRect(0, 2, getWidth(), getHeight() - 4, 12, 12);
        } else if (sobre) {
            g2.setColor(Theme.NAVY_HOVER);
            g2.fillRoundRect(0, 2, getWidth(), getHeight() - 4, 12, 12);
        }
        if (isFocusOwner() && !selecionado) {
            g2.setColor(new Color(0x3B82F6));
            g2.drawRoundRect(0, 2, getWidth() - 1, getHeight() - 5, 12, 12);
        }
        Color cor = selecionado ? Color.WHITE : new Color(0xC3D0E6);
        Icons.paint(g2, icone, 16, (getHeight() - 20) / 2.0, 20, cor);
        g2.setFont(selecionado ? Theme.font(Font.BOLD, 14f) : getFont());
        g2.setColor(cor);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(texto, 48, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }
}

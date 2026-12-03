package school.sptech.ui.components;

import school.sptech.ui.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

/** Campo de texto moderno com texto de ajuda (placeholder). */
public class HintTextField extends JTextField {

    private String dica;

    public HintTextField(String dica) {
        this.dica = dica;
        setOpaque(false);
        setBorder(new FieldBorder(9, 12));
        setFont(Theme.font(Font.PLAIN, 14f));
        setForeground(Theme.TEXT);
        setCaretColor(Theme.ACCENT);
        setSelectionColor(new Color(0xBFDBFE));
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

    public void setDica(String dica) {
        this.dica = dica;
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(Math.max(d.width, 120), 42);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(isEnabled() ? Color.WHITE : new Color(0xF1F5F9));
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
        g2.dispose();
        super.paintComponent(g);
        if (getText().isEmpty() && dica != null) {
            Graphics2D h = (Graphics2D) g.create();
            h.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            h.setFont(getFont());
            h.setColor(new Color(0x94A3B8));
            Insets in = getInsets();
            FontMetrics fm = h.getFontMetrics();
            h.drawString(dica, in.left, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            h.dispose();
        }
    }
}

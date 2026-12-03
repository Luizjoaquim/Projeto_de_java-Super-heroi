package school.sptech.ui.components;

import school.sptech.ui.Theme;

import javax.swing.*;
import java.awt.*;

/** Botão plano com cantos arredondados em quatro variações de estilo. */
public class RoundedButton extends JButton {

    public enum Variant { PRIMARY, SECONDARY, SUCCESS }

    private final Variant variante;
    private final Icons.Kind icone;

    public RoundedButton(String texto, Variant variante) {
        this(texto, variante, null);
    }

    public RoundedButton(String texto, Variant variante, Icons.Kind icone) {
        super(texto);
        this.variante = variante;
        this.icone = icone;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setBorder(BorderFactory.createEmptyBorder());
        setFont(Theme.font(Font.BOLD, 13f));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        int largura = fm.stringWidth(getText()) + 40 + (icone != null ? 26 : 0);
        return new Dimension(Math.max(largura, 100), 42);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        boolean ativo = isEnabled();
        boolean sobre = ativo && getModel().isRollover();
        boolean pressionado = ativo && getModel().isPressed();

        Color fundo;
        Color texto;
        Color borda = null;
        switch (variante) {
            case SECONDARY -> {
                fundo = pressionado ? new Color(0xE2E8F0) : sobre ? new Color(0xF1F5F9) : Color.WHITE;
                texto = ativo ? Theme.TEXT : new Color(0x94A3B8);
                borda = Theme.BORDER_STRONG;
            }
            case SUCCESS -> {
                Color base = new Color(0x16A34A);
                fundo = !ativo ? new Color(0xCBD5E1) : pressionado ? new Color(0x14532D) : sobre ? new Color(0x15803D) : base;
                texto = Color.WHITE;
            }
            default -> {
                fundo = !ativo ? new Color(0xCBD5E1) : pressionado ? new Color(0x1E40AF) : sobre ? Theme.ACCENT_DARK : Theme.ACCENT;
                texto = Color.WHITE;
            }
        }
        g2.setColor(fundo);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
        if (borda != null) {
            g2.setColor(borda);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
        }
        if (isFocusOwner() && ativo) {
            g2.setColor(new Color(0x93C5FD));
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 11, 11);
        }

        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        int larguraTexto = fm.stringWidth(getText());
        int larguraIcone = icone != null ? 26 : 0;
        int x = (getWidth() - larguraTexto - larguraIcone) / 2;
        if (icone != null) {
            Icons.paint(g2, icone, x, (getHeight() - 18) / 2.0, 18, texto);
            x += larguraIcone;
        }
        g2.setColor(texto);
        g2.drawString(getText(), x, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }
}

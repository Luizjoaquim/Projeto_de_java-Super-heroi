package school.sptech.ui.components;

import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;

/** Barra de rolagem fina, sem botões de seta. */
public class ModernScrollBarUI extends BasicScrollBarUI {

    @Override
    protected void configureScrollBarColors() {
        thumbColor = new Color(0xCBD5E1);
        trackColor = Color.WHITE;
    }

    private JButton botaoVazio() {
        JButton botao = new JButton();
        botao.setPreferredSize(new Dimension(0, 0));
        botao.setMinimumSize(new Dimension(0, 0));
        botao.setMaximumSize(new Dimension(0, 0));
        return botao;
    }

    @Override
    protected JButton createDecreaseButton(int orientation) {
        return botaoVazio();
    }

    @Override
    protected JButton createIncreaseButton(int orientation) {
        return botaoVazio();
    }

    @Override
    protected void paintTrack(Graphics g, JComponent c, Rectangle area) {
        g.setColor(trackColor);
        g.fillRect(area.x, area.y, area.width, area.height);
    }

    @Override
    protected void paintThumb(Graphics g, JComponent c, Rectangle area) {
        if (area.isEmpty() || !scrollbar.isEnabled()) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(isDragging ? new Color(0x94A3B8) : isThumbRollover() ? new Color(0xB4C0D0) : thumbColor);
        g2.fillRoundRect(area.x + 2, area.y + 2, area.width - 4, area.height - 4, 8, 8);
        g2.dispose();
    }

    @Override
    public Dimension getPreferredSize(JComponent c) {
        return new Dimension(12, 12);
    }
}

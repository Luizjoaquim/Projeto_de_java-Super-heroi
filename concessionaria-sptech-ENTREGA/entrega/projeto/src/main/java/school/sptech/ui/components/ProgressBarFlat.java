package school.sptech.ui.components;

import javax.swing.*;
import java.awt.*;

/** Barra de progresso arredondada (0.0 a 1.0). */
public class ProgressBarFlat extends JComponent {

    private double progresso;
    private Color cor;

    public ProgressBarFlat(Color cor) {
        this.cor = cor;
    }

    public void setProgresso(double progresso) {
        this.progresso = Math.max(0, Math.min(1, progresso));
        repaint();
    }

    public void setCor(Color cor) {
        this.cor = cor;
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(200, 12);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int altura = 12;
        int y = (getHeight() - altura) / 2;
        g2.setColor(new Color(0xE2E8F0));
        g2.fillRoundRect(0, y, getWidth(), altura, altura, altura);
        int largura = (int) Math.round(getWidth() * progresso);
        if (largura > 0) {
            g2.setColor(cor);
            g2.fillRoundRect(0, y, Math.max(largura, altura), altura, altura, altura);
        }
        g2.dispose();
    }
}

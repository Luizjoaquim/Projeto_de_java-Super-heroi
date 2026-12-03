package school.sptech.ui.components;

import school.sptech.ui.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Painel branco com cantos arredondados, borda suave e sombra discreta. */
public class Card extends JPanel {

    private final int arco;

    public Card() {
        this(16);
    }

    public Card(int arco) {
        super(new BorderLayout());
        this.arco = arco;
        setOpaque(false);
        setBorder(new EmptyBorder(20, 22, 23, 22));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth() - 1;
        int h = getHeight() - 3;
        g2.setColor(new Color(15, 23, 42, 12));
        g2.fillRoundRect(0, 2, w, h, arco, arco);
        g2.setColor(Theme.CARD);
        g2.fillRoundRect(0, 0, w, h, arco, arco);
        g2.setColor(Theme.BORDER);
        g2.drawRoundRect(0, 0, w, h, arco, arco);
        g2.dispose();
        super.paintComponent(g);
    }
}

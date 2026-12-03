package school.sptech.ui.components;

import school.sptech.ui.Theme;

import javax.swing.border.Border;
import java.awt.*;

/** Borda arredondada que muda de cor quando o campo recebe o foco. */
public class FieldBorder implements Border {

    private final Insets margens;

    public FieldBorder(int vertical, int horizontal) {
        this.margens = new Insets(vertical, horizontal, vertical, horizontal);
    }

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int largura, int altura) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        boolean foco = c.hasFocus() || (c instanceof Container cont && temFilhoComFoco(cont));
        if (foco && c.isEnabled()) {
            g2.setColor(Theme.ACCENT);
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(x + 1, y + 1, largura - 3, altura - 3, 10, 10);
        } else {
            g2.setColor(c.isEnabled() ? Theme.BORDER_STRONG : Theme.BORDER);
            g2.drawRoundRect(x, y, largura - 1, altura - 1, 10, 10);
        }
        g2.dispose();
    }

    private boolean temFilhoComFoco(Container c) {
        for (Component filho : c.getComponents()) {
            if (filho.hasFocus()) {
                return true;
            }
        }
        return false;
    }

    @Override
    public Insets getBorderInsets(Component c) {
        return (Insets) margens.clone();
    }

    @Override
    public boolean isBorderOpaque() {
        return false;
    }
}

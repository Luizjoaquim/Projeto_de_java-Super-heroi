package school.sptech.ui.components;

import school.sptech.ui.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Faixa de mensagem (sucesso, erro, informação ou aviso) que some sozinha depois de alguns segundos. */
public class FeedbackBanner extends JPanel {

    private enum Tipo { SUCESSO, ERRO, INFO, AVISO }

    private final JLabel texto = new JLabel();
    private final Timer temporizador;
    private Tipo tipo = Tipo.INFO;

    public FeedbackBanner() {
        super(new BorderLayout());
        setOpaque(false);
        setBorder(new EmptyBorder(13, 52, 13, 18));
        texto.setFont(Theme.font(Font.BOLD, 13f));
        add(texto, BorderLayout.CENTER);
        setVisible(false);
        temporizador = new Timer(9000, e -> ocultar());
        temporizador.setRepeats(false);
    }

    public void sucesso(String mensagem) {
        mostrar(Tipo.SUCESSO, mensagem);
    }

    public void erro(String mensagem) {
        mostrar(Tipo.ERRO, mensagem);
    }

    public void info(String mensagem) {
        mostrar(Tipo.INFO, mensagem);
    }

    public void aviso(String mensagem) {
        mostrar(Tipo.AVISO, mensagem);
    }

    public void ocultar() {
        temporizador.stop();
        setVisible(false);
        revalidate();
        repaint();
    }

    private void mostrar(Tipo novo, String mensagem) {
        this.tipo = novo;
        texto.setText(mensagem);
        texto.setToolTipText(mensagem);
        texto.setForeground(corTexto());
        setVisible(true);
        revalidate();
        repaint();
        temporizador.restart();
    }

    private Color corTexto() {
        return switch (tipo) {
            case SUCESSO -> Theme.SUCCESS;
            case ERRO -> Theme.DANGER;
            case AVISO -> Theme.WARNING;
            case INFO -> Theme.ACCENT_DARK;
        };
    }

    private Color corFundo() {
        return switch (tipo) {
            case SUCESSO -> Theme.SUCCESS_BG;
            case ERRO -> Theme.DANGER_BG;
            case AVISO -> Theme.WARNING_BG;
            case INFO -> Theme.ACCENT_SOFT;
        };
    }

    private Icons.Kind icone() {
        return switch (tipo) {
            case SUCESSO -> Icons.Kind.CHECK;
            case ERRO -> Icons.Kind.CROSS;
            case AVISO -> Icons.Kind.WARNING;
            case INFO -> Icons.Kind.INFO;
        };
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(corFundo());
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
        g2.setColor(corTexto());
        g2.fillRoundRect(0, 0, 5, getHeight() - 1, 5, 5);
        Icons.paint(g2, icone(), 20, (getHeight() - 20) / 2.0, 20, corTexto());
        g2.dispose();
        super.paintComponent(g);
    }
}

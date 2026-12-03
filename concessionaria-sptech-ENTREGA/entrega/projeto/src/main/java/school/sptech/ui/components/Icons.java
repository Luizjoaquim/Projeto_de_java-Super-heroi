package school.sptech.ui.components;

import javax.swing.Icon;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.geom.Rectangle2D;

/** Ícones vetoriais simples desenhados com Java2D (sem arquivos externos). */
public final class Icons {

    public enum Kind {
        DASHBOARD, CAR, PERSON, BUILDING, DOCUMENT, SEARCH, MONEY, CHECK, CROSS, INFO, WARNING, TREND, CLOCK, WALLET
    }

    private Icons() {
    }

    public static Icon icon(Kind tipo, int tamanho, Color cor) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                paint((Graphics2D) g, tipo, x, y, tamanho, cor);
            }

            @Override
            public int getIconWidth() {
                return tamanho;
            }

            @Override
            public int getIconHeight() {
                return tamanho;
            }
        };
    }

    public static void paint(Graphics2D g0, Kind tipo, double x, double y, double tamanho, Color cor) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.translate(x, y);
        double escala = tamanho / 24.0;
        g.scale(escala, escala);
        g.setColor(cor);
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (tipo) {
            case DASHBOARD -> {
                g.draw(new RoundRectangle2D.Double(3, 3, 7, 7, 2, 2));
                g.draw(new RoundRectangle2D.Double(14, 3, 7, 7, 2, 2));
                g.draw(new RoundRectangle2D.Double(3, 14, 7, 7, 2, 2));
                g.draw(new RoundRectangle2D.Double(14, 14, 7, 7, 2, 2));
            }
            case CAR -> {
                g.draw(new RoundRectangle2D.Double(3, 11, 18, 6, 3, 3));
                Path2D teto = new Path2D.Double();
                teto.moveTo(6, 11);
                teto.lineTo(8.5, 6.5);
                teto.lineTo(15.5, 6.5);
                teto.lineTo(18, 11);
                g.draw(teto);
                g.fill(new Ellipse2D.Double(5, 15.5, 4, 4));
                g.fill(new Ellipse2D.Double(15, 15.5, 4, 4));
            }
            case PERSON -> {
                g.draw(new Ellipse2D.Double(8, 3.5, 8, 8));
                Path2D ombros = new Path2D.Double();
                ombros.moveTo(4.5, 21);
                ombros.curveTo(4.5, 14, 19.5, 14, 19.5, 21);
                g.draw(ombros);
            }
            case BUILDING -> {
                g.draw(new RoundRectangle2D.Double(5, 3, 14, 18, 2, 2));
                g.fill(new Rectangle2D.Double(8, 6.5, 2.2, 2.2));
                g.fill(new Rectangle2D.Double(13.8, 6.5, 2.2, 2.2));
                g.fill(new Rectangle2D.Double(8, 11, 2.2, 2.2));
                g.fill(new Rectangle2D.Double(13.8, 11, 2.2, 2.2));
                g.draw(new Rectangle2D.Double(10.2, 16, 3.6, 5));
            }
            case DOCUMENT -> {
                g.draw(new RoundRectangle2D.Double(5, 3, 14, 18, 3, 3));
                g.draw(new Line2D.Double(8.5, 9, 15.5, 9));
                g.draw(new Line2D.Double(8.5, 13, 15.5, 13));
                g.draw(new Line2D.Double(8.5, 17, 12.5, 17));
            }
            case SEARCH -> {
                g.draw(new Ellipse2D.Double(4, 4, 12, 12));
                g.draw(new Line2D.Double(14.5, 14.5, 20, 20));
            }
            case MONEY -> {
                g.draw(new Ellipse2D.Double(3, 3, 18, 18));
                g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
                FontMetrics fm = g.getFontMetrics();
                g.drawString("$", (24 - fm.stringWidth("$")) / 2f, 12 + (fm.getAscent() - fm.getDescent()) / 2f);
            }
            case CHECK -> {
                g.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                Path2D visto = new Path2D.Double();
                visto.moveTo(5, 12.5);
                visto.lineTo(10, 17.5);
                visto.lineTo(19, 7);
                g.draw(visto);
            }
            case CROSS -> {
                g.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.draw(new Line2D.Double(6, 6, 18, 18));
                g.draw(new Line2D.Double(18, 6, 6, 18));
            }
            case INFO -> {
                g.draw(new Ellipse2D.Double(3, 3, 18, 18));
                g.draw(new Line2D.Double(12, 11, 12, 16.5));
                g.fill(new Ellipse2D.Double(11, 6.8, 2, 2));
            }
            case WARNING -> {
                Path2D triangulo = new Path2D.Double();
                triangulo.moveTo(12, 3.5);
                triangulo.lineTo(21.5, 20);
                triangulo.lineTo(2.5, 20);
                triangulo.closePath();
                g.draw(triangulo);
                g.draw(new Line2D.Double(12, 9.5, 12, 14.5));
                g.fill(new Ellipse2D.Double(11, 16, 2, 2));
            }
            case TREND -> {
                Path2D linha = new Path2D.Double();
                linha.moveTo(3, 17);
                linha.lineTo(9, 11);
                linha.lineTo(13, 15);
                linha.lineTo(21, 6);
                g.draw(linha);
                Path2D seta = new Path2D.Double();
                seta.moveTo(15.5, 6);
                seta.lineTo(21, 6);
                seta.lineTo(21, 11.5);
                g.draw(seta);
            }
            case CLOCK -> {
                g.draw(new Ellipse2D.Double(3, 3, 18, 18));
                Path2D ponteiros = new Path2D.Double();
                ponteiros.moveTo(12, 7);
                ponteiros.lineTo(12, 12);
                ponteiros.lineTo(15.5, 14);
                g.draw(ponteiros);
            }
            case WALLET -> {
                g.draw(new RoundRectangle2D.Double(3, 6, 18, 13, 3, 3));
                g.draw(new Line2D.Double(3, 10.5, 21, 10.5));
                g.draw(new Line2D.Double(7, 15.5, 11, 15.5));
            }
        }
        g.dispose();
    }
}

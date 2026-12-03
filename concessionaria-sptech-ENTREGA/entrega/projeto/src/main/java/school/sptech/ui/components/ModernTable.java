package school.sptech.ui.components;

import school.sptech.ui.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import javax.swing.table.TableModel;
import java.awt.*;

/** JTable com visual limpo: cabeçalho discreto, linhas zebradas, colunas alinháveis e coluna de situação em "pílula". */
public class ModernTable extends JTable {

    private int[] alinhamentos = new int[0];
    private int colunaStatus = -1;

    public ModernTable(TableModel modelo) {
        super(modelo);
        setRowHeight(40);
        setShowVerticalLines(false);
        setShowHorizontalLines(true);
        setGridColor(new Color(0xEEF2F7));
        setIntercellSpacing(new Dimension(0, 1));
        setSelectionBackground(Theme.ACCENT_SOFT);
        setSelectionForeground(Theme.TEXT);
        setFont(Theme.font(Font.PLAIN, 13f));
        setForeground(Theme.TEXT);
        setFillsViewportHeight(true);
        setBackground(Color.WHITE);
        setAutoResizeMode(AUTO_RESIZE_ALL_COLUMNS);
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        getTableHeader().setReorderingAllowed(false);
        getTableHeader().setPreferredSize(new Dimension(100, 40));
        getTableHeader().setDefaultRenderer(new CabecalhoRenderer());
        setDefaultRenderer(Object.class, new CelulaRenderer());
    }

    public void setAlinhamentos(int... alinhamentos) {
        this.alinhamentos = alinhamentos;
    }

    public void setColunaStatus(int coluna) {
        this.colunaStatus = coluna;
    }

    public void setLarguras(int... larguras) {
        for (int i = 0; i < larguras.length && i < getColumnModel().getColumnCount(); i++) {
            TableColumn coluna = getColumnModel().getColumn(i);
            coluna.setPreferredWidth(larguras[i]);
            coluna.setMinWidth(Math.min(larguras[i], 70));
        }
    }

    private int alinhamento(int coluna) {
        return coluna < alinhamentos.length ? alinhamentos[coluna] : SwingConstants.LEFT;
    }

    /** Ocupa toda a largura quando há espaço; se faltar, mantém as larguras e mostra a rolagem horizontal. */
    @Override
    public boolean getScrollableTracksViewportWidth() {
        return getParent() == null || getPreferredSize().width <= getParent().getWidth();
    }

    private final class CabecalhoRenderer implements TableCellRenderer {
        private final JLabel label = new JLabel();

        CabecalhoRenderer() {
            label.setOpaque(true);
            label.setBackground(new Color(0xF8FAFC));
            label.setForeground(Theme.MUTED);
            label.setFont(Theme.font(Font.BOLD, 11f));
            label.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                    new EmptyBorder(0, 12, 0, 12)));
        }

        @Override
        public Component getTableCellRendererComponent(JTable tabela, Object valor, boolean sel, boolean foco,
                                                       int linha, int coluna) {
            label.setText(valor == null ? "" : valor.toString().toUpperCase());
            label.setHorizontalAlignment(alinhamento(coluna));
            return label;
        }
    }

    private final class CelulaRenderer extends DefaultTableCellRenderer {
        private Color fundoLinha = Color.WHITE;
        private Color pilulaFundo;
        private Color pilulaTexto;
        private boolean pilula;

        @Override
        public Component getTableCellRendererComponent(JTable tabela, Object valor, boolean selecionada,
                                                       boolean foco, int linha, int coluna) {
            super.getTableCellRendererComponent(tabela, valor, false, false, linha, coluna);
            setBorder(new EmptyBorder(0, 12, 0, 12));
            setHorizontalAlignment(alinhamento(coluna));
            setFont(Theme.font(Font.PLAIN, 13f));
            setForeground(Theme.TEXT);
            fundoLinha = selecionada ? Theme.ACCENT_SOFT : (linha % 2 == 0 ? Color.WHITE : new Color(0xFAFBFD));
            setBackground(fundoLinha);
            pilula = coluna == colunaStatus && valor != null;
            if (pilula) {
                String texto = valor.toString();
                switch (texto) {
                    case "Quitado", "Disponível" -> {
                        pilulaFundo = Theme.SUCCESS_BG;
                        pilulaTexto = Theme.SUCCESS;
                    }
                    case "Em andamento" -> {
                        pilulaFundo = Theme.ACCENT_SOFT;
                        pilulaTexto = Theme.ACCENT_DARK;
                    }
                    case "Financiado" -> {
                        pilulaFundo = Theme.WARNING_BG;
                        pilulaTexto = Theme.WARNING;
                    }
                    default -> {
                        pilulaFundo = new Color(0xF1F5F9);
                        pilulaTexto = Theme.MUTED;
                    }
                }
                setOpaque(false);
            } else {
                setOpaque(true);
            }
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (!pilula) {
                super.paintComponent(g);
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(fundoLinha);
            g2.fillRect(0, 0, getWidth(), getHeight());
            Font fonte = Theme.font(Font.BOLD, 12f);
            g2.setFont(fonte);
            FontMetrics fm = g2.getFontMetrics();
            String texto = getText();
            int largura = fm.stringWidth(texto) + 22;
            int altura = 24;
            int x = 12;
            int y = (getHeight() - altura) / 2;
            g2.setColor(pilulaFundo);
            g2.fillRoundRect(x, y, largura, altura, altura, altura);
            g2.setColor(pilulaTexto);
            g2.drawString(texto, x + 11, y + (altura - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }
}

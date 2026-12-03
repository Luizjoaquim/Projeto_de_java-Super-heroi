package school.sptech.ui;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.FontUIResource;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Set;

/** Paleta, fontes e pequenas fábricas de componentes usadas por toda a interface. */
public final class Theme {

    public static final Color NAVY = new Color(0x0B1F3F);
    public static final Color NAVY_DARK = new Color(0x081833);
    public static final Color NAVY_HOVER = new Color(0x16315E);
    public static final Color ACCENT = new Color(0x2563EB);
    public static final Color ACCENT_DARK = new Color(0x1D4ED8);
    public static final Color ACCENT_SOFT = new Color(0xE8F0FE);
    public static final Color BG = new Color(0xF1F4F9);
    public static final Color CARD = Color.WHITE;
    public static final Color BORDER = new Color(0xE2E8F0);
    public static final Color BORDER_STRONG = new Color(0xCBD5E1);
    public static final Color TEXT = new Color(0x1E293B);
    public static final Color MUTED = new Color(0x64748B);
    public static final Color SUCCESS = new Color(0x15803D);
    public static final Color SUCCESS_BG = new Color(0xE7F6EC);
    public static final Color DANGER = new Color(0xB91C1C);
    public static final Color DANGER_BG = new Color(0xFDECEC);
    public static final Color WARNING = new Color(0xB45309);
    public static final Color WARNING_BG = new Color(0xFEF3E2);

    private static final String FAMILIA = escolherFamilia();

    private Theme() {
    }

    private static String escolherFamilia() {
        String[] preferidas = {"Segoe UI", "Inter", "SF Pro Text", "Helvetica Neue", "Roboto", "Open Sans", "Arial"};
        Set<String> disponiveis = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String familia : preferidas) {
            if (disponiveis.contains(familia)) {
                return familia;
            }
        }
        return Font.SANS_SERIF;
    }

    public static Font font(int estilo, float tamanho) {
        return new Font(FAMILIA, Font.PLAIN, 13).deriveFont(estilo, tamanho);
    }

    /** Aplica look and feel e fontes padrão. Deve ser chamado antes de criar componentes. */
    public static void instalar() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignorada) {
            // mantém o look and feel padrão
        }
        Enumeration<Object> chaves = UIManager.getDefaults().keys();
        while (chaves.hasMoreElements()) {
            Object chave = chaves.nextElement();
            if (UIManager.get(chave) instanceof FontUIResource) {
                UIManager.put(chave, new FontUIResource(font(Font.PLAIN, 13)));
            }
        }
        UIManager.put("ToolTip.background", NAVY);
        UIManager.put("ToolTip.foreground", Color.WHITE);
        UIManager.put("ToolTip.border", BorderFactory.createEmptyBorder(6, 10, 6, 10));
    }

    public static JLabel label(String texto, int estilo, float tamanho, Color cor) {
        JLabel label = new JLabel(texto);
        label.setFont(font(estilo, tamanho));
        label.setForeground(cor);
        return label;
    }

    /** Título de seção dentro de um card. */
    public static JLabel secao(String texto) {
        return label(texto, Font.BOLD, 16f, TEXT);
    }

    /** Rótulo pequeno acima de um campo de formulário. */
    public static JPanel campo(String rotulo, JComponent componente) {
        JPanel painel = new JPanel(new BorderLayout(0, 6));
        painel.setOpaque(false);
        painel.add(label(rotulo, Font.BOLD, 12f, new Color(0x475569)), BorderLayout.NORTH);
        painel.add(componente, BorderLayout.CENTER);
        return painel;
    }

    public static void aoDigitar(JTextComponent campo, Runnable acao) {
        campo.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                acao.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                acao.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                acao.run();
            }
        });
    }

    public static JPanel transparente(LayoutManager layout) {
        JPanel painel = new JPanel(layout);
        painel.setOpaque(false);
        return painel;
    }
}

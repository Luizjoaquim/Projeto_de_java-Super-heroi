package school.sptech.ui;

import school.sptech.service.ConcessionariaService;
import school.sptech.ui.components.Icons;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

/** Janela principal da aplicação. */
public class MainWindow extends JFrame {

    private final AppShell shell;

    public MainWindow(ConcessionariaService service) {
        super(service.getNomeConcessionaria() + " — Gestão de financiamentos");
        shell = new AppShell(service);
        setContentPane(shell);
        setIconImage(criarIcone());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1120, 720));
        setSize(1360, 840);
        setLocationRelativeTo(null);
    }

    public AppShell getShell() {
        return shell;
    }

    private static Image criarIcone() {
        BufferedImage imagem = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = imagem.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Theme.ACCENT);
        g.fillRoundRect(2, 2, 60, 60, 18, 18);
        Icons.paint(g, Icons.Kind.CAR, 12, 12, 40, Color.WHITE);
        g.dispose();
        return imagem;
    }
}

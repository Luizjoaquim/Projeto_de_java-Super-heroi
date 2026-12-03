package school.sptech;

import school.sptech.service.ConcessionariaService;
import school.sptech.ui.MainWindow;
import school.sptech.ui.Theme;

import javax.swing.*;
import java.awt.GraphicsEnvironment;

/** Ponto de entrada: inicia a interface gráfica da concessionária. */
public class Main {

    public static final String NOME_CONCESSIONARIA = "SPTech Motors";

    public static void main(String[] args) {
        if (GraphicsEnvironment.isHeadless()) {
            System.err.println("Este sistema precisa de um ambiente gráfico (tela) para ser executado.");
            System.exit(1);
        }
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        SwingUtilities.invokeLater(() -> {
            Theme.instalar();
            ConcessionariaService service = new ConcessionariaService(NOME_CONCESSIONARIA);
            new MainWindow(service).setVisible(true);
        });
    }
}

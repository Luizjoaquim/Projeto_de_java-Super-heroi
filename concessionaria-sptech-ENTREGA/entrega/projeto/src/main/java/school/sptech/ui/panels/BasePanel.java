package school.sptech.ui.panels;

import school.sptech.service.ConcessionariaService;
import school.sptech.service.Mensagens;
import school.sptech.ui.Theme;
import school.sptech.ui.components.FeedbackBanner;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Estrutura comum das telas: título, subtítulo, faixa de feedback e área de conteúdo. */
public abstract class BasePanel extends JPanel {

    protected final ConcessionariaService service;
    protected final FeedbackBanner banner = new FeedbackBanner();
    protected final JPanel corpo = Theme.transparente(new BorderLayout(0, 18));

    protected BasePanel(ConcessionariaService service, String titulo, String subtitulo) {
        super(new BorderLayout(0, 18));
        this.service = service;
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(28, 32, 24, 32));

        JPanel cabecalho = Theme.transparente(new GridLayout(2, 1, 0, 4));
        cabecalho.add(Theme.label(titulo, Font.BOLD, 26f, Theme.TEXT));
        cabecalho.add(Theme.label(subtitulo, Font.PLAIN, 14f, Theme.MUTED));
        add(cabecalho, BorderLayout.NORTH);

        JPanel centro = Theme.transparente(new BorderLayout(0, 14));
        centro.add(banner, BorderLayout.NORTH);
        centro.add(corpo, BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);
    }

    /** Recarrega os dados exibidos a partir do serviço. */
    public abstract void atualizar();

    /** Executa uma ação de formulário mostrando erros de forma amigável. */
    protected void executar(Runnable acao) {
        try {
            acao.run();
        } catch (RuntimeException erro) {
            banner.erro(Mensagens.amigavel(erro));
        }
    }
}

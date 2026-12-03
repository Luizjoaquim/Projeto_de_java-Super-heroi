package school.sptech.ui.panels;

/** Permite que um painel peça a troca para outra tela. */
@FunctionalInterface
public interface Navegador {
    void irPara(String idPainel);
}

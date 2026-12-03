package school.sptech.ui.components;

import school.sptech.financiamento.Financiamento;
import school.sptech.service.Formatador;
import school.sptech.service.FinanciamentoInfo;

import javax.swing.SwingConstants;
import java.util.List;

/** Tabela de financiamentos com três configurações de colunas, conforme a tela que a usa. */
public class FinanciamentoTabela {

    public enum Modo { RESUMO, COMPLETO, PAGAMENTO, RECENTES }

    private final ListTableModel<Financiamento> modelo = new ListTableModel<>();
    private final ModernTable tabela;

    public FinanciamentoTabela(Modo modo) {
        final int E = SwingConstants.LEFT;
        final int D = SwingConstants.RIGHT;
        final int C = SwingConstants.CENTER;
        switch (modo) {
            case COMPLETO -> {
                modelo.coluna("Cliente / Empresa", f -> duasLinhas(FinanciamentoInfo.cliente(f),
                                FinanciamentoInfo.tipoCurto(f) + " · " + FinanciamentoInfo.documento(f)))
                        .coluna("Veículo", f -> duasLinhas(FinanciamentoInfo.placa(f), FinanciamentoInfo.veiculo(f)))
                        .coluna("Financiado", f -> Formatador.moeda(f.calcularValorFinanciamento()))
                        .coluna("Parcela", f -> Formatador.moeda(f.calcularValorParcela()))
                        .coluna("Pagas", FinanciamentoInfo::progresso)
                        .coluna("Valor pago", f -> Formatador.moeda(f.calcularValorPago()))
                        .coluna("Restante", f -> Formatador.moeda(f.calcularValorAPagar()))
                        .coluna("Situação", FinanciamentoInfo::situacao);
                tabela = new ModernTable(modelo);
                tabela.setRowHeight(56);
                tabela.setAlinhamentos(E, E, D, D, C, D, D, E);
                tabela.setLarguras(200, 140, 125, 105, 70, 120, 120, 112);
                tabela.setColunaStatus(7);
            }
            case PAGAMENTO -> {
                modelo.coluna("Cliente / Empresa", FinanciamentoInfo::cliente)
                        .coluna("Veículo", FinanciamentoInfo::veiculoComPlaca)
                        .coluna("Pagas", FinanciamentoInfo::progresso)
                        .coluna("Parcela", f -> Formatador.moeda(f.calcularValorParcela()))
                        .coluna("Situação", FinanciamentoInfo::situacao);
                tabela = new ModernTable(modelo);
                tabela.setAlinhamentos(E, E, C, D, E);
                tabela.setLarguras(125, 165, 65, 100, 110);
                tabela.setColunaStatus(4);
            }
            case RECENTES -> {
                modelo.coluna("Cliente / Empresa", FinanciamentoInfo::cliente)
                        .coluna("Veículo", FinanciamentoInfo::veiculoComPlaca)
                        .coluna("Financiado", f -> Formatador.moeda(f.calcularValorFinanciamento()))
                        .coluna("Pagas", FinanciamentoInfo::progresso)
                        .coluna("Situação", FinanciamentoInfo::situacao);
                tabela = new ModernTable(modelo);
                tabela.setAlinhamentos(E, E, D, C, E);
                tabela.setLarguras(140, 165, 125, 60, 110);
                tabela.setColunaStatus(4);
            }
            default -> {
                modelo.coluna("Cliente / Empresa", FinanciamentoInfo::cliente)
                        .coluna("Veículo", FinanciamentoInfo::veiculoComPlaca)
                        .coluna("Financiado", f -> Formatador.moeda(f.calcularValorFinanciamento()))
                        .coluna("Parcela", f -> Formatador.moeda(f.calcularValorParcela()))
                        .coluna("Pagas", FinanciamentoInfo::progresso)
                        .coluna("Valor pago", f -> Formatador.moeda(f.calcularValorPago()))
                        .coluna("Restante", f -> Formatador.moeda(f.calcularValorAPagar()))
                        .coluna("Situação", FinanciamentoInfo::situacao);
                tabela = new ModernTable(modelo);
                tabela.setAlinhamentos(E, E, D, D, C, D, D, E);
                tabela.setLarguras(140, 170, 115, 95, 60, 105, 105, 110);
                tabela.setColunaStatus(7);
            }
        }
    }

    private static String escapar(String texto) {
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static String semQuebra(String texto) {
        return escapar(texto).replace(" ", "&nbsp;");
    }

    /** Célula com texto principal e, abaixo, um detalhe em cinza. */
    private static String duasLinhas(String principal, String detalhe) {
        return "<html>" + semQuebra(principal) + "<br><font color='#64748B' size='-1'>" + semQuebra(detalhe) + "</font></html>";
    }

    public ModernTable tabela() {
        return tabela;
    }

    public ListTableModel<Financiamento> modelo() {
        return modelo;
    }

    public void setFinanciamentos(List<Financiamento> lista) {
        modelo.setLinhas(lista);
    }

    public Financiamento selecionado() {
        int linha = tabela.getSelectedRow();
        return linha < 0 ? null : modelo.linha(linha);
    }

    public void selecionar(Financiamento financiamento) {
        int indice = modelo.indiceDe(financiamento);
        if (indice >= 0) {
            tabela.setRowSelectionInterval(indice, indice);
            tabela.scrollRectToVisible(tabela.getCellRect(indice, 0, true));
        }
    }
}

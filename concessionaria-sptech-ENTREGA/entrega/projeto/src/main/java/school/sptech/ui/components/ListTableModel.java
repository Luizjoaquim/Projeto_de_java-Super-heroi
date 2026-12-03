package school.sptech.ui.components;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/** Modelo de tabela genérico: cada coluna é uma função que extrai o valor do objeto da linha. */
public class ListTableModel<T> extends AbstractTableModel {

    private record Coluna<T>(String nome, Function<T, Object> extrator) {
    }

    private final List<Coluna<T>> colunas = new ArrayList<>();
    private List<T> linhas = new ArrayList<>();

    public ListTableModel<T> coluna(String nome, Function<T, Object> extrator) {
        colunas.add(new Coluna<>(nome, extrator));
        return this;
    }

    public void setLinhas(List<T> novas) {
        this.linhas = new ArrayList<>(novas);
        fireTableDataChanged();
    }

    public T linha(int indice) {
        return linhas.get(indice);
    }

    public int indiceDe(T item) {
        return linhas.indexOf(item);
    }

    @Override
    public int getRowCount() {
        return linhas.size();
    }

    @Override
    public int getColumnCount() {
        return colunas.size();
    }

    @Override
    public String getColumnName(int coluna) {
        return colunas.get(coluna).nome();
    }

    @Override
    public Object getValueAt(int linha, int coluna) {
        return colunas.get(coluna).extrator().apply(linhas.get(linha));
    }

    @Override
    public boolean isCellEditable(int linha, int coluna) {
        return false;
    }
}

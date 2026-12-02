package testafacil.view.componentes;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import javax.swing.table.AbstractTableModel;

/**
 * Modelo de tabela genérico: cada coluna é uma função que tira o valor do objeto da linha.
 * Ex.: new ModeloTabela&lt;Projeto&gt;(new String[]{"Nome"}, Projeto::getNome)
 */
public class ModeloTabela<T> extends AbstractTableModel {

    private final String[] colunas;
    private final List<Function<T, Object>> extratores;
    private List<T> linhas = new ArrayList<>();

    @SafeVarargs
    public ModeloTabela(String[] colunas, Function<T, Object>... extratores) {
        this.colunas = colunas;
        this.extratores = List.of(extratores);
    }

    public void setLinhas(List<T> novas) {
        this.linhas = new ArrayList<>(novas);
        fireTableDataChanged();
    }

    public List<T> getLinhas() {
        return linhas;
    }

    public T getLinha(int linhaModelo) {
        return linhaModelo < 0 || linhaModelo >= linhas.size() ? null : linhas.get(linhaModelo);
    }

    public int indiceDe(T objeto) {
        return linhas.indexOf(objeto);
    }

    @Override
    public int getRowCount() {
        return linhas.size();
    }

    @Override
    public int getColumnCount() {
        return colunas.length;
    }

    @Override
    public String getColumnName(int coluna) {
        return colunas[coluna];
    }

    @Override
    public Object getValueAt(int linha, int coluna) {
        return extratores.get(coluna).apply(linhas.get(linha));
    }
}
